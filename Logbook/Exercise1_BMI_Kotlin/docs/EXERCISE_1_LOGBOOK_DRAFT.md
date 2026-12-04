# COMP1786 Logbook - Exercise 1: BMI Calculator

*Academic English draft. Replace the bracketed personal details and insert genuine screenshots and source listings after running the application. Select the completion statement only after the local Android Studio build and device tests have succeeded.*

## 1. Basic Information

**1.1 Student name:** [Your full name]  
**1.2 Who did you work with?:** Individual work  
**1.3 Exercise:** Exercise 1 - BMI Calculator  
**1.4 Completion:** [Select the statement that accurately reflects your tested result.]  

**1.5 Brief explanation:**

I developed a native Android BMI Calculator using Kotlin and Android XML layouts. The application accepts weight in kilograms or pounds and height in centimetres or metres. Before calculating BMI, it converts the entered measurements into kilograms and metres. It validates the input to prevent calculations using missing, non-numeric, non-finite, non-positive or out-of-range values. When an input is invalid, the application displays a field-level error message. For a valid calculation, it displays the BMI value and one of four colour-coded adult BMI categories.

The user interface follows a Warm Wellness visual direction, using a warm ivory background, muted sage accents, rounded cards and clearly labelled native Android controls. The calculation and validation rules are separated from the Activity so that they can be tested independently. The coursework brief does not specify exact numerical validation limits; therefore, I documented the implementation assumptions of 1-500 kg and 0.50-2.50 m after unit conversion. The project must be built and tested on an Android emulator or physical device before I claim that every requirement has been fully completed.

## 2. Exercise Answer

### 2.1 Screenshots demonstrating what I achieved

**Figure 1. BMI input screen.**  
[Insert a genuine screenshot of the running application.] This figure demonstrates the Warm Wellness interface, the weight and height fields, the measurement-unit selectors and the Calculate and Reset actions.

**Figure 2. Successful BMI calculation.**  
[Insert a genuine screenshot using 70 kg and 175 cm.] This figure demonstrates unit selection, BMI calculation and the Healthy weight category with its colour-coded presentation.

**Figure 3. Alternative BMI category.**  
[Insert a genuine screenshot using 80 kg and 170 cm.] This figure demonstrates that a different BMI category is communicated through a different colour treatment and explanatory message.

**Figure 4. Input validation.**  
[Insert a genuine screenshot showing an invalid or out-of-range value.] This figure demonstrates that the application rejects invalid input and identifies the field that needs correction.

### 2.2 Code that I wrote

**File: `BmiCalculator.kt` - calculation, unit conversion and validation**

The calculation logic is separated from the Activity. This separation keeps the BMI formula and validation rules independent of the screen layout. The function converts the selected units to kilograms and metres, checks the configured ranges, calculates BMI and maps the result to an adult BMI category. The implementation returns a success result or a validation error, allowing the Activity to respond appropriately.

[Insert the actual `BmiCalculator.kt` source code here.]

**File: `MainActivity.kt` - user interaction and result presentation**

The Activity connects the XML views to the calculation class. It reads the values entered by the user, determines the selected measurement units and calls the calculation function. It displays field-level validation errors when necessary. For a successful calculation, it updates the BMI value, category label, explanatory message and category-specific colour treatment. The Reset action clears the form and hides the previous result.

[Insert the actual `MainActivity.kt` source code here.]

**File: `activity_main.xml` - screen layout**

The XML layout defines a scrollable screen containing the introductory text, measurement card, input fields, unit selectors, action buttons, result card and disclaimer. Colours, text and dimensions are stored in Android resource files to make the interface more consistent and maintainable.

[Insert the actual relevant XML code here.]

## Testing Record

Complete the Actual Result column after running each case on an Android emulator or physical device.

| Test | Expected behaviour | Actual result |
|---|---|---|
| Valid metric values: 70 kg, 175 cm | Display BMI approximately 22.9 and Healthy weight | [Record after device test] |
| Valid mixed units: 154.3 lb, 1.75 m | Convert units and display BMI approximately 22.9 | [Record after device test] |
| Underweight: 50 kg, 180 cm | Display Underweight with its colour treatment | [Record after device test] |
| Overweight: 80 kg, 170 cm | Display Overweight with its colour treatment | [Record after device test] |
| Obesity: 90 kg, 170 cm | Display Obesity with its colour treatment | [Record after device test] |
| Missing/non-numeric input | Display a field-level error and no BMI result | [Record after device test] |
| Out-of-range input: 0.5 kg or 260 cm | Display a range error and no BMI result | [Record after device test] |
| Reset action | Clear both values, restore kg/cm and hide the result | [Record after device test] |

---

**Submission reminder:** The logbook template requires actual screenshots and actual source code, not screenshots of code. Insert the source files from the final project and capture screenshots directly from the running application.
