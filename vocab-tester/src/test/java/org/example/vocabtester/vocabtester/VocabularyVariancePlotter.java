package org.example.vocabtester.vocabtester;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartUtils;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;

public class VocabularyVariancePlotter {

    public static void main(String[] args) {
        String filePath = "vocabulary_stats.csv"; // 确保文件路径正确
        Map<Double, List<Double>> percentageToVocabularyMap = new HashMap<>();

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            boolean isHeader = true;
            while ((line = br.readLine()) != null) {
                if (isHeader) {
                    isHeader = false;
                    continue;
                }
                String[] parts = line.split(",");
                if (parts.length >= 3) {
                    //获取比例
                    double percentage = Double.parseDouble(parts[0].trim());
                    // 第三列是词汇量
                    double vocabulary = Double.parseDouble(parts[2].trim());

                    percentageToVocabularyMap.computeIfAbsent(percentage, k -> new ArrayList<>()).add(vocabulary);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
            return;
        }

        // 创建数据集
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();

        // 将比例排序
        List<Double> sortedPercentages = new ArrayList<>(percentageToVocabularyMap.keySet());
        Collections.sort(sortedPercentages);

        for (Double percentage : sortedPercentages) {
            List<Double> vocabularies = percentageToVocabularyMap.get(percentage);

            // 计算平均值
            double sum = 0;
            for (double vocabulary : vocabularies) {
                sum += vocabulary;
            }
            double mean = sum / vocabularies.size();

            // 计算方差
            double variance = 0;
            for (double vocabulary : vocabularies) {
                variance += Math.pow(vocabulary - mean, 2);
            }
            variance /= vocabularies.size();

            // 添加到数据集
            dataset.addValue(variance, "Variance", String.valueOf(percentage) + "%");
        }

        // 创建图表
        JFreeChart chart = ChartFactory.createLineChart(
                "Vocabulary Variance by Percentage",
                "Percentage",
                "Variance",
                dataset,
                PlotOrientation.VERTICAL,
                true, true, false);

        // 保存图表为图片
        try {
            ChartUtils.saveChartAsPNG(new java.io.File("VocabularyVariancePlot.png"), chart, 800, 600);
            System.out.println("Chart saved as VocabularyVariancePlot.png");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}