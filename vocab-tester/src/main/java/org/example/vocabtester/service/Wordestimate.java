
package org.example.vocabtester.service;
import org.example.vocabtester.entity.Word;
import org.example.vocabtester.repository.WordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class Wordestimate {
    private final WordRepository wordRepository;

    // 难度分档阈值
    private static final double BAND1_THRESHOLD = 0.3;
    private static final double BAND2_THRESHOLD = 0.45;
    private static final double BAND3_THRESHOLD = 0.6;
    private static final double BAND4_THRESHOLD = 0.75;

    // 数据库中各难度等级词汇量
    private static final Map<Double, Long> DIFFICULTY_LEVEL_COUNTS = Map.of(
            0.2, 1000L, 0.4, 2000L, 0.5, 7000L,
            0.6, 20000L, 0.7, 50000L, 0.8, 50000L, 0.9, 15000L
    );

    // 频段总词汇量
    private static final long[] BAND_TOTALS = {
            DIFFICULTY_LEVEL_COUNTS.get(0.2), // 频段0: 0.2
            DIFFICULTY_LEVEL_COUNTS.get(0.4), // 频段1: 0.4
            DIFFICULTY_LEVEL_COUNTS.get(0.5) + DIFFICULTY_LEVEL_COUNTS.get(0.6), // 频段2: 0.5-0.6
            DIFFICULTY_LEVEL_COUNTS.get(0.7), // 频段3: 0.7
            DIFFICULTY_LEVEL_COUNTS.get(0.8) + DIFFICULTY_LEVEL_COUNTS.get(0.9)  // 频段4: 0.8-0.9
    };

    @Autowired
    public Wordestimate(WordRepository wordRepository) {
        this.wordRepository = wordRepository;
    }

    public long advancedEstimate(List<Long> knownCommonIds, List<Long> knownUncommonIds) {
        // 合并所有已知单词ID
        List<Long> allKnownIds = Stream.concat(knownCommonIds.stream(), knownUncommonIds.stream())
                .collect(Collectors.toList());

        // 获取所有已知单词实体
        List<Word> knownWords = wordRepository.findAllById(allKnownIds);

        // 计算总勾选单词数
        int totalKnown = allKnownIds.size();

        // 小样本时使用保守估计
        if (totalKnown < 5) {
            return conservativeEstimate(knownCommonIds, knownUncommonIds, totalKnown);
        }

        // 计算各频段认知比例
        double[] bandRatios = calculateBandRatios(knownCommonIds, knownUncommonIds);

        // 计算基础估算值
        double baseEstimate = calculateBaseEstimate(bandRatios);

        // 计算词汇深度因子
        double depthFactor = calculateDepthFactor(knownWords, totalKnown);

        // 最终结果计算
        double finalEstimate = baseEstimate * depthFactor;

        // 应用对数增长曲线（仅当词汇量超过1万时）
        if (finalEstimate > 10000) {
            // 使用更平缓的对数增长
            finalEstimate = 10000 + 4000 * Math.log(finalEstimate / 10000.0 + 1);
        }

        return Math.round(finalEstimate);
    }

    // 小样本保守估计（认识单词少于5个）
    private long conservativeEstimate(List<Long> knownCommonIds, List<Long> knownUncommonIds, int totalKnown) {
        // 基本值：每个认识的简单词+55，每个认识的难词+220
        long baseValue = knownCommonIds.size() * 55 + knownUncommonIds.size() * 220;

        // 如果认识单词但数量很少，给予基础词汇量
        if (totalKnown > 0) {
            return Math.max(350, baseValue);  // 适当提高基础值
        }

        return 0; // 完全不认识任何单词
    }

    private double[] calculateBandRatios(List<Long> knownCommonIds, List<Long> knownUncommonIds) {
        // 统计已知单词在各频段的数量
        long[] knownCounts = new long[5];
        List<Word> knownWords = wordRepository.findAllById(
                Stream.concat(knownCommonIds.stream(), knownUncommonIds.stream())
                        .collect(Collectors.toList())
        );

        for (Word word : knownWords) {
            double level = word.getDifficultyLevel();
            if (level < BAND1_THRESHOLD) knownCounts[0]++;
            else if (level < BAND2_THRESHOLD) knownCounts[1]++;
            else if (level < BAND3_THRESHOLD) knownCounts[2]++;
            else if (level < BAND4_THRESHOLD) knownCounts[3]++;
            else knownCounts[4]++;
        }

        // 计算认知比例（强平滑避免零值）
        double[] ratios = new double[5];
        for (int i = 0; i < 5; i++) {
            // 调整平滑参数：分子+1，分母+5
            ratios[i] = (knownCounts[i] + 1.0) / (BAND_TOTALS[i] / 800.0 + 5.0);
        }

        return ratios;
    }

    private double calculateBaseEstimate(double[] bandRatios) {
        double estimate = 0;
        for (int i = 0; i < 5; i++) {
            // 微调权重系数
            double weight = 1.0;
            if (i == 0) weight = 0.12;   // 超高频词
            if (i == 1) weight = 0.22;   // 高频词
            if (i == 2) weight = 0.48;   // 中频词
            if (i == 3) weight = 0.85;   // 低频词
            if (i == 4) weight = 1.25;   // 超低频词

            estimate += BAND_TOTALS[i] * bandRatios[i] * weight;
        }
        return estimate;
    }

    private double calculateDepthFactor(List<Word> knownWords, int totalKnown) {
        if (knownWords.isEmpty()) return 1.0;

        // 计算平均难度
        double avgDifficulty = knownWords.stream()
                .mapToDouble(Word::getDifficultyLevel)
                .average()
                .orElse(0.3);

        // 调整深度因子范围：0.92（简单）到1.35（困难）
        return 0.92 + avgDifficulty * 0.43;
    }
}


