package jp.co.sss.lms.ct.f04_attendance;

import static jp.co.sss.lms.ct.util.WebDriverUtils.*;
import static org.junit.Assert.*;

import java.time.Duration;
import java.util.List;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * 結合テスト 勤怠管理機能
 * ケース10
 * @author holy
 */
@TestMethodOrder(OrderAnnotation.class)
@DisplayName("ケース10 受講生 勤怠登録 正常系")
public class Case10 {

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
			// 初回ログイン済みの受講生のテスト用ログイン情報を直接設定する。
			String loginId = "StudentAA01"; // テスト用ログインIDを入力
			String password = "StudentAA02"; // テスト用パスワードを入力
			assertTrue("loginId に受講生のテスト用ログインIDを設定してください",
					loginId != null && !loginId.isBlank());
			assertTrue("password に受講生のテスト用パスワードを設定してください",
					password != null && !password.isBlank());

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
			assertTrue(webDriver.findElement(By.linkText("勤怠")).isDisplayed());
			assertTrue(webDriver.findElement(By.cssSelector("a[href$='/user/detail']")).isDisplayed());
		} finally {
			getEvidence(new Object() {
			});
		}
	}

	@Test
	@Order(3)
	@DisplayName("テスト03 上部メニューの「勤怠」リンクから勤怠管理画面に遷移")
	void test03() {
		try {
			// 上部メニューの「勤怠」リンクを押下する。
			webDriver.findElement(By.linkText("勤怠")).click();
			closeAttendanceNotice();

			// 勤怠管理画面のURL・画面タイトル・ボタン・リンクを確認する。
			new WebDriverWait(webDriver, Duration.ofSeconds(10))
					.until(ExpectedConditions.urlToBe("http://localhost:8080/lms/attendance/detail"));
			visibilityTimeout(By.name("punchIn"), 10);
			assertEquals("勤怠情報変更｜LMS", webDriver.getTitle());
			assertEquals("勤怠管理", webDriver.findElement(By.cssSelector("h2")).getText());
			assertTrue(webDriver.findElement(By.name("punchIn")).isDisplayed());
			assertTrue(webDriver.findElement(By.name("punchOut")).isDisplayed());
			assertTrue(webDriver.findElement(By.linkText("勤怠情報を直接編集する")).isDisplayed());
		} finally {
			getEvidence(new Object() {
			});
		}
	}

	@Test
	@Order(4)
	@DisplayName("テスト04 「出勤」ボタンを押下し出勤時間を登録")
	void test04() {
		try {
			// 当日が研修日であり、前提となる打刻状態を確認する。
			List<WebElement> cells = getTodayCells();
			assertEquals("当日の出勤時刻が未登録であること", "", cells.get(2).getText());
			assertEquals("当日の退勤時刻が未登録であること", "", cells.get(3).getText());
			WebElement punchButton = webDriver.findElement(By.name("punchIn"));
			punchButton.click();
			// 確認ダイアログの文言を確認し、OKを押下する。
			Alert alert = new WebDriverWait(webDriver, Duration.ofSeconds(10))
					.until(ExpectedConditions.alertIsPresent());
			String message = alert.getText();
			alert.accept();
			assertEquals("打刻します。よろしいですか？", message);
			closeAttendanceNotice();

			// 打刻前の画面が消え、勤怠管理画面が再表示されることを確認する。
			new WebDriverWait(webDriver, Duration.ofSeconds(10))
					.until(ExpectedConditions.stalenessOf(punchButton));
			new WebDriverWait(webDriver, Duration.ofSeconds(10))
					.until(ExpectedConditions.urlToBe("http://localhost:8080/lms/attendance/detail"));
			visibilityTimeout(By.linkText("勤怠情報を直接編集する"), 10);
			assertEquals("勤怠情報変更｜LMS", webDriver.getTitle());
			assertTrue("エラーメッセージが表示されないこと",
					webDriver.findElements(By.cssSelector(".help-inline.error")).isEmpty());
			assertTrue("打刻時刻がHH:mm形式で表示されること",
					getTodayCells().get(2).getText().matches("[0-9]{2}:[0-9]{2}"));
		} finally {
			getEvidence(new Object() {
			});
		}
	}

	@Test
	@Order(5)
	@DisplayName("テスト05 「退勤」ボタンを押下し退勤時間を登録")
	void test05() {
		try {
			// 当日が研修日であり、前提となる打刻状態を確認する。
			List<WebElement> cells = getTodayCells();
			assertTrue("当日の出勤時刻が登録済みであること",
					cells.get(2).getText().matches("[0-9]{2}:[0-9]{2}"));
			assertEquals("当日の退勤時刻が未登録であること", "", cells.get(3).getText());
			WebElement punchButton = webDriver.findElement(By.name("punchOut"));
			punchButton.click();
			// 確認ダイアログの文言を確認し、OKを押下する。
			Alert alert = new WebDriverWait(webDriver, Duration.ofSeconds(10))
					.until(ExpectedConditions.alertIsPresent());
			String message = alert.getText();
			alert.accept();
			assertEquals("打刻します。よろしいですか？", message);
			closeAttendanceNotice();

			// 打刻前の画面が消え、勤怠管理画面が再表示されることを確認する。
			new WebDriverWait(webDriver, Duration.ofSeconds(10))
					.until(ExpectedConditions.stalenessOf(punchButton));
			new WebDriverWait(webDriver, Duration.ofSeconds(10))
					.until(ExpectedConditions.urlToBe("http://localhost:8080/lms/attendance/detail"));
			visibilityTimeout(By.linkText("勤怠情報を直接編集する"), 10);
			assertEquals("勤怠情報変更｜LMS", webDriver.getTitle());
			assertTrue("エラーメッセージが表示されないこと",
					webDriver.findElements(By.cssSelector(".help-inline.error")).isEmpty());
			assertTrue("打刻時刻がHH:mm形式で表示されること",
					getTodayCells().get(3).getText().matches("[0-9]{2}:[0-9]{2}"));
		} finally {
			getEvidence(new Object() {
			});
		}
	}

	/** 過去日の未入力に関する通知が表示された場合のみ閉じる。 */
	private void closeAttendanceNotice() {
		try {
			Alert alert = new WebDriverWait(webDriver, Duration.ofSeconds(2))
					.until(ExpectedConditions.alertIsPresent());
			String message = alert.getText();
			alert.accept();
			assertEquals("過去日の勤怠に未入力があります。", message);
		} catch (TimeoutException e) {
			// 通知が表示されない場合は、そのまま処理を続ける。
		}
	}

	/** 勤怠一覧から当日の研修行のセルを取得する。 */
	private List<WebElement> getTodayCells() {
		List<WebElement> rows = webDriver.findElements(By.cssSelector("tbody tr.info"));
		assertEquals("当日の研修日が1件であること", 1, rows.size());
		return rows.get(0).findElements(By.tagName("td"));
	}

}
