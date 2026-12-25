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
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * 結合テスト レポート機能
 * ケース08
 * @author holy
 */
@TestMethodOrder(OrderAnnotation.class)
@DisplayName("ケース08 受講生 レポート修正(週報) 正常系")
public class Case08 {

	/** 対象研修日（表示例：2026年12月22日） */
	private static final String TARGET_DATE = "2022年10月1日";
	/** 対象レポート名（実際の画面表示に合わせて設定する） */
	private static final String REPORT_NAME = "日報【デモ】";
	/** 修正後の報告内容 */
	private static final String UPDATED_CONTENT = "Selenium結合テスト：修正後の報告内容です。";
	/** 修正対象の提出ID */
	private static String reportId;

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
	@DisplayName("テスト03 提出済の研修日の「詳細」ボタンを押下しセクション詳細画面に遷移")
	void test03() {
		try {
			// 対象研修日・提出状況（または試験有無）が一致する行の「詳細」を押下する。
			assertFalse("TARGET_DATE に対象研修日を設定してください", TARGET_DATE.isBlank());
			List<WebElement> targetRows = new ArrayList<>();
			for (WebElement row : webDriver.findElements(By.cssSelector("tr"))) {
				if (row.getText().contains(TARGET_DATE)
						&& !row.findElements(By.xpath(".//span[normalize-space(.)='提出済み']")).isEmpty()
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
	@DisplayName("テスト04 「確認する」ボタンを押下しレポート登録画面に遷移")
	void test04() {
		try {
			// 提出済み週報を表示する。
			By reportButton = By
					.cssSelector("form[action$='/report/regist'] input[value='提出済み" + REPORT_NAME + "を確認する']");
			visibilityTimeout(reportButton, 10);
			webDriver.findElement(reportButton).click();

			// レポート登録画面の表示と提出済みの内容を確認し、提出IDを取得する。
			new WebDriverWait(webDriver, Duration.ofSeconds(10))
					.until(ExpectedConditions.urlToBe("http://localhost:8080/lms/report/regist"));
			visibilityTimeout(By.cssSelector("form[action$='/report/complete'] button[type='submit']"), 10);
			assertEquals("レポート登録 | LMS", webDriver.getTitle());
			assertEquals(REPORT_NAME, webDriver.findElement(By.name("reportName")).getAttribute("value"));
			assertTrue(webDriver.findElement(By.cssSelector("form[action$='/report/complete'] button[type='submit']"))
					.isDisplayed());
			reportId = webDriver.findElement(By.name("dailyReportSubmitId")).getAttribute("value");
			assertFalse("提出IDが設定されていること", reportId.isBlank());
			List<WebElement> fields = webDriver.findElements(By.cssSelector("textarea[id^='content_']"));
			assertFalse("提出済みの報告内容があること",
					fields.stream().allMatch(field -> field.getAttribute("value").trim().isEmpty()));
		} finally {
			getEvidence(new Object() {
			});
		}
	}

	@Test
	@Order(5)
	@DisplayName("テスト05 報告内容を修正して「提出する」ボタンを押下しセクション詳細画面に遷移")
	void test05() {
		try {
			// 学習理解度と報告内容を修正し、提出する。
			fillReport(UPDATED_CONTENT);
			WebElement submitButton = webDriver
					.findElement(By.cssSelector("form[action$='/report/complete'] button[type='submit']"));
			submitButton.click();
			// 古い登録画面が消えてから、提出結果を確認する。
			new WebDriverWait(webDriver, Duration.ofSeconds(10))
					.until(ExpectedConditions.stalenessOf(submitButton));

			// セクション詳細画面に戻り、同じ提出IDの確認ボタンが表示されることを確認する。
			new WebDriverWait(webDriver, Duration.ofSeconds(10))
					.until(ExpectedConditions.urlContains("http://localhost:8080/lms/section/detail"));
			assertEquals("セクション詳細 | LMS", webDriver.getTitle());
			By submittedButton = By.xpath("//form[input[@name='dailyReportSubmitId' and @value='" + reportId
					+ "']]//input[@value='提出済み" + REPORT_NAME + "を確認する']");
			visibilityTimeout(submittedButton, 10);
			assertTrue(webDriver.findElement(submittedButton).isDisplayed());
		} finally {
			getEvidence(new Object() {
			});
		}
	}

	@Test
	@Order(6)
	@DisplayName("テスト06 上部メニューの「ようこそ○○さん」リンクからユーザー詳細画面に遷移")
	void test06() {
		try {
			// 受講生名のリンクからユーザー詳細画面へ遷移する。
			By userLink = By.cssSelector("a[href$='/user/detail']");
			visibilityTimeout(userLink, 10);
			webDriver.findElement(userLink).click();

			// ユーザー詳細画面のURLと画面タイトルを確認する。
			new WebDriverWait(webDriver, Duration.ofSeconds(10))
					.until(ExpectedConditions.urlToBe("http://localhost:8080/lms/user/detail"));
			assertEquals("ユーザー詳細", webDriver.getTitle());
		} finally {
			getEvidence(new Object() {
			});
		}
	}

	@Test
	@Order(7)
	@DisplayName("テスト07 該当レポートの「詳細」ボタンを押下しレポート詳細画面で修正内容が反映される")
	void test07() {
		try {
			// 修正前と同一の提出IDを持つ週報の詳細を表示する。
			By detailButton = By.xpath(
					"//form[contains(@action,'/report/detail') and input[@name='dailyReportSubmitId' and @value='"
							+ reportId + "']]//input[@value='詳細']");
			visibilityTimeout(detailButton, 10);

			// 詳細ボタンを画面中央までスクロールする。
			WebElement button = webDriver.findElement(detailButton);

			((JavascriptExecutor) webDriver).executeScript(
					"arguments[0].scrollIntoView({block: 'center'});", button);

			// クリック可能になるまで待機して押下する。
			new WebDriverWait(webDriver, Duration.ofSeconds(10))
					.until(ExpectedConditions.elementToBeClickable(detailButton))
					.click();

			// レポート詳細画面に修正後の報告内容が表示されることを確認する。
			new WebDriverWait(webDriver, Duration.ofSeconds(10))
					.until(ExpectedConditions.urlToBe("http://localhost:8080/lms/report/detail"));
			assertEquals("レポート詳細 | LMS", webDriver.getTitle());
			assertTrue("修正後の報告内容が表示されること",
					webDriver.findElement(By.tagName("body")).getText().contains(UPDATED_CONTENT));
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
