package com.agoda.test.debug;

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

public class AgodaChildSelectionDebug {
    public static void main(String[] args) {
        WebDriver driver = null;
        try {
            System.out.println("=== AGODA CHILD SELECTION DEBUG TEST ===");

            // Setup Chrome driver with WebDriverManager
            WebDriverManager.chromedriver().setup();
            ChromeOptions options = new ChromeOptions();
            options.addArguments("--start-maximized");
            options.addArguments("--disable-blink-features=AutomationControlled");
            options.addArguments("--disable-web-security");
            options.addArguments("--user-agent=Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36");
            driver = new ChromeDriver(options);

            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

            // Navigate to Agoda
            System.out.println("\n--- Navigating to Agoda ---");
            driver.get("https://www.agoda.com");
            System.out.println("✓ Navigated to Agoda homepage");

            Thread.sleep(3000);

            // Step 1: Search destination - After selection, calendar opens automatically
            System.out.println("\n--- Step 1: Searching for Antalya ---");
            try {
                WebElement searchInput = wait.until(ExpectedConditions.elementToBeClickable(
                    By.cssSelector("[data-selenium='textInput']")));
                searchInput.click();
                searchInput.clear();
                searchInput.sendKeys("Antalya");
                System.out.println("✓ Entered Antalya in search box");

                Thread.sleep(2000);

                // Select from dropdown - this will automatically open calendar
                try {
                    WebElement suggestion = wait.until(ExpectedConditions.elementToBeClickable(
                        By.cssSelector("[data-selenium='autosuggest-item']")));
                    suggestion.click();
                    System.out.println("✓ Selected Antalya from dropdown - Calendar should open automatically");
                    Thread.sleep(3000);
                } catch (Exception e) {
                    System.out.println("! No dropdown appeared, continuing...");
                }

            } catch (Exception e) {
                System.out.println("! Error with destination search: " + e.getMessage());
                return;
            }

            // Step 2: Date Selection - Calendar should be open automatically after Antalya selection
            System.out.println("\n--- Step 2: Date Selection (Calendar Auto-Opened) ---");
            try {
                // Wait a bit for calendar to stabilize
                Thread.sleep(2000);

                // Navigate to July 2026 (7 months forward) using exact selector
                System.out.println("\n--- Navigating to July 2026 (7 clicks) ---");
                for (int i = 0; i < 7; i++) {
                    try {
                        WebElement nextMonthButton = wait.until(ExpectedConditions.elementToBeClickable(
                            By.cssSelector("button[data-selenium='calendar-next-month-button']")));
                        nextMonthButton.click();
                        System.out.println("✓ Clicked next month button - " + (i + 1) + "/7");
                        Thread.sleep(1000);
                    } catch (Exception e) {
                        System.out.println("! Error clicking next month button " + (i + 1) + ": " + e.getMessage());
                        // Try alternative selector
                        try {
                            WebElement altNextBtn = driver.findElement(By.xpath("//button[@data-selenium='calendar-next-month-button']"));
                            altNextBtn.click();
                            System.out.println("✓ Clicked next month via XPath - " + (i + 1) + "/7");
                            Thread.sleep(1000);
                        } catch (Exception e2) {
                            System.out.println("! Both selectors failed for month " + (i + 1));
                            break;
                        }
                    }
                }

                Thread.sleep(1500);

                // Select July 1, 2026 using XPath
                System.out.println("\n--- Selecting Check-in Date (July 1) ---");
                try {
                    WebElement july1 = wait.until(ExpectedConditions.elementToBeClickable(
                        By.xpath("//span[@data-selenium-date='2026-07-01']")));
                    july1.click();
                    System.out.println("✓ Selected July 1, 2026 as check-in date");
                    Thread.sleep(1000);
                } catch (Exception e) {
                    System.out.println("! Could not select July 1: " + e.getMessage());
                    // Try CSS selector
                    try {
                        WebElement july1Alt = wait.until(ExpectedConditions.elementToBeClickable(
                            By.cssSelector("span[data-selenium-date='2026-07-01']")));
                        july1Alt.click();
                        System.out.println("✓ Selected July 1 via CSS selector");
                        Thread.sleep(1000);
                    } catch (Exception e2) {
                        System.out.println("! All July 1 selection methods failed");
                    }
                }

                // Select July 6, 2026
                System.out.println("\n--- Selecting Check-out Date (July 6) ---");
                try {
                    WebElement july6 = wait.until(ExpectedConditions.elementToBeClickable(
                        By.xpath("//span[@data-selenium-date='2026-07-06']")));
                    july6.click();
                    System.out.println("✓ Selected July 6, 2026 as check-out date");
                } catch (Exception e) {
                    System.out.println("! Could not select July 6: " + e.getMessage());
                    try {
                        WebElement july6Alt = wait.until(ExpectedConditions.elementToBeClickable(
                            By.cssSelector("span[data-selenium-date='2026-07-06']")));
                        july6Alt.click();
                        System.out.println("✓ Selected July 6 via CSS selector");
                    } catch (Exception e2) {
                        System.out.println("! All July 6 selection methods failed");
                    }
                }

                Thread.sleep(2000);
                System.out.println("✓ Date selection completed - Guest selection should open automatically");

            } catch (Exception e) {
                System.out.println("! Error during date selection: " + e.getMessage());
                e.printStackTrace();
            }

            // Step 3: Guest selection - Should open automatically after date selection
            System.out.println("\n--- Step 3: Guest Selection (Auto-Opened After Dates) ---");

            try {
                // Wait for guest selection panel to appear automatically
                Thread.sleep(3000);
                System.out.println("Waiting for guest selection panel to appear automatically...");

                // Look for children plus button directly (no need to click occupancy box)
                System.out.println("\n--- Adding Child ---");
                WebElement childrenPlusButton = null;

                // Try to find the children plus button with multiple attempts
                for (int attempt = 1; attempt <= 3; attempt++) {
                    try {
                        childrenPlusButton = wait.until(ExpectedConditions.elementToBeClickable(
                            By.cssSelector("button[data-selenium='plus'][data-element-name='occupancy-selector-panel-children']")));
                        break;
                    } catch (Exception e) {
                        System.out.println("! Attempt " + attempt + " failed to find children plus button, retrying...");
                        Thread.sleep(2000);
                    }
                }

                if (childrenPlusButton != null) {
                    childrenPlusButton.click();
                    System.out.println("✓ Clicked children plus button");
                    Thread.sleep(4000); // Wait for age dropdown to appear
                } else {
                    System.out.println("! Could not find children plus button");
                    // Try to manually click occupancy box first
                    try {
                        WebElement occupancyBox = driver.findElement(By.cssSelector("div[data-selenium='occupancyBox']"));
                        occupancyBox.click();
                        System.out.println("✓ Manually clicked occupancy box");
                        Thread.sleep(2000);

                        childrenPlusButton = wait.until(ExpectedConditions.elementToBeClickable(
                            By.cssSelector("button[data-selenium='plus'][data-element-name='occupancy-selector-panel-children']")));
                        childrenPlusButton.click();
                        System.out.println("✓ Clicked children plus button after manual occupancy click");
                        Thread.sleep(4000);
                    } catch (Exception e2) {
                        System.out.println("! Manual occupancy box click also failed: " + e2.getMessage());
                        return;
                    }
                }

                // Debug age dropdown
                System.out.println("\n--- Age Dropdown Debug ---");
                try {
                    WebElement ageDropdown = wait.until(ExpectedConditions.elementToBeClickable(
                        By.cssSelector("[data-element-name='occ-child-age-dropdown']")));
                    ageDropdown.click();
                    System.out.println("✓ Opened age dropdown");

                    Thread.sleep(2000);

                    // List all age options with different selectors
                    System.out.println("\n--- Available Age Options Debug ---");

                    String[] ageSelectors = {
                        "span[data-testid='title']",
                        "div[data-testid='title']",
                        "[data-selenium*='age']",
                        "span[contains(text(), 'yaş')]",
                        ".age-option",
                        "li span"
                    };

                    List<WebElement> ageOptions = null;
                    String workingSelector = null;

                    for (String selector : ageSelectors) {
                        try {
                            ageOptions = driver.findElements(By.cssSelector(selector));
                            if (!ageOptions.isEmpty()) {
                                workingSelector = selector;
                                System.out.println("✓ Found age options with selector: " + selector);
                                break;
                            }
                        } catch (Exception e) {
                            System.out.println("- Selector failed: " + selector);
                        }
                    }

                    if (ageOptions != null && !ageOptions.isEmpty()) {
                        System.out.println("\n--- Age Options Found (" + ageOptions.size() + " options) ---");
                        for (int i = 0; i < ageOptions.size() && i < 20; i++) {
                            WebElement option = ageOptions.get(i);
                            try {
                                String text = option.getText();
                                if (!text.trim().isEmpty()) {
                                    System.out.println((i+1) + ". '" + text + "'");
                                }
                            } catch (Exception e) {
                                System.out.println((i+1) + ". [Error reading text]");
                            }
                        }

                        // Try to select age 6
                        System.out.println("\n--- Selecting Age 6 ---");
                        WebElement age6Option = null;

                        // Try different text patterns
                        String[] patterns = {"6 yaşında", "6 years", "6", "6 yaş"};

                        for (String pattern : patterns) {
                            for (WebElement option : ageOptions) {
                                try {
                                    if (option.getText().toLowerCase().contains(pattern.toLowerCase())) {
                                        age6Option = option;
                                        System.out.println("✓ Found age 6 option with pattern: " + pattern);
                                        break;
                                    }
                                } catch (Exception e) {
                                    // Continue
                                }
                            }
                            if (age6Option != null) break;
                        }

                        if (age6Option != null) {
                            age6Option.click();
                            System.out.println("✓ Successfully selected age 6: " + age6Option.getText());
                            Thread.sleep(2000);
                        } else {
                            System.out.println("! Age 6 option not found, trying XPath...");
                            try {
                                WebElement age6XPath = driver.findElement(By.xpath("//span[contains(text(), '6') and (contains(text(), 'yaş') or contains(text(), 'years'))]"));
                                age6XPath.click();
                                System.out.println("✓ Selected age 6 via XPath: " + age6XPath.getText());
                            } catch (Exception e) {
                                System.out.println("! Could not select age 6 with any method");
                            }
                        }

                    } else {
                        System.out.println("! No age options found with any selector");
                    }

                } catch (Exception e) {
                    System.out.println("! Error during age selection: " + e.getMessage());
                    e.printStackTrace();
                }

                System.out.println("\n✓ Child selection debug completed!");

            } catch (Exception e) {
                System.out.println("! Error during guest selection: " + e.getMessage());
                e.printStackTrace();
            }

            // Step 4: Search Button Debug
            System.out.println("\n--- Step 4: Search Button Debug ---");
            try {
                Thread.sleep(2000);

                // Debug different search button selectors
                String[] searchButtonSelectors = {
                    "button.Searchbox__searchButton",
                    ".Searchbox__searchButton",
                    "button[data-selenium='searchButton']",
                    ".search-button",
                    "button[type='submit']",
                    "[data-testid='search-button']",
                    "button[data-element-name='search-button']"
                };

                WebElement searchButton = null;
                String workingSearchSelector = null;

                for (String selector : searchButtonSelectors) {
                    try {
                        searchButton = driver.findElement(By.cssSelector(selector));
                        if (searchButton.isDisplayed() && searchButton.isEnabled()) {
                            workingSearchSelector = selector;
                            System.out.println("✓ Found search button with selector: " + selector);
                            break;
                        }
                    } catch (Exception e) {
                        System.out.println("- Search button selector failed: " + selector);
                    }
                }

                if (searchButton != null) {
                    try {
                        searchButton.click();
                        System.out.println("✓ Successfully clicked search button!");

                        // Wait for search results page to load
                        System.out.println("\n--- Waiting for Search Results ---");
                        WebDriverWait searchWait = new WebDriverWait(driver, Duration.ofSeconds(20));

                        try {
                            searchWait.until(ExpectedConditions.or(
                                ExpectedConditions.urlContains("search"),
                                ExpectedConditions.urlContains("hotels"),
                                ExpectedConditions.urlContains("results"),
                                ExpectedConditions.presenceOfElementLocated(By.cssSelector(".hotel-list, .search-results, [data-testid='property-card'], .PropertyCardDesktop"))
                            ));
                            System.out.println("✓ Search results page loaded successfully!");
                            System.out.println("Current URL: " + driver.getCurrentUrl());
                        } catch (Exception e) {
                            System.out.println("! Search results page load timeout, but search was triggered");
                            System.out.println("Current URL: " + driver.getCurrentUrl());
                        }

                    } catch (Exception e) {
                        System.out.println("! Error clicking search button: " + e.getMessage());
                        // Try JavaScript click
                        try {
                            ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", searchButton);
                            System.out.println("✓ Search button clicked via JavaScript");
                        } catch (Exception jsError) {
                            System.out.println("! JavaScript click also failed: " + jsError.getMessage());
                        }
                    }
                } else {
                    System.out.println("! Search button not found with any selector");

                    // List all available buttons for debugging
                    List<WebElement> allButtons = driver.findElements(By.tagName("button"));
                    System.out.println("Available buttons on page: " + allButtons.size());
                    for (int i = 0; i < Math.min(allButtons.size(), 10); i++) {
                        WebElement btn = allButtons.get(i);
                        try {
                            String text = btn.getText();
                            String className = btn.getAttribute("class");
                            System.out.println((i+1) + ". Button text: '" + text + "', class: '" + className + "'");
                        } catch (Exception e) {
                            System.out.println((i+1) + ". [Error reading button info]");
                        }
                    }
                }

            } catch (Exception e) {
                System.out.println("! Error during search button debug: " + e.getMessage());
                e.printStackTrace();
            }

            System.out.println("\n=== DEBUG COMPLETED - Keeping browser open for 10 seconds ===");
            Thread.sleep(10000);

        } catch (Exception e) {
            System.err.println("Fatal Error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (driver != null) {
                driver.quit();
                System.out.println("Browser closed.");
            }
        }
    }
}
