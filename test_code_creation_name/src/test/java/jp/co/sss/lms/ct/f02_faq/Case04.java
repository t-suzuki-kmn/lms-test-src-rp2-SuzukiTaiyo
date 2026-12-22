package jp.co.sss.lms.ct.f02_faq;

import static jp.co.sss.lms.ct.util.WebDriverUtils.*;
import static org.junit.Assert.*;

import java.time.Duration;
import java.util.HashSet;
import java.util.Set;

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
 * 結合テスト よくある質問機能
 * ケース04
 * @author holy
 */
@TestMethodOrder(OrderAnnotation.class)
@DisplayName("ケース04 よくある質問画面への遷移")
public class Case04 {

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

	@Test
	@Order(3)
	@DisplayName("テスト03 上部メニューの「ヘルプ」リンクからヘルプ画面に遷移")
	void test03() {
		try {
			// 受講生の上部メニュー「機能」を開き、「ヘルプ」を押下する。
			webDriver.findElement(By.linkText("機能")).click();
			visibilityTimeout(By.linkText("ヘルプ"), 10);
			webDriver.findElement(By.linkText("ヘルプ")).click();

			// ヘルプ画面に遷移したことを確認する。
			new WebDriverWait(webDriver, Duration.ofSeconds(10))
					.until(ExpectedConditions.urlToBe("http://localhost:8080/lms/help"));
			visibilityTimeout(By.linkText("よくある質問"), 10);
			assertEquals("ヘルプ | LMS", webDriver.getTitle());
			assertEquals("ヘルプ", webDriver.findElement(By.cssSelector("h2")).getText());
			assertTrue(webDriver.findElement(By.linkText("よくある質問")).isDisplayed());
		} finally {
			getEvidence(new Object() {
			});
		}
	}

	@Test
	@Order(4)
	@DisplayName("テスト04 「よくある質問」リンクからよくある質問画面を別タブに開く")
	void test04() {
		try {
			// ヘルプ画面のタブを記録してから、よくある質問リンクを押下する。
			String helpTab = webDriver.getWindowHandle();
			Set<String> oldTabs = new HashSet<>(webDriver.getWindowHandles());
			webDriver.findElement(By.linkText("よくある質問")).click();

			// 新しいタブが開くまで待機し、そのタブに切り替える。
			new WebDriverWait(webDriver, Duration.ofSeconds(10))
					.until(ExpectedConditions.numberOfWindowsToBe(oldTabs.size() + 1));
			Set<String> newTabs = new HashSet<>(webDriver.getWindowHandles());
			newTabs.removeAll(oldTabs);
			assertEquals(1, newTabs.size());
			assertTrue(webDriver.getWindowHandles().contains(helpTab));
			webDriver.switchTo().window(newTabs.iterator().next());

			// よくある質問画面が別タブに表示されたことを確認する。
			visibilityTimeout(By.name("keyword"), 10);
			assertEquals("http://localhost:8080/lms/faq", webDriver.getCurrentUrl());
			assertEquals("よくある質問 | LMS", webDriver.getTitle());
			assertEquals("よくある質問", webDriver.findElement(By.cssSelector("h2")).getText());
			assertTrue(webDriver.findElement(By.cssSelector("input[value='検索']")).isDisplayed());
			assertTrue(webDriver.findElement(By.cssSelector("input[value='クリア']")).isDisplayed());
		} finally {
			getEvidence(new Object() {
			});
		}
	}

}
