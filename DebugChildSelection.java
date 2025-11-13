import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;
import io.github.bonigarcia.wdm.WebDriverManager;
import java.time.Duration;
import java.util.List;

public class DebugChildSelection {
    public static void main(String[] args) {
        WebDriver driver = null;
        try {
            // Setup Chrome driver with WebDriverManager
            WebDriverManager.chromedriver().setup();
            ChromeOptions options = new ChromeOptions();
            options.addArguments("--start-maximized");
            options.addArguments("--disable-blink-features=AutomationControlled");
            options.addArguments("--disable-web-security");
            driver = new ChromeDriver(options);

            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

            System.out.println("=== AGODA CHILD SELECTION DEBUG TEST ===");

            // Navigate to Agoda
            driver.get("https://www.agoda.com");
            System.out.println("✓ Navigated to Agoda homepage");

            Thread.sleep(2000);

            // Step 1: Search destination
            System.out.println("\n--- Step 1: Searching for Antalya ---");
            WebElement searchInput = wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("[data-selenium='textInput']")));
            searchInput.click();
            searchInput.clear();
            searchInput.sendKeys("Antalya");
            System.out.println("✓ Entered Antalya in search box");

            Thread.sleep(1000);

            // Select from dropdown
            try {
                WebElement suggestion = wait.until(ExpectedConditions.elementToBeClickable(
                    By.cssSelector("[data-selenium='autosuggest-item']")));
                suggestion.click();
                System.out.println("✓ Selected Antalya from dropdown");
                Thread.sleep(2000);
            } catch (Exception e) {
                System.out.println("! No dropdown appeared");
            }

            // Step 2: Guest selection debugging
            System.out.println("\n--- Step 2: Guest Selection Debug ---");

            // Click occupancy box
            WebElement occupancyBox = wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("div[data-selenium='occupancyBox']")));
            occupancyBox.click();
            System.out.println("✓ Clicked occupancy box");

            Thread.sleep(2000);

            // Add child
            System.out.println("\n--- Adding Child ---");
            WebElement childrenPlusButton = wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("button[data-selenium='plus'][data-element-name='occupancy-selector-panel-children']")));
            childrenPlusButton.click();
            System.out.println("✓ Clicked children plus button");

            Thread.sleep(3000);

            // Debug age dropdown
            System.out.println("\n--- Age Dropdown Debug ---");
            try {
                WebElement ageDropdown = wait.until(ExpectedConditions.elementToBeClickable(
                    By.cssSelector("[data-element-name='occ-child-age-dropdown']")));
                ageDropdown.click();
                System.out.println("✓ Opened age dropdown");

                Thread.sleep(2000);

                // List all age options
                System.out.println("\n--- Available Age Options ---");
                List<WebElement> ageOptions = driver.findElements(By.cssSelector("span[data-testid='title']"));
                for (int i = 0; i < ageOptions.size(); i++) {
                    WebElement option = ageOptions.get(i);
                    System.out.println((i+1) + ". " + option.getText());
                }

                // Try to select age 6
                System.out.println("\n--- Selecting Age 6 ---");
                WebElement age6Option = null;
                for (WebElement option : ageOptions) {
                    if (option.getText().contains("6 yaşında") || option.getText().contains("6")) {
                        age6Option = option;
                        break;
                    }
                }

                if (age6Option != null) {
                    age6Option.click();
                    System.out.println("✓ Successfully selected age 6");
                } else {
                    System.out.println("! Age 6 option not found");
                    // Try alternative selector
                    WebElement altAge6 = driver.findElement(By.xpath("//span[contains(text(), '6')]"));
                    altAge6.click();
                    System.out.println("✓ Selected age 6 via alternative method");
                }

                Thread.sleep(2000);
                System.out.println("✓ Child selection completed successfully!");

            } catch (Exception e) {
                System.out.println("! Error during age selection: " + e.getMessage());

                // Debug: List all available elements
                System.out.println("\n--- All Available Elements Debug ---");
                List<WebElement> allElements = driver.findElements(By.cssSelector("*[data-element-name*='age']"));
                for (WebElement el : allElements) {
                    System.out.println("Element: " + el.getTagName() + " - " + el.getAttribute("data-element-name"));
                }
            }

            System.out.println("\n=== DEBUG COMPLETED ===");
            Thread.sleep(5000);

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (driver != null) {
                driver.quit();
            }
        }
    }
}
