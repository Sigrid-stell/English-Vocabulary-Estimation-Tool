package org.example.vocabtester.test;

import org.example.vocabtester.entity.Word;
import org.example.vocabtester.repository.WordRepository;
import org.example.vocabtester.service.Wordestimate;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartUtils;
import org.jfree.chart.JFreeChart;
import org.jfree.data.category.DefaultCategoryDataset;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

public class test1 {
    private final WordRepository wordRepository;
    private final Wordestimate wordestimate;

    public test1(WordRepository wordRepository, Wordestimate wordestimate) {
        this.wordRepository = wordRepository;
        this.wordestimate = wordestimate;
    }

    public void processVocabularyData() {
        String inputFilePath = "D:\\user\\project\\vocab-tester(1)\\vocab-tester\\vocab-tester\\test1.csv";
        String outputFilePath = "vocabulary_stats.csv";
        String chartImagePath = "vocabulary_stats_chart.png";

        try {
            // 读取所有单词，最多300个
            List<String> allWords = readAllWords(inputFilePath).stream()
                    .limit(300)
                    .collect(Collectors.toList());
            if (allWords.isEmpty()) {
                System.out.println("输入文件为空或没有有效单词");
                return;
            }

            // 准备不同比例的测试
            int[] percentages = {10, 20, 30, 40, 50, 60, 70, 80, 90};
            int minTestRuns = 3; // 每个比例至少测试3次
            Map<Integer, List<Pair<String, Double>>> estimatedVocabularyByPercentage = new HashMap<>(); // 使用Pair来存储单词列表和估算词汇量

            // 对每个比例运行测试
            for (int percentage : percentages) {
                List<Pair<String, Double>> estimatedVocabularies = new ArrayList<>();
                int testRuns = Math.max(minTestRuns, calculateOptimalTestRuns(allWords.size(), percentage));//运行次数为3

                for (int i = 0; i < testRuns; i++) {
                    // 随机选择单词
                    List<String> testWords = selectRandomWords(allWords, percentage);
                    String testWordsStr = String.join(";", testWords); // 将单词列表转换为字符串

                    // 获取单词ID列表
                    List<Long> allKnownWordIds = getWordIdsFromWords(testWords);

                    // 如果没有找到任何单词ID，跳过这次测试
                    if (allKnownWordIds.isEmpty()) {
                        System.out.println("警告: 这一组测试单词中没有找到任何有效的单词ID，跳过处理");
                        continue;
                    }

                    // 分类高频和低频单词
                    List<Long> highFreqKnownIds = new ArrayList<>();
                    List<Long> lowFreqKnownIds = new ArrayList<>();

                    List<Word> allHighFreqWords = wordRepository.findByDifficultyLevelBetween(0.2, 0.4);
                    for (Long id : allKnownWordIds) {
                        boolean isHighFreq = allHighFreqWords.stream()
                                .anyMatch(word -> word.getId().equals(id));
                        if (isHighFreq) {
                            highFreqKnownIds.add(id);
                        } else {
                            lowFreqKnownIds.add(id);
                        }
                    }

                    // 估算词汇量
                    long estimatedVocabulary = wordestimate.advancedEstimate(highFreqKnownIds, lowFreqKnownIds);
                    estimatedVocabularies.add(new Pair<>(testWordsStr, (double) estimatedVocabulary));
                }

                estimatedVocabularyByPercentage.put(percentage, estimatedVocabularies);
            }

            // 写入CSV文件
            writeToCSV(outputFilePath, percentages, estimatedVocabularyByPercentage);

            // 生成图表
            generateChart(chartImagePath, percentages, estimatedVocabularyByPercentage);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void writeToCSV(String filePath, int[] percentages, Map<Integer, List<Pair<String, Double>>> estimatedVocabularyByPercentage) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            // 写入表头
            writer.write("Percentage,KnownWords,EstimatedVocabulary");
            writer.newLine();

            // 写入数据
            for (int percentage : percentages) {
                List<Pair<String, Double>> estimatedVocabularies = estimatedVocabularyByPercentage.get(percentage);
                for (Pair<String, Double> pair : estimatedVocabularies) {
                    writer.write(String.format("%d,\"%s\",%.2f", percentage, pair.getFirst(), pair.getSecond()));
                    writer.newLine();
                }
            }
        }
    }

    private void generateChart(String chartImagePath, int[] percentages, Map<Integer, List<Pair<String, Double>>> estimatedVocabularyByPercentage) throws IOException {
        // 创建一个默认的类别数据集，用于存储图表的数据
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        //遍历
        for (int percentage : percentages) {
            // 根据当前百分比从映射中获取对应的词汇对列表
            List<Pair<String, Double>> estimatedVocabularies = estimatedVocabularyByPercentage.get(percentage);
            // 计算该百分比下所有词汇对中估计词汇量的总和
            double sum = estimatedVocabularies.stream()
                    .mapToDouble(Pair::getSecond)
                    .sum();

            // 将词汇对列表转换为流，并提取每个词汇对的第二个元素（即估计词汇量）
            double average = sum / estimatedVocabularies.size();
            //将平均词汇量添加到数据集中
            dataset.addValue(average, "Estimated Vocabulary", String.valueOf(percentage) + "%");
        }

        JFreeChart chart = ChartFactory.createBarChart(
                "Vocabulary Estimation by Percentage",//标题
                "Percentage",//x轴
                "Estimated Vocabulary",//y轴
                dataset//数据集
        );

        ChartUtils.saveChartAsPNG(new File(chartImagePath), chart, 800, 600);
    }

    //查看单词
    private List<String> readAllWords(String filePath) throws IOException {
        return Files.readAllLines(Paths.get(filePath));
    }

    //选择随机单词
    private List<String> selectRandomWords(List<String> allWords, int percentage) {
        int testSize = (int) (allWords.size() * percentage / 100.0);
        Collections.shuffle(allWords);
        return allWords.subList(0, Math.min(testSize, allWords.size()));
    }

    //获取单词的id
    private List<Long> getWordIdsFromWords(List<String> words) {
        List<Long> wordIds = new ArrayList<>();
        for (String word : words) {
            List<Word> foundWords = wordRepository.findByWord(word.trim());
            if (foundWords != null && !foundWords.isEmpty()) {
                wordIds.add(foundWords.get(0).getId());
                if (foundWords.size() > 1) {
                    System.err.println("警告: 单词 '" + word + "' 有多个匹配项，使用第一个ID: " + foundWords.get(0).getId());
                }
            }
        }
        return wordIds;
    }

    private int calculateOptimalTestRuns(int totalWords, int percentage) {
        // 模拟计算最优测试次数的方法
        return 100; // 简化处理，实际应用中可能需要更复杂的逻辑
    }

    // 辅助类，用于存储单词列表和估算词汇量
    private static class Pair<T, U> {
        private final T first;
        private final U second;

        public Pair(T first, U second) {
            this.first = first;
            this.second = second;
        }

        public T getFirst() {
            return first;
        }

        public U getSecond() {
            return second;
        }
    }
}