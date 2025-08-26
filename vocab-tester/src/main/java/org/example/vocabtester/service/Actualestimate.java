package org.example.vocabtester.service;

import org.example.vocabtester.entity.Word;
import org.example.vocabtester.repository.WordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@Service
public class Actualestimate {

    private final WordRepository wordRepository;
    //private final EstimationService estimationService;
    private final Wordestimate wordestimate;

    @Autowired
    public Actualestimate(WordRepository wordRepository, Wordestimate wordestimate) {
        this.wordRepository = wordRepository;
        this.wordestimate = wordestimate;
    }

    public void estimateVocabularyFromDocument(String fileName) {
        List<String> wordsInDocument = readWordsFromDocument(fileName);
        List<Long> knownCommonIds = new ArrayList<>();
        List<Long> knownUncommonIds = new ArrayList<>();

        // 查询数据库中的所有单词
        List<Word> allWords = wordRepository.findAll();
        for (Word word : allWords) {
            if (wordsInDocument.contains(word.getWord().toLowerCase())) {
                if (word.getIsCommon()) {
                    knownCommonIds.add(word.getId());
                } else {
                    knownUncommonIds.add(word.getId());
                }
            }
        }

        // 调用现有的估算方法
        long vocabularySize = wordestimate.advancedEstimate(knownCommonIds, knownUncommonIds);

        // 打印结果
        System.out.println("Estimated vocabulary size from document " + fileName + ": " + vocabularySize);

        // 计算确信度
        double confidence = calculateConfidence(vocabularySize,fileName);
        DecimalFormat df = new DecimalFormat("#.##");
        System.out.println("Confidence: " + df.format(confidence)+"%");
    }

    private List<String> readWordsFromDocument(String fileName) {
        List<String> words = new ArrayList<>();
        try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream("org/example/vocabtester/data/" + fileName)) {

            if (inputStream == null) {
                System.err.println("File not found: " + fileName);
                return words;
            }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
                String line;
                // 优化正则：匹配单词并处理连字符、缩写
                Pattern pattern = Pattern.compile("\\b[a-zA-Z'-]+\\b");
                //Pattern pattern = Pattern.compile("[a-zA-Z]+");
                while ((line = reader.readLine()) != null) {
                    String[] tokens = line.split("\\s+");
                    for (String token : tokens) {
                        java.util.regex.Matcher matcher = pattern.matcher(token);
                        while (matcher.find()) {
                            // 统一转小写并去除单引号（如 "don't" → "dont"）
                            String word = matcher.group().toLowerCase().replace("'", "");
                            //String word = matcher.group().toLowerCase();
                            words.add(word);
                        }
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return words;
    }

    // 计算确信度的方法
    private double calculateConfidence(long estimatedVocabulary, String fileName) {
        int A=0;
        switch (fileName) {
            case "C.txt":
                A=6000*4;
                break;
            case "F.txt":
                A=4500*4;
                break;
            case "K.txt":
                A=2500*4;
                break;
            case "P.txt":
                A=3500*4;
                break;
        }
        double con=(1 - Math.abs(A - estimatedVocabulary) / (double) Math.max(A, estimatedVocabulary))*100;

        return con;
    }

}
