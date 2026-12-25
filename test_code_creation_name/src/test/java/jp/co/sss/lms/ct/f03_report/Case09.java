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
 * ケース09
 * @author holy
 */
@TestMethodOrder(OrderAnnotation.class)
@DisplayName("ケース09 受講生 レポート登録 入力チェック")
public class Case09 {

	/** 対象研修日（表示例：2026年12月22日） */
	private static final String TARGET_DATE = "2022年10月2日";
	/** 対象レポート名（実際の画面表示に合わせて設定する） */
	private static final String REPORT_NAME = "週報【デモ】";
	/** 正常値として入力する報告内容 */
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
	@DisplayName("テスト03 上部メニューの「ようこそ○○さん」リンクからユーザー詳細画面に遷移")
	void test03() {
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
	@Order(4)
	@DisplayName("テスト04 該当レポートの「修正する」ボタンを押下しレポート登録画面に遷移")
	void test04() {
		try {
			// 対象研修日・レポート名が一致する提出済み週報を特定する。
			assertFalse("TARGET_DATE を設定してください", TARGET_DATE.isBlank());
			List<WebElement> targetRows = new ArrayList<>();
			for (WebElement row : webDriver.findElements(By.cssSelector("tr"))) {
				if (row.getText().contains(TARGET_DATE) && row.getText().contains(REPORT_NAME)
						&& !row.findElements(By.cssSelector("input[value='修正する']")).isEmpty()) {
					targetRows.add(row);
				}
			}
			assertEquals("対象の提出済み週報が1件であること", 1, targetRows.size());
			// 対象の修正ボタンを取得する。
			WebElement button = targetRows.get(0)
					.findElement(By.cssSelector("input[value='修正する']"));

			// 修正ボタンを画面中央までスクロールする。
			((JavascriptExecutor) webDriver).executeScript(
					"arguments[0].scrollIntoView({block: 'center'});", button);

			// クリック可能になるまで待機して押下する。
			new WebDriverWait(webDriver, Duration.ofSeconds(10))
					.until(ExpectedConditions.elementToBeClickable(button))
					.click();

			// レポート登録画面とテスト対象の入力欄が表示されることを確認する。
			new WebDriverWait(webDriver, Duration.ofSeconds(10))
					.until(ExpectedConditions.urlToBe("http://localhost:8080/lms/report/regist"));
			visibilityTimeout(By.cssSelector("form[action$='/report/complete'] button[type='submit']"), 10);
			assertEquals("レポート登録 | LMS", webDriver.getTitle());
			assertEquals(REPORT_NAME, webDriver.findElement(By.name("reportName")).getAttribute("value"));
			assertTrue(webDriver.findElement(By.cssSelector("form[action$='/report/complete'] button[type='submit']"))
					.isDisplayed());
			visibilityTimeout(By.id("intFieldName_0"), 10);
			assertTrue(webDriver.findElement(By.id("intFieldName_0")).isDisplayed());
			assertTrue(webDriver.findElement(By.id("intFieldValue_0")).isDisplayed());
			assertTrue(webDriver.findElement(getReportField("達成度")).isDisplayed());
			assertTrue(webDriver.findElement(getReportField("所感")).isDisplayed());
			assertTrue(webDriver.findElement(getReportField("一週間の振り返り")).isDisplayed());
		} finally {
			getEvidence(new Object() {
			});
		}
	}

	@Test
	@Order(5)
	@DisplayName("テスト05 報告内容を修正して「提出する」ボタンを押下しエラー表示：学習項目が未入力")
	void test05() {
		try {
			// 他の項目に正常値を設定し、対象項目のみ不正な値に変更する。
			fillReport(REPORT_CONTENT);
			webDriver.findElement(By.id("intFieldName_0")).clear();

			// 不正な内容で提出する。
			WebElement submitButton = webDriver
					.findElement(By.cssSelector("form[action$='/report/complete'] button[type='submit']"));
			((JavascriptExecutor) webDriver).executeScript(
					"arguments[0].scrollIntoView({block:'center'});",
					submitButton);

			new WebDriverWait(webDriver, Duration.ofSeconds(10))
					.until(ExpectedConditions.elementToBeClickable(submitButton))
					.click();
			// 古い登録画面が消えてから、提出結果を確認する。
			new WebDriverWait(webDriver, Duration.ofSeconds(10))
					.until(ExpectedConditions.stalenessOf(submitButton));

			// レポート登録画面が再表示され、対象項目にエラーが表示されることを確認する。
			assertReportError(By.id("intFieldName_0"));
		} finally {
			getEvidence(new Object() {
			});
		}
	}

	@Test
	@Order(6)
	@DisplayName("テスト06 不適切な内容で修正して「提出する」ボタンを押下しエラー表示：理解度が未入力")
	void test06() {
		try {
			// 他の項目に正常値を設定し、対象項目のみ不正な値に変更する。
			fillReport(REPORT_CONTENT);
			new Select(webDriver.findElement(By.id("intFieldValue_0"))).selectByValue("");

			// 不正な内容で提出する。
			WebElement submitButton = webDriver
					.findElement(By.cssSelector("form[action$='/report/complete'] button[type='submit']"));
			((JavascriptExecutor) webDriver).executeScript(
					"arguments[0].scrollIntoView({block:'center'});",
					submitButton);

			new WebDriverWait(webDriver, Duration.ofSeconds(10))
					.until(ExpectedConditions.elementToBeClickable(submitButton))
					.click();
			// 古い登録画面が消えてから、提出結果を確認する。
			new WebDriverWait(webDriver, Duration.ofSeconds(10))
					.until(ExpectedConditions.stalenessOf(submitButton));

			// レポート登録画面が再表示され、対象項目にエラーが表示されることを確認する。
			assertReportError(By.id("intFieldValue_0"));
		} finally {
			getEvidence(new Object() {
			});
		}
	}

	@Test
	@Order(7)
	@DisplayName("テスト07 不適切な内容で修正して「提出する」ボタンを押下しエラー表示：目標の達成度が数値以外")
	void test07() {
		try {
			// 他の項目に正常値を設定し、対象項目のみ不正な値に変更する。
			fillReport(REPORT_CONTENT);
			By target = getReportField("達成度");
			webDriver.findElement(target).clear();
			webDriver.findElement(target).sendKeys("abc");

			// 不正な内容で提出する。
			WebElement submitButton = webDriver
					.findElement(By.cssSelector("form[action$='/report/complete'] button[type='submit']"));
			((JavascriptExecutor) webDriver).executeScript(
					"arguments[0].scrollIntoView({block:'center'});",
					submitButton);

			new WebDriverWait(webDriver, Duration.ofSeconds(10))
					.until(ExpectedConditions.elementToBeClickable(submitButton))
					.click();
			// 古い登録画面が消えてから、提出結果を確認する。
			new WebDriverWait(webDriver, Duration.ofSeconds(10))
					.until(ExpectedConditions.stalenessOf(submitButton));

			// レポート登録画面が再表示され、対象項目にエラーが表示されることを確認する。
			assertReportError(target);
		} finally {
			getEvidence(new Object() {
			});
		}
	}

	@Test
	@Order(8)
	@DisplayName("テスト08 不適切な内容で修正して「提出する」ボタンを押下しエラー表示：目標の達成度が範囲外")
	void test08() {
		try {
			// 他の項目に正常値を設定し、対象項目のみ不正な値に変更する。
			fillReport(REPORT_CONTENT);
			By target = getReportField("達成度");
			String index = webDriver.findElement(target).getAttribute("id").substring("content_".length());
			int max = Integer.parseInt(webDriver.findElement(By.id("rangeTo_" + index)).getAttribute("value"));
			webDriver.findElement(target).clear();
			webDriver.findElement(target).sendKeys(String.valueOf(max + 1));

			// 不正な内容で提出する。
			WebElement submitButton = webDriver
					.findElement(By.cssSelector("form[action$='/report/complete'] button[type='submit']"));
			((JavascriptExecutor) webDriver).executeScript(
					"arguments[0].scrollIntoView({block:'center'});",
					submitButton);

			new WebDriverWait(webDriver, Duration.ofSeconds(10))
					.until(ExpectedConditions.elementToBeClickable(submitButton))
					.click();
			// 古い登録画面が消えてから、提出結果を確認する。
			new WebDriverWait(webDriver, Duration.ofSeconds(10))
					.until(ExpectedConditions.stalenessOf(submitButton));

			// レポート登録画面が再表示され、対象項目にエラーが表示されることを確認する。
			assertReportError(target);
		} finally {
			getEvidence(new Object() {
			});
		}
	}

	@Test
	@Order(9)
	@DisplayName("テスト09 不適切な内容で修正して「提出する」ボタンを押下しエラー表示：目標の達成度・所感が未入力")
	void test09() {
		try {
			// 他の項目に正常値を設定し、対象項目のみ不正な値に変更する。
			fillReport(REPORT_CONTENT);
			By achievement = getReportField("達成度");
			By impression = getReportField("所感");
			webDriver.findElement(achievement).clear();
			webDriver.findElement(impression).clear();

			// 不正な内容で提出する。
			WebElement submitButton = webDriver
					.findElement(By.cssSelector("form[action$='/report/complete'] button[type='submit']"));
			((JavascriptExecutor) webDriver).executeScript(
					"arguments[0].scrollIntoView({block:'center'});",
					submitButton);

			new WebDriverWait(webDriver, Duration.ofSeconds(10))
					.until(ExpectedConditions.elementToBeClickable(submitButton))
					.click();
			// 古い登録画面が消えてから、提出結果を確認する。
			new WebDriverWait(webDriver, Duration.ofSeconds(10))
					.until(ExpectedConditions.stalenessOf(submitButton));

			// レポート登録画面が再表示され、対象項目にエラーが表示されることを確認する。
			assertReportError(achievement);
			assertReportError(impression);
		} finally {
			getEvidence(new Object() {
			});
		}
	}

	@Test
	@Order(10)
	@DisplayName("テスト10 不適切な内容で修正して「提出する」ボタンを押下しエラー表示：所感・一週間の振り返りが2000文字超")
	void test10() {
		try {
			// 他の項目に正常値を設定し、対象項目のみ不正な値に変更する。
			fillReport(REPORT_CONTENT);
			By impression = getReportField("所感");
			By reflection = getReportField("一週間の振り返り");
			webDriver.findElement(impression).clear();
			webDriver.findElement(impression).sendKeys("あ".repeat(2001));
			webDriver.findElement(reflection).clear();
			webDriver.findElement(reflection).sendKeys("あ".repeat(2001));

			// 不正な内容で提出する。
			WebElement submitButton = webDriver
					.findElement(By.cssSelector("form[action$='/report/complete'] button[type='submit']"));
			((JavascriptExecutor) webDriver).executeScript(
					"arguments[0].scrollIntoView({block:'center'});",
					submitButton);

			new WebDriverWait(webDriver, Duration.ofSeconds(10))
					.until(ExpectedConditions.elementToBeClickable(submitButton))
					.click();
			// 古い登録画面が消えてから、提出結果を確認する。
			new WebDriverWait(webDriver, Duration.ofSeconds(10))
					.until(ExpectedConditions.stalenessOf(submitButton));

			// レポート登録画面が再表示され、対象項目にエラーが表示されることを確認する。
			assertReportError(impression);
			assertReportError(reflection);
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

	/** 報告レポートの項目名から該当入力欄のロケータを取得する。 */
	private By getReportField(String fieldName) {
		List<WebElement> fields = webDriver.findElements(By.cssSelector("input[name^='fieldNameArray']"));
		for (int i = 0; i < fields.size(); i++) {
			if (fields.get(i).getAttribute("value").contains(fieldName)) {
				return By.id("content_" + i);
			}
		}
		throw new AssertionError("対象の報告レポート項目がない: " + fieldName);
	}

	/** レポート登録画面が再表示され、指定した入力欄がエラー表示となることを確認する。 */
	private void assertReportError(By target) {
		new WebDriverWait(webDriver, Duration.ofSeconds(10))
				.until(ExpectedConditions.urlToBe("http://localhost:8080/lms/report/complete"));
		visibilityTimeout(target, 10);
		assertEquals("レポート登録 | LMS", webDriver.getTitle());
		assertTrue(webDriver.findElement(By.cssSelector("form[action$='/report/complete'] button[type='submit']"))
				.isDisplayed());
		assertTrue("対象の入力欄がエラー表示となること",
				webDriver.findElement(target).getAttribute("class").contains("errorInput"));
	}

}