/*package org.example.vocabtester.service;
import org.example.vocabtester.entity.Word;
import org.example.vocabtester.repository.WordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class Wordestimate {
    private final WordRepository wordRepository;

    // 优化后的难度分档阈值
    private static final double BAND1_THRESHOLD = 0.3;
    private static final double BAND2_THRESHOLD = 0.45;
    private static final double BAND3_THRESHOLD = 0.6;
    private static final double BAND4_THRESHOLD = 0.75;

    // 数据库中各难度等级词汇量
    private static final Map<Double, Long> DIFFICULTY_LEVEL_COUNTS = Map.of(
            0.2, 1000L, 0.4, 2000L, 0.5, 7000L,
            0.6, 40000L, 0.7, 50000L, 0.8, 60000L, 0.9, 15000L
    );

    // 频段总词汇量
    private static final long[] BAND_TOTALS = {
            DIFFICULTY_LEVEL_COUNTS.get(0.2), // 频段0: 0.2
            DIFFICULTY_LEVEL_COUNTS.get(0.4), // 频段1: 0.4
            DIFFICULTY_LEVEL_COUNTS.get(0.5) + DIFFICULTY_LEVEL_COUNTS.get(0.6), // 频段2: 0.5-0.6
            DIFFICULTY_LEVEL_COUNTS.get(0.7), // 频段3: 0.7
            DIFFICULTY_LEVEL_COUNTS.get(0.8) + DIFFICULTY_LEVEL_COUNTS.get(0.9)  // 频段4: 0.8-0.9
    };

    @Autowired
    public Wordestimate(WordRepository wordRepository) {
        this.wordRepository = wordRepository;
    }

    public long advancedEstimate(List<Long> knownCommonIds, List<Long> knownUncommonIds) {
        // 合并所有已知单词ID
        List<Long> allKnownIds = Stream.concat(knownCommonIds.stream(), knownUncommonIds.stream())
                .collect(Collectors.toList());

        // 获取所有已知单词实体
        List<Word> knownWords = wordRepository.findAllById(allKnownIds);

        // 计算总勾选单词数
        int totalKnown = allKnownIds.size();

        // 小样本时使用保守估计
        if (totalKnown < 5) {
            return conservativeEstimate(knownCommonIds, knownUncommonIds, totalKnown);
        }

        // 计算各频段认知比例
        double[] bandRatios = calculateBandRatios(knownCommonIds, knownUncommonIds);

        // 计算基础估算值
        double baseEstimate = calculateBaseEstimate(bandRatios);

        // 计算词汇深度因子
        double depthFactor = calculateDepthFactor(knownWords, totalKnown);

        // 最终结果计算
        double finalEstimate = baseEstimate * depthFactor;

        // 应用对数增长曲线（仅当词汇量超过1万时）
        if (finalEstimate > 10000) {
            finalEstimate *= (1.0 + Math.log(finalEstimate / 10000.0) * 0.5);
        }

        return Math.round(finalEstimate);
    }

    // 小样本保守估计（认识单词少于5个）
    private long conservativeEstimate(List<Long> knownCommonIds, List<Long> knownUncommonIds, int totalKnown) {
        // 基本值：每个认识的简单词+50，每个认识的难词+200
        long baseValue = knownCommonIds.size() * 50 + knownUncommonIds.size() * 200;

        // 如果认识单词但数量很少，给予基础词汇量
        if (totalKnown > 0) {
            return Math.max(100, baseValue);
        }

        return 0; // 完全不认识任何单词
    }

    private double[] calculateBandRatios(List<Long> knownCommonIds, List<Long> knownUncommonIds) {
        // 统计已知单词在各频段的数量
        long[] knownCounts = new long[5];
        List<Word> knownWords = wordRepository.findAllById(
                Stream.concat(knownCommonIds.stream(), knownUncommonIds.stream())
                        .collect(Collectors.toList())
        );

        for (Word word : knownWords) {
            double level = word.getDifficultyLevel();
            if (level < BAND1_THRESHOLD) knownCounts[0]++;
            else if (level < BAND2_THRESHOLD) knownCounts[1]++;
            else if (level < BAND3_THRESHOLD) knownCounts[2]++;
            else if (level < BAND4_THRESHOLD) knownCounts[3]++;
            else knownCounts[4]++;
        }

        // 计算认知比例（强平滑避免零值）
        double[] ratios = new double[5];
        for (int i = 0; i < 5; i++) {
            // 平滑处理：分子+1，分母+2
            ratios[i] = (knownCounts[i] + 1.0) / (BAND_TOTALS[i] / 1000 + 2.0);
        }

        return ratios;
    }

    private double calculateBaseEstimate(double[] bandRatios) {
        double estimate = 0;
        for (int i = 0; i < 5; i++) {
            // 不同频段有不同权重
            double weight = 1.0;
            if (i == 0) weight = 0.1;   // 超高频词
            if (i == 1) weight = 0.2;   // 高频词
            if (i == 2) weight = 0.5;   // 中频词
            if (i == 3) weight = 1.0;   // 低频词
            if (i == 4) weight = 1.5;   // 超低频词

            estimate += BAND_TOTALS[i] * bandRatios[i] * weight;
        }
        return estimate;
    }

    private double calculateDepthFactor(List<Word> knownWords, int totalKnown) {
        if (knownWords.isEmpty()) return 1.0;

        // 计算平均难度
        double avgDifficulty = knownWords.stream()
                .mapToDouble(Word::getDifficultyLevel)
                .average()
                .orElse(0.3);

        // 深度因子范围：0.9（简单）到1.5（困难）
        return 0.9 + avgDifficulty * 0.6;
    }
}*/


