# COMP1786 Logbook - Exercise 1: BMI & Wellbeing

**Platform:** Native Android  
**Language:** Kotlin  
**UI approach:** Android Views with XML layouts  
**Design direction:** Warm Wellness  
**Package:** `com.example.bmicalculator`

## 1. Coursework requirements covered

This application is being developed against the supplied `CW2_COMP1786_Logbook_26-27.pdf` specification. It includes:

- Weight input in kilograms (`kg`) or pounds (`lb`).
- Height input in centimetres (`cm`) or metres (`m`).
- Unit conversion to kilograms and metres before the BMI calculation.
- BMI calculation using `weight (kg) / height (m)²`.
- Adult BMI feedback across four colour-coded categories.
- Validation for missing, non-numeric, non-finite, non-positive and out-of-range values.
- Clear field-level error messages when an input is invalid.
- A native, scrollable Android interface using XML layouts, standard Android views, reusable resources and a dedicated theme.
- Calculate and Reset actions, including recalculation from the keyboard's Done action.

The interface follows the selected **Warm Wellness** direction: warm ivory backgrounds, muted sage accents, soft surfaces and readable typography. The design is deliberately calm and restrained rather than using a clinical or high-contrast dashboard style.

## 2. Validation assumptions

The coursework asks for valid numbers within a reasonable range but does not prescribe exact numerical limits. This implementation uses the following explicit assumptions after converting the selected units:

- Weight: 1-500 kg.
- Height: 0.50-2.50 m.

These are implementation choices, not limits stated by the lecturer. They are documented so they can be explained and adjusted if required.

## 3. BMI category reference and limitation

The current implementation uses the commonly published adult BMI categories:

- Underweight: below 18.5.
- Healthy weight: 18.5 to below 25.
- Overweight: 25 to below 30.
- Obesity: 30 or above.

These thresholds are intended for adults. BMI is a screening measure rather than a diagnosis, and the application does not interpret BMI for children or teenagers.

Reference: US Centers for Disease Control and Prevention (CDC), *Adult BMI Categories*, https://www.cdc.gov/bmi/adult-calculator/bmi-categories.html (accessed 30 November 2026).

## 4. Project structure

```text
COMP1786_Logbook_Exercise1_BMI_Kotlin/
├── app/
│   ├── src/main/java/com/example/bmicalculator/
│   │   ├── BmiCalculator.kt       # Unit conversion, validation and BMI categories
│   │   └── MainActivity.kt        # View binding, input handling and result display
│   ├── src/main/res/
│   │   ├── drawable/              # Warm Wellness cards, inputs, buttons and icon
│   │   ├── layout/                # Main screen and spinner item layouts
│   │   └── values/                # Colours, dimensions, strings and theme
│   └── src/test/java/...          # Unit tests for calculation and validation
├── docs/
│   └── EXERCISE_1_LOGBOOK_DRAFT.md
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

## 5. Open and run in Android Studio

1. Download and extract the ZIP to a normal working folder, for example `Documents/AndroidProjects/`.
2. Open **Android Studio**.
3. On the Welcome screen, select **Open**. If another project is already open, use **File > Open**.
4. Select the extracted folder `COMP1786_Logbook_Exercise1_BMI_Kotlin`. Select the project root, not the `app` subfolder. The root contains `settings.gradle.kts` and `build.gradle.kts`.
5. When Android Studio asks whether to trust the project, choose **Trust Project** if the files came from this supplied project.
6. Allow **Gradle Sync** to finish. The configuration uses Android Gradle Plugin 8.11.1, Gradle 8.13, Kotlin 2.2.21, JDK 17 and Android SDK 36.
7. If Android Studio reports that SDK 36 is missing, open **Tools > SDK Manager**, select **Android SDK Platform 36**, and install it. Also ensure that Android SDK Build-Tools are installed.
8. Open **Tools > Device Manager** and create an emulator, preferably a recent Pixel device with API 36 (or a supported installed API level). Alternatively, connect a physical Android phone and enable Developer options and USB debugging.
9. Select the `app` run configuration in the top toolbar, select your emulator/device, and press the green **Run** triangle.
10. Wait for the app to install. It should open on the BMI input screen.

**First-time setup:** Gradle may need Internet access to download the Gradle distribution and Android/Kotlin dependencies. Do not open only the `app` folder; open the project root.

## 6. Test cases to run

| Test | Input | Expected result |
|---|---|---|
| Metric calculation | 70 kg, 175 cm | BMI approximately 22.9; Healthy weight |
| Mixed-unit calculation | 154.3 lb, 1.75 m | BMI approximately 22.9; Healthy weight |
| Underweight | 50 kg, 180 cm | Underweight; blue-grey result treatment |
| Overweight | 80 kg, 170 cm | Overweight; muted amber result treatment |
| Obesity | 90 kg, 170 cm | Obesity; muted terracotta result treatment |
| Missing/non-numeric input | Leave a field empty or enter letters | Field-level validation message; no result shown |
| Out-of-range input | 0.5 kg or 260 cm | Range error; no result shown |
| Reset | Calculate, then press Reset | Inputs clear, units return to kg/cm and result hides |
| Edit after calculation | Change either measurement after a result | Old result hides until Calculate is pressed again |

## 7. Run unit tests

In Android Studio, open the `BmiCalculatorTest.kt` file and select the green run icon beside the class or a test method. Alternatively, open the Gradle tool window and run `app > Tasks > verification > testDebugUnitTest`.

The tests cover metric calculation, mixed-unit conversion, all four categories, configured range boundaries, invalid ranges and non-finite values. UI behaviour still needs to be checked on an emulator or physical device.

## 8. Current verification status

- The Kotlin calculation and validation source is designed to be independently unit-tested.
- XML resource files and the manifest have been reviewed for consistency at source level.
- A full Android Gradle build and emulator run have **not** been completed in this preparation environment because an Android SDK and emulator are not available here.
- Do not mark the logbook as fully complete until Gradle Sync, the app build, the tests and the emulator/device checks have succeeded on your machine.

## 9. Genuine logbook screenshots to capture

After running the application, capture these screenshots from the emulator or physical device:

1. **Input screen:** show the Warm Wellness design, weight and height fields, and unit selectors.
2. **Successful result:** enter `70` kg and `175` cm, press Calculate, and show BMI `22.9` with the Healthy weight category.
3. **Alternative category:** for example, enter `80` kg and `170` cm and show the Overweight colour treatment.
4. **Validation:** enter an out-of-range value such as `260` cm and show the relevant error.
5. **Reset:** optionally show that inputs clear and the result panel is hidden.

Use screenshots captured from the running app. Do not substitute design mock-ups for evidence of a functioning application.
