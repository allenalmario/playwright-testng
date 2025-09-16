package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import pages.HomePage;

public class HomePageTests extends BaseTest {

    private HomePage homePage;

    @BeforeClass(alwaysRun = true)
    public void setupHomePage() {
        homePage = new HomePage(page, props);
    }

    @Test(description = "Validate home page test")
    public void navigateToHomePage() {
        homePage.navigateToHomePage();
        Assert.assertEquals(homePage.getHomePageTitle(), "Home Page");
    }

    @Test(description = "Validate failed test")
    public void failedTest() {
        homePage.navigateToHomePage();
        Assert.assertEquals(homePage.getHomePageTitle(), "home page");
    }

}
