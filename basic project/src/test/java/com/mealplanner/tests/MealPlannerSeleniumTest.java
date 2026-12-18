package com.mealplanner.tests;

import com.mealplanner.MealWebApp;
import org.openqa.selenium.By;
import org.openqa.selenium.Cookie;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.io.IOException;
import java.time.Duration;
import java.util.Set;

/**
 * End-to-end Selenium + TestNG suite covering text, button, checkbox, click,
 * keys, navigation, manage, and windows on the MealDatabase web application.
 */
public class MealPlannerSeleniumTest {

    private static final long STEP_DELAY_MS = 2000;

    private MealWebApp app;
    private WebDriver driver;
    private WebDriverWait wait;
    private String baseUrl;

    /**
     * Pauses execution for the given milliseconds (Java equivalent of Python's time.sleep)
     * so browser interactions remain easy to follow visually.
     */
    private void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @BeforeClass
    public void setUpSuite() throws IOException {
        app = new MealWebApp(0);
        app.start();
        baseUrl = app.getBaseUrl();

        ChromeOptions options = new ChromeOptions();
        if (Boolean.parseBoolean(System.getProperty("headless", "false"))) {
            options.addArguments("--headless=new", "--window-size=1280,800");
        }
        driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(15));
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @BeforeMethod
    public void resetApplicationState() {
        app.resetMeals();
        driver.get(baseUrl + "/");
        wait.until(ExpectedConditions.textToBePresentInElementLocated(
                By.id("mealCount"), "Showing 40 of 40 meals"));
        sleep(STEP_DELAY_MS);
    }

    @AfterClass(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
        if (app != null) {
            app.stop();
        }
    }

    @Test(priority = 1, description = "Demonstrates driver.manage(): window size, maximize, timeouts, and cookies")
    public void testManageWindowTimeoutsAndCookies() {
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        driver.manage().window().setSize(new Dimension(1100, 750));
        sleep(STEP_DELAY_MS);
        Dimension resized = driver.manage().window().getSize();
        Assert.assertTrue(resized.getWidth() >= 1000 && resized.getHeight() >= 700,
                "Expected window size to update");

        driver.manage().window().maximize();
        sleep(STEP_DELAY_MS);

        Cookie customCookie = new Cookie("preferredCategory", "Breakfast");
        driver.manage().addCookie(customCookie);

        Cookie retrieved = driver.manage().getCookieNamed("preferredCategory");
        Assert.assertNotNull(retrieved, "Cookie should be stored by browser");
        Assert.assertEquals(retrieved.getValue(), "Breakfast");

        driver.manage().deleteCookieNamed("preferredCategory");
        Assert.assertNull(driver.manage().getCookieNamed("preferredCategory"),
                "Cookie should be removed after deleteCookieNamed");
    }

    @Test(priority = 2, description = "Demonstrates text reading (getText/getAttribute), typing (sendKeys), and clearing")
    public void testTextReadWriteAndClear() {
        WebElement title = driver.findElement(By.id("pageTitle"));
        Assert.assertEquals(title.getText(), "Meal Database & Planner");

        WebElement countBadge = driver.findElement(By.id("mealCount"));
        Assert.assertEquals(countBadge.getText(), "Showing 40 of 40 meals");

        WebElement searchInput = driver.findElement(By.id("searchInput"));
        searchInput.sendKeys("Paneer");
        sleep(STEP_DELAY_MS);
        Assert.assertEquals(searchInput.getAttribute("value"), "Paneer");

        driver.findElement(By.id("searchBtn")).click();
        sleep(STEP_DELAY_MS);
        Assert.assertEquals(countBadge.getText(), "Showing 6 of 40 meals");

        searchInput.clear();
        sleep(STEP_DELAY_MS);
        Assert.assertEquals(searchInput.getAttribute("value"), "");
    }

