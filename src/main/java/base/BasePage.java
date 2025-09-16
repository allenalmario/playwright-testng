package base;

import com.microsoft.playwright.Page;
import lombok.extern.slf4j.Slf4j;

import java.util.Properties;

@Slf4j
public class BasePage {

    protected Page page;
    protected Properties props;

    public BasePage(Page page, Properties props) {
        this.page = page;
        this.props = props;
        log.info("Base Page initialized");
    }

    public void navigateTo(String url) {
        log.info("Navigating to URL: {}", url);
        page.navigate(url);
    }

    public String getElementText(String element) {
        String text = page.innerText(element);
        log.info("Getting text: {} from locator: {}", text, element );
        return text;
    }

}