/*
package org.example.vocabtester.service;
import org.example.vocabtester.entity.Word;
import org.example.vocabtester.repository.WordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class Wordestimate {
    // 单词仓库接口，用于数据库操作
    private final WordRepository wordRepository;

    // 修改后的难度分档阈值定义（难度等级越低表示单词越简单）
    private static final double HIGH_FREQUENCY_THRESHOLD = 0.4;     // 高频词分界点（简单词）
    private static final double MID_HIGH_FREQUENCY_THRESHOLD = 0.5; // 中高频词分界点
    private static final double MID_FREQUENCY_THRESHOLD = 0.6;     // 中频词分界点
    private static final double LOW_FREQUENCY_THRESHOLD = 0.8;     // 低频词分界点

    private static final int SAMPLE_SIZE = 60;                      // 测试样本量
    private static final double ZIPF_EXPONENT = 0.95;               // Zipf定律指数，用于调整低频词权重

    // 五个频段的权重分配（从高频到低频）
    private static final double[] BAND_WEIGHTS = {0.05, 0.10, 0.20, 0.35, 0.30};

    // 词汇深度因子，用于调整词汇量估算（根据已掌握单词数量）
    private static final Map<String, Double> CORPUS_DOMAIN_FACTOR = Map.of(
            "academic", 2.5, "technical", 2.2, "literature", 1.8,
            "daily", 1.0, "history", 1.7, "science", 1.5
    );

    // 构造函数，依赖注入WordRepository
    @Autowired
    public Wordestimate(WordRepository wordRepository) {
        this.wordRepository = wordRepository;
    }


    */
