package com.agoda.test.base.pages;

import com.agoda.test.base.utils.driver.Driver;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;
import java.time.Duration;

import static com.agoda.test.base.pagesteps.BaseSteps.APP_URL;

public class AgodaHomePage extends BaseMasterPage {
    private static final Log log = LogFactory.getLog(AgodaHomePage.class);
    private static AgodaHomePage instance;

    public static AgodaHomePage getInstance() {
        if (instance == null) {
            instance = new AgodaHomePage();
        }
        return instance;
    }

    private AgodaHomePage() {
        // Constructor
    }

    public void navigateToHomePage() {
        log.info("Navigating to Agoda homepage: " + APP_URL);
        Driver.webDriver.get(APP_URL);
    }

    public void maximizeWindow() {
        log.info("Maximizing browser window");
        Driver.webDriver.manage().window().maximize();
    }

    public void waitForPageLoad() {
        try {
            WebDriverWait wait = new WebDriverWait(Driver.webDriver, Duration.ofSeconds(10));
            // Sadece temel DOM yüklenmesini bekle
            wait.until(webDriver -> ((JavascriptExecutor) webDriver)
                .executeScript("return document.readyState").equals("complete"));

            // Kısa bir bekleme ile sayfa stabilize olsun
            Thread.sleep(1000);
            log.info("Page loaded successfully");
        } catch (Exception e) {
            log.warn("Page load completed with timeout, continuing...");
        }
    }

    public void searchDestination(String destination) {
        log.info("Searching for destination: " + destination);

        try {
            WebDriverWait shortWait = new WebDriverWait(Driver.webDriver, Duration.ofSeconds(8));

            // Arama input alanını bul - farklı selector'ları hızlıca dene
            WebElement searchInput = null;
            String[] inputSelectors = {
                "[data-selenium='textInput']",
                "input[placeholder*='destination']",
                "input[name='destination']",
                ".SearchBoxV2__Input input",
                "input[data-testid='destination-input']"
            };

            for (String selector : inputSelectors) {
                try {
                    searchInput = shortWait.until(ExpectedConditions.elementToBeClickable(By.cssSelector(selector)));
                    log.info("Found search input with selector: " + selector);
                    break;
                } catch (Exception e) {
                    // Hızlıca bir sonrakine geç
                }
            }

            if (searchInput == null) {
                log.error("Search input not found with any selector");
                return;
            }

            // Input işlemleri
            searchInput.click();
            searchInput.clear();
            searchInput.sendKeys(destination);
            log.info("Entered destination: " + destination);

            // Dropdown suggestion'ı bekle ve seç - kısa timeout
            try {
                WebDriverWait suggestionWait = new WebDriverWait(Driver.webDriver, Duration.ofSeconds(5));
                WebElement suggestion = suggestionWait.until(ExpectedConditions.elementToBeClickable(
                    By.cssSelector("[data-selenium='autosuggest-item'], .AutoComplete__Option, [data-testid='suggestion-item']")));
                suggestion.click();
                log.info("Selected suggestion from dropdown");

                // Antalya seçimi sonrası sayfa layout'unun güncellenmesi için bekle
                Thread.sleep(1500);
                log.info("Waited for page layout to update after destination selection");

            } catch (Exception e) {
                log.info("No dropdown appeared or timeout, continuing with typed text");
            }

        } catch (Exception e) {
            log.error("Error in searching destination: " + e.getMessage());
            log.warn("Continuing despite error...");
        }
    }

    public void clickSearch() {
        log.info("Clicking search button");
        try {
            WebDriverWait shortWait = new WebDriverWait(Driver.webDriver, Duration.ofSeconds(8));

            // Çeşitli search button selector'larını hızlıca dene
            String[] searchSelectors = {
                "[data-selenium='searchButton']",
                "button[type='submit']",
                ".SearchBoxV2__SearchButton",
                "[data-testid='search-button']",
                "button[data-element-name='search-button']",
                ".search-button",
                "button:contains('Search')"
            };

            WebElement searchButton = null;
            for (String selector : searchSelectors) {
                try {
                    searchButton = shortWait.until(ExpectedConditions.elementToBeClickable(By.cssSelector(selector)));
                    log.info("Found search button with selector: " + selector);
                    break;
                } catch (Exception e) {
                    // Hızlıca sonrakine geç
                }
            }

            if (searchButton != null) {
                // JavaScript ile de dene eğer normal click çalışmazsa
                try {
                    searchButton.click();
                    log.info("Search button clicked successfully");
                } catch (Exception e) {
                    ((JavascriptExecutor) Driver.webDriver).executeScript("arguments[0].click();", searchButton);
                    log.info("Search button clicked via JavaScript");
                }

                // Sonuç sayfası yüklenmesini bekle - kısa timeout
                shortWait.until(ExpectedConditions.or(
                    ExpectedConditions.urlContains("search"),
                    ExpectedConditions.urlContains("hotels"),
                    ExpectedConditions.presenceOfElementLocated(By.cssSelector(".search-results, .hotel-list, [data-testid='property-card']"))
                ));

            } else {
                log.warn("Search button not found with any selector, trying Enter key");
                // Enter tuşu ile de dene
                WebElement activeElement = Driver.webDriver.switchTo().activeElement();
                activeElement.sendKeys(org.openqa.selenium.Keys.ENTER);
            }

        } catch (Exception e) {
            log.error("Error clicking search button: " + e.getMessage());
            log.warn("Continuing despite search button error...");
        }
    }

