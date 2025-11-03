package com.dictionary.service;

import com.dictionary.model.FrequencyStat;

public interface FrequencyAnalysisService {
    FrequencyStat analyzeFrequency(String term);
    Integer calculateFrequencyLevel(double frequency);
    String getFrequencyExplanation(Integer level);
}