/**
     * 网页勾选词汇量估算方法（基于已知单词ID列表）
     * @param knownCommonIds 已知常见词ID列表
     * @param knownUncommonIds 已知不常见词ID列表
     * @return 估算的总词汇量
     *//*

    public long advancedEstimate(List<Long> knownCommonIds, List<Long> knownUncommonIds) {
        // 获取各频段单词总数
        long[] bandTotals = getFrequencyBandTotals();
        // 统计已知单词在各频段的数量
        long[] knownCounts = countKnownWordsByBand(knownCommonIds, knownUncommonIds);

        // 计算各频段认知比例（使用四参数平滑）
        double[] bandRatios = new double[bandTotals.length];
        for (int i = 0; i < bandTotals.length; i++) {
            bandRatios[i] = (knownCounts[i] + 1.8) / (bandTotals[i] + 5.0);
        }

        // 计算基础估算值
        double baseEstimate = 0;
        for (int i = 0; i < bandTotals.length; i++) {
            baseEstimate += bandTotals[i] * bandRatios[i] * BAND_WEIGHTS[i];
        }

        // 计算词汇深度因子和领域因子
        double depthFactor = calculateDepthFactor(knownCommonIds, knownUncommonIds);
        double domainFactor = calculateDomainFactor(knownCommonIds, knownUncommonIds);

        // 最终结果乘以经验系数10.0并四舍五入
        return Math.round(baseEstimate * depthFactor * domainFactor * 10.0);
    }

    */
/**
     * 获取各频段单词总数
     * @return 长度为5的数组，分别表示5个频段的单词数量
     *//*

    private long[] getFrequencyBandTotals() {
        // 获取所有单词
        List<Word> allWords = wordRepository.findAll();
        long totalWords = allWords.size();

        // 统计高频简单词数量（难度等级最低）
        long highFreq = allWords.stream()
                .filter(w -> w.getDifficultyLevel() != null && w.getDifficultyLevel() < HIGH_FREQUENCY_THRESHOLD)
                .count();

        // 统计中高频词数量
        long midHighFreq = allWords.stream()
                .filter(w -> w.getDifficultyLevel() != null &&
                        w.getDifficultyLevel() >= HIGH_FREQUENCY_THRESHOLD &&
                        w.getDifficultyLevel() < MID_HIGH_FREQUENCY_THRESHOLD)
                .count();

        // 统计中频词数量
        long midFreq = allWords.stream()
                .filter(w -> w.getDifficultyLevel() != null &&
                        w.getDifficultyLevel() >= MID_HIGH_FREQUENCY_THRESHOLD &&
                        w.getDifficultyLevel() < MID_FREQUENCY_THRESHOLD)
                .count();

        // 统计低频词数量
        long lowFreq = allWords.stream()
                .filter(w -> w.getDifficultyLevel() != null &&
                        w.getDifficultyLevel() >= MID_FREQUENCY_THRESHOLD &&
                        w.getDifficultyLevel() < LOW_FREQUENCY_THRESHOLD)
                .count();

        // 计算超低频词数量（难度等级最高）
        long ultraLowFreq = totalWords - highFreq - midHighFreq - midFreq - lowFreq;

        return new long[]{highFreq, midHighFreq, midFreq, lowFreq, ultraLowFreq};
    }



    */
/**
     * 计算词汇深度因子（基于已知单词的平均难度）
     * @param knownCommonIds 已知常见词ID列表
     * @param knownUncommonIds 已知不常见词ID列表
     * @return 深度修正因子（用于调整估算结果的系数）
     *//*

    private double calculateDepthFactor(List<Long> knownCommonIds, List<Long> knownUncommonIds) {
        // 合并并获取所有已知单词
        List<Word> knownWords = wordRepository.findAllById(
                Stream.concat(knownCommonIds.stream(), knownUncommonIds.stream())
                        .collect(Collectors.toList())
        );

        if (knownWords.isEmpty()) return 1.0;

        // 计算已知单词的平均难度
        double avgDifficulty = knownWords.stream()
                .filter(w -> w.getDifficultyLevel() != null)
                .mapToDouble(Word::getDifficultyLevel)
                .average()
                .orElse(0.3);

        // 平均难度越高，深度因子越大（范围0.7-3.0）
        return 0.7 + avgDifficulty * 2.3;
    }

    */
