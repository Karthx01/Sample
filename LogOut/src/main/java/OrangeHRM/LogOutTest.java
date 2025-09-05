package OrangeHRM;

import io.github.bonigarcia.wdm.WebDriverManager;  // <-- for auto driver setup
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.time.Duration;

public class LogOutTest {

    WebDriver driver;   // ✅ Use WebDriver instead of ChromeDriver
    WebDriverWait wait;

    @BeforeClass
    public void setUp() {
        WebDriverManager.chromedriver().setup();   // downloads driver automatically
        driver = new ChromeDriver();               // no casting needed
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @Test
    public void testLoginAndLogout() throws InterruptedException {
        // Step 1: Open OrangeHRM
        driver.get("https://opensource-demo.orangehrmlive.com/");
        Thread.sleep(3000);

        // Step 2: Enter username
        WebElement usernameField = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.name("username")));
        usernameField.sendKeys("Admin");
        Thread.sleep(3000);

        // Step 3: Enter password
        WebElement passwordField = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.name("password")));
        passwordField.sendKeys("admin123");
        Thread.sleep(3000);

        // Step 4: Click login
        WebElement loginButton = wait.until(
                ExpectedConditions.elementToBeClickable(By.xpath("//button[@type='submit']")));
        loginButton.click();
        Thread.sleep(3000);

        // Step 5: Verify Dashboard
        WebElement dashboardHeader = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.xpath("//h6[text()='Dashboard']")));
        Assert.assertTrue(dashboardHeader.isDisplayed(), "❌ Dashboard not visible after login");
        Thread.sleep(3000);

        // Step 6: Open user dropdown
        WebElement userDropdown = wait.until(
                ExpectedConditions.elementToBeClickable(By.xpath("//p[@class='oxd-userdropdown-name']")));
        userDropdown.click();
        Thread.sleep(3000);

        // Step 7: Click logout
        WebElement logoutButton = wait.until(
                ExpectedConditions.elementToBeClickable(By.xpath("//a[text()='Logout']")));
        logoutButton.click();
        Thread.sleep(3000);

        // Step 8: Verify login page again
        WebElement loginPanel = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.name("username")));
        Assert.assertTrue(loginPanel.isDisplayed(), "❌ Login page not visible after logout");
        System.out.println("Succesfully Logging in also Loged Out");
        Thread.sleep(3000);
    }

    @AfterClass
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
