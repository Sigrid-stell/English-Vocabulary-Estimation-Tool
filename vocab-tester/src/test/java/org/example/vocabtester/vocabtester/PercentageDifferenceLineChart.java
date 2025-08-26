package org.example.vocabtester.vocabtester;


import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartUtils;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.xy.DefaultXYDataset;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class PercentageDifferenceLineChart {

    public static void main(String[] args) {
        String csvFile = "D:\\user\\project\\vocab-tester(1)\\vocab-tester\\vocab-tester\\results.csv";
        String outputImage = "percentage_difference_chart.png";

        try {
            // 读取CSV文件并提取数据
            List<Double> percentageDifferences = readPercentageDifferences(csvFile);

            // 创建数据集
            DefaultXYDataset dataset = createDataset(percentageDifferences);

            // 创建图表
            JFreeChart chart = ChartFactory.createXYLineChart(
                    "Percentage Difference Over Time", // 图表标题
                    "Data Point",                      // X轴标签
                    "Percentage Difference (%)",       // Y轴标签
                    dataset,                           // 数据集
                    PlotOrientation.VERTICAL,          // 方向
                    true,                              // 显示图例
                    true,                              // 显示工具提示
                    false                              // 不显示URL
            );

            // 保存图表为图片
            ChartUtils.saveChartAsPNG(new java.io.File(outputImage), chart, 800, 600);
            System.out.println("图表已成功生成并保存为: " + outputImage);

        } catch (IOException e) {
            System.err.println("处理文件时出错: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // 读取CSV文件并提取PercentageDifference列
    private static List<Double> readPercentageDifferences(String csvFile) throws IOException {
        List<Double> percentages = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(csvFile))) {
            String line;
            boolean isFirstLine = true;

            while ((line = br.readLine()) != null) {
                // 跳过表头
                if (isFirstLine) {
                    isFirstLine = false;
                    continue;
                }

                // 分割CSV行，处理可能包含逗号的引号字段
                String[] values = parseCSVLine(line);

                if (values.length >= 7) { // 确保有足够的列
                    try {
                        // 去除百分号并解析百分比值
                        String percentageStr = values[6].replace("%", "").trim();
                        double percentage = Double.parseDouble(percentageStr);
                        percentages.add(percentage);
                    } catch (NumberFormatException e) {
                        System.err.println("无法解析百分比差异值: " + values[6]);
                    }
                }
            }
        }

        return percentages;
    }

    // 改进的CSV解析方法，处理引号包围的字段
    private static String[] parseCSVLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder currentField = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);

            if (c == '"') {
                inQuotes = !inQuotes;
            } else if (c == ',' && !inQuotes) {
                fields.add(currentField.toString());
                currentField.setLength(0);
            } else {
                currentField.append(c);
            }
        }

        // 添加最后一个字段
        fields.add(currentField.toString());

        return fields.toArray(new String[0]);
    }

    // 创建XY数据集
    private static DefaultXYDataset createDataset(List<Double> percentages) {
        int size = percentages.size();
        double[] xValues = new double[size];
        double[] yValues = new double[size];

        for (int i = 0; i < size; i++) {
            xValues[i] = i + 1; // X轴从1开始
            yValues[i] = percentages.get(i);
        }

        DefaultXYDataset dataset = new DefaultXYDataset();
        dataset.addSeries("Percentage Difference", new double[][]{xValues, yValues});

        return dataset;
    }
}