package org.example.vocabtester.vocabtester;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.BufferedWriter;
import java.time.Duration;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.concurrent.TimeUnit;

public class test1 {
    private WebDriver driver;
    private static final String TEST_FILE_PATH = "test.csv";

    @BeforeEach
    public void setup() {
        System.setProperty("webdriver.chrome.driver", "C:\\Users\\zcy\\AppData\\Local\\Google\\Chrome\\Application\\chromedriver.exe");
        ChromeOptions chromeOptions = new ChromeOptions();
        chromeOptions.addArguments("--remote-allow-origins=*");
        driver = new ChromeDriver(chromeOptions);
        driver.get("https://preply.com/en/learn/english/test-your-vocab");
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(10, TimeUnit.SECONDS);

        initializeTestFile();
    }

    //文件初始化
    private void initializeTestFile() {
        try {
            if (!Files.exists(Paths.get(TEST_FILE_PATH))) {
                try (BufferedWriter writer = new BufferedWriter(new FileWriter(TEST_FILE_PATH))) {
                    writer.write("Timestamp,Selected Words,Unselected Words,Vocabulary Estimate\n");
                }
            }
        } catch (IOException e) {
            System.err.println("Error initializing test file: " + e.getMessage());
        }
    }

    //测试
    @Test
    public void testVocabularyTest() throws InterruptedException {
        try {
            Thread.sleep(5000);

            // 收集高频词汇的选中状态
            List<String> commonSelectedWords = new ArrayList<>();
            List<String> commonUnselectedWords = new ArrayList<>();
            //选择复选框并记录单词
            processWordSection(driver, true, commonSelectedWords, commonUnselectedWords);

            //下一步
            Thread.sleep(3000);
            WebElement next = driver.findElement(By.xpath("/html/body/div[1]/div[4]/div/div/div/div[2]/div/div/div/div/div/div/div/div/div/div/div/div/div[2]/div/div/div/div/div/div/div/div[2]/button/span"));
            next.click();

            Thread.sleep(3000);
            // 收集低频词汇的选中状态
            List<String> uncommonSelectedWords = new ArrayList<>();
            List<String> uncommonUnselectedWords = new ArrayList<>();
            processWordSection(driver, false, uncommonSelectedWords, uncommonUnselectedWords);

            //下一步
            Thread.sleep(3000);
            WebElement next1 = driver.findElement(By.xpath("//*[@id=\"__next\"]/div[4]/div/div/div/div[2]/div/div/div/div/div/div/div/div/div/div/div/div/div[2]/div/div/div/div/div/div/div/div[2]/button[2]/span"));
            next1.click();

            //收集词汇量
            WebElement number = driver.findElement(By.xpath("/html/body/div[1]/div[3]/div/div[1]/div/div[1]/div/div/div/div/div/div[1]/div/div/div/div/div/div/div[1]/div/div/div/div/div/div[2]/div/div[1]/div/h3"));
            String vocabText = number.getText();
            System.out.println("获取到的词汇量信息: " + vocabText);

            //解析词汇量
            int vocabEstimate = 0;
            try {
                String[] parts = vocabText.split(" ");
                for (String part : parts) {
                    if (part.matches("\\d+")) {
                        vocabEstimate = Integer.parseInt(part);
                        break;
                    }
                }
            } catch (Exception e) {
                System.err.println("Error parsing vocabulary estimate: " + e.getMessage());
                vocabEstimate = 0;
            }

            // 合并高频和低频的选中/未选中单词
            List<String> allSelectedWords = new ArrayList<>();
            List<String> allUnselectedWords = new ArrayList<>();

            allSelectedWords.addAll(commonSelectedWords);
            allSelectedWords.addAll(uncommonSelectedWords);
            allUnselectedWords.addAll(commonUnselectedWords);
            allUnselectedWords.addAll(uncommonUnselectedWords);

            // 保存单词数据到test.csv
            saveWordsToCsv(allSelectedWords, allUnselectedWords, vocabEstimate);

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            driver.quit();
        }
    }

    //记录单词，并勾选复选框
    private void processWordSection(WebDriver driver, boolean isCommonSection,
                                    List<String> selectedWords, List<String> unselectedWords) {
        //计算复选框的数量
        try {
            List<WebElement> checkboxes = new WebDriverWait(driver, Duration.ofSeconds(30))
                    .until(ExpectedConditions.presenceOfAllElementsLocatedBy(
                            By.cssSelector("div.checkbox__KtCna > input[type='checkbox'][aria-checked='false']")
                    ));

            // 随机选择0到总数的复选框
            Random random = new Random();
            int checkboxesToSelect = random.nextInt(checkboxes.size() + 1); // 0到checkboxes.size()之间的随机数

            // 创建索引列表并打乱顺序
            List<Integer> indices = new ArrayList<>();
            for (int i = 0; i < checkboxes.size(); i++) {
                indices.add(i);
            }
            Collections.shuffle(indices);

            // 选择随机复选框从 indices 列表中获取当前循环对应的索引，再根据这个索引从 checkboxes 列表中获取对应的复选框元素。indices 列表通常是一个随机生成的索引列表。
            for (int i = 0; i < checkboxesToSelect; i++) {
                int index = indices.get(i);
                WebElement checkbox = checkboxes.get(index);
                WebElement parentDiv = checkbox.findElement(By.xpath("ancestor::div[contains(@class, 'checkbox__KtCna')]"));
                WebElement wordElement = parentDiv.findElement(By.xpath("./following-sibling::span[@data-preply-ds-component='Text']"));
                String word = wordElement.getText().trim();//获取单词并去除空白符

                // 选中单词
                ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", checkbox);//滚动勾选
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", checkbox);//点击
                new WebDriverWait(driver, Duration.ofSeconds(10))
                        .until(ExpectedConditions.attributeToBe(checkbox, "aria-checked", "true"));
                selectedWords.add(word);
            }

            // 记录未选中的单词
            for (int i = checkboxesToSelect; i < checkboxes.size(); i++) {
                int index = indices.get(i);
                WebElement checkbox = checkboxes.get(index);
                WebElement parentDiv = checkbox.findElement(By.xpath("ancestor::div[contains(@class, 'checkbox__KtCna')]"));
                WebElement wordElement = parentDiv.findElement(By.xpath("./following-sibling::span[@data-preply-ds-component='Text']"));
                String word = wordElement.getText().trim();
                unselectedWords.add(word);
            }

        } catch (Exception e) {
            System.err.println("Error processing word section: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void saveWordsToCsv(List<String> selectedWords, List<String> unselectedWords, int vocabEstimate) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);

        // 转换为逗号分隔的字符串
        String selectedWordsStr = String.join(", ", selectedWords);
        String unselectedWordsStr = String.join(", ", unselectedWords);

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(TEST_FILE_PATH, true))) {
            writer.write(String.format("%s,\"%s\",\"%s\",%d\n",
                    timestamp, selectedWordsStr, unselectedWordsStr, vocabEstimate));
            System.out.println("Words data saved to test.csv successfully.");
        } catch (IOException e) {
            System.err.println("Error saving words data to test.csv: " + e.getMessage());
        }
    }
}
