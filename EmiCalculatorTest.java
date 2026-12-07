import java.io.File;
import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class EmiCalculatorTest {

    WebDriver driver;

    @BeforeMethod
    public void setUp() {
        // Initialize ChromeDriver (Selenium Manager automatically handles the driver binary)
        driver = new ChromeDriver();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
        driver.manage().window().maximize();

        // Dynamically load the local index.html file from the project root
        File htmlFile = new File("index.html");
        driver.get(htmlFile.toURI().toString());
    }

    @Test(priority = 1, description = "Verify accurate EMI and Total Interest for valid inputs")
    public void testValidEmiCalculation() {
        driver.findElement(By.id("amount")).sendKeys("500000");
        driver.findElement(By.id("rate")).sendKeys("8.5");
        driver.findElement(By.id("tenure")).sendKeys("5");

        driver.findElement(By.className("btn-calc")).click();

        WebElement resultBox = driver.findElement(By.id("resultBox"));
        Assert.assertTrue(resultBox.isDisplayed(), "Result box should be visible for valid inputs");

        String monthlyEmi = driver.findElement(By.id("monthlyEmi")).getText();
        String totalInterest = driver.findElement(By.id("totalInterest")).getText();

        Assert.assertEquals(monthlyEmi, "10,258.27", "Monthly EMI calculation mismatch");
        Assert.assertEquals(totalInterest, "1,15,496.01", "Total interest calculation mismatch");
    }

    @Test(priority = 2, description = "Verify validation errors when submitting empty fields")
    public void testEmptyInputValidation() {
        driver.findElement(By.className("btn-calc")).click();

        String amountError = driver.findElement(By.id("amountError")).getText();
        String rateError = driver.findElement(By.id("rateError")).getText();
        String tenureError = driver.findElement(By.id("tenureError")).getText();

        Assert.assertFalse(amountError.isEmpty(), "Amount error message should be displayed");
        Assert.assertFalse(rateError.isEmpty(), "Rate error message should be displayed");
        Assert.assertFalse(tenureError.isEmpty(), "Tenure error message should be displayed");

        WebElement resultBox = driver.findElement(By.id("resultBox"));
        Assert.assertFalse(resultBox.isDisplayed(), "Result box must remain hidden on invalid input");
    }

    @Test(priority = 3, description = "Verify boundary and negative value handling")
    public void testNegativeAndDecimalValidation() {
        driver.findElement(By.id("amount")).sendKeys("-10000");
        driver.findElement(By.id("rate")).sendKeys("105");
        driver.findElement(By.id("tenure")).sendKeys("2.5");

        driver.findElement(By.className("btn-calc")).click();

        Assert.assertEquals(
            driver.findElement(By.id("amountError")).getText(),
            "Enter a valid loan amount between ₹1 and ₹10,00,00,000."
        );
        Assert.assertEquals(
            driver.findElement(By.id("rateError")).getText(),
            "Enter a valid interest rate between 0.1% and 100%."
        );
        Assert.assertEquals(
            driver.findElement(By.id("tenureError")).getText(),
            "Enter a whole number of years between 1 and 50."
        );
    }

    @Test(priority = 4, description = "Verify Reset button clears inputs and hides output")
    public void testResetButton() {
        driver.findElement(By.id("amount")).sendKeys("100000");
        driver.findElement(By.id("rate")).sendKeys("10");
        driver.findElement(By.id("tenure")).sendKeys("2");
        driver.findElement(By.className("btn-calc")).click();

        driver.findElement(By.className("btn-reset")).click();

        Assert.assertEquals(driver.findElement(By.id("amount")).getAttribute("value"), "");
        Assert.assertFalse(driver.findElement(By.id("resultBox")).isDisplayed());
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
