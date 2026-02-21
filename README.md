# Squid Math: Equation Swap

Native Android Kotlin puzzle game using multi-module Clean Architecture:
- `:domain` pure Kotlin game engine.
- `:data` DataStore-backed repositories.
- `:app` Jetpack Compose UI, navigation, and ViewModel.

## Modules
- `domain`: `BoardManager`, `EquationFinder`, `EquationValidator`, `ExpressionEvaluator`, `MoveFinder`, `GameController`, `AbilityManager`, `EconomyManager`, `LevelManager`.
- `data`: repositories for economy/abilities/levels.
- `app`: Main menu, level select, game screen, shop, and tutorial overlay.

## Run
Open in Android Studio and run the `app` module.

## Tests
Domain unit tests included for equation validation/finding, gravity/refill, and move availability.
