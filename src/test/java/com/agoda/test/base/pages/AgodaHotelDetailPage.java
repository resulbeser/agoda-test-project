package com.agoda.test.base.pages;

import com.agoda.test.base.utils.driver.Driver;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;

public class AgodaHotelDetailPage extends BaseMasterPage {
    private static final Log log = LogFactory.getLog(AgodaHotelDetailPage.class);
    private static AgodaHotelDetailPage instance;

    public static AgodaHotelDetailPage getInstance() {
        if (instance == null) {
            instance = new AgodaHotelDetailPage();
        }
        return instance;
    }

    private AgodaHotelDetailPage() {
        // Constructor
    }

    public void waitForHotelDetailPage() {
        WebDriverWait wait = new WebDriverWait(Driver.webDriver, Duration.ofSeconds(30));
        log.info("Waiting for hotel detail page to load");
        // Implementation will be added when locators are provided
    }

    public String getHotelName() {
        log.info("Getting hotel name");
        // Implementation will be added when locators are provided
        return "";
    }

    public String getHotelStarRating() {
        log.info("Getting hotel star rating");
        // Implementation will be added when locators are provided
        return "";
    }

    public void addToFavorites() {
        log.info("Adding hotel to favorites");
        // Implementation will be added when locators are provided
    }

    public boolean verifyHotelNameDisplayed() {
        log.info("Verifying hotel name is displayed");
        // Implementation will be added when locators are provided
        return true;
    }

    public boolean verifyStarRatingDisplayed() {
        log.info("Verifying star rating is displayed");
        // Implementation will be added when locators are provided
        return true;
    }
}
