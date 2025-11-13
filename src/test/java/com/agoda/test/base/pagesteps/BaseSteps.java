package com.agoda.test.base.pagesteps;

import com.agoda.test.base.pages.AgodaHomePage;
import com.agoda.test.base.utils.driver.Driver;
import com.thoughtworks.gauge.Step;

public class BaseSteps {

    public static String APP_URL = System.getenv("APP_URL");
    private static AgodaHomePage denemetestPage = AgodaHomePage.getInstance();

    @Step("Go to project")
    public void goURL() {
        Driver.webDriver.get(APP_URL);
        Driver.webDriver.manage().window().maximize();
    }
}

