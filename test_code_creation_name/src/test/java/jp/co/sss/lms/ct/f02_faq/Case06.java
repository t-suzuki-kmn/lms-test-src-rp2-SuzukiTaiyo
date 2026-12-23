package jp.co.sss.lms.ct.f02_faq;

import static jp.co.sss.lms.ct.util.WebDriverUtils.*;
import static org.junit.Assert.*;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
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
 * ケース06
 * @author holy
 */
@TestMethodOrder(OrderAnnotation.class)
@DisplayName("ケース06 カテゴリ検索 正常系")
public class Case06 {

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

	@Test
	@Order(5)
	@DisplayName("テスト05 カテゴリ検索で該当カテゴリの検索結果だけ表示")
	void test05() {
		// 実際のカテゴリ名と、そのカテゴリに登録されている全質問文を設定する。
		// LinkedHashMapを使用して、記載した順番で検索する。
		Map<String, List<String>> expectedByCategory = new LinkedHashMap<>();
		expectedByCategory.put("【研修関係】", List.of("研修の申し込みはどのようにすれば良いですか？",
				"キャンセル料・途中退校について"));
		expectedByCategory.put("【遠隔研修】", List.of());
		expectedByCategory.put("【人材開発支援助成金】", List.of("助成金書類の作成方法が分かりません",
				"事業所が変わった場合、何かしら手続きをする必要がありますか？",
				"セルフ・キャリアドック制度とは何か"));

		assertEquals("異なる3つのカテゴリ名を設定してください", 3, expectedByCategory.size());

		int categoryNo = 0;
		for (Map.Entry<String, List<String>> entry : expectedByCategory.entrySet()) {
			categoryNo++;
			String categoryName = entry.getKey();
			List<String> expectedQuestions = entry.getValue();

			try {
				// 検索ごとにFAQの全件表示へ戻し、前回の絞り込みを解除する。
				goTo("http://localhost:8080/lms/faq");
				visibilityTimeout(By.name("keyword"), 10);

				List<String> allQuestions = getAllQuestions();
				assertTrue("全件表示に期待する質問が存在すること：" + categoryName,
						allQuestions.containsAll(expectedQuestions));
				assertTrue("別カテゴリの質問も登録してください：" + categoryName,
						allQuestions.size() > expectedQuestions.size());
				if (categoryNo == expectedByCategory.size()) {
					assertFalse("最後のカテゴリにはテスト06で使用する質問を登録してください",
							expectedQuestions.isEmpty());
				}

				// 対象カテゴリのリンクをクリックする。
				By categoryLink = By.linkText(categoryName);
				visibilityTimeout(categoryLink, 10);
				WebElement link = webDriver.findElement(categoryLink);
				String categoryUrl = link.getAttribute("href");
				assertTrue("カテゴリ検索リンクであること：" + categoryName,
						categoryUrl != null && categoryUrl.contains("frequentlyAskedQuestionCategoryId="));
				link.click();

				// 対象カテゴリの質問だけが過不足なく表示されることを確認する。
				new WebDriverWait(webDriver, Duration.ofSeconds(10))
						.until(ExpectedConditions.urlToBe(categoryUrl));
				assertEquals("よくある質問 | LMS", webDriver.getTitle());
				List<String> expected = expectedQuestions.stream().sorted().toList();
				List<String> actual = getAllQuestions().stream().sorted().toList();
				assertEquals("カテゴリ検索結果：" + categoryName, expected, actual);
			} finally {
				// カテゴリごとに異なるファイル名でエビデンスを保存する。
				getEvidence(new Object() {
				}, String.format("category%02d", categoryNo));
			}
		}
		// 最後のカテゴリ検索結果を表示したままテスト06へ進む。
	}

	@Test
	@Order(6)
	@DisplayName("テスト06 検索結果の質問をクリックしその回答を表示")
	void test06() {
		try {
			// カテゴリ検索結果の先頭の質問と、その質問の回答要素を取得する。
			List<WebElement> questions = webDriver.findElements(
					By.cssSelector("table.sortabletable tbody dl[id^='question-h']"));
			assertFalse("検索結果が存在すること", questions.isEmpty());
			WebElement question = questions.get(0);
			WebElement answer = question.findElement(By.cssSelector("dd[id^='answer-h']"));
			String expectedAnswer = answer.findElement(By.cssSelector("span:last-child"))
					.getDomProperty("textContent").strip();
			assertFalse("回答文が設定されていること", expectedAnswer.isEmpty());
			assertFalse("クリックする前は回答が非表示であること", answer.isDisplayed());

			// 質問をクリックすると、対応する回答が表示されることを確認する。
			question.findElement(By.cssSelector("dt")).click();
			new WebDriverWait(webDriver, Duration.ofSeconds(10))
					.until(ExpectedConditions.visibilityOf(answer));
			assertTrue(answer.isDisplayed());
			assertEquals(expectedAnswer.replaceAll("\\s+", " "),
					answer.findElement(By.cssSelector("span:last-child"))
							.getText().strip().replaceAll("\\s+", " "));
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

	/** 検索結果の全質問文を取得する。 */
	private List<String> getAllQuestions() {
		List<String> questions = new ArrayList<>();
		for (WebElement row : getFaqRows()) {
			questions.add(row.findElement(By.cssSelector("dt span:last-child"))
					.getDomProperty("textContent").strip());
		}
		return questions;
	}

}