    @Test(priority = 3, description = "Demonstrates button states (isDisplayed/isEnabled) and click() interactions")
    public void testButtonsAndClick() {
        WebElement searchBtn = driver.findElement(By.id("searchBtn"));
        WebElement resetBtn = driver.findElement(By.id("resetBtn"));
        WebElement calcTimeBtn = driver.findElement(By.id("calcTimeBtn"));

        Assert.assertTrue(searchBtn.isDisplayed() && searchBtn.isEnabled());
        Assert.assertTrue(resetBtn.isDisplayed() && resetBtn.isEnabled());
        Assert.assertTrue(calcTimeBtn.isDisplayed() && calcTimeBtn.isEnabled());

        driver.findElement(By.id("maxTimeInput")).sendKeys("10");
        sleep(STEP_DELAY_MS);
        searchBtn.click();
        sleep(STEP_DELAY_MS);

        String status = driver.findElement(By.id("statusMessage")).getText();
        Assert.assertTrue(status.contains("Search clicked"), "Status should reflect search button click");
        Assert.assertEquals(driver.findElement(By.id("mealCount")).getText(), "Showing 11 of 40 meals");

        resetBtn.click();
        sleep(STEP_DELAY_MS);
        Assert.assertEquals(driver.findElement(By.id("statusMessage")).getText(), "Filters reset");
        Assert.assertEquals(driver.findElement(By.id("mealCount")).getText(), "Showing 40 of 40 meals");
    }

    @Test(priority = 4, description = "Demonstrates checkbox selection, isSelected(), and meal time calculation")
    public void testCheckboxesAndSelection() {
        WebElement catBreakfast = driver.findElement(By.id("catBreakfast"));
        WebElement quickOnly = driver.findElement(By.id("quickOnly"));

        Assert.assertFalse(catBreakfast.isSelected());
        Assert.assertFalse(quickOnly.isSelected());

        catBreakfast.click();
        sleep(STEP_DELAY_MS);
        Assert.assertTrue(catBreakfast.isSelected());
        Assert.assertEquals(driver.findElement(By.id("mealCount")).getText(), "Showing 10 of 40 meals");

        quickOnly.click();
        sleep(STEP_DELAY_MS);
        Assert.assertTrue(quickOnly.isSelected());
        Assert.assertEquals(driver.findElement(By.id("mealCount")).getText(), "Showing 4 of 40 meals");

        WebElement pohaCheckbox = driver.findElement(By.id("select-101"));
        WebElement oatsCheckbox = driver.findElement(By.id("select-107"));
        pohaCheckbox.click();
        oatsCheckbox.click();
        sleep(STEP_DELAY_MS);
        Assert.assertTrue(pohaCheckbox.isSelected());
        Assert.assertTrue(oatsCheckbox.isSelected());

        driver.findElement(By.id("calcTimeBtn")).click();
        sleep(STEP_DELAY_MS);
        Assert.assertEquals(driver.findElement(By.id("selectedSummary")).getText(),
                "Selected: 2 meal(s), Total Prep Time: 25 mins");

        quickOnly.click();
        sleep(STEP_DELAY_MS);
        Assert.assertFalse(quickOnly.isSelected());
    }

