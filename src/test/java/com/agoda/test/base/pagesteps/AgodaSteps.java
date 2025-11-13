package com.agoda.test.base.pagesteps;

import com.agoda.test.base.pages.AgodaHomePage;
import com.agoda.test.base.pages.AgodaSearchResultsPage;
import com.agoda.test.base.pages.AgodaHotelDetailPage;
import com.thoughtworks.gauge.Step;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

public class AgodaSteps extends BaseSteps {
    private static final Log log = LogFactory.getLog(AgodaSteps.class);

    @Step("Navigate to Agoda homepage")
    public void navigateToAgodaHomepage() {
        log.info("Step: Navigate to Agoda homepage");
        AgodaHomePage.getInstance().navigateToHomePage();
        AgodaHomePage.getInstance().maximizeWindow();
        AgodaHomePage.getInstance().waitForPageLoad();
    }

    @Step("Search for hotels in <destination>")
    public void searchForHotels(String destination) {
        log.info("Step: Search for hotels in " + destination);
        AgodaHomePage.getInstance().searchDestination(destination);
        // searchDestination sonrası calendar otomatik açılıyor, ayrı click search gerekmez
        log.info("Destination selected, calendar should open automatically");
    }

    @Step("Set check-in date as <checkInDate> and check-out date as <checkOutDate>")
    public void setDates(String checkInDate, String checkOutDate) {
        log.info("Step: Setting check-in date: " + checkInDate + " and check-out date: " + checkOutDate);
        log.info("Calendar should be open automatically after destination selection");
        AgodaHomePage.getInstance().setCheckInDate(checkInDate);
        AgodaHomePage.getInstance().setCheckOutDate(checkOutDate);
        log.info("Date selection completed - Guest selection should open automatically");
    }

    @Step("Set guest details with <adults> adults and <children> child aged <childAge>")
    public void setGuestDetails(String adults, String children, String childAge) {
        log.info("Step: Setting guest details - Adults: " + adults + ", Children: " + children + ", Child age: " + childAge);
        AgodaHomePage.getInstance().setGuestDetails(adults, children, childAge);
        log.info("Guest details configured successfully");
    }

    @Step("Click search to find hotels")
    public void clickFinalSearch() {
        log.info("Step: Clicking final search button to find hotels");
        AgodaHomePage.getInstance().clickFinalSearch();
        log.info("Search initiated");
    }

    @Step("Apply 5-star filter to search results")
    public void applyFiveStarFilter() {
        log.info("Step: Applying 5-star filter to search results");
        AgodaSearchResultsPage.getInstance().waitForSearchResults();
        AgodaSearchResultsPage.getInstance().applyFiveStarFilter();
        log.info("5-star filter applied successfully");
    }

    @Step("Apply filters for <starRating> star hotels with <breakfast> and <pool>")
    public void applyFilters(String starRating, String breakfast, String pool) {
        log.info("Step: Applying filters - Star rating: " + starRating + ", Breakfast: " + breakfast + ", Pool: " + pool);
        AgodaSearchResultsPage.getInstance().waitForSearchResults();

        if ("5".equals(starRating)) {
            AgodaSearchResultsPage.getInstance().applyFiveStarFilter();
        }

        if ("breakfast".equals(breakfast)) {
            AgodaSearchResultsPage.getInstance().applyBreakfastFilter();
        }

        if ("pool".equals(pool)) {
            AgodaSearchResultsPage.getInstance().applyPoolFilter();
        }
    }

    @Step("Select first hotel from search results")
    public void selectFirstHotel() {
        log.info("Step: Select first hotel from search results");
        AgodaSearchResultsPage.getInstance().selectFirstHotel();
    }

    @Step("Verify hotel name and star rating are displayed correctly")
    public void verifyHotelDetails() {
        log.info("Step: Verify hotel name and star rating are displayed correctly");
        AgodaHotelDetailPage.getInstance().waitForHotelDetailPage();

        boolean isNameDisplayed = AgodaHotelDetailPage.getInstance().verifyHotelNameDisplayed();
        boolean isStarRatingDisplayed = AgodaHotelDetailPage.getInstance().verifyStarRatingDisplayed();

        if (!isNameDisplayed) {
            throw new AssertionError("Hotel name is not displayed correctly");
        }

        if (!isStarRatingDisplayed) {
            throw new AssertionError("Star rating is not displayed correctly");
        }

        log.info("Hotel details verification completed successfully");
    }

    @Step("Add hotel to favorites")
    public void addHotelToFavorites() {
        log.info("Step: Add hotel to favorites");
        AgodaHotelDetailPage.getInstance().addToFavorites();
    }
}
