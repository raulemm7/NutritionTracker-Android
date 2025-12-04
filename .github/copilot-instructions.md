# NutritionTracker-Android AI Agent Instructions

## Project Overview
Android nutrition tracking app built with **Jetpack Compose**, **Kotlin**, and **MVVM architecture**. Currently implements basic login/list/edit navigation structure with planned master-detail pattern for meal tracking (breakfast/lunch/dinner with food items).

## Tech Stack
- **UI**: Jetpack Compose (Material3) with Compose Navigation
- **Architecture**: MVVM with ViewModels and StateFlow
- **Networking**: Retrofit 2.9.0 + Gson converter
- **Min SDK**: 26 | Target SDK: 36 | JVM Target: 11
- **Build System**: Gradle with Kotlin DSL (version catalogs in `gradle/libs.versions.toml`)

## Key Architecture Patterns

### Package Structure
```
com.example.nutritiontracker_android/
├── data/
│   ├── DietEntry.kt           # Data models with @SerializedName annotations
│   ├── Meal.kt                # Meal data model (Breakfast, Lunch, Dinner)
│   ├── Food.kt                # Food item data model with calories
│   ├── local/
│   │   └── LocalDatabase.kt   # JSON-based local storage using SharedPreferences
│   └── network/
│       ├── RetrofitClient.kt  # Singleton Retrofit instance with OkHttp
│       ├── AuthService.kt     # Auth API interface + AuthApi object
│       ├── AuthInterceptor.kt # JWT token interceptor for Authorization headers
│       ├── TokenManager.kt    # JWT token storage via SharedPreferences
│       └── DietApiService.kt  # Diet API interface + DietApi object
├── ui/
│   ├── login/                 # LoginScreen + LoginViewModel
│   ├── list/                  # ListScreen + ListViewModel (displays meals)
│   ├── edit/                  # EditScreen + EditViewModel (manages foods)
│   └── theme/                 # Color, Type, Theme composables
├── navigation/
│   └── AppNavigation.kt       # NavHost with routes: login, list, edit/{itemId}
└── MainActivity.kt            # Entry point with AppNavigation()
```

### Navigation Pattern
- Uses Compose Navigation with string-based routes
- Route pattern: `"edit/{itemId}"` with argument extraction via `backStackEntry.arguments?.getString()`
- Login screen uses `popUpTo("login") { inclusive = true }` to prevent back navigation after auth

### ViewModel Pattern
- ViewModels use `MutableStateFlow<T>` internally, expose as `StateFlow<T>`
- UI observes state via `collectAsState()` in composables
- Network calls in `viewModelScope.launch` with try-catch + fallback to sample data
- Sealed classes for result states (e.g., `LoginResult.Success/Error/Loading/Idle`)

### Network Layer
- Base URL: `https://my-json-server.typicode.com/` (placeholder)
- API objects (e.g., `AuthApi`, `DietApi`) expose `retrofitService` lazily
- **Local Storage**: `LocalDatabase` class uses SharedPreferences with JSON serialization for persistent data
- **Fallback Strategy**: Try API first, if fails (HTTP 404), use LocalDatabase automatically
- All data (meals, foods) persists between app sessions via JSON storage

## Homework Requirements (Not Yet Implemented)

### Master-Detail Structure
**Master**: Meal categories (Breakfast, Lunch, Dinner) ✅ IMPLEMENTED  
**Detail**: Food items within each meal with add/delete functionality ✅ IMPLEMENTED

### Implementation Status
1. **Data Models** ✅: `Meal(id, name, mealType)` and `Food(id, name, calories, mealId)` created
2. **API Services** ✅: CRUD endpoints added in `DietApiService` for meals and foods
3. **List Screen** ✅: Displays 3 meal categories (Breakfast, Lunch, Dinner)
4. **Edit Screen** ✅: Full food management with:
   - Display foods for selected meal
   - Add food form (TextField + Button)
   - Delete button per food item
   - Total calories display
   - Back navigation to meals list
5. **Authentication** ✅: JWT token storage via `TokenManager` + `AuthInterceptor` for Authorization headers
6. **Local Storage** ✅: `LocalDatabase` class persists all data in JSON format via SharedPreferences

### Sample Data Structure for Testing
```kotlin
// In ViewModel init or fallback catch block
listOf(
    Meal(1, "Breakfast", "breakfast"),
    Meal(2, "Lunch", "lunch"),
    Meal(3, "Dinner", "dinner")
)

// For a selected meal
listOf(
    Food(1, "Oatmeal", 150, mealId = 1),
    Food(2, "Banana", 105, mealId = 1),
    Food(3, "Coffee", 2, mealId = 1)
)
```

## Development Workflow

### Running the App
- Build via Android Studio's "Run" button or Gradle task: `./gradlew installDebug`
- Ensure emulator/device is running (min API 26)
- Internet permission already declared in `AndroidManifest.xml`

### Adding Dependencies
1. Define version in `gradle/libs.versions.toml` under `[versions]`
2. Add library in `[libraries]` section with version reference
3. Use in `app/build.gradle.kts` via `implementation(libs.library.name)`
4. Sync Gradle

### Navigation Changes
- Add routes in `AppNavigation.kt` composable block
- Pass `navController` to screen composables
- Navigate with `navController.navigate("route/param")`

### State Management
- Use `mutableStateOf()` for local UI state (e.g., text fields)
- Use `StateFlow` in ViewModels for shared/persisted state
- Observe with `collectAsState()` in composables
- Trigger `LaunchedEffect(key)` for side effects on state changes (e.g., navigation on login success)

## Common Pitfalls
- **Do not** use `&&` in terminal commands (Windows PowerShell uses `;` for chaining)
- **Always** handle API failures gracefully (see existing try-catch + sample data pattern)
- **Remember** to use `Modifier.fillMaxWidth()` for full-width inputs (established pattern in LoginScreen)
- **Never** forget `@Composable` annotation on UI functions
- **Use** fully qualified names in navigation imports if IDE shows ambiguous references

## Testing Strategy
- Unit tests: `app/src/test/java/` (currently has placeholder `ExampleUnitTest.kt`)
- Instrumented tests: `app/src/androidTest/java/` (currently has placeholder)
- For homework: Mock API responses or use in-memory data for reliable testing

## Code Style
- Use Kotlin idiomatic patterns (data classes, sealed classes, object singletons)
- Compose UI: Column/Row/Box layouts with Modifier chains
- Spacing: `Spacer(modifier = Modifier.height(8.dp))` for vertical gaps
- Error display: Show error text above buttons in red `MaterialTheme.colorScheme.error`
