**Bijli Bill Estimator** ⚡

An Android utility app built with *Kotlin, **XML, and **Material Components* in Android Studio to estimate electricity bills quickly—including meter-based estimation and appliance-level breakdown planning.

- *App Name:* Bijli Bill Estimator
- *Package Name:* com.example.bijlibillestimator
- *Repository:* [github.com/MALIKHUSNAIN41/BijliBillEstimator](https://github.com/MALIKHUSNAIN41/BijliBillEstimator)
- *Developer:* Husnain Malik

## Highlights

- *Meter-Based Estimation:* Estimate electricity usage directly from meter readings with an *Estimate From Meter* workflow.
- *Appliance-Aware Layout:* Structured UI sections (activity_main.xml) using ScrollView, LinearLayout, and MaterialCardView with custom theming (themes.xml).
- *Clean Android Architecture:* Core activity logic in MainActivity.kt with Gradle Kotlin DSL configuration.
- *Ready for Device Sharing:* Supports building debug/release APKs for direct installation and testing on Android devices.

## Project Structure

```text
BijliBillEstimator/
├── app/
│   ├── build.gradle.kts
│   └── src/main/
│       ├── java/com/example/bijlibillestimator/MainActivity.kt
│       └── res/layout/activity_main.xml
├── gradle/
├── build.gradle.kts
├── settings.gradle.kts
└── .gitignore