/**
     * 计算领域复杂度因子
     * @param knownCommonIds 已知常见词ID列表
     * @param knownUncommonIds 已知不常见词ID列表
     * @return 领域修正因子（弥补理论模型与实际领域特征之间的差异）
     *//*

    private double calculateDomainFactor(List<Long> knownCommonIds, List<Long> knownUncommonIds) {
        // 合并并获取所有已知单词
        List<Word> knownWords = wordRepository.findAllById(
                Stream.concat(knownCommonIds.stream(), knownUncommonIds.stream())
                        .collect(Collectors.toList())
        );

        if (knownWords.isEmpty()) return 1.0;

        // 统计各语料库来源的单词数量
        Map<Double, Integer> corpusCount = knownWords.stream()
                .filter(w -> w.getDifficultyLevel() != null)
                .collect(Collectors.groupingBy(
                        Word::getDifficultyLevel,
                        Collectors.summingInt(word -> 1)
                ));

        // 计算加权平均领域复杂度
        double totalWeight = 0;
        int totalTerms = 0;
        for (Map.Entry<Double, Integer> entry : corpusCount.entrySet()) {
            String corpus = String.valueOf(entry.getKey());
            int count = entry.getValue();
            totalWeight += CORPUS_DOMAIN_FACTOR.getOrDefault(corpus, 1.0) * count;
            totalTerms += count;
        }

        // 返回调整后的领域因子
        return totalTerms > 0 ? 1.0 + (totalWeight / totalTerms - 1.0) * 0.9 : 1.0;
    }

    */
/**
     * 统计已知单词在各频段的数量
     * @param knownCommonIds 已知常见词ID列表
     * @param knownUncommonIds 已知不常见词ID列表
     * @return 各频段已知单词数量数组
     *//*

    private long[] countKnownWordsByBand(List<Long> knownCommonIds, List<Long> knownUncommonIds) {
        // 合并所有已知单词ID
        List<Long> allKnown = Stream.concat(knownCommonIds.stream(), knownUncommonIds.stream())
                .collect(Collectors.toList());

        if (allKnown.isEmpty()) return new long[5];

        // 获取所有已知单词实体
        List<Word> knownWords = wordRepository.findAllById(allKnown);

        // 统计高频简单词数量（难度等级最低）
        long highFreq = knownWords.stream()
                .filter(w -> w.getDifficultyLevel() != null && w.getDifficultyLevel() < HIGH_FREQUENCY_THRESHOLD)
                .count();

        // 统计中高频词数量
        long midHighFreq = knownWords.stream()
                .filter(w -> w.getDifficultyLevel() != null &&
                        w.getDifficultyLevel() >= HIGH_FREQUENCY_THRESHOLD &&
                        w.getDifficultyLevel() < MID_HIGH_FREQUENCY_THRESHOLD)
                .count();

        // 统计中频词数量
        long midFreq = knownWords.stream()
                .filter(w -> w.getDifficultyLevel() != null &&
                        w.getDifficultyLevel() >= MID_HIGH_FREQUENCY_THRESHOLD &&
                        w.getDifficultyLevel() < MID_FREQUENCY_THRESHOLD)
                .count();

        // 统计低频词数量
        long lowFreq = knownWords.stream()
                .filter(w -> w.getDifficultyLevel() != null &&
                        w.getDifficultyLevel() >= MID_FREQUENCY_THRESHOLD &&
                        w.getDifficultyLevel() < LOW_FREQUENCY_THRESHOLD)
                .count();

        // 计算超低频词数量（难度等级最高）
        long ultraLowFreq = knownWords.size() - highFreq - midHighFreq - midFreq - lowFreq;

        return new long[]{highFreq, midHighFreq, midFreq, lowFreq, ultraLowFreq};
    }


}
*/






/*package org.example.vocabtester.service;
import org.example.vocabtester.entity.Word;
import org.example.vocabtester.repository.WordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class Wordestimate {
    // 单词仓库接口，用于数据库操作
    private final WordRepository wordRepository;

    // 复杂度分档阈值定义（基于单词的complexity复杂性字段）
    private static final double HIGH_COMPLEXITY_THRESHOLD = 0.2;    // 高复杂度分界点
    private static final double MID_HIGH_COMPLEXITY_THRESHOLD = 0.4; // 中高复杂度分界点
    private static final double MID_COMPLEXITY_THRESHOLD = 0.6;     // 中等复杂度分界点
    private static final double LOW_COMPLEXITY_THRESHOLD = 0.8;     // 低复杂度分界点

    private static final int SAMPLE_SIZE = 60;                      // 测试样本量
    private static final double ZIPF_EXPONENT = 0.95;               // Zipf定律指数，用于调整低频词权重

    // 五个频段的权重分配（从高频到低频）
    private static final double[] BAND_WEIGHTS = {0.05, 0.10, 0.20, 0.35, 0.30};

    // 教育水平修正因子（1-6级分别对应不同系数）
    private static final Map<String, Double> EDUCATION_FACTOR = Map.of(
            "1", 1.0, "2", 1.5, "3", 2.0,
            "4", 3.2, "5", 4.5, "6", 6.0
    );

    // 不同领域的复杂度因子（基于corpus字段）
    private static final Map<String, Double> CORPUS_DOMAIN_FACTOR = Map.of(
            "academic", 2.5, "technical", 2.2, "literature", 1.8,
            "daily", 1.0, "history", 1.7, "science", 1.5
    );

    // 构造函数，依赖注入WordRepository
    @Autowired
    public Wordestimate(WordRepository wordRepository) {
        this.wordRepository = wordRepository;
    }

    */
