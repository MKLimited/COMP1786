package com.example.eventmanager

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

/**
 * Synchronises the local Room database with the coursework Supabase project.
 * Uses one JSON object per POST request to keep each PostgREST request body
 * small and unambiguous. All database/network work runs on a background thread.
 */
object SupabaseSyncClient {
    private val worker = Executors.newSingleThreadExecutor()

    fun downloadAll(context: Context, db: EventDatabase, done: (Boolean, String) -> Unit) {
        if (!SupabaseConfig.isConfigured) {
            done(false, "Set the Supabase Project URL and publishable key in SupabaseConfig.kt first.")
            return
        }
        if (!hasInternet(context)) {
            done(false, "No active internet connection. Connect and try again.")
            return
        }

        worker.execute {
            try {
                val remoteEvents = get("events?select=*&order=event_date.asc")
                val remoteSessions = get("sessions?select=*&order=session_time.asc")
                var importedEvents = 0
                var importedSessions = 0

                db.runInTransaction {
                    val localIdsByCloudId = mutableMapOf<String, Long>()
                    for (i in 0 until remoteEvents.length()) {
                        val row = remoteEvents.getJSONObject(i)
                        val cloudId = row.getString("id")
                        val existing = db.eventDao().findByCloudId(cloudId)
                        val remoteUpdatedAt = row.optLong("updated_at", System.currentTimeMillis())
                        val useRemote = existing == null || remoteUpdatedAt >= existing.updatedAt

                        val event = if (existing != null && !useRemote) {
                            existing
                        } else {
                            EventEntity(
                                id = existing?.id ?: 0L,
                                cloudId = cloudId,
                                name = row.getString("name"),
                                date = fromIsoDate(row.getString("event_date")),
                                location = row.getString("location"),
                                organiser = row.getString("organiser"),
                                type = row.getString("event_type"),
                                status = row.optString("event_status", EventStatuses.UPCOMING)
                                    .ifBlank { EventStatuses.UPCOMING },
                                description = nullableString(row, "description"),
                                contactEmail = nullableString(row, "contact_email"),
                                contactPhone = nullableString(row, "contact_phone"),
                                updatedAt = remoteUpdatedAt
                            )
                        }

                        val localId = if (useRemote) {
                            db.eventDao().upsertFromCloud(event)
                        } else {
                            event.id
                        }
                        localIdsByCloudId[cloudId] = localId
                        importedEvents++
                    }

                    for (i in 0 until remoteSessions.length()) {
                        val row = remoteSessions.getJSONObject(i)
                        val cloudEventId = row.getString("event_id")
                        val localEventId = localIdsByCloudId[cloudEventId]
                            ?: db.eventDao().findByCloudId(cloudEventId)?.id
                            ?: continue

                        val sessionId = row.getString("id")
                        val existingSession = db.sessionDao().findById(sessionId)
                        val remoteUpdatedAt = row.optLong("updated_at", System.currentTimeMillis())
                        val useRemote = existingSession == null || remoteUpdatedAt >= existingSession.updatedAt

                        if (useRemote) {
                            db.sessionDao().upsertFromCloud(
                                SessionEntity(
                                    id = sessionId,
                                    eventId = localEventId,
                                    name = row.getString("name"),
                                    time = row.getString("session_time"),
                                    speaker = nullableString(row, "speaker"),
                                    room = nullableString(row, "room"),
                                    type = row.optString("session_type", "Others").ifBlank { "Others" },
                                    description = nullableString(row, "description"),
                                    updatedAt = remoteUpdatedAt
                                )
                            )
                        }
                        importedSessions++
                    }
                }

                done(true, "Loaded $importedEvents events and $importedSessions sessions from Supabase.")
            } catch (t: Throwable) {
                done(false, "Cloud download failed: ${t.message ?: "Unknown error"}")
            }
        }
    }

