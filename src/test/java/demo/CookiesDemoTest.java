package demo;
 
import java.time.Duration;
import java.util.Set;

import org.openqa.selenium.Cookie;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
 
public class CookiesDemoTest {
	private WebDriver driver;
	
	@BeforeMethod
	public void setUp() {
		driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
        
        
        
	}
	@Test
	public void addDelelteCookies_demo() {
		driver.get("https://the-internet.herokuapp.com");
		Cookie myCookie = new Cookie("trainerCookie", "Archana123");
		driver.manage().addCookie(myCookie);
		
		
		Cookie fetched = driver.manage().getCookieNamed("trainerCookie");
		System.out.println("Total cookies now:"+ fetched);
		Assert.assertNotNull(fetched, "Cookie was NOt added!");
		Assert.assertEquals(fetched.getValue(),"Archana123","Cookie value mismatch!");

	
	
	Set<Cookie> all = driver.manage().getCookies();
	System.out.println("the total cookies now:" +all.size());
	for(Cookie c : all)
	{
		//System.out.println("Cookie -> "+ c.getName() +"=" + c.getValue() );
		//System.out.println("Is Secure:"+ c.isSecure());
		//System.out.println("THE Exipry:"+ c.getExpiry());
		//System.out.println("THE Exipry:"+ c.getExpiry());

		//System.out.println("THE"+ c.getSameSite());
		//System.out.println("IS HTTP ONLY:"+ c.isHttpOnly());
             System.out.println("path:"+c.getPath());

	}
	
	
	}
	
}
 