package com.agoda.test.base.pages;

import com.agoda.test.base.utils.driver.Driver;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;
import java.time.Duration;
import java.util.List;

public class AgodaSearchResultsPage extends BaseMasterPage {
    private static final Log log = LogFactory.getLog(AgodaSearchResultsPage.class);
    private static AgodaSearchResultsPage instance;

    public static AgodaSearchResultsPage getInstance() {
        if (instance == null) {
            instance = new AgodaSearchResultsPage();
        }
        return instance;
    }

    private AgodaSearchResultsPage() {
        // Constructor
    }

    public void waitForSearchResults() {
        try {
            WebDriverWait wait = new WebDriverWait(Driver.webDriver, Duration.ofSeconds(30));
            log.info("Waiting for search results page to load completely");

            // Wait for page to be ready
            Thread.sleep(10000);

            // Wait for any loading indicators to disappear or results to appear
            wait.until(ExpectedConditions.or(
                ExpectedConditions.presenceOfElementLocated(By.cssSelector(".hotel-list, .search-results, [data-testid='property-card'], .PropertyCardDesktop")),
                ExpectedConditions.urlContains("search"),
                ExpectedConditions.urlContains("hotels")
            ));

            log.info("Search results page loaded successfully");

        } catch (Exception e) {
            log.warn("Search results loading timeout, continuing: " + e.getMessage());
        }
    }

    public void applyFiveStarFilter() {
        log.info("Applying 5-star filter");
        try {
            WebDriverWait wait = new WebDriverWait(Driver.webDriver, Duration.ofSeconds(15));

            // Scroll down to make filters visible
            for (int scroll = 0; scroll < 5; scroll++) {
                ((JavascriptExecutor) Driver.webDriver).executeScript("window.scrollBy(0, 400);");
                Thread.sleep(1500);
            }

            // Look for the specific 5-star filter element
            String targetSelector = "label[data-component='search-filter-starratingwithluxury'][data-element-value='5']";

            WebElement fiveStarFilter = wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector(targetSelector)));
            log.info("Found 5-star filter element");

            // Scroll to make sure it's visible
            ((JavascriptExecutor) Driver.webDriver).executeScript("arguments[0].scrollIntoView({behavior: 'smooth', block: 'center'});", fiveStarFilter);
            Thread.sleep(2000);

            // Check current state
            boolean isSelected = fiveStarFilter.getAttribute("class").contains("selected") ||
                               fiveStarFilter.getAttribute("aria-checked") != null;

