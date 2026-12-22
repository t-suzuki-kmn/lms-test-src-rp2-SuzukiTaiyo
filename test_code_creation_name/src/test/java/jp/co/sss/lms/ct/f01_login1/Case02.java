package jp.co.sss.lms.ct.f01_login1;

import static jp.co.sss.lms.ct.util.WebDriverUtils.*;
import static org.junit.Assert.*;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

/**
 * 結合テスト ログイン機能①
 * ケース02
 * @author holy
 */
@TestMethodOrder(OrderAnnotation.class)
@DisplayName("ケース02 受講生 ログイン 認証失敗")
public class Case02 {

	/** 前処理 */
	@BeforeAll
	static void before() {
		createDriver();
	}

	/** 後処理 */
	@AfterAll
	static void after() {
		closeDriver();
	}

	@Test
	@Order(1)
	@DisplayName("テスト01 トップページURLでアクセス")
	void test01() {
		try {
			// LMSのトップページにアクセスする。
			goTo("http://localhost:8080/lms/");
			visibilityTimeout(By.id("loginId"), 10);

			// ログイン画面が表示されていることを確認する。
			assertEquals("ログイン | LMS", webDriver.getTitle());
			assertTrue(webDriver.findElement(By.id("loginId")).isDisplayed());
			assertTrue(webDriver.findElement(By.id("password")).isDisplayed());
			assertTrue(webDriver.findElement(
					By.cssSelector("input[type='submit'][value='ログイン']")).isDisplayed());
		} finally {
			// 検証に失敗した場合も、確認時の画面を保存する。
			getEvidence(new Object() {
			});
		}
	}

	@Test
	@Order(2)
	@DisplayName("テスト02 DBに登録されていないユーザーでログイン")
	void test02() {
		try {
			// DBに登録されていないことを事前に確認したテスト用IDを使用する。
			WebElement loginId = webDriver.findElement(By.id("loginId"));
			loginId.clear();
			loginId.sendKeys("not-registered-test-user-999999");

			WebElement password = webDriver.findElement(By.id("password"));
			password.clear();
			password.sendKeys("TestPass123");

			// ログインボタンを押下する。
			webDriver.findElement(
					By.cssSelector("input[type='submit'][value='ログイン']")).click();

			// 認証失敗のメッセージが表示されるまで待機する。
			By error = By.cssSelector("form > span.help-inline.error");
			visibilityTimeout(error, 10);

			// ログイン画面に留まり、認証失敗のメッセージが表示されることを確認する。
			assertEquals("ログイン | LMS", webDriver.getTitle());
			assertTrue(webDriver.findElement(By.id("loginId")).isDisplayed());
			assertTrue(webDriver.findElement(By.id("password")).isDisplayed());
			assertTrue(webDriver.findElement(error).getText().contains("ログインに失敗しました。"));
		} finally {
			getEvidence(new Object() {
			});
		}
	}

}
