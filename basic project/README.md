# Meal Database - Selenium & TestNG Project

This project builds on `MealDatabase.java` and `Recipe.java` by exposing the 40 meal recipes through a lightweight built-in Java web server (`MealWebApp.java`) and automating it with **Selenium WebDriver** and **TestNG**.

## Project Structure

- `pom.xml` — Maven configuration (Java 17, Selenium `4.54.0`, TestNG `7.10.2`)
- `testng.xml` — TestNG suite configuration
- `src/main/java/com/mealplanner/Recipe.java` — Meal model (`id`, `name`, `category`, `ingredients`, `time`)
- `src/main/java/com/mealplanner/MealDatabase.java` — Loads all 40 predefined meals
- `src/main/java/com/mealplanner/MealWebApp.java` — Built-in JDK `HttpServer` serving `/`, `/planner`, `/about`, `/recipe?id=...`, and `/api/add`
- `src/test/java/com/mealplanner/tests/MealPlannerSeleniumTest.java` — TestNG + Selenium tests covering:
  - **manage**: `implicitlyWait`, `pageLoadTimeout`, `window().setSize()`, `window().maximize()`, `addCookie()`, `getCookieNamed()`, `deleteCookieNamed()`
  - **text**: `getText()`, `getAttribute("value")`, `sendKeys()`, `clear()`
  - **button** & **click**: `isDisplayed()`, `isEnabled()`, `.click()` on Search, Reset, Calculate, and Add Meal buttons
  - **checkbox**: Category and Quick Meals checkboxes, per-meal selection checkboxes, `isSelected()`
  - **keys**: `Keys.ENTER`, `Keys.chord(Keys.CONTROL, "a")`, `Keys.BACK_SPACE`, `Keys.ESCAPE`, `Keys.TAB`
  - **navigation**: `navigate().to()`, `navigate().back()`, `navigate().forward()`, `navigate().refresh()`
  - **windows**: `getWindowHandle()`, `getWindowHandles()`, `switchTo().window()`, `close()`, returning to parent window

## How to Run

### Run all TestNG tests (visible Chrome window)
```powershell
.\mvnw.cmd test
```

### Run all TestNG tests (headless Chrome)
```powershell
.\mvnw.cmd test -Dheadless=true
```

### Run the web app manually in browser
Run `com.mealplanner.MealWebApp` from your IDE (or `java -cp target\classes com.mealplanner.MealWebApp`) and open `http://localhost:8085`.