            if (!isSelected) {
                // Click the filter
                try {
                    fiveStarFilter.click();
                    log.info("Clicked 5-star filter successfully");
                } catch (Exception e) {
                    // Try JavaScript click as backup
                    ((JavascriptExecutor) Driver.webDriver).executeScript("arguments[0].click();", fiveStarFilter);
                    log.info("Clicked 5-star filter via JavaScript");
                }

                // Wait for filter to be applied
                Thread.sleep(5000);

                // Wait for page to update with filtered results
                Thread.sleep(8000);
                log.info("5-star filter applied, results updated");
            } else {
                log.info("5-star filter was already selected");
            }

        } catch (Exception e) {
            log.error("Error applying 5-star filter: " + e.getMessage());

            // Try alternative selectors as fallback
            String[] altSelectors = {
                "label[data-element-value='5']",
                "[data-component='search-filter-starratingwithluxury']",
                "label[data-component*='star'][data-element-value='5']"
            };

            for (String selector : altSelectors) {
                try {
                    List<WebElement> elements = Driver.webDriver.findElements(By.cssSelector(selector));
                    if (!elements.isEmpty()) {
                        WebElement element = elements.get(0);
                        ((JavascriptExecutor) Driver.webDriver).executeScript("arguments[0].scrollIntoView(true);", element);
                        Thread.sleep(1000);
                        element.click();
                        log.info("Applied 5-star filter using alternative selector");
                        Thread.sleep(5000);
                        break;
                    }
                } catch (Exception selectorError) {
                    // Continue to next selector
                }
            }
        }
    }

    public void applyBreakfastFilter() {
        log.info("Applying breakfast filter");
        try {
            WebDriverWait wait = new WebDriverWait(Driver.webDriver, Duration.ofSeconds(10));

            // Look for breakfast filter - similar pattern to 5-star filter
            String[] breakfastSelectors = {
                "label[data-element-value='breakfast']",
                "label[data-component*='breakfast']",
                "//label[contains(text(), 'Breakfast') or contains(text(), 'Kahvaltı')]",
                "input[type='checkbox'][id*='breakfast']"
            };

            WebElement breakfastFilter = null;
            for (String selector : breakfastSelectors) {
                try {
                    if (selector.startsWith("//")) {
                        breakfastFilter = Driver.webDriver.findElement(By.xpath(selector));
                    } else {
                        breakfastFilter = Driver.webDriver.findElement(By.cssSelector(selector));
                    }
                    if (breakfastFilter.isDisplayed()) {
                        break;
                    }
                } catch (Exception e) {
                    // Try next selector
                }
            }

            if (breakfastFilter != null) {
                ((JavascriptExecutor) Driver.webDriver).executeScript("arguments[0].scrollIntoView(true);", breakfastFilter);
                Thread.sleep(1000);
                breakfastFilter.click();
                log.info("✓ Applied breakfast filter");
                Thread.sleep(3000);
            } else {
                log.warn("Breakfast filter not found");
            }

        } catch (Exception e) {
            log.warn("Could not apply breakfast filter: " + e.getMessage());
        }
    }

    public void applyPoolFilter() {
        log.info("Applying pool filter");
        try {
            WebDriverWait wait = new WebDriverWait(Driver.webDriver, Duration.ofSeconds(10));

            // Look for pool filter
            String[] poolSelectors = {
                "label[data-element-value='pool']",
                "label[data-component*='pool']",
                "//label[contains(text(), 'Pool') or contains(text(), 'Havuz')]",
                "input[type='checkbox'][id*='pool']"
            };

            WebElement poolFilter = null;
            for (String selector : poolSelectors) {
                try {
                    if (selector.startsWith("//")) {
                        poolFilter = Driver.webDriver.findElement(By.xpath(selector));
                    } else {
                        poolFilter = Driver.webDriver.findElement(By.cssSelector(selector));
                    }
                    if (poolFilter.isDisplayed()) {
                        break;
                    }
                } catch (Exception e) {
                    // Try next selector
                }
            }

            if (poolFilter != null) {
                ((JavascriptExecutor) Driver.webDriver).executeScript("arguments[0].scrollIntoView(true);", poolFilter);
                Thread.sleep(1000);
                poolFilter.click();
                log.info("✓ Applied pool filter");
                Thread.sleep(3000);
            } else {
                log.warn("Pool filter not found");
            }

        } catch (Exception e) {
            log.warn("Could not apply pool filter: " + e.getMessage());
        }
    }

    public void selectFirstHotel() {
        log.info("Selecting first hotel from search results");
        try {
            WebDriverWait wait = new WebDriverWait(Driver.webDriver, Duration.ofSeconds(15));

            // Wait for hotels to load after filtering
            Thread.sleep(5000);

            // Look for hotel cards
            String[] hotelSelectors = {
                "[data-testid='property-card']:first-child",
                ".PropertyCardDesktop:first-child",
                ".hotel-item:first-child",
                ".search-results .hotel:first-child",
                "[data-selenium='hotel-item']:first-child"
            };

            WebElement firstHotel = null;
            for (String selector : hotelSelectors) {
                try {
                    firstHotel = wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector(selector)));
                    log.info("Found first hotel with selector: " + selector);
                    break;
                } catch (Exception e) {
                    // Try next selector
                }
            }

            if (firstHotel != null) {
                ((JavascriptExecutor) Driver.webDriver).executeScript("arguments[0].scrollIntoView(true);", firstHotel);
                Thread.sleep(1000);
                firstHotel.click();
                log.info("✓ Clicked first hotel from filtered results");

                // Wait for hotel detail page to load
                Thread.sleep(5000);

            } else {
                log.warn("First hotel not found with any selector");
            }

        } catch (Exception e) {
            log.error("Error selecting first hotel: " + e.getMessage());
        }
    }
}