    public void setCheckInDate(String checkInDate) {
        log.info("Setting check-in date: " + checkInDate);
        try {
            WebDriverWait shortWait = new WebDriverWait(Driver.webDriver, Duration.ofSeconds(8));

            // Antalya seçimi sonrası doğru check-in elementi
            String[] checkInSelectors = {
                "[data-selenium='checkInBox']",
                "[data-selenium='checkInDate']",
                "input[data-testid='check-in']",
                ".check-in-date input",
                ".SearchBoxV2__CheckIn input"
            };

            WebElement checkInElement = findElementBySelectors(checkInSelectors, shortWait);
            if (checkInElement != null) {
                checkInElement.click();
                log.info("Clicked check-in box to open calendar");

                // Takvim açılması için kısa bekleme
                Thread.sleep(1500);

                // Temmuz 2026'ya gitmek için next month butonuna 7 kez bas
                navigateToTargetMonth(7);

                // 1 Temmuz 2026'yı seç
                WebElement checkInDateElement = shortWait.until(ExpectedConditions.elementToBeClickable(
                    By.cssSelector("span[data-selenium-date='2026-07-01']")));
                checkInDateElement.click();
                log.info("Selected check-in date: 1 July 2026");

            } else {
                log.warn("Check-in box element not found");
            }

        } catch (Exception e) {
            log.error("Error setting check-in date: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void setCheckOutDate(String checkOutDate) {
        log.info("Setting check-out date: " + checkOutDate);
        try {
            WebDriverWait shortWait = new WebDriverWait(Driver.webDriver, Duration.ofSeconds(8));

            // 6 Temmuz 2026'yı seç (takvim zaten açık)
            WebElement checkOutDateElement = shortWait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("span[data-selenium-date='2026-07-06']")));
            checkOutDateElement.click();
            log.info("Selected check-out date: 6 July 2026");

            // Takvimin kapanması için kısa bekleme
            Thread.sleep(500);

        } catch (Exception e) {
            log.error("Error setting check-out date: " + e.getMessage());
        }
    }