    fun uploadAll(context: Context, db: EventDatabase, done: (Boolean, String) -> Unit) {
        if (!SupabaseConfig.isConfigured) {
            done(false, "Add the Supabase Project URL and publishable key in SupabaseConfig.kt first.")
            return
        }
        if (!hasInternet(context)) {
            done(false, "No active internet connection. Connect and try again.")
            return
        }

        worker.execute {
            try {
                val events = db.eventDao().getAllSnapshot()
                val sessions = db.sessionDao().getAllSnapshot()

                if (events.isEmpty()) {
                    done(true, "There are no local events to upload.")
                    return@execute
                }

                // Upload parent events first so that every Session foreign key exists remotely.
                val cloudIdsByLocalId = events.associate { it.id to it.cloudId }
                var uploadedEvents = 0
                for (event in events) {
                    val payload = JSONObject().apply {
                        put("id", event.cloudId)
                        put("name", event.name)
                        put("event_date", toIsoDate(event.date))
                        put("location", event.location)
                        put("organiser", event.organiser)
                        put("event_type", event.type)
                        put("event_status", event.status)
                        putNullable("description", event.description)
                        putNullable("contact_email", event.contactEmail)
                        putNullable("contact_phone", event.contactPhone)
                        put("updated_at", event.updatedAt)
                    }
                    post("events", payload)
                    uploadedEvents++
                }

                var uploadedSessions = 0
                for (session in sessions) {
                    val parentCloudId = cloudIdsByLocalId[session.eventId] ?: continue
                    val payload = JSONObject().apply {
                        put("id", session.id)
                        put("event_id", parentCloudId)
                        put("name", session.name)
                        put("session_time", session.time)
                        putNullable("speaker", session.speaker)
                        putNullable("room", session.room)
                        put("session_type", session.type)
                        putNullable("description", session.description)
                        put("updated_at", session.updatedAt)
                    }
                    post("sessions", payload)
                    uploadedSessions++
                }

                done(true, "Uploaded $uploadedEvents events and $uploadedSessions sessions to Supabase.")
            } catch (t: Throwable) {
                done(false, "Cloud upload failed: ${t.message ?: "Unknown error"}")
            }
        }
    }

    private fun get(path: String): JSONArray {
        val connection = (URL("${SupabaseConfig.PROJECT_URL}/rest/v1/$path").openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 15_000
            readTimeout = 20_000
            setRequestProperty("apikey", SupabaseConfig.PUBLISHABLE_KEY)
            setRequestProperty("Authorization", "Bearer ${SupabaseConfig.PUBLISHABLE_KEY}")
            setRequestProperty("Accept", "application/json")
            setRequestProperty("Accept-Profile", "public")
        }

        return try {
            val code = connection.responseCode
            val response = readResponse(connection, code)
            if (code !in 200..299) {
                throw IllegalStateException("GET returned HTTP $code: $response")
            }
            JSONArray(response)
        } finally {
            connection.disconnect()
        }
    }

    /** Sends exactly one JSON object with a fixed UTF-8 Content-Length. */
    private fun post(table: String, payload: JSONObject) {
        val bodyBytes = payload.toString().toByteArray(Charsets.UTF_8)
        require(bodyBytes.isNotEmpty()) { "Refusing to send an empty JSON body to $table." }

        val connection = (URL("${SupabaseConfig.PROJECT_URL}/rest/v1/$table?on_conflict=id").openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 15_000
            readTimeout = 20_000
            doOutput = true
            useCaches = false
            setFixedLengthStreamingMode(bodyBytes.size)
            setRequestProperty("apikey", SupabaseConfig.PUBLISHABLE_KEY)
            setRequestProperty("Authorization", "Bearer ${SupabaseConfig.PUBLISHABLE_KEY}")
            setRequestProperty("Content-Type", "application/json; charset=utf-8")
            setRequestProperty("Accept", "application/json")
            setRequestProperty("Content-Profile", "public")
            setRequestProperty("Prefer", "resolution=merge-duplicates,return=minimal")
        }

        try {
            connection.outputStream.use { output ->
                output.write(bodyBytes)
                output.flush()
            }

            val code = connection.responseCode
            val response = readResponse(connection, code)
            if (code !in 200..299) {
                // The response body is retained in the message so the actual PostgREST
                // details/message are visible in the app's upload error toast.
                throw IllegalStateException("$table returned HTTP $code: $response")
            }
        } finally {
            connection.disconnect()
        }
    }

    private fun readResponse(connection: HttpURLConnection, code: Int): String {
        val stream = if (code in 200..299) connection.inputStream else connection.errorStream
        return stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
    }

    private fun JSONObject.putNullable(key: String, value: String?) {
        put(key, value ?: JSONObject.NULL)
    }

    private fun nullableString(row: JSONObject, key: String): String? {
        if (row.isNull(key)) return null
        return row.optString(key).takeIf { it.isNotBlank() && it != "null" }
    }

    private fun fromIsoDate(value: String): String {
        val parts = value.take(10).split("-")
        require(parts.size == 3 && parts[0].length == 4 && parts[1].length == 2 && parts[2].length == 2) {
            "Invalid Supabase event_date: $value"
        }
        return "${parts[2]}/${parts[1]}/${parts[0]}"
    }

    private fun toIsoDate(value: String): String {
        val parts = value.split("/")
        require(parts.size == 3 && parts[0].length == 2 && parts[1].length == 2 && parts[2].length == 4) {
            "Invalid DD/MM/YYYY date: $value"
        }
        return "${parts[2]}-${parts[1]}-${parts[0]}"
    }

    private fun hasInternet(context: Context): Boolean {
        val manager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = manager.activeNetwork ?: return false
        val capabilities = manager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }
}