    @Test(priority = 5, description = "Demonstrates keyboard Keys: ENTER, CONTROL+A, BACK_SPACE, ESCAPE, and TAB")
    public void testKeyboardKeys() {
        WebElement searchInput = driver.findElement(By.id("searchInput"));
        searchInput.sendKeys("Dosa" + Keys.ENTER);
        sleep(STEP_DELAY_MS);

        Assert.assertTrue(driver.findElement(By.id("statusMessage")).getText().startsWith("Enter key:"));
        Assert.assertEquals(driver.findElement(By.id("mealCount")).getText(), "Showing 1 of 40 meals");

        searchInput.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        sleep(STEP_DELAY_MS);
        Assert.assertEquals(searchInput.getAttribute("value"), "");

        searchInput.sendKeys("Rice");
        sleep(STEP_DELAY_MS);
        searchInput.sendKeys(Keys.ESCAPE);
        sleep(STEP_DELAY_MS);
        Assert.assertEquals(searchInput.getAttribute("value"), "");
        Assert.assertEquals(driver.findElement(By.id("statusMessage")).getText(), "Search cleared via Escape");

        WebElement newName = driver.findElement(By.id("newName"));
        newName.sendKeys("Pesarattu", Keys.TAB);
        WebElement activeAfterFirstTab = driver.switchTo().activeElement();
        Assert.assertEquals(activeAfterFirstTab.getAttribute("id"), "newCategory");

        new Select(activeAfterFirstTab).selectByVisibleText("Breakfast");
        activeAfterFirstTab.sendKeys(Keys.TAB);
        driver.switchTo().activeElement().sendKeys("Moong Dal, Ginger", Keys.TAB);
        driver.switchTo().activeElement().sendKeys("20");
        sleep(STEP_DELAY_MS);

        driver.findElement(By.id("addMealBtn")).click();
        wait.until(ExpectedConditions.textToBePresentInElementLocated(
                By.id("mealCount"), "Showing 41 of 41 meals"));
        sleep(STEP_DELAY_MS);
        Assert.assertTrue(driver.findElement(By.id("statusMessage")).getText().contains("Added meal Pesarattu"));
    }

    @Test(priority = 6, description = "Demonstrates driver.navigate(): to(), back(), forward(), and refresh()")
    public void testNavigation() {
        driver.navigate().to(baseUrl + "/planner");
        sleep(STEP_DELAY_MS);
        Assert.assertEquals(driver.getTitle(), "Meal Planner - Weekly Schedule");
        Assert.assertEquals(driver.findElement(By.id("plannerTitle")).getText(), "Weekly Meal Planner");

        driver.navigate().to(baseUrl + "/about");
        sleep(STEP_DELAY_MS);
        Assert.assertEquals(driver.getTitle(), "Nutrition Guide - Meal Database");
        Assert.assertEquals(driver.findElement(By.id("aboutTitle")).getText(), "Nutrition & Cooking Guide");

        driver.navigate().back();
        sleep(STEP_DELAY_MS);
        Assert.assertTrue(driver.getCurrentUrl().endsWith("/planner"));
        Assert.assertEquals(driver.getTitle(), "Meal Planner - Weekly Schedule");

        driver.navigate().forward();
        sleep(STEP_DELAY_MS);
        Assert.assertTrue(driver.getCurrentUrl().endsWith("/about"));
        Assert.assertEquals(driver.getTitle(), "Nutrition Guide - Meal Database");

        driver.navigate().refresh();
        sleep(STEP_DELAY_MS);
        Assert.assertEquals(driver.findElement(By.id("aboutTitle")).getText(), "Nutrition & Cooking Guide");
    }

    @Test(priority = 7, description = "Demonstrates handling multiple browser windows/tabs with switchTo().window()")
    public void testMultipleWindows() {
        String parentWindow = driver.getWindowHandle();

        driver.findElement(By.id("open-104")).click();
        wait.until(ExpectedConditions.numberOfWindowsToBe(2));

        Set<String> allWindows = driver.getWindowHandles();
        String childWindow = allWindows.stream()
                .filter(handle -> !handle.equals(parentWindow))
                .findFirst()
                .orElseThrow();

        driver.switchTo().window(childWindow);
        sleep(STEP_DELAY_MS);
        Assert.assertEquals(driver.getTitle(), "Recipe Details - Masala Dosa");
        Assert.assertEquals(driver.findElement(By.id("recipeTitle")).getText(), "Masala Dosa");
        Assert.assertEquals(driver.findElement(By.id("recipeCategory")).getText(), "Breakfast");
        Assert.assertEquals(driver.findElement(By.id("recipeIngredients")).getText(), "Rice, Potato, Spices");
        Assert.assertEquals(driver.findElement(By.id("recipeTime")).getText(), "25 mins");

        driver.close();
        driver.switchTo().window(parentWindow);
        sleep(STEP_DELAY_MS);

        Assert.assertEquals(driver.getWindowHandles().size(), 1);
        Assert.assertEquals(driver.getTitle(), "Meal Database - Home");
    }
}
