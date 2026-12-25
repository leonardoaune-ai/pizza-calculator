# Pizza Calculator

An Android pizza dough calculator built with Kotlin and Jetpack Compose.

## Features

- Add any number of pizza sizes, with a dough-ball weight and quantity for each.
- Choose classic yeast, sourdough, biga, or poolish.
- Adjust hydration, yeast or active starter, and optional salt, sugar, and oil.
- Enter preferment, bulk fermentation, and final proofing times.
- See live total ingredients, separate preferment and final-mix amounts, and the total fermentation schedule.

All ingredient percentages are baker's percentages based on total flour. Biga uses 50% of the flour at 60% hydration; poolish uses 30% at 100% hydration. Sourdough starter is assumed to be at 100% hydration, and its flour and water are included in the total formula rather than added twice.

## Build

```bash
./gradlew testDebugUnitTest assembleDebug
```

The app targets Android 35 and supports Android 7.0 (API 24) and newer.
