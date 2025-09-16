package factory;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

@Slf4j
public class PlaywrightFactory {

    private Playwright playwright;
    private Browser context;
    @Getter
    private Page page;
    @Getter
    private Properties props = new Properties();

    public void initProperties() {
        try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream("config.properties")) {
            if (inputStream == null) {
                throw new FileNotFoundException("config.properties not found in classpath");
            }
            props.load(inputStream);
            log.info("Properties loaded successfully");
        } catch (IOException e) {
            log.error("Failed to initialize properties", e);
        }
    }

    public void initPlaywright() {

        playwright = Playwright.create();
        String browser = props.getProperty("browser").toLowerCase();
        Boolean headlessValue = Boolean.valueOf(props.getProperty("headless"));

        log.info("Headless value: {}", headlessValue);
        log.info("Browser: {}", browser);

        BrowserType.LaunchOptions options = new BrowserType.LaunchOptions().setHeadless(headlessValue);

        switch (browser) {
            case "firefox":
                context = playwright.firefox().launch(options);
                break;

            case "safari":
                context = playwright.webkit().launch(options);
                break;

            case "edge":
                options.setChannel("msedge");
                context = playwright.chromium().launch(options);
                break;

            case "chrome":
                options.setChannel("chrome");
                context = playwright.chromium().launch(options);
                break;
            default:
                log.error("Unsupported browser provided in config: {}", browser);
                throw new IllegalArgumentException("Unsupported browser: " + browser);
        }

        page = context.newPage();

        log.info("Playwright Page initialized");

    }

    public void closeBrowser() {
        if (page != null) page.close();
        if (context != null) context.close();
        log.info("Closing browser");
    }

    public void quitPlaywright() {
        if (playwright != null) playwright.close();
        log.info("Quitting Playwright");
    }

}