/**
     * 输入TXT词汇量估算方法
     * @param commonKnown 已知常见词数量
     * @param uncommonKnown 已知不常见词数量
     * @return 估算的总词汇量
     *//*

    public long estimateVocabularySize(int commonKnown, int uncommonKnown) {
        // 输入参数校验，确保在合理范围内
        commonKnown = Math.max(0, Math.min(commonKnown, SAMPLE_SIZE));
        uncommonKnown = Math.max(0, Math.min(uncommonKnown, SAMPLE_SIZE));

        // 获取各频段单词总数
        long[] bandTotals = getFrequencyBandTotals();
        // 计算各频段认知比例
        double[] knownRatios = calculateBandRatios(commonKnown, uncommonKnown);
        // 计算Zipf权重
        double[] zipfWeights = calculateZipfWeights(bandTotals);

        // 加权计算总词汇量
        double estimatedWords = 0;
        for (int i = 0; i < bandTotals.length; i++) {
            estimatedWords += bandTotals[i] * knownRatios[i] * zipfWeights[i];
        }

        // 应用教育水平和领域修正因子
        double educationFactor = EDUCATION_FACTOR.getOrDefault("4", 3.2);
        double domainFactor = getDomainFactorFromCorpus(); // 从语料库估算领域复杂度

        // 最终结果乘以经验系数7.0并四舍五入
        return Math.round(estimatedWords * educationFactor * domainFactor * 7.0);
    }

    */
/**
     * 网页勾选词汇量估算方法（基于已知单词ID列表）
     * @param knownCommonIds 已知常见词ID列表
     * @param knownUncommonIds 已知不常见词ID列表
     * @return 估算的总词汇量
     *//*

    public long advancedEstimate(List<Long> knownCommonIds, List<Long> knownUncommonIds) {
        // 获取各频段单词总数
        long[] bandTotals = getFrequencyBandTotals();
        // 统计已知单词在各频段的数量
        long[] knownCounts = countKnownWordsByBand(knownCommonIds, knownUncommonIds);

        // 计算各频段认知比例（使用四参数平滑）
        double[] bandRatios = new double[bandTotals.length];
        for (int i = 0; i < bandTotals.length; i++) {
            bandRatios[i] = (knownCounts[i] + 1.8) / (bandTotals[i] + 5.0);
        }

        // 计算基础估算值
        double baseEstimate = 0;
        for (int i = 0; i < bandTotals.length; i++) {
            baseEstimate += bandTotals[i] * bandRatios[i] * BAND_WEIGHTS[i];
        }

        // 计算词汇深度因子和领域因子
        double depthFactor = calculateDepthFactor(knownCommonIds, knownUncommonIds);
        double domainFactor = calculateDomainFactor(knownCommonIds, knownUncommonIds);

        // 最终结果乘以经验系数10.0并四舍五入
        return Math.round(baseEstimate * depthFactor * domainFactor * 10.0);
    }

    */
