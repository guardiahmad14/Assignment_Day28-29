package tests;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.example.Pages.LoginPage;
import org.example.Utils.TestUtils;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

@Listeners({ScreenshotListener.class, ExtentReportListener.class})

public class LoginTest extends BaseTest {
    private static final Logger log = LogManager.getLogger(LoginTest.class);

    @Test(priority = 1, groups = {"smoke"}, description = "Test successful login")
    public void testLogin() {
        long threadId = Thread.currentThread().getId();
        log.info("Ini untuk login success", threadId);


        LoginPage loginPage = new LoginPage(driver);
        loginPage.login(config.getProperty("standardUser"), config.getProperty("password"));

        try {
            Thread.sleep(2000);
            log.info("login completed for user: {}", threadId, config.getProperty("standardUser"));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("login gagal", threadId, e);
        }
    }

    @Test(priority = 2, description = "Test failed login")
    public void testFailedLogin() {
        long threadId = Thread.currentThread().getId();
        log.info("Ini untuk login gagal", threadId);


        LoginPage loginPage = new LoginPage(driver);
        loginPage.login(config.getProperty("failedUser"), config.getProperty("password"));

        String actualError = loginPage.getFailedLoginErrorMessage();
        String expectedError = config.getProperty("errorMessage");


        log.info("Actual error message: ", threadId, actualError);
        log.info("Expected error message: ", threadId, expectedError);


        try {
            Assert.assertTrue(actualError.contains(expectedError),
                    "Error message should contain expected text");
            log.info("Error message validation", threadId);


            Assert.assertFalse(actualError.isEmpty(),
                    "Error message should not be empty");
            log.info("Error message is not empty", threadId);


            String currentUrl = driver.getCurrentUrl();
            Assert.assertTrue(currentUrl.contains("saucedemo.com"),
                    "User Should remain on login page");
            log.info("User Still on login page", threadId);


            Assert.assertFalse(currentUrl.contains("inventory"),
                    "user should not navigate to inventory page");
            log.info("User Not on inventory page", threadId);


            log.info("all hard assertions passed", threadId);
        } catch (AssertionError e) {
            log.error("hard assertion failed", threadId, e.getMessage());
            throw e;
        }
    }

    @DataProvider(name = "loginCredentials", parallel = true)
    public Object[][] loginCredentials() {
        return TestUtils.getTestData("src/test/resources/data/login-data-test.xlsx", "login-test");
    }


    @Test(priority = 3, dataProvider = "loginCredentials",
            description = "Data-driven login test using SOFT ASSERTIONS")
    public void testDataDriven(String username, String password, String expectedResult) {
        long threadId = Thread.currentThread().getId();
        log.info("Data-Driven Login Test with soft assertions", threadId);
        log.info("Username", threadId, username);
        log.info("Password", threadId, password);
        log.info("Expected Result", threadId, expectedResult);


        SoftAssert softAssert = new SoftAssert();
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login(username, password);


        if ("success".equalsIgnoreCase(expectedResult)) {
            log.info("User Successful login", threadId);
            try {
                Thread.sleep(2000);
                String currentUrl = driver.getCurrentUrl();
                log.info("Current URL: {}", threadId, currentUrl);


                softAssert.assertTrue(currentUrl.contains("inventory"),
                        "User valid should land on invetory page");
                log.info("Check URL that contains 'inventory'", threadId);

                softAssert.assertFalse(currentUrl.contains("/login"),
                        "User should not be on login page");
                log.info("User not in the login page anymore", threadId);


                String pageTitle = driver.getTitle();
                softAssert.assertTrue(pageTitle.contains("Swag Labs"),
                        "user can see the title contains text 'Swag Labs'");
                log.info("Page title correct", threadId);


                softAssert.assertAll();
                log.info("all soft assertions passed for successful login", threadId);


                clearSession();
                driver.get(config.getProperty("baseUrl"));
                log.info("user navigated back to login page", threadId);
            } catch (AssertionError e) {
                log.error("Soft assertions failed", threadId, e.getMessage());
                log.error("Current URL: https://www.saucedemo.com/", threadId, driver.getCurrentUrl());
                throw e;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.error("Thread was interrupted", threadId, e);
            }
        } else if ("failure".equalsIgnoreCase(expectedResult)) {
            log.info("Failed login with error message", threadId);
            try {
                String actualError = loginPage.getFailedLoginErrorMessage();
                log.info("Username and password do not match any user in this service", threadId, actualError);


                softAssert.assertFalse(actualError.isEmpty(),
                        "Error message should be displayed for failed login");
                log.info("Error message should not empty", threadId);


                String currentUrl = driver.getCurrentUrl();
                softAssert.assertFalse(currentUrl.contains("inventory"),
                        "User should not navigate to inventory on failed login");
                log.info("User still on login page", threadId);


                softAssert.assertTrue(actualError.length() > 10,
                        "Error message should be meaningful (length > 10)");
                log.info("User check for the Error message is meaningful", threadId);


                softAssert.assertAll();
                log.info("all soft assertions passed for failed login", threadId);
            } catch (AssertionError e) {
                log.error("soft assertions failed", threadId, e.getMessage());
                log.error("Current URL: https://www.saucedemo.com/", threadId, driver.getCurrentUrl());
                throw e;
            }
        }


        log.info("Test Completed for user: {} ===\n", threadId, username);
    }
}
