package com.dictionary.service.impl;

import com.dictionary.model.FrequencyStat;
import com.dictionary.service.FrequencyAnalysisService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Random;

@Service
public class FrequencyAnalysisServiceImpl implements FrequencyAnalysisService {
    private static final Random random = new Random();

    @Value("${app.dictionary.frequency-corpus:coca,bnc}")
    private String[] frequencyCorpora;

    @Override
    public FrequencyStat analyzeFrequency(String term) {
        // 实际实现中，这里应该调用COCA、BNC等语料库的API来获取真实频率数据
        // 目前使用模拟数据作为示例
        double cocaFrequency = generateMockCocaFrequency(term);
        double bncFrequency = generateMockBncFrequency(term);
        String frequencyRank = determineFrequencyRank(cocaFrequency);

        return FrequencyStat.builder()
            .cocaFrequency(cocaFrequency)
            .bncFrequency(bncFrequency)
            .frequencyRank(frequencyRank)
            .corpusSources(String.join(", ", frequencyCorpora))
            .frequencyExplanation(generateFrequencyExplanation(cocaFrequency))
            .build();
    }

    @Override
    public Integer calculateFrequencyLevel(double frequency) {
        if (frequency > 100.0) {
            return 1; // 最高频
        } else if (frequency > 50.0) {
            return 2; // 非常高频
        } else if (frequency > 10.0) {
            return 3; // 中高频
        } else if (frequency > 1.0) {
            return 4; // 低频
        } else {
            return 5; // 非常低频
        }
    }

    @Override
    public String getFrequencyExplanation(Integer level) {
        switch (level) {
            case 1:
                return "最高频词汇，在日常对话、写作和学术中都极为常见，是英语的核心词汇。";
            case 2:
                return "非常高频词汇，在各种语境中都经常使用，掌握这些词汇对于流畅交流至关重要。";
            case 3:
                return "中高频词汇，在写作和正式场合中常见，是扩展词汇量的重要部分。";
            case 4:
                return "低频词汇，主要在特定领域或正式文本中使用，日常交流中较少遇到。";
            case 5:
                return "非常低频词汇，通常只在专业领域、文学作品或特定语境中出现。";
            default:
                return "未知频率等级";
        }
    }

    private double generateMockCocaFrequency(String term) {
        // 模拟COCA语料库中的频率数据（每百万词出现次数）
        // 根据单词长度和常见性生成不同的频率范围
        int length = term.length();
        if (length <= 3) {
            return 50.0 + random.nextDouble() * 200.0; // 短词通常频率较高
        } else if (length <= 6) {
            return 10.0 + random.nextDouble() * 100.0;
        } else if (length <= 10) {
            return 1.0 + random.nextDouble() * 50.0;
        } else {
            return 0.1 + random.nextDouble() * 5.0; // 长词通常频率较低
        }
    }

    private double generateMockBncFrequency(String term) {
        // 模拟BNC语料库中的频率数据，通常比COCA略低
        double cocaFreq = generateMockCocaFrequency(term);
        return cocaFreq * (0.7 + random.nextDouble() * 0.4);
    }

    private String determineFrequencyRank(double frequency) {
        if (frequency > 100.0) {
            return "Top 1%";
        } else if (frequency > 50.0) {
            return "Top 5%";
        } else if (frequency > 10.0) {
            return "Top 20%";
        } else if (frequency > 1.0) {
            return "Top 50%";
        } else {
            return "Bottom 50%";
        }
    }

    private String generateFrequencyExplanation(double frequency) {
        Integer level = calculateFrequencyLevel(frequency);
        String levelExplanation = getFrequencyExplanation(level);

        String rank = determineFrequencyRank(frequency);
        return String.format("%s 在COCA语料库中每百万词出现约 %.1f 次，属于%s词汇。%s",
            levelExplanation, frequency, rank, levelExplanation);
    }
}