/**
     * 获取各频段单词总数
     * @return 长度为5的数组，分别表示5个频段的单词数量
     *//*

    private long[] getFrequencyBandTotals() {
        // 获取所有单词
        List<Word> allWords = wordRepository.findAll();
        long totalWords = allWords.size();

        // 统计高复杂度单词数量
        long highFreq = allWords.stream()
                .filter(w -> w.getDifficultyLevel() != null && w.getDifficultyLevel() < HIGH_COMPLEXITY_THRESHOLD)
                .count();

        // 统计中高复杂度单词数量
        long midHighFreq = allWords.stream()
                .filter(w -> w.getDifficultyLevel() != null &&
                        w.getDifficultyLevel() >= HIGH_COMPLEXITY_THRESHOLD &&
                        w.getDifficultyLevel() < MID_HIGH_COMPLEXITY_THRESHOLD)
                .count();

        // 统计中等复杂度单词数量
        long midFreq = allWords.stream()
                .filter(w -> w.getDifficultyLevel() != null &&
                        w.getDifficultyLevel() >= MID_HIGH_COMPLEXITY_THRESHOLD &&
                        w.getDifficultyLevel() < MID_COMPLEXITY_THRESHOLD)
                .count();

        // 统计低复杂度单词数量
        long lowFreq = allWords.stream()
                .filter(w -> w.getDifficultyLevel() != null &&
                        w.getDifficultyLevel() >= MID_COMPLEXITY_THRESHOLD &&
                        w.getDifficultyLevel() < LOW_COMPLEXITY_THRESHOLD)
                .count();

        // 计算超低频单词数量（剩余部分）
        long ultraLowFreq = totalWords - highFreq - midHighFreq - midFreq - lowFreq;

        return new long[]{highFreq, midHighFreq, midFreq, lowFreq, ultraLowFreq};
    }

    */
/**
     * 计算Zipf权重（基于频段）
     * @param bandTotals 各频段单词总数
     * @return 各频段的Zipf权重数组
     *//*

    private double[] calculateZipfWeights(long[] bandTotals) {
        double[] weights = new double[bandTotals.length];
        double sum = 0;

        // 为每个频段分配基于排名的权重
        for (int i = 0; i < weights.length; i++) {
            double rank = i == 0 ? 1.0 :
                    i == 1 ? 4.0 :
                            i == 2 ? 15.0 :
                                    i == 3 ? 60.0 : 250.0;
            // 应用Zipf定律公式
            weights[i] = 1.0 / Math.pow(rank, ZIPF_EXPONENT);
            sum += weights[i];
        }

        // 归一化处理
        for (int i = 0; i < weights.length; i++) {
            weights[i] /= sum;
        }

        return weights;
    }

    */
/**
     * 计算词汇深度因子（基于已知单词的平均复杂度）
     * @param knownCommonIds 已知常见词ID列表
     * @param knownUncommonIds 已知不常见词ID列表
     * @return 深度修正因子（用于调整估算结果的系数）
     *//*

    private double calculateDepthFactor(List<Long> knownCommonIds, List<Long> knownUncommonIds) {
        // 合并并获取所有已知单词
        List<Word> knownWords = wordRepository.findAllById(
                Stream.concat(knownCommonIds.stream(), knownUncommonIds.stream())
                        .collect(Collectors.toList())
        );

        if (knownWords.isEmpty()) return 1.0;

        // 计算已知单词的平均复杂度
        double avgComplexity = knownWords.stream()
                .filter(w -> w.getDifficultyLevel() != null)
                .mapToDouble(Word::getComplexity)
                .average()
                .orElse(0.3);

        // 平均复杂度越高，深度因子越大（范围0.7-3.0）
        return 0.7 + avgComplexity * 2.3;
    }

    */
/**
     * 计算领域复杂度因子
     * @param knownCommonIds 已知常见词ID列表
     * @param knownUncommonIds 已知不常见词ID列表
     * @return 领域修正因子（弥补理论模型与实际领域特征之间的差异）
     *//*

    private double calculateDomainFactor(List<Long> knownCommonIds, List<Long> knownUncommonIds) {
        // 合并并获取所有已知单词
        List<Word> knownWords = wordRepository.findAllById(
                Stream.concat(knownCommonIds.stream(), knownUncommonIds.stream())
                        .collect(Collectors.toList())
        );

        if (knownWords.isEmpty()) return 1.0;

        // 统计各语料库来源的单词数量
        Map<String, Integer> corpusCount = knownWords.stream()
                .filter(w -> w.getDifficultyLevel() != null)
                .collect(Collectors.groupingBy(
                        Word::getCorpus,
                        Collectors.summingInt(word -> 1)
                ));

        // 计算加权平均领域复杂度
        double totalWeight = 0;
        int totalTerms = 0;
        for (Map.Entry<String, Integer> entry : corpusCount.entrySet()) {
            String corpus = entry.getKey();
            int count = entry.getValue();
            totalWeight += CORPUS_DOMAIN_FACTOR.getOrDefault(corpus, 1.0) * count;
            totalTerms += count;
        }

        // 返回调整后的领域因子
        return totalTerms > 0 ? 1.0 + (totalWeight / totalTerms - 1.0) * 0.9 : 1.0;
    }

    */
