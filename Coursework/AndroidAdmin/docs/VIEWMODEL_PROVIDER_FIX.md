# Fix: ViewModelProvider constructor error

## Cause

The project was using the older `ViewModelProvider(owner)` construction pattern while the selected Lifecycle API exposes provider creation through `ViewModelProvider.create(owner)`. The two screens also extended `android.app.Activity`, which does not supply the `ViewModelStoreOwner` and `LifecycleOwner` contracts required by ViewModel and LiveData observation.

## Files changed

1. `app/src/main/java/com/example/eventmanager/MainActivity.kt`
2. `app/src/main/java/com/example/eventmanager/AddEventActivity.kt`
3. `app/build.gradle.kts`

Both screens now extend `androidx.activity.ComponentActivity`, and both use:

```kotlin
viewModel = ViewModelProvider.create(this)[EventViewModel::class.java]
```

The app module now declares:

```kotlin
implementation("androidx.activity:activity-ktx:1.13.0")
```

## Apply the fix in Android Studio

1. Close the old project or replace its files with the corresponding files from this fixed project.
2. Open the project root (the folder containing `settings.gradle.kts`).
3. Select **File > Sync Project with Gradle Files**.
4. Select **Build > Clean Project**.
5. Select **Build > Rebuild Project**.
6. Run the `app` configuration on the emulator.

The first Gradle sync requires Internet access to download the AndroidX Activity dependency and any missing Gradle artifacts.

## Verification status

Static source checks confirm that both screen classes extend `ComponentActivity`, both use `ViewModelProvider.create(this)`, and the previous constructor call has been removed. A full Gradle build and emulator run have not been completed in this environment because the Gradle distribution host was unreachable.
