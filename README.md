# Recipe Explorer App 🍳

An Android recipe app built with Kotlin and Jetpack Compose that lets you search for recipes, filter by meal type or difficulty, view top-rated dishes, read cooking details, save favorite recipes and leave feedback.

## 🎯 Core Features

* Simple Landing / Onboarding Page: Opens with a custom welcome screen featuring a call-to-action button (Go to Home) that transitions smoothly into the main recipe discovery feed.

* Live Search: Provides real-time recipe searching by title of the recipes with debounced input handling to minimize unnecessary API calls, complete with one-tap clear and search submission actions.

* Multi-Criteria Filtering: Lets users narrow down recipes simultaneously by Meal Category (*Breakfast, Lunch, Dinner, Snack, Dessert, Beverages, Side Dish, Appetizer*) and Difficulty Level (*All Levels, Easy, Medium, Hard*).

* Featured Top-Rated Recipes: Highlights top-rated recipes (rated 4.8 and above) at the top of the feed, displaying each dish's rating badge, preparation time and calorie count for quick inspiration.

* Recipe Discovery List: Displays recipes in a grid with high-resolution dish photography, star ratings, prep duration and calorie tags, plus a **Love** icon button on each card to save recipes directly to your bookmarks.

* Load More Feature: Browse recipes seamlessly with incremental **Load More** pagination and a quick scroll-to-top button when viewing longer recipe lists.

* Scroll-to-Top Button: Includes a floating Arrow Up button on the right side that appears once more than 10 recipes are loaded so users can jump straight back to the top in a single tap.

* Detailed Recipe Page: Tapping any recipe card opens a full recipe detail with complete ingredient lists, step-by-step cooking instructions, cooking/preparation time and calories count.

* Bookmarks Page: Allows users to save and manage favorite recipes locally when offline and local image caching so saved and cached recipes remain accessible without an active internet connection.

## 📱 App Screenshots

| Onboarding / Landing | Home Feed | Search | Multi-Criteria Filter |
| :---: | :---: | :---: | :---: |
| ![Landing Page](screenshots/landing_page.png) | ![Home Feed](screenshots/home.png) | ![Search](screenshots/search.png) | ![Filter Tab](screenshots/filter_tab.png) |

| Scroll-to-Top / Load More | Recipe Details | Bookmarks | Clear Bookmarks |
| :---: | :---: | :---: | :---: |
| ![Load More](screenshots/load_more.png) | ![Recipe Details](screenshots/recipe_details.png) | ![Bookmarks](screenshots/bookmarks.png) | ![Clear Bookmarks](screenshots/clear_bookmarks.png) |

## 🏗️ Architecture & Tech Stack

* Language: Kotlin

* UI Toolkit: Jetpack Compose (Material 3)

* Architecture Pattern: MVVM (`RecipeViewModel`) with unidirectional data flow (`UIState`)

* Project Structure (`com.example.recipeexplorerapp`):

  * `model/` – Core domain data models (`Recipe.kt`)

  * `network/` – API integration (`RecipeApiService`) and memory/disk image caching (`ImageCache`)

  * `storage/` – Local persistence layers (`FavoritesStorage`, `OfflineRecipeStorage`)

  * `ui/` – Modular Compose screens and reusable components (`LandingScreen.kt`, `RecipeExplorerScreens.kt`, `FloatingBottomNavBar.kt`, `RecipeImage.kt`, `RecipeTheme.kt`)

  * `viewmodel/` – Centralized state management and logic (`RecipeViewModel.kt`)

## 🚀 How to Set Up and Run the App

### 1. System & Test Environment Requirements

* IDE: Android Studio Ladybug (2024.2.1) or newer

* JDK: Java 17 (included with Android Studio)

* Android SDK: Minimum API 24 (Android 7.0) | Target API 34/35

* Test Environment: Physical Android device with USB Debugging enabled, connected to the computer via USB cable.

### 2. Preparing the Physical Android Device

1. On your physical Android device, open Settings > About phone and tap Build number 7 times until developer mode is enabled.

2. Go back to Settings > System > Developer options and turn on USB debugging.

3. Connect the physical Android device to your computer using a USB data cable and tap “Allow” on the device's “*Allow USB debugging?*” prompt.

### 3. Installation & Execution Steps

1. Clone the repository project into your own local folder:

   ```
    git clone https://github.com/MasturaaMustafa/RecipeExplorerApp.git
   ```

2. Launch Android Studio, select File > Open and choose the `RecipeExplorerApp` folder.

3. Allow Android Studio to complete the automatic Gradle Sync.

4. Select your connected physical Android device from the target device dropdown in Android Studio's top toolbar and click Run 'app' ( ▶ or Shift + F10) to install and launch the app on the device.

5. Tap “Go to Home” button on the onboarding screen to browse the Recipe Explorer App.

## 📋 Engineering & Product Assumptions

1. Network Caching:

   * Previously loaded recipes and dish images are cached locally (`OfflineRecipeStorage` and `ImageCache`) to reduce repeat network requests and speed up browsing. A clear error message with a retry option is only shown if the app is offline on the very first launch before any recipes have been cached.

3. Bookmarks Data Storage:

   * Bookmarked recipes are stored directly on the phone using `FavoritesStorage` so saving or removing favorites feels instant and works without setting up a cloud database or backend.

4. Adaptive Screen Orientations:

   * Layouts are designed for mobile phone screens across both portrait and landscape orientations.
     
9. Recipe Ratings & Comments:
   
   * Users can view the recipes rating, rate and comment on each recipe directly from the recipe details.
  
 