/**
     * 统计已知单词在各频段的数量
     * @param knownCommonIds 已知常见词ID列表
     * @param knownUncommonIds 已知不常见词ID列表
     * @return 各频段已知单词数量数组
     *//*

    private long[] countKnownWordsByBand(List<Long> knownCommonIds, List<Long> knownUncommonIds) {
        // 合并所有已知单词ID
        List<Long> allKnown = Stream.concat(knownCommonIds.stream(), knownUncommonIds.stream())
                .collect(Collectors.toList());

        if (allKnown.isEmpty()) return new long[5];

        // 获取所有已知单词实体
        List<Word> knownWords = wordRepository.findAllById(allKnown);

        // 统计高复杂度已知单词数量
        long highFreq = knownWords.stream()
                .filter(w -> w.getDifficultyLevel() != null && w.getDifficultyLevel() < HIGH_COMPLEXITY_THRESHOLD)
                .count();

        // 统计中高复杂度已知单词数量
        long midHighFreq = knownWords.stream()
                .filter(w -> w.getDifficultyLevel() != null &&
                        w.getDifficultyLevel() >= HIGH_COMPLEXITY_THRESHOLD &&
                        w.getDifficultyLevel() < MID_HIGH_COMPLEXITY_THRESHOLD)
                .count();

        // 统计中等复杂度已知单词数量
        long midFreq = knownWords.stream()
                .filter(w -> w.getDifficultyLevel() != null &&
                        w.getDifficultyLevel() >= MID_HIGH_COMPLEXITY_THRESHOLD &&
                        w.getDifficultyLevel() < MID_COMPLEXITY_THRESHOLD)
                .count();

        // 统计低复杂度已知单词数量
        long lowFreq = knownWords.stream()
                .filter(w -> w.getDifficultyLevel() != null &&
                        w.getDifficultyLevel() >= MID_COMPLEXITY_THRESHOLD &&
                        w.getDifficultyLevel() < LOW_COMPLEXITY_THRESHOLD)
                .count();

        // 计算超低频已知单词数量
        long ultraLowFreq = knownWords.size() - highFreq - midHighFreq - midFreq - lowFreq;

        return new long[]{highFreq, midHighFreq, midFreq, lowFreq, ultraLowFreq};
    }

    */
/**
     * 计算各频段认知比例
     * @param commonKnown 已知常见词数量
     * @param uncommonKnown 已知不常见词数量
     * @return 各频段认知比例数组
     *//*

    private double[] calculateBandRatios(int commonKnown, int uncommonKnown) {
        // 初始化比例数组
        double[] ratios = new double[5];
        // 分配比例（高频词主要来自commonKnown，低频词主要来自uncommonKnown）
        ratios[0] = commonKnown * 0.20 / SAMPLE_SIZE;  // 高频简单词
        ratios[1] = commonKnown * 0.30 / SAMPLE_SIZE;  // 中高频词
        ratios[2] = uncommonKnown * 0.30 / SAMPLE_SIZE; // 中频词
        ratios[3] = uncommonKnown * 0.40 / SAMPLE_SIZE; // 低频复杂词
        ratios[4] = uncommonKnown * 0.35 / SAMPLE_SIZE; // 超低频专业词

        // 应用平滑处理（拉普拉斯平滑变体）
        for (int i = 0; i < ratios.length; i++) {
            ratios[i] = (ratios[i] * SAMPLE_SIZE + 1.5) / (SAMPLE_SIZE + 4.0);
        }

        return ratios;
    }

    */
/**
     * 从语料库估算领域复杂度因子
     * @return 领域复杂度因子
     *//*

    private double getDomainFactorFromCorpus() {
        // 获取所有单词
        List<Word> allWords = wordRepository.findAll();
        if (allWords.isEmpty()) return 1.0;

        // 统计各语料库来源的单词数量
        Map<String, Long> corpusStats = allWords.stream()
                .filter(w -> w.getDifficultyLevel() != null)
                .collect(Collectors.groupingBy(
                        Word::getCorpus,
                        Collectors.counting()
                ));

        // 计算加权平均领域复杂度
        double totalWeight = 0;
        long totalWords = allWords.size();

        for (Map.Entry<String, Long> entry : corpusStats.entrySet()) {
            String corpus = entry.getKey();
            long count = entry.getValue();
            totalWeight += CORPUS_DOMAIN_FACTOR.getOrDefault(corpus, 1.0) * count;
        }

        return totalWords > 0 ? totalWeight / totalWords : 1.0;
    }
}*/
