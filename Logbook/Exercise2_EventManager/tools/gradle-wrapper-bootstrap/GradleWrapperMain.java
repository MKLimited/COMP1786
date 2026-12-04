package org.gradle.wrapper;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/** Small bootstrap launcher for this coursework bundle's pinned Gradle distribution. */
public final class GradleWrapperMain {
    private GradleWrapperMain() {}

    public static void main(String[] args) throws Exception {
        Path projectDir = findProjectDir(args);
        Path propertiesFile = projectDir.resolve("gradle/wrapper/gradle-wrapper.properties");
        if (!Files.isRegularFile(propertiesFile)) {
            throw new IllegalStateException("Cannot find " + propertiesFile + ". Open the project root folder.");
        }

        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(propertiesFile)) {
            properties.load(input);
        }
        String distributionUrl = properties.getProperty("distributionUrl");
        if (distributionUrl == null || distributionUrl.isBlank()) {
            throw new IllegalStateException("distributionUrl is missing from gradle-wrapper.properties");
        }
        distributionUrl = distributionUrl.replace("\\:", ":").replace("\\/", "/");

        URI uri = URI.create(distributionUrl);
        String fileName = Paths.get(uri.getPath()).getFileName().toString();
        String distributionName = fileName.replaceFirst("\\.zip$", "");
        String gradleHomeName = fileName.replaceFirst("-(bin|all)\\.zip$", "");
        String checksum = sha256(distributionUrl).substring(0, 16);
        Path cacheDir = Paths.get(System.getProperty("user.home"), ".gradle", "wrapper", "dists",
                distributionName, checksum);
        Path gradleHome = cacheDir.resolve(gradleHomeName);
        Path executable = gradleHome.resolve(isWindows() ? "bin/gradle.bat" : "bin/gradle");

        if (!Files.isRegularFile(executable)) {
            Files.createDirectories(cacheDir);
            Path zipFile = cacheDir.resolve(fileName);
            if (!Files.isRegularFile(zipFile)) {
                System.out.println("Downloading Gradle distribution: " + distributionUrl);
                download(uri.toURL(), zipFile);
            }
            unzip(zipFile, cacheDir);
            Files.deleteIfExists(zipFile);
        }

        if (!Files.isRegularFile(executable)) {
            throw new IllegalStateException("Gradle executable was not found after extracting " + fileName);
        }

        List<String> command = new ArrayList<>();
        if (isWindows()) {
            command.add("cmd.exe");
            command.add("/c");
            command.add("call " + quote(executable.toAbsolutePath().toString()) + joinQuoted(args));
        } else {
            command.add(executable.toAbsolutePath().toString());
            for (String arg : args) command.add(arg);
        }
        Process process = new ProcessBuilder(command).directory(projectDir.toFile()).inheritIO().start();
        System.exit(process.waitFor());
    }

    private static Path findProjectDir(String[] args) {
        for (int i = 0; i < args.length - 1; i++) {
            if ("-p".equals(args[i]) || "--project-dir".equals(args[i])) {
                return Paths.get(args[i + 1]).toAbsolutePath().normalize();
            }
        }
        return Paths.get(System.getProperty("user.dir")).toAbsolutePath().normalize();
    }

    private static void download(URL url, Path destination) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setConnectTimeout(15000);
        connection.setReadTimeout(60000);
        connection.setInstanceFollowRedirects(true);
        connection.setRequestProperty("User-Agent", "COMP1786-Gradle-Wrapper/1.0");
        int status = connection.getResponseCode();
        if (status < 200 || status >= 300) {
            throw new IOException("Gradle distribution download failed with HTTP " + status + " from " + url);
        }
        try (InputStream input = new BufferedInputStream(connection.getInputStream())) {
            Files.copy(input, destination, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            connection.disconnect();
        }
    }

    private static void unzip(Path zipFile, Path destination) throws IOException {
        try (ZipInputStream input = new ZipInputStream(new BufferedInputStream(Files.newInputStream(zipFile)))) {
            ZipEntry entry;
            while ((entry = input.getNextEntry()) != null) {
                Path target = destination.resolve(entry.getName()).normalize();
                if (!target.startsWith(destination.normalize())) {
                    throw new IOException("Unsafe path in Gradle distribution archive: " + entry.getName());
                }
                if (entry.isDirectory()) {
                    Files.createDirectories(target);
                } else {
                    Files.createDirectories(target.getParent());
                    Files.copy(input, target, StandardCopyOption.REPLACE_EXISTING);
                    if (target.toString().replace('\\', '/').contains("/bin/")) {
                        target.toFile().setExecutable(true, false);
                    }
                }
                input.closeEntry();
            }
        }
    }

    private static String sha256(String value) throws Exception {
        byte[] digest = MessageDigest.getInstance("SHA-256").digest(value.getBytes(java.nio.charset.StandardCharsets.UTF_8));
        StringBuilder result = new StringBuilder();
        for (byte b : digest) result.append(String.format("%02x", b));
        return result.toString();
    }

    private static boolean isWindows() {
        return System.getProperty("os.name", "").toLowerCase().contains("win");
    }

    private static String quote(String value) {
        return "\"" + value.replace("\"", "\\\"") + "\"";
    }

    private static String joinQuoted(String[] args) {
        StringBuilder result = new StringBuilder();
        for (String arg : args) result.append(' ').append(quote(arg));
        return result.toString();
    }
}
