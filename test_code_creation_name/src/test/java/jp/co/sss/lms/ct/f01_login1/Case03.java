package jp.co.sss.lms.ct.f01_login1;

import static jp.co.sss.lms.ct.util.WebDriverUtils.*;
import static org.junit.Assert.*;

import java.time.Duration;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * 結合テスト ログイン機能①
 * ケース03
 * @author holy
 */
@TestMethodOrder(OrderAnnotation.class)
@DisplayName("ケース03 受講生 ログイン 正常系")
public class Case03 {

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

			// ログイン画面のタイトルと入力欄、ボタンを確認する。
			assertEquals("ログイン | LMS", webDriver.getTitle());
			assertTrue(webDriver.findElement(By.id("loginId")).isDisplayed());
			assertTrue(webDriver.findElement(By.id("password")).isDisplayed());
			assertTrue(webDriver.findElement(
					By.cssSelector("input[type='submit'][value='ログイン']")).isDisplayed());
		} finally {
			getEvidence(new Object() {
			});
		}
	}

	@Test
	@Order(2)
	@DisplayName("テスト02 初回ログイン済みの受講生ユーザーでログイン")
	void test02() {
		try {
			String loginId = "StudentAA01"; // テスト用ログインIDを入力
			String password = "StudentAA02"; // テスト用パスワードを入力
			assertTrue("ログインIDを設定してください", !loginId.isBlank());
			assertTrue("パスワードを設定してください", !password.isBlank());

			// ログイン情報を入力し、ログインボタンを押下する。
			webDriver.findElement(By.id("loginId")).clear();
			webDriver.findElement(By.id("loginId")).sendKeys(loginId);
			webDriver.findElement(By.id("password")).clear();
			webDriver.findElement(By.id("password")).sendKeys(password);
			webDriver.findElement(
					By.cssSelector("input[type='submit'][value='ログイン']")).click();

			// 受講生のコース詳細画面に遷移したことを確認する。
			new WebDriverWait(webDriver, Duration.ofSeconds(10))
					.until(ExpectedConditions.urlToBe("http://localhost:8080/lms/course/detail"));
			assertEquals("コース詳細 | LMS", webDriver.getTitle());
			assertTrue(webDriver.findElement(By.linkText("マイコース")).isDisplayed());
			assertTrue(webDriver.findElement(By.cssSelector("button[onclick*='/lms/logout']")).isDisplayed());
		} finally {
			getEvidence(new Object() {
			});
		}
	}
}
