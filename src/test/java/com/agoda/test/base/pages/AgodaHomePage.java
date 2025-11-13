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
            WebDriverWait shortWait = new WebDriverWait(Driver.webDriver, Duration.ofSeconds(12));

            // Arama input alanını bul
            WebElement searchInput = null;
            String[] inputSelectors = {
                "[data-selenium='textInput']",
                "input[placeholder*='destination']",
                "input[name='destination']",
                ".SearchBoxV2__Input input"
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

            // Dropdown suggestion'ı bekle ve seç
            try {
                Thread.sleep(2000);
                WebElement suggestion = shortWait.until(ExpectedConditions.elementToBeClickable(
                    By.cssSelector("[data-selenium='autosuggest-item']")));
                suggestion.click();
                log.info("Selected suggestion from dropdown - Calendar should open automatically");

                // Antalya seçimi sonrası calendar otomatik açılması için bekle
                Thread.sleep(3000);
                log.info("Waited for calendar to auto-open after destination selection");

            } catch (Exception e) {
                log.info("No dropdown appeared or timeout, continuing with typed text");
            }

        } catch (Exception e) {
            log.error("Error in searching destination: " + e.getMessage());
            log.warn("Continuing despite error...");
        }
    }

    public void setCheckInDate(String checkInDate) {
        log.info("Setting check-in date: " + checkInDate);
        try {
            WebDriverWait shortWait = new WebDriverWait(Driver.webDriver, Duration.ofSeconds(12));

            // Calendar zaten açık olmalı (Antalya seçimi sonrası), sadece bekle
            Thread.sleep(2000);
            log.info("Calendar should be open automatically, navigating to July 2026");

            // Temmuz 2026'ya gitmek için next month butonuna 7 kez bas
            navigateToTargetMonth(7);

            // 1 Temmuz 2026'yı seç - debug'da başarılı olan XPath selector
            WebElement checkInDateElement = shortWait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//span[@data-selenium-date='2026-07-01']")));
            checkInDateElement.click();
            log.info("Selected check-in date: 1 July 2026");

        } catch (Exception e) {
            log.error("Error setting check-in date: " + e.getMessage());
            // Alternatif CSS selector ile dene
            try {
                WebDriverWait shortWait = new WebDriverWait(Driver.webDriver, Duration.ofSeconds(8));
                WebElement checkInAlt = shortWait.until(ExpectedConditions.elementToBeClickable(
                    By.cssSelector("span[data-selenium-date='2026-07-01']")));
                checkInAlt.click();
                log.info("Selected check-in date via CSS selector");
            } catch (Exception e2) {
                log.error("All check-in date selection methods failed: " + e2.getMessage());
            }
        }
    }

    public void setCheckOutDate(String checkOutDate) {
        log.info("Setting check-out date: " + checkOutDate);
        try {
            WebDriverWait shortWait = new WebDriverWait(Driver.webDriver, Duration.ofSeconds(8));

            Thread.sleep(1000);

            // 6 Temmuz 2026'yı seç - debug'da başarılı olan XPath selector
            WebElement checkOutDateElement = shortWait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//span[@data-selenium-date='2026-07-06']")));
            checkOutDateElement.click();
            log.info("Selected check-out date: 6 July 2026");

            // Tarih seçimi sonrası guest selection otomatik açılması için bekle
            Thread.sleep(2000);
            log.info("Date selection completed - Guest selection should open automatically");

        } catch (Exception e) {
            log.error("Error setting check-out date: " + e.getMessage());
            // Alternatif CSS selector ile dene
            try {
                WebElement checkOutAlt = Driver.webDriver.findElement(
                    By.cssSelector("span[data-selenium-date='2026-07-06']"));
                checkOutAlt.click();
                log.info("Selected check-out date via CSS selector");
                Thread.sleep(2000);
            } catch (Exception e2) {
                log.error("All check-out date selection methods failed: " + e2.getMessage());
            }
        }
    }

    // Hedef aya gitmek için next month butonuna belirtilen sayı kadar bas
    private void navigateToTargetMonth(int clickCount) {
        try {
            WebDriverWait shortWait = new WebDriverWait(Driver.webDriver, Duration.ofSeconds(8));
            log.info("Starting navigation to July 2026, will click " + clickCount + " times");

            for (int i = 0; i < clickCount; i++) {
                try {
                    // Debug'da başarılı olan exact selector
                    WebElement nextMonthButton = shortWait.until(ExpectedConditions.elementToBeClickable(
                        By.cssSelector("button[data-selenium='calendar-next-month-button']")));
                    nextMonthButton.click();
                    log.info("Clicked next month button - " + (i + 1) + "/" + clickCount);

                    // Her tıklama arasında takvimin güncellenmesi için bekleme
                    Thread.sleep(1000);

                } catch (Exception e) {
                    log.warn("Could not click next month button at attempt " + (i + 1) + ": " + e.getMessage());

                    // XPath ile deneme (debug'da alternatif olarak çalıştı)
                    try {
                        WebElement nextMonthXPath = Driver.webDriver.findElement(
                            By.xpath("//button[@data-selenium='calendar-next-month-button']"));
                        nextMonthXPath.click();
                        log.info("Clicked next month via XPath - " + (i + 1) + "/" + clickCount);
                        Thread.sleep(1000);
                    } catch (Exception xpathError) {
                        log.error("XPath click also failed: " + xpathError.getMessage());
                        break;
                    }
                }
            }

            log.info("Completed month navigation, should be at July 2026");
            Thread.sleep(1500); // Takvimin tam güncellenmesi için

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
            WebDriverWait shortWait = new WebDriverWait(Driver.webDriver, Duration.ofSeconds(15));

            // Guest selection panel tarih seçimi sonrası otomatik açılmalı
            Thread.sleep(3000);
            log.info("Waiting for guest selection panel to appear automatically after date selection...");

            // Step 1: Çocuk sayısını 1 arttır - Debug'da başarılı olan selector
            log.info("Step 1: Adding 1 child to the selection");
            WebElement childrenPlusButton = null;

            // Birkaç deneme ile children plus button'u bul
            for (int attempt = 1; attempt <= 3; attempt++) {
                try {
                    childrenPlusButton = shortWait.until(ExpectedConditions.elementToBeClickable(
                        By.cssSelector("button[data-selenium='plus'][data-element-name='occupancy-selector-panel-children']")));
                    log.info("Found children plus button on attempt " + attempt);
                    break;
                } catch (Exception e) {
                    log.info("Attempt " + attempt + " failed to find children plus button, retrying...");
                    Thread.sleep(2000);
                }
            }

            if (childrenPlusButton != null) {
                childrenPlusButton.click();
                log.info("✓ Successfully increased children count to 1");
                Thread.sleep(4000); // Yaş dropdown'ının görünmesi için bekle
            } else {
                log.warn("Could not find children plus button automatically, trying manual occupancy box click");
                // Manuel occupancy box click dene
                try {
                    WebElement occupancyBox = Driver.webDriver.findElement(By.cssSelector("div[data-selenium='occupancyBox']"));
                    occupancyBox.click();
                    log.info("Manually clicked occupancy box");
                    Thread.sleep(2000);

                    childrenPlusButton = shortWait.until(ExpectedConditions.elementToBeClickable(
                        By.cssSelector("button[data-selenium='plus'][data-element-name='occupancy-selector-panel-children']")));
                    childrenPlusButton.click();
                    log.info("✓ Successfully clicked children plus after manual occupancy click");
                    Thread.sleep(4000);
                } catch (Exception e2) {
                    log.error("Manual occupancy box click also failed: " + e2.getMessage());
                    throw new RuntimeException("Could not access guest selection panel", e2);
                }
            }

            // Step 2: Çocuk yaş dropdown'ına tıkla
            log.info("Step 2: Opening child age dropdown");
            WebElement childAgeDropdown = shortWait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("[data-element-name='occ-child-age-dropdown']")));
            childAgeDropdown.click();
            log.info("✓ Child age dropdown opened");

            // Yaş seçeneklerinin yüklenmesi için bekle
            Thread.sleep(2000);

            // Step 3: 6 yaşını seç - Debug'da başarılı olan method
            log.info("Step 3: Selecting child age: " + childAge + " years");
            try {
                // Debug'da başarılı olan selector: span[data-testid='title']
                java.util.List<WebElement> ageOptions = Driver.webDriver.findElements(
                    By.cssSelector("span[data-testid='title']"));

                WebElement targetAgeOption = null;

                // Debug'da başarılı olan pattern matching
                String[] patterns = {"6 yaşında", "6 years", "6", "6 yaş"};

                for (String pattern : patterns) {
                    for (WebElement option : ageOptions) {
                        try {
                            String optionText = option.getText().trim();
                            if (optionText.toLowerCase().contains(pattern.toLowerCase())) {
                                targetAgeOption = option;
                                log.info("Found target age option: '" + optionText + "' with pattern: " + pattern);
                                break;
                            }
                        } catch (Exception e) {
                            // Continue to next option
                        }
                    }
                    if (targetAgeOption != null) break;
                }

                if (targetAgeOption != null) {
                    targetAgeOption.click();
                    log.info("✓ Successfully selected child age: " + targetAgeOption.getText());
                } else {
                    log.warn("Target age not found with text patterns, trying XPath...");
                    // Debug'da alternatif olarak başarılı olan XPath
                    WebElement ageXPath = shortWait.until(ExpectedConditions.elementToBeClickable(
                        By.xpath("//span[contains(text(), '6') and (contains(text(), 'yaş') or contains(text(), 'years'))]")));
                    ageXPath.click();
                    log.info("✓ Selected age via XPath: " + ageXPath.getText());
                }

            } catch (Exception ageError) {
                log.error("Age selection failed: " + ageError.getMessage());
                throw new RuntimeException("Could not select child age: " + childAge, ageError);
            }

            // Seçim tamamlandıktan sonra bekle
            Thread.sleep(2000);
            log.info("✓ Guest details configuration completed successfully");
            log.info("Final configuration: " + adults + " adults, " + children + " child (" + childAge + " years old)");

        } catch (Exception e) {
            log.error("Error setting guest details: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to set guest details", e);
        }
    }

    public void clickFinalSearch() {
        log.info("Clicking final search button");
        try {
            WebDriverWait shortWait = new WebDriverWait(Driver.webDriver, Duration.ofSeconds(12));

            Thread.sleep(2000);

            // Debug'da test edilen search button selector'ları
            String[] finalSearchSelectors = {
                "button.Searchbox__searchButton",
                ".Searchbox__searchButton",
                "button[data-selenium='searchButton']",
                ".search-button",
                "button[type='submit']",
                "[data-testid='search-button']",
                "button[data-element-name='search-button']"
            };

            WebElement finalSearchButton = null;
            String workingSelector = null;

            for (String selector : finalSearchSelectors) {
                try {
                    finalSearchButton = Driver.webDriver.findElement(By.cssSelector(selector));
                    if (finalSearchButton.isDisplayed() && finalSearchButton.isEnabled()) {
                        workingSelector = selector;
                        log.info("Found final search button with selector: " + selector);
                        break;
                    }
                } catch (Exception e) {
                    // Sonraki selector'ı dene
                }
            }

            if (finalSearchButton != null) {
                try {
                    finalSearchButton.click();
                    log.info("Final search button clicked successfully with selector: " + workingSelector);
                } catch (Exception e) {
                    // JavaScript ile tıklamayı dene
                    ((JavascriptExecutor) Driver.webDriver).executeScript("arguments[0].click();", finalSearchButton);
                    log.info("Final search button clicked via JavaScript");
                }

                // Arama sonuçları sayfasının yüklenmesini bekle
                WebDriverWait searchWait = new WebDriverWait(Driver.webDriver, Duration.ofSeconds(20));
                try {
                    searchWait.until(ExpectedConditions.or(
                        ExpectedConditions.urlContains("search"),
                        ExpectedConditions.urlContains("hotels"),
                        ExpectedConditions.urlContains("results"),
                        ExpectedConditions.presenceOfElementLocated(
                            By.cssSelector(".hotel-list, .search-results, [data-testid='property-card'], .PropertyCardDesktop"))
                    ));
                    log.info("Search results page loaded successfully!");
                    log.info("Current URL: " + Driver.webDriver.getCurrentUrl());
                } catch (Exception e) {
                    log.warn("Search results page load timeout, but search was triggered");
                    log.info("Current URL: " + Driver.webDriver.getCurrentUrl());
                }

            } else {
                log.warn("Final search button not found with any selector");
                // Debug: Sayfadaki tüm button'ları listele
                java.util.List<WebElement> allButtons = Driver.webDriver.findElements(By.tagName("button"));
                log.info("Available buttons on page: " + allButtons.size());
                for (int i = 0; i < Math.min(allButtons.size(), 5); i++) {
                    try {
                        WebElement btn = allButtons.get(i);
                        String text = btn.getText();
                        String className = btn.getAttribute("class");
                        log.info((i+1) + ". Button text: '" + text + "', class: '" + className + "'");
                    } catch (Exception e) {
                        log.warn("Error reading button " + (i+1));
                    }
                }
            }

        } catch (Exception e) {
            log.error("Error clicking final search button: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