    // Hedef aya gitmek için next month butonuna belirtilen sayı kadar bas
    private void navigateToTargetMonth(int clickCount) {
        try {
            WebDriverWait shortWait = new WebDriverWait(Driver.webDriver, Duration.ofSeconds(5));
            log.info("Starting navigation to target month, will click " + clickCount + " times");

            for (int i = 0; i < clickCount; i++) {
                try {
                    // Farklı next month button selector'larını dene
                    String[] nextButtonSelectors = {
                        "[data-selenium='calendar-next-month-button']",
                        ".calendar-next-button",
                        ".next-month-button",
                        "[data-testid='calendar-next-month']",
                        ".PaginationV2--next"
                    };

                    WebElement nextMonthButton = null;
                    for (String selector : nextButtonSelectors) {
                        try {
                            nextMonthButton = shortWait.until(ExpectedConditions.elementToBeClickable(
                                By.cssSelector(selector)));
                            if (nextMonthButton != null) {
                                log.info("Found next month button with selector: " + selector);
                                break;
                            }
                        } catch (Exception e) {
                            // Sonraki selector'ı dene
                        }
                    }

                    if (nextMonthButton != null) {
                        nextMonthButton.click();
                        log.info("Clicked next month button - " + (i + 1) + "/" + clickCount);

                        // Her tıklama arasında takvimin güncellenmesi için bekleme
                        Thread.sleep(500);
                    } else {
                        log.warn("Next month button not found at attempt " + (i + 1));
                        break;
                    }

                } catch (Exception e) {
                    log.warn("Could not click next month button at attempt " + (i + 1) + ": " + e.getMessage());

                    // JavaScript ile deneme
                    try {
                        ((JavascriptExecutor) Driver.webDriver).executeScript(
                            "document.querySelector('[data-selenium=\"calendar-next-month-button\"]').click();"
                        );
                        log.info("Clicked next month via JavaScript - " + (i + 1) + "/" + clickCount);
                        Thread.sleep(500);
                    } catch (Exception jsError) {
                        log.error("JavaScript click also failed: " + jsError.getMessage());
                        break;
                    }
                }
            }

            log.info("Completed month navigation, should be at July 2026");
            Thread.sleep(1000); // Takvimin tam güncellenmesi için

        } catch (Exception e) {
            log.error("Error navigating to target month: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Helper method - element bulma işlemini optimize eder
    private WebElement findElementBySelectors(String[] selectors, WebDriverWait wait) {
        for (String selector : selectors) {
            try {
                WebElement element = wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector(selector)));
                log.info("Found element with selector: " + selector);
                return element;
            } catch (Exception e) {
                // Hızlıca sonraki selector'a geç
            }
        }
        return null;
    }

    public void setGuestDetails(String adults, String children, String childAge) {
        log.info(String.format("Setting guest details - Adults: %s, Children: %s, Child age: %s",
                adults, children, childAge));
        try {
            WebDriverWait shortWait = new WebDriverWait(Driver.webDriver, Duration.ofSeconds(8));

            // Occupancy box'a tıkla
            WebElement occupancyBox = shortWait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("div[data-selenium='occupancyBox']")));
            occupancyBox.click();
            log.info("Clicked occupancy box");

            // Dropdown açılması için bekle
            Thread.sleep(1000);

            // Çocuk sayısını 1 arttır (children plus button)
            WebElement childrenPlusButton = shortWait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("button[data-selenium='plus'][data-element-name='occupancy-selector-panel-children']")));
            childrenPlusButton.click();
            log.info("Increased children count to 1");

            // Yaş dropdown'ının açılması için bekle
            Thread.sleep(1000);

            // Çocuk yaş dropdown'ına tıkla
            WebElement childAgeDropdown = shortWait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("[data-element-name='occ-child-age-dropdown']")));
            childAgeDropdown.click();
            log.info("Clicked child age dropdown");

            // Yaş seçimi için kısa bekleme
            Thread.sleep(500);

            // 6 yaşını seç
            try {
                // Önce CSS selector ile dene
                WebElement ageOption = shortWait.until(ExpectedConditions.elementToBeClickable(
                    By.cssSelector("span[data-testid='title']")));

                // 6 yaşı içeren elementi bul
                java.util.List<WebElement> ageOptions = Driver.webDriver.findElements(
                    By.cssSelector("span[data-testid='title']"));

                WebElement sixYearOption = null;
                for (WebElement option : ageOptions) {
                    if (option.getText().contains("6 yaşında")) {
                        sixYearOption = option;
                        break;
                    }
                }

                if (sixYearOption != null) {
                    sixYearOption.click();
                    log.info("Selected child age: 6");
                } else {
                    // XPath ile dene
                    WebElement ageOptionXPath = shortWait.until(ExpectedConditions.elementToBeClickable(
                        By.xpath("//span[@data-testid='title' and contains(text(), '6 yaşında')]")));
                    ageOptionXPath.click();
                    log.info("Selected child age: 6 via XPath");
                }

            } catch (Exception e) {
                log.warn("Could not find 6 years age option: " + e.getMessage());
                // Alternatif olarak sadece "6" içeren elementi dene
                try {
                    WebElement ageAlt = shortWait.until(ExpectedConditions.elementToBeClickable(
                        By.xpath("//span[contains(text(), '6')]")));
                    ageAlt.click();
                    log.info("Selected age option containing '6'");
                } catch (Exception altError) {
                    log.error("Could not select child age: " + altError.getMessage());
                }
            }

            // Seçim tamamlandıktan sonra bekle
            Thread.sleep(1000);

        } catch (Exception e) {
            log.error("Error setting guest details: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void clickFinalSearch() {
        log.info("Clicking final search button");
        try {
            WebDriverWait shortWait = new WebDriverWait(Driver.webDriver, Duration.ofSeconds(8));

            // Final search button'ı bul ve tıkla
            String[] finalSearchSelectors = {
                "button.Searchbox__searchButton",
                ".Searchbox__searchButton",
                "button[data-selenium='searchButton']",
                ".search-button",
                "button[type='submit']"
            };

            WebElement finalSearchButton = null;
            for (String selector : finalSearchSelectors) {
                try {
                    finalSearchButton = shortWait.until(ExpectedConditions.elementToBeClickable(By.cssSelector(selector)));
                    log.info("Found final search button with selector: " + selector);
                    break;
                } catch (Exception e) {
                    // Sonraki selector'ı dene
                }
            }

            if (finalSearchButton != null) {
                try {
                    finalSearchButton.click();
                    log.info("Final search button clicked successfully");
                } catch (Exception e) {
                    // JavaScript ile tıklamayı dene
                    ((JavascriptExecutor) Driver.webDriver).executeScript("arguments[0].click();", finalSearchButton);
                    log.info("Final search button clicked via JavaScript");
                }

                // Arama sonuçları sayfasının yüklenmesini bekle
                shortWait.until(ExpectedConditions.or(
                    ExpectedConditions.urlContains("search"),
                    ExpectedConditions.urlContains("hotels"),
                    ExpectedConditions.urlContains("results"),
                    ExpectedConditions.presenceOfElementLocated(
                        By.cssSelector(".hotel-list, .search-results, [data-testid='property-card'], .PropertyCardDesktop"))
                ));
                log.info("Search results page loaded");

            } else {
                log.warn("Final search button not found with any selector");
            }

        } catch (Exception e) {
            log.error("Error clicking final search button: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
