package jp.co.sss.lms.ct.f03_report;

import static jp.co.sss.lms.ct.util.WebDriverUtils.*;
import static org.junit.Assert.*;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * 結合テスト レポート機能
 * ケース07
 * @author holy
 */
@TestMethodOrder(OrderAnnotation.class)
@DisplayName("ケース07 受講生 レポート新規登録(日報) 正常系")
public class Case07 {

	/** 対象研修日（表示例：2026年12月22日） */
	private static final String TARGET_DATE = "2022年10月5日";
	/** 対象レポート名（実際の画面表示に合わせて設定する） */
	private static final String REPORT_NAME = "日報【デモ】";
	/** 報告レポートのテスト用文章 */
	private static final String REPORT_CONTENT = "Selenium結合テスト：学習内容を確認しました。";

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
	@DisplayName("テスト03 未提出の研修日の「詳細」ボタンを押下しセクション詳細画面に遷移")
	void test03() {
		try {
			// 対象研修日・提出状況（または試験有無）が一致する行の「詳細」を押下する。
			assertFalse("TARGET_DATE に対象研修日を設定してください", TARGET_DATE.isBlank());
			List<WebElement> targetRows = new ArrayList<>();
			for (WebElement row : webDriver.findElements(By.cssSelector("tr"))) {
				if (row.getText().contains(TARGET_DATE)
						&& !row.findElements(By.xpath(".//span[normalize-space(.)='未提出']")).isEmpty()
						&& !row.findElements(By.cssSelector("form[action$='/section/detail'] input[value='詳細']"))
								.isEmpty()) {
					targetRows.add(row);
				}
			}
			assertEquals("対象の研修日が1件であること", 1, targetRows.size());
			targetRows.get(0).findElement(By.cssSelector("form[action$='/section/detail'] input[value='詳細']")).click();

			// セクション詳細画面に遷移したことを確認する。
			new WebDriverWait(webDriver, Duration.ofSeconds(10))
					.until(ExpectedConditions.urlToBe("http://localhost:8080/lms/section/detail"));
			assertEquals("セクション詳細 | LMS", webDriver.getTitle());
		} finally {
			getEvidence(new Object() {
			});
		}
	}

	@Test
	@Order(4)
	@DisplayName("テスト04 「提出する」ボタンを押下しレポート登録画面に遷移")
	void test04() {
		try {
			// 対象の日報を提出するため、レポート登録画面を開く。
			By reportButton = By.cssSelector("form[action$='/report/regist'] input[value='" + REPORT_NAME + "を提出する']");
			visibilityTimeout(reportButton, 10);
			webDriver.findElement(reportButton).click();

			// レポート登録画面のURL・タイトル・対象の日報名・提出ボタンを確認する。
			new WebDriverWait(webDriver, Duration.ofSeconds(10))
					.until(ExpectedConditions.urlToBe("http://localhost:8080/lms/report/regist"));
			visibilityTimeout(By.cssSelector("form[action$='/report/complete'] button[type='submit']"), 10);
			assertEquals("レポート登録 | LMS", webDriver.getTitle());
			assertEquals(REPORT_NAME, webDriver.findElement(By.name("reportName")).getAttribute("value"));
			assertTrue(webDriver.findElement(By.cssSelector("form[action$='/report/complete'] button[type='submit']"))
					.isDisplayed());
		} finally {
			getEvidence(new Object() {
			});
		}
	}

	@Test
	@Order(5)
	@DisplayName("テスト05 報告内容を入力して「提出する」ボタンを押下し確認ボタン名が更新される")
	void test05() {
		try {
			// 学習理解度と報告内容に正常値を入力し、提出する。
			fillReport(REPORT_CONTENT);
			WebElement submitButton = webDriver
					.findElement(By.cssSelector("form[action$='/report/complete'] button[type='submit']"));
			submitButton.click();
			// 古い登録画面が消えてから、提出結果を確認する。
			new WebDriverWait(webDriver, Duration.ofSeconds(10))
					.until(ExpectedConditions.stalenessOf(submitButton));

			// セクション詳細画面に戻り、提出済み日報の確認ボタンが表示されることを確認する。
			new WebDriverWait(webDriver, Duration.ofSeconds(10))
					.until(ExpectedConditions.urlContains("http://localhost:8080/lms/section/detail"));
			assertEquals("セクション詳細 | LMS", webDriver.getTitle());
			By submittedButton = By.cssSelector("input[value='提出済み" + REPORT_NAME + "を確認する']");
			visibilityTimeout(submittedButton, 10);
			assertTrue(webDriver.findElement(submittedButton).isDisplayed());
			assertTrue(webDriver.findElements(By.cssSelector("input[value='" + REPORT_NAME + "を提出する']")).isEmpty());
		} finally {
			getEvidence(new Object() {
			});
		}
	}

	/** 学習理解度と報告レポートに正常値を入力する。 */
	private void fillReport(String content) {
		List<WebElement> names = webDriver.findElements(By.cssSelector("input[id^='intFieldName_']"));
		for (int i = 0; i < names.size(); i++) {
			names.get(i).clear();
			names.get(i).sendKeys("Javaの基礎");
			new Select(webDriver.findElement(By.id("intFieldValue_" + i))).selectByValue("1");
		}
		List<WebElement> fields = webDriver.findElements(By.cssSelector("textarea[id^='content_']"));
		assertFalse("報告レポート欄が存在すること", fields.isEmpty());
		// 数値入力欄には設定下限値、文章入力欄にはテスト用文章を入力する。
		for (WebElement field : fields) {
			String index = field.getAttribute("id").substring("content_".length());
			String inputType = webDriver.findElement(By.id("type_" + index)).getAttribute("value");
			String inputValue = "0".equals(inputType)
					? webDriver.findElement(By.id("rangeFrom_" + index)).getAttribute("value")
					: content;
			field.clear();
			field.sendKeys(inputValue);
		}
	}

}
