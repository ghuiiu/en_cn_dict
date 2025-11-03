package com.dictionary.service.impl;

import com.dictionary.model.*;
import com.dictionary.repository.WordRepository;
import com.dictionary.service.DictionaryService;
import com.dictionary.service.DictionaryApiService;
import com.dictionary.service.FrequencyAnalysisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class DictionaryServiceImpl implements DictionaryService {
    private static final String CACHE_NAME = "words";

    @Autowired
    private WordRepository wordRepository;

    @Autowired
    private DictionaryApiService dictionaryApiService;

    @Autowired
    private FrequencyAnalysisService frequencyAnalysisService;

    @Override
    @Cacheable(value = CACHE_NAME, key = "#term.toLowerCase()")
    public Word getWord(String term) {
        Optional<Word> optionalWord = wordRepository.findByTermIgnoreCase(term);
        if (optionalWord.isPresent()) {
            return optionalWord.get();
        }

        // 如果数据库中没有，调用外部API获取
        Word word = dictionaryApiService.fetchWordFromApi(term);
        if (word == null) {
            return null;
        }

        // 分析频率
        FrequencyStat frequencyStat = frequencyAnalysisService.analyzeFrequency(term);
        word.setFrequencyStat(frequencyStat);

        // 计算频率等级
        Integer frequencyLevel = calculateFrequencyLevel(frequencyStat);
        word.setFrequencyLevel(frequencyLevel);

        return wordRepository.save(word);
    }

    @Override
    public Word updateWord(String term, Word word) {
        Optional<Word> optionalWord = wordRepository.findByTermIgnoreCase(term);
        if (optionalWord.isPresent()) {
            Word existingWord = optionalWord.get();
            existingWord.setPhonetic(word.getPhonetic());
            existingWord.setPartOfSpeech(word.getPartOfSpeech());
            existingWord.setFrequencyLevel(word.getFrequencyLevel());
            existingWord.setSummary(word.getSummary());
            existingWord.setDefinitions(word.getDefinitions());
            existingWord.setExampleSentences(word.getExampleSentences());
            existingWord.setFrequencyStat(word.getFrequencyStat());
            return wordRepository.save(existingWord);
        }
        return null;
    }

    @Override
    public void deleteWord(String term) {
        Optional<Word> optionalWord = wordRepository.findByTermIgnoreCase(term);
        optionalWord.ifPresent(wordRepository::delete);
    }

    @Override
    public List<Word> searchWords(String query) {
        return wordRepository.searchWords(query);
    }

    @Override
    public Word addWord(Word word) {
        word.setCreatedAt(LocalDateTime.now());
        word.setUpdatedAt(LocalDateTime.now());
        return wordRepository.save(word);
    }

    private Integer calculateFrequencyLevel(FrequencyStat frequencyStat) {
        if (frequencyStat == null || frequencyStat.getCocaFrequency() == null) {
            return 3; // 默认中高频
        }

        double frequency = frequencyStat.getCocaFrequency();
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
}