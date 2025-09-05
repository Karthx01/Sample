package OrangeHRM;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;
import org.testng.annotations.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

public class ProfileUpdate {

    WebDriver driver;
    WebDriverWait wait;

    @BeforeClass
    public void setUp() {
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    @Test
    public void testUpdateProfilePicture() {
        // Step 1: Open OrangeHRM
        driver.get("https://opensource-demo.orangehrmlive.com/");

        // Step 2: Login
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("username"))).sendKeys("Admin");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("password"))).sendKeys("admin123");
        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("button[type='submit']"))).click();

        // Step 3: Navigate to My Info
        wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//span[text()='My Info']"))).click();

        // Step 4: Click profile picture
        WebElement profilePic = wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("img.employee-image")));
        profilePic.click();

        // Step 5: Upload new picture
        String filePath = "C:\\Users\\karthi.ka\\Pictures\\levi.jpg";  // ✅ make sure this file exists
        if (!Files.exists(Path.of(filePath))) {
            Assert.fail("❌ Test file not found at path: " + filePath);
        }

        WebElement uploadInput = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//input[@type='file']")));
        uploadInput.sendKeys(filePath);

        // Step 6: Click Save
        WebElement saveButton = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[normalize-space()='Save']")));
        saveButton.click();

        // Step 7: Verify success message
        By toastBy = By.cssSelector(".oxd-toast");  // ✅ robust locator for OrangeHRM toasts
        WebElement toast = wait.until(ExpectedConditions.presenceOfElementLocated(toastBy));

        String toastText = toast.getText();
        System.out.println("Toast message: " + toastText);

        Assert.assertTrue(
                toastText.toLowerCase().contains("success"),
                "❌ Expected success message but got: " + toastText
        );

        System.out.println("✅ Profile picture updated successfully!");
    }

    @AfterClass
    public void tearDown() {
        if (driver != null) driver.quit();
    }
}
