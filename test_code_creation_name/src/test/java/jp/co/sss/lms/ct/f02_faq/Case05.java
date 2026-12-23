package jp.co.sss.lms.ct.f02_faq;

import static jp.co.sss.lms.ct.util.WebDriverUtils.*;
import static org.junit.Assert.*;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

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
 * 結合テスト よくある質問機能
 * ケース05
 * @author holy
 */
@TestMethodOrder(OrderAnnotation.class)
@DisplayName("ケース05 キーワード検索 正常系")
public class Case05 {

	private static final String KEYWORD = "申し込み";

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
			// 初回ログイン済みの受講生の認証情報を実行環境から取得する。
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

	@Test
	@Order(5)
	@DisplayName("テスト05 キーワード検索で該当キーワードを含む検索結果だけ表示")
	void test05() {
		try {
			// 検索前の全質問・回答を取得し、期待する検索結果を算出する。
			List<String> allFaqs = getAllFaqTexts();
			List<String> expected = allFaqs.stream()
					.filter(text -> text.contains(KEYWORD)).sorted().toList();
			assertFalse("キーワードを含むFAQを登録してください", expected.isEmpty());
			assertTrue("キーワードを含まないFAQも登録してください",
					expected.size() < allFaqs.size());

			// キーワードを入力して検索する。
			webDriver.findElement(By.name("keyword")).clear();
			webDriver.findElement(By.name("keyword")).sendKeys(KEYWORD);
			webDriver.findElement(By.cssSelector("input[type='submit'][value='検索']")).click();

			// 検索後、質問または回答にキーワードを含む全件だけが表示されることを確認する。
			visibilityTimeout(By.name("keyword"), 10);
			assertEquals("よくある質問 | LMS", webDriver.getTitle());
			assertEquals(KEYWORD, webDriver.findElement(By.name("keyword")).getDomProperty("value"));
			List<String> actual = getAllFaqTexts().stream().sorted().toList();
			assertEquals(expected, actual);
		} finally {
			getEvidence(new Object() {
			});
		}
	}

	@Test
	@Order(6)
	@DisplayName("テスト06 「クリア」ボタン押下で入力したキーワードを消去")
	void test06() {
		try {
			// キーワード検索後に「クリア」ボタンを押下する。
			assertEquals(KEYWORD, webDriver.findElement(By.name("keyword")).getDomProperty("value"));
			webDriver.findElement(By.cssSelector("input[type='button'][value='クリア']")).click();

			// 入力欄が空になり、同じ画面に留まることを確認する。
			assertEquals("", webDriver.findElement(By.name("keyword")).getDomProperty("value"));
			assertEquals("よくある質問 | LMS", webDriver.getTitle());
		} finally {
			getEvidence(new Object() {
			});
		}
	}

	/** FAQ一覧を全件表示し、検索結果の要素を取得する。 */
	private List<WebElement> getFaqRows() {
		By displayCount = By.cssSelector(".dataTables_length select");
		visibilityTimeout(displayCount, 10);
		new Select(webDriver.findElement(displayCount)).selectByValue("-1");
		return webDriver.findElements(
				By.cssSelector("table.sortabletable tbody dl[id^='question-h']"));
	}

	/** 質問と回答の組み合わせを、非表示の回答文も含めて取得する。 */
	private List<String> getAllFaqTexts() {
		List<String> texts = new ArrayList<>();
		for (WebElement row : getFaqRows()) {
			String question = row.findElement(By.cssSelector("dt span:last-child"))
					.getDomProperty("textContent").strip();
			String answer = row.findElement(By.cssSelector("dd span:last-child"))
					.getDomProperty("textContent").strip();
			texts.add(question + "\n" + answer);
		}
		return texts;
	}

}
