package advantageonlineshoping;

import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.*;

import java.time.Duration;
import java.util.List;

public class SearchProductResults {

    WebDriver driver;
    WebDriverWait wait;

    @BeforeClass
    public void setUp() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        driver.get("https://advantageonlineshopping.com/");
    }

    // Utility method for safe clicks
    private void safeClick(WebElement element) {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(element)).click();
        } catch (Exception e) {
            // Fallback: use JavaScript if normal click fails
            JavascriptExecutor js = (JavascriptExecutor) driver;
            js.executeScript("arguments[0].click();", element);
        }
    }

    @Test
    public void testSearchAndCountResults() throws InterruptedException {
        // Wait for any loader
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".loader")));

        // Click search icon
        WebElement searchIcon = wait.until(ExpectedConditions.elementToBeClickable(By.id("menuSearch")));
        safeClick(searchIcon);

        Thread.sleep(1000);

        // Enter search keyword
        WebElement searchBox = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("autoComplete")));
        searchBox.clear();
        searchBox.sendKeys("laptop");

        Thread.sleep(2000); // give suggestions time to load

        // Wait for suggestions
        List<WebElement> suggestions = wait.until(
                ExpectedConditions.visibilityOfAllElementsLocatedBy(By.cssSelector(".searchPopUp .product"))
        );
        Assert.assertTrue(suggestions.size() > 0, "No search suggestions found!");
        System.out.println("Suggestions found: " + suggestions.size());

        // Click the first suggestion
        safeClick(suggestions.get(0));

        // Wait for loader again
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".loader")));

        // Wait for product results
        List<WebElement> products = wait.until(
                ExpectedConditions.visibilityOfAllElementsLocatedBy(By.cssSelector(".product.ng-scope"))
        );

        Assert.assertTrue(products.size() > 0, "No products found in search results!");
        System.out.println("Products found: " + products.size());
    }

    @AfterClass
    public void tearDown() {
        if (driver != null) {
//            driver.quit();
        }
    }
}
