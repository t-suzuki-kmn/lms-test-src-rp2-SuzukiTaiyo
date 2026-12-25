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
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * 結合テスト 勤怠管理機能
 * ケース11
 * @author holy
 */
@TestMethodOrder(OrderAnnotation.class)
@DisplayName("ケース11 受講生 勤怠直接編集 正常系")
public class Case11 {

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
	@DisplayName("テスト04 「勤怠情報を直接編集する」リンクから勤怠情報直接変更画面に遷移")
	void test04() {
		try {
			// 「勤怠情報を直接編集する」リンクを押下する。
			webDriver.findElement(By.linkText("勤怠情報を直接編集する")).click();

			// 勤怠情報直接変更画面と各入力欄・更新ボタンが表示されることを確認する。
			new WebDriverWait(webDriver, Duration.ofSeconds(10))
					.until(ExpectedConditions.urlToBe("http://localhost:8080/lms/attendance/update"));
			visibilityTimeout(By.id("startHour0"), 10);
			assertEquals("勤怠情報変更｜LMS", webDriver.getTitle());
			assertTrue(webDriver.findElement(By.id("startHour0")).isDisplayed());
			assertTrue(webDriver.findElement(By.id("startMinute0")).isDisplayed());
			assertTrue(webDriver.findElement(By.id("endHour0")).isDisplayed());
			assertTrue(webDriver.findElement(By.id("endMinute0")).isDisplayed());
			assertTrue(webDriver.findElement(By.name("attendanceList[0].blankTime")).isDisplayed());
			assertTrue(webDriver.findElement(By.name("attendanceList[0].note")).isDisplayed());
			assertTrue(webDriver.findElement(By.cssSelector("input[value='更新']")).isDisplayed());
		} finally {
			getEvidence(new Object() {
			});
		}
	}

	@Test
	@Order(5)
	@DisplayName("テスト05 すべての研修日程の勤怠情報を正しく更新し勤怠管理画面に遷移")
	void test05() {
		try {
			// 全研修日の出勤・退勤・中抜け時間・備考に正常値を入力する。
			int count = fillAttendance();

			// 更新ボタンを押下する。
			WebElement updateButton = webDriver.findElement(
					By.cssSelector("input[value='更新']"));

			// 更新ボタンを画面中央に移動する。
			((JavascriptExecutor) webDriver).executeScript(
					"arguments[0].scrollIntoView({block:'center'});",
					updateButton);

			// 更新ボタンを押下する。
			new WebDriverWait(webDriver, Duration.ofSeconds(10))
					.until(ExpectedConditions.elementToBeClickable(updateButton))
					.click();
			// 確認ダイアログの文言を確認し、OKを押下する。
			Alert alert = new WebDriverWait(webDriver, Duration.ofSeconds(10))
					.until(ExpectedConditions.alertIsPresent());
			String message = alert.getText();
			alert.accept();
			assertEquals("更新します。よろしいですか？", message);
			closeAttendanceNotice();
			new WebDriverWait(webDriver, Duration.ofSeconds(10))
					.until(ExpectedConditions.stalenessOf(updateButton));

			// 勤怠管理画面に戻り、全研修日の入力内容が反映されたことを確認する。
			visibilityTimeout(By.linkText("勤怠情報を直接編集する"), 10);
			assertEquals("勤怠情報変更｜LMS", webDriver.getTitle());
			assertTrue("エラーメッセージが表示されないこと",
					webDriver.findElements(By.cssSelector(".help-inline.error")).isEmpty());
			List<WebElement> rows = webDriver.findElements(By.cssSelector("table.dataTable tbody tr"));
			assertEquals("全研修日が表示されること", count, rows.size());
			for (WebElement row : rows) {
				List<WebElement> cells = row.findElements(By.tagName("td"));
				assertEquals("09:00", cells.get(2).getText());
				assertEquals("18:00", cells.get(3).getText());
				assertTrue("中抜け時間30分が反映されること",
						cells.get(4).getText().matches("30分|0?0:30|0時間30分"));
				assertEquals("自動テスト", cells.get(6).getText());
			}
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

	/** 全研修日の勤怠入力欄に正常値を設定する。 */
	private int fillAttendance() {
		List<WebElement> rows = webDriver.findElements(By.cssSelector("select[id^='startHour']"));
		int count = rows.size();
		assertTrue("研修日が存在すること", count > 0);
		for (int i = 0; i < count; i++) {
			new Select(webDriver.findElement(By.id("startHour" + i))).selectByValue("9");
			new Select(webDriver.findElement(By.id("startMinute" + i))).selectByValue("0");
			new Select(webDriver.findElement(By.id("endHour" + i))).selectByValue("18");
			new Select(webDriver.findElement(By.id("endMinute" + i))).selectByValue("0");
			new Select(webDriver.findElement(By.name("attendanceList[" + i + "].blankTime"))).selectByValue("30");
			WebElement note = webDriver.findElement(By.name("attendanceList[" + i + "].note"));
			note.clear();
			note.sendKeys("自動テスト");
		}
		return count;
	}

}
