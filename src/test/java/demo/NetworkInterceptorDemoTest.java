
package demo; 

 

import org.openqa.selenium.By; 

import org.openqa.selenium.WebDriver; 

import org.openqa.selenium.chrome.ChromeDriver; 

import org.openqa.selenium.chrome.ChromeOptions; 

 

import org.openqa.selenium.devtools.NetworkInterceptor; 

import org.openqa.selenium.remote.http.Contents; 

import org.openqa.selenium.remote.http.HttpMethod; 

import org.openqa.selenium.remote.http.HttpResponse; 

import org.openqa.selenium.remote.http.Route; 

 

import org.testng.Assert; 

import org.testng.annotations.AfterMethod; 

import org.testng.annotations.BeforeMethod; 

import org.testng.annotations.Test; 

 

public class NetworkInterceptorDemoTest { 

 

    private WebDriver driver; 

 

    @BeforeMethod 

    public void setup() { 

        ChromeOptions options = new ChromeOptions(); 

        options.addArguments("--start-maximized"); 

 

        // Optional for CI/no-UI machines: 

        // options.addArguments("--headless=new"); 

 

        driver = new ChromeDriver(options); 

    } 

 

    @Test 

    public void demo_networkInterceptor_mockWholePage() throws InterruptedException { 

 

        //Our fake HTML response (this is what browser will receive) 

        String mockedHtml = 

                "<html><head><title>Mocked By Selenium</title></head>" 

                        + "<body style='font-family:Arial;'>" 

                        + "<h1 id='msg'>Hello Freshers! Network Interceptor Working </h1>" 

                        + "<p>Real request was intercepted and replaced by this response.</p>" 

                        + "</body></html>"; 

 

        // Route = rule to match request 

        // Match any GET request to example.com 

        Route route = Route.matching(req -> 

                        req.getMethod() == HttpMethod.GET 

                                && req.getUri().contains("example.com")) 

                .to(() -> req -> new HttpResponse() 

                        .setStatus(200) 

                        .addHeader("Content-Type", "text/html; charset=utf-8") 

                        .setContent(Contents.utf8String(mockedHtml))); 

 

        //NetworkInterceptor ON (try-with-resources ensures it closes properly) 

        try (NetworkInterceptor interceptor = new NetworkInterceptor(driver, route)) { 

 

            // This normally opens the real website, 

            // but our interceptor will return the mocked HTML instead. 

            driver.get("https://example.com/"); 

 

            //Validate that our MOCK page loaded (not real example.com) 

            String title = driver.getTitle(); 

            System.out.println("Title after interception = " + title); 

            Assert.assertEquals(title, "Mocked By Selenium"); 

 

            String message = driver.findElement(By.id("msg")).getText(); 

            System.out.println("Page message = " + message); 

            Assert.assertTrue(message.contains("Network Interceptor Working")); 
            Thread.sleep(5000);

        } 

    } 

 

    @AfterMethod(alwaysRun = true) 

    public void tearDown() { 

        if (driver != null) driver.quit(); 

    } 

} 
