package demo; 

 

import org.openqa.selenium.JavascriptExecutor; 

import org.openqa.selenium.WebDriver; 

import org.openqa.selenium.chrome.ChromeDriver; 

import org.openqa.selenium.chrome.ChromeOptions; 

 

import org.openqa.selenium.devtools.DevTools; 

import org.openqa.selenium.devtools.v144.network.Network; 

import org.openqa.selenium.devtools.v144.network.model.ConnectionType; 

 

import org.openqa.selenium.support.ui.WebDriverWait; 

import org.testng.Assert; 

import org.testng.annotations.*; 

 

import java.time.Duration; 

import java.util.Map; 

import java.util.Optional; 

 

public class WebPagePerformanceTest { 

 

    private ChromeDriver driver;     // ChromeDriver so we can use DevTools easily 

    private JavascriptExecutor js; 

 

    @BeforeMethod 

    public void setup() { 

        ChromeOptions options = new ChromeOptions(); 

        options.addArguments("--start-maximized"); 

        // For CI machines (optional): 

        // options.addArguments("--headless=new"); 

 

        driver = new ChromeDriver(options); 

        js = (JavascriptExecutor) driver; 

    } 

 

    // ✅ Test 1: Measure normal page load performance using Navigation Timing API 

    @Test 

    public void measurePerformance_normalNetwork() { 

        String url = "https://the-internet.herokuapp.com/?t=" + System.currentTimeMillis(); 

 

        driver.get(url); 

        waitForDocumentReady(); 

 

        Map<String, Object> metrics = readNavigationTimingMetrics(); 

        printMetrics("NORMAL NETWORK", metrics); 

 

        // Keep assertions very safe (test should not fail randomly) 

        Assert.assertNotNull(metrics, "Metrics should not be null"); 

        Assert.assertTrue(getDouble(metrics, "loadMs") > 0, "Load time should be > 0"); 

        Assert.assertTrue(driver.getTitle() != null, "Title should exist"); 

    } 

 

    // ✅ Test 2: Measure performance under slow network (CDP network throttling) 

    @Test 

    public void measurePerformance_slowNetwork_3G() { 

        DevTools devTools = driver.getDevTools(); 

        devTools.createSession(); 

 

        // Enable Network domain 

        devTools.send(Network.enable(Optional.empty(), Optional.empty(), Optional.empty(), java.util.Optional.empty(), java.util.Optional.empty())); 

 

        // Disable cache to make performance comparison clearer 

        devTools.send(Network.setCacheDisabled(true)); 

 

        // Emulate slow 3G-ish conditions 

        // latency(ms), download(bytes/sec), upload(bytes/sec) 

        devTools.send(Network.emulateNetworkConditions( 

                false, 

                200, 

                150 * 1024 / 8,   // ~150 kbps download 

                50 * 1024 / 8,    // ~50 kbps upload 

                Optional.of(ConnectionType.CELLULAR3G), java.util.Optional.empty(), java.util.Optional.empty(), java.util.Optional.empty() 

        )); 

 

        String url = "https://the-internet.herokuapp.com/?t=" + System.currentTimeMillis(); 

 

        driver.get(url); 

        waitForDocumentReady(); 

 

        Map<String, Object> metrics = readNavigationTimingMetrics(); 

        printMetrics("SLOW NETWORK (3G)", metrics); 

 

        Assert.assertNotNull(metrics, "Metrics should not be null"); 

        Assert.assertTrue(getDouble(metrics, "loadMs") > 0, "Load time should be > 0"); 

    } 

 

    // ---------------- HELPER METHODS ---------------- 

 

    // Wait until the browser says page is fully loaded 

    private void waitForDocumentReady() { 

        new WebDriverWait(driver, Duration.ofSeconds(30)).until(d -> 

                "complete".equals(js.executeScript("return document.readyState")) 

        ); 

    } 

 

    // Read timings from Performance API (Navigation Timing) 

    // This is the standard way: performance.getEntriesByType('navigation')[0] 

    private Map<String, Object> readNavigationTimingMetrics() { 

        Object result = js.executeScript( 

                "const nav = performance.getEntriesByType('navigation')[0];" + 

                "if (!nav) return null;" + 

                "return {" + 

                "  dnsMs: (nav.domainLookupEnd - nav.domainLookupStart)," + 

                "  tcpMs: (nav.connectEnd - nav.connectStart)," + 

                "  ttfbMs: (nav.responseStart - nav.requestStart)," + 

                "  responseMs: (nav.responseEnd - nav.responseStart)," + 

                "  domContentLoadedMs: (nav.domContentLoadedEventEnd - nav.startTime)," + 

                "  loadMs: (nav.loadEventEnd - nav.startTime)" + 

                "};" 

        ); 

        return (Map<String, Object>) result; 

    } 

 

    private void printMetrics(String label, Map<String, Object> m) { 

        System.out.println("\n=============================="); 

        System.out.println("WEB PAGE PERFORMANCE: " + label); 

        System.out.println("=============================="); 

 

        System.out.printf("DNS Lookup       : %.2f ms%n", getDouble(m, "dnsMs")); 

        System.out.printf("TCP Connect      : %.2f ms%n", getDouble(m, "tcpMs")); 

        System.out.printf("TTFB             : %.2f ms%n", getDouble(m, "ttfbMs")); 

        System.out.printf("Response Download: %.2f ms%n", getDouble(m, "responseMs")); 

        System.out.printf("DOM ContentLoaded: %.2f ms%n", getDouble(m, "domContentLoadedMs")); 

        System.out.printf("Full Page Load   : %.2f ms%n", getDouble(m, "loadMs")); 

    } 

 

    private double getDouble(Map<String, Object> m, String key) { 

        Object val = m.get(key); 

        return val == null ? 0.0 : ((Number) val).doubleValue(); 

    } 

 

    @AfterMethod(alwaysRun = true) 

    public void tearDown() { 

        if (driver != null) driver.quit(); 

    } 

} 