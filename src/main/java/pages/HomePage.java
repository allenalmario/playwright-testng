package pages;

import base.BasePage;
import com.microsoft.playwright.Page;
import lombok.extern.slf4j.Slf4j;

import java.util.Properties;

@Slf4j
public class HomePage extends BasePage {

    String home_page_title = "//span[@class='base']";

    public HomePage(Page page, Properties props) {
        super(page, props);
        log.info("Home Page initialized");
    }

    public void navigateToHomePage() {
        log.info("Navigating to home page");
        navigateTo(props.getProperty("url"));
    }

    public String getHomePageTitle() {
        log.info("Getting home page title");
        return getElementText(home_page_title);
    }

}
