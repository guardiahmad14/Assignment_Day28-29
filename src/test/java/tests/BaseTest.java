package tests;




import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.example.Core.ConfigReader;
import org.example.Core.DriverManager;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterTest;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;




import java.util.Properties;




public class BaseTest {




    private static final Logger log = LogManager.getLogger(BaseTest.class);
    protected static Properties config;
    protected WebDriver driver;


    @BeforeSuite(alwaysRun = true)
    public void loadConfig() {
        String env = System.getProperty("env"); // -Penv=production
        env = (env == null || env.isEmpty()) ? "staging" : env;
        config = ConfigReader.loadProperties(env);




        log.info("Loaded config env: {}", env);
    }




    @BeforeTest(alwaysRun = true)
    @Parameters("browser")
    public void setUp(@Optional("chrome") String browser) {
        DriverManager.initDriver(browser);
        driver = DriverManager.getDriver();
        driver.manage().window().maximize();
        driver.get(config.getProperty("baseUrl"));
    }




    @AfterTest(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            log.info("Clearing session and cookies...");
            driver.manage().deleteAllCookies();
            driver.manage().deleteCookieNamed("session-username");
            log.info("Session cleared successfully");
        }
        DriverManager.quitDriver();
    }


    protected void clearSession() {
        if (driver != null) {
            log.info("Clearing session and cookies manually...");
            driver.manage().deleteAllCookies();
            driver.navigate().refresh();
            log.info("Session cleared and page refreshed");
        }
    }
}

