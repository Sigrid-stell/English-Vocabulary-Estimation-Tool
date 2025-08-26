package org.example.vocabtester.test;

import org.example.vocabtester.entity.Word;
import org.example.vocabtester.repository.WordRepository;
import org.example.vocabtester.service.Wordestimate;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class test {
    private final WordRepository wordRepository;
    private final Wordestimate wordestimate;

    public test(WordRepository wordRepository, Wordestimate wordestimate) {
        this.wordRepository = wordRepository;
        this.wordestimate = wordestimate;
    }
//处理
    public void processVocabularyData() {
        //输入输出文件路径
        String inputFilePath = "E:\\文档\\课设\\vocab-tester(1)\\vocab-tester\\vocab-tester\\test.csv";
        String outputFilePath = "results.csv";

        try (BufferedReader reader = new BufferedReader(new FileReader(inputFilePath));//读
             BufferedWriter writer = new BufferedWriter(new FileWriter(outputFilePath, true))) {//追加写入

            boolean fileExists = Files.exists(Paths.get(outputFilePath));//判断文件是否存在
            boolean isFileEmpty = fileExists && Files.size(Paths.get(outputFilePath)) == 0;//判断文件是否为空

            //写入表头， 文件存在或文件为空
            if (!fileExists || isFileEmpty) {
                writer.write("Timestamp,KnownWords,KnownCount,EstimatedVocabulary,OriginalEstimate,AbsoluteDifference,PercentageDifference\n");
            }

            //读取文件
            String header = reader.readLine();
            if (header == null) {
                System.out.println("输入文件为空");
                return;
            }

            System.out.println("文件头: " + header);

            //对读取数据进行处理
            String line;
            int lineCount = 0;
            while ((line = reader.readLine()) != null) {
                lineCount++;
                try {
                    System.out.println("正在处理第 " + lineCount + " 行: " + line);

                    String[] columns = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)", -1);//匹配，读取双引号内的文字

                    if (columns.length < 4) {
                        System.out.println("跳过不完整的行: " + line);
                        continue;
                    }

                    String timestamp = unquote(columns[0]);//读取时间
                    String knownWordsStr = unquote(columns[1]);//读取知道的单词

                    String originalEstimateStr = unquote(columns[3]);//读取词汇量

                    List<String> knownWords = parseWordList(knownWordsStr);//拆分认识的单词为单词序列


                    long originalEstimate = Long.parseLong(originalEstimateStr);//统计总单词数

                    List<Long> allKnownWordIds = getWordIdsFromWords(knownWords);//获取单词的id

                    // 如果没有找到任何单词ID，跳过这一行的处理
                    if (allKnownWordIds.isEmpty()) {
                        System.out.println("警告: 这一行中没有找到任何有效的单词ID，跳过处理");
                        continue;
                    }
                    //定义高频和低频的认识单词列表
                    List<Long> highFreqKnownIds = new ArrayList<>();
                    List<Long> lowFreqKnownIds = new ArrayList<>();

                    //高频区分为难度等级为0.2-0.4
                    List<Word> allHighFreqWords = wordRepository.findByDifficultyLevelBetween(0.2, 0.4);
                    //遍历
                    for (Long id : allKnownWordIds) {
                        boolean isHighFreq = allHighFreqWords.stream()
                                .anyMatch(word -> word.getId().equals(id));//判断单词id和循环的id是否有相同的

                        if (isHighFreq) {
                            highFreqKnownIds.add(id);//判断为高频
                        } else {
                            lowFreqKnownIds.add(id);//不是高频
                        }
                    }

                    //计算词汇量
                    long estimatedVocab = wordestimate.advancedEstimate(highFreqKnownIds, lowFreqKnownIds);
                    long knownWordCount = allKnownWordIds.size(); // 使用找到的ID数量而不是原始单词数量

                    //计算差值
                    long absoluteDifference = Math.abs(originalEstimate - estimatedVocab);
                    //计算百分比
                    double percentageDifference = estimatedVocab != 0 ?
                            (double) absoluteDifference / estimatedVocab * 100 : 0;

                    // 只写入那些有有效单词ID的单词
                    List<String> validKnownWords = filterValidWords(knownWords, allKnownWordIds);

                    //写入文件
                    writer.write(String.format("%s,\"%s\",%d,%d,%d,%d,%.2f%%\n",
                            timestamp,
                            String.join(";", validKnownWords),//将认识的单词用；分隔，连在一起
                            knownWordCount,
                            estimatedVocab,
                            originalEstimate,
                            absoluteDifference,
                            percentageDifference));

                    System.out.println("处理完成一行: " + timestamp);
                    System.out.println("已知单词: " + knownWordCount + " 个");
                    System.out.println("估算词汇量: " + estimatedVocab);
                    System.out.println("原始估算值: " + originalEstimate);
                    System.out.println("绝对差值: " + absoluteDifference);
                    System.out.println("百分比差值: " + percentageDifference + "%");
                    System.out.println("------------------------");

                } catch (Exception e) {
                    System.err.println("处理行时出错: " + line);
                    e.printStackTrace();
                }
            }

            System.out.println("处理完成，所有结果已追加写入: " + outputFilePath);

        } catch (IOException e) {
            System.err.println("处理文件时出错: " + e.getMessage());
            e.printStackTrace();
        }
    }

    //拆分
    private String unquote(String input) {
        if (input == null || input.length() < 2) {//输入的列数小于2
            return input;
        }
        if (input.startsWith("\"") && input.endsWith("\"")) {//去除双引号
            return input.substring(1, input.length() - 1);
        }
        return input;
    }
//拆分
    private List<String> parseWordList(String wordListStr) {
        if (wordListStr == null || wordListStr.isEmpty()) {
            return new ArrayList<>();
        }

        // 移除方括号和引号
        String cleaned = wordListStr
                .replace("[", "")
                .replace("]", "")
                .replace("\"", "");

        // 按逗号分割，但保留引号内的内容
        return Arrays.asList(cleaned.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)", -1));
    }

    //获取单词id
    private List<Long> getWordIdsFromWords(List<String> words) {
        List<Long> wordIds = new ArrayList<>();
        for (String word : words) {
            // 处理可能返回多个结果的情况
            List<Word> foundWords = wordRepository.findByWord(word.trim());
            if (foundWords != null && !foundWords.isEmpty()) {
                // 取第一个找到的单词
                wordIds.add(foundWords.get(0).getId());

                if (foundWords.size() > 1) {
                    System.err.println("警告: 单词 '" + word + "' 有多个匹配项，使用第一个ID: " + foundWords.get(0).getId());
                }
            }
            // 如果找不到单词，则跳过，不添加到wordIds中
        }
        return wordIds;
    }


    private List<String> filterValidWords(List<String> allWords, List<Long> validWordIds) {
        List<String> validWords = new ArrayList<>();

        // 获取所有单词和ID的映射
        List<Word> allWordsWithIds = new ArrayList<>();//初始化列表
        for (String word : allWords) {//遍历
            List<Word> foundWords = wordRepository.findByWord(word.trim());//查找单词（去除前后的空白）
            if (foundWords != null && !foundWords.isEmpty()) {//检查查询结果
                allWordsWithIds.add(foundWords.get(0)); // 取第一个匹配项
            }
        }

        // 现在根据validWordIds过滤出有效的单词
        for (Word wordWithId : allWordsWithIds) {
            if (validWordIds.contains(wordWithId.getId())) {
                validWords.add(wordWithId.getWord());
            }
        }

        return validWords;
    }
}