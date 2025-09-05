package OrangeHRM;
	

	import org.openqa.selenium.*;
	import org.openqa.selenium.chrome.ChromeDriver;
	import org.openqa.selenium.support.ui.ExpectedConditions;
	import org.openqa.selenium.support.ui.WebDriverWait;
	import org.testng.Assert;
	import org.testng.annotations.*;

	import java.io.File;
	import java.nio.file.*;
	import java.text.SimpleDateFormat;
	import java.time.Duration;
	import java.util.Date;
	import java.util.Optional;

	public class LogInFailed{
		
	    WebDriver driver;
	    WebDriverWait wait;

	    // Folder where screenshots are saved: <project>/screenshots/testNgTest/
	    private Path screenshotsDir;

	    @BeforeClass
	    public void setUp() {
	        driver = new ChromeDriver();
	        driver.manage().window().maximize();

	        wait = new WebDriverWait(driver, Duration.ofSeconds(10));

	        String packagePath = this.getClass().getPackage().getName().replace('.', File.separatorChar);
	        screenshotsDir = Paths.get(System.getProperty("user.dir"), "screenshots", packagePath);
	        try {
	            Files.createDirectories(screenshotsDir);
	        } catch (Exception e) {
	            throw new RuntimeException("Could not create screenshots folder: " + screenshotsDir, e);
	        }
	    }

	    @Test
	    public void testLoginAndLogout() {
	        driver.get("https://opensource-demo.orangehrmlive.com/");

	        // Enter username
	        WebElement usernameField = wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("username")));
	        usernameField.sendKeys("Admin");

	        // ❌ Intentionally use wrong password
	        WebElement passwordField = wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("password")));
	        passwordField.sendKeys("wrongPass");

	        // Click login
	        WebElement loginButton = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[@type='submit']")));
	        loginButton.click();

	        // Check if login succeeded or failed
	        By dashboardHeaderBy = By.xpath("//h6[text()='Dashboard']");
	        boolean loggedIn = appearedWithin(dashboardHeaderBy, Duration.ofSeconds(6));

	        if (!loggedIn) {
	            // Detect error banner
	            Optional<WebElement> errorBanner = firstPresent(
	                    By.xpath("//*[contains(text(),'Invalid credentials')]"),
	                    By.cssSelector(".oxd-alert-content--error"),
	                    By.xpath("//p[contains(@class,'oxd-alert-content-text')]")
	            );

	            if (errorBanner.isPresent()) {
	                // Highlight the error, username & password fields + take screenshot
	                screenshotWithHighlight("Invalid_Login", "red",
	                        errorBanner.get(), usernameField, passwordField);
	                Assert.fail("Login failed due to invalid username/password. Screenshot captured.");
	            } else {
	                takeScreenshot("Login_Unknown_State");
	                Assert.fail("Login ended in unknown state. Screenshot captured.");
	            }
	        }

	        // ✅ Only runs if login succeeds
	        WebElement dashboardHeader = wait.until(ExpectedConditions.visibilityOfElementLocated(dashboardHeaderBy));
	        Assert.assertTrue(dashboardHeader.isDisplayed(), "Dashboard is NOT visible after login!");

	        // Logout flow
	        WebElement userDropdown = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//p[@class='oxd-userdropdown-name']")));
	        userDropdown.click();

	        WebElement logoutButton = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//a[text()='Logout']")));
	        logoutButton.click();

	        WebElement loginPanel = wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("username")));
	        Assert.assertTrue(loginPanel.isDisplayed(), "Login page is NOT visible after logout!");
	    }

	    @AfterClass
	    public void tearDown() {
	        if (driver != null) driver.quit();
	    }

	    // ===== Helper Methods =====

	    private boolean appearedWithin(By locator, Duration timeout) {
	        try {
	            new WebDriverWait(driver, timeout).until(ExpectedConditions.visibilityOfElementLocated(locator));
	            return true;
	        } catch (TimeoutException te) {
	            return false;
	        }
	    }

	    private Optional<WebElement> firstPresent(By... locators) {
	        for (By by : locators) {
	            try {
	                WebElement el = driver.findElement(by);
	                if (el.isDisplayed()) return Optional.of(el);
	            } catch (NoSuchElementException ignored) {}
	        }
	        return Optional.empty();
	    }

	    private Path screenshotWithHighlight(String baseName, String color, WebElement... elements) {
	        String[] originals = new String[elements.length];
	        try {
	            for (int i = 0; i < elements.length; i++) {
	                WebElement el = elements[i];
	                String original = el.getAttribute("style");
	                originals[i] = original;
	                String style = (original == null ? "" : original + "; ")
	                        + "outline: 3px solid " + color + " !important; "
	                        + "outline-offset: 2px; "
	                        + "box-shadow: 0 0 0 4px " + color + "55 !important;";
	                ((JavascriptExecutor) driver).executeScript(
	                        "arguments[0].setAttribute('style', arguments[1]);", el, style
	                );
	            }
	            Thread.sleep(150); // repaint
	            return takeScreenshot(baseName);
	        } catch (Exception e) {
	            return takeScreenshot(baseName + "_NoHighlight");
	        } finally {
	            for (int i = 0; i < elements.length; i++) {
	                try {
	                    WebElement el = elements[i];
	                    if (originals[i] == null) {
	                        ((JavascriptExecutor) driver).executeScript("arguments[0].removeAttribute('style');", el);
	                    } else {
	                        ((JavascriptExecutor) driver).executeScript("arguments[0].setAttribute('style', arguments[1]);", el, originals[i]);
	                    }
	                } catch (Exception ignored) {}
	            }
	        }
	    }

	    private Path takeScreenshot(String baseName) {
	        String ts = new SimpleDateFormat("yyyyMMdd_HHmmss_SSS").format(new Date());
	        Path dest = screenshotsDir.resolve(baseName + "_" + ts + ".png");
	        try {
	            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
	            Files.copy(src.toPath(), dest, StandardCopyOption.REPLACE_EXISTING);
	            System.out.println("[SCREENSHOT] Saved: " + dest.toAbsolutePath());
	        } catch (Exception e) {
	            System.err.println("[SCREENSHOT] Failed to save screenshot: " + e.getMessage());
	        }
	        return dest;
	    }
	}
