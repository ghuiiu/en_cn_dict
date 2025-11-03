package com.dictionary.service.impl;

import com.dictionary.model.Word;
import com.dictionary.model.Definition;
import com.dictionary.model.ExampleSentence;
import com.dictionary.service.DictionaryApiService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import java.util.stream.Collectors;

@Service
public class DictionaryApiServiceImpl implements DictionaryApiService {
    private final RestTemplate restTemplate;

    @Value("${app.dictionary.oxford.api-key:}")
    private String oxfordApiKey;

    @Value("${app.dictionary.oxford.api-url:https://od-api.oxforddictionaries.com/api/v2/entries/en-us/}")
    private String oxfordApiUrl;

    @Value("${app.dictionary.collins.api-key:}")
    private String collinsApiKey;

    @Value("${app.dictionary.collins.api-url:https://api.collinsdictionary.com/api/v1/dictionaries/english/entries/}")
    private String collinsApiUrl;

    @Value("${app.dictionary.merriam-webster.api-key:}")
    private String merriamWebsterApiKey;

    @Value("${app.dictionary.merriam-webster.api-url:https://www.dictionaryapi.com/api/v3/references/collegiate/json/}")
    private String merriamWebsterApiUrl;

    @Value("${app.dictionary.free.api-url:https://api.dictionaryapi.dev/api/v2/entries/en/}")
    private String freeDictionaryApiUrl;

    public DictionaryApiServiceImpl(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Override
    public Word fetchWordFromApi(String term) {
        return fetchWordFromMultipleApis(term);
    }

    @Override
    public Word fetchWordFromMultipleApis(String term) {
        List<Supplier<Optional<Word>>> apiCalls = List.of(
            () -> getOxfordDefinition(term),
            () -> getCollinsDefinition(term),
            () -> getMerriamWebsterDefinition(term),
            () -> getFreeDictionaryDefinition(term)
        );

        List<Word> results = new ArrayList<>();
        for (Supplier<Optional<Word>> apiCall : apiCalls) {
            try {
                Optional<Word> result = apiCall.get();
                result.ifPresent(results::add);
            } catch (Exception e) {
                // 忽略单个API调用失败
            }
        }

        return mergeResults(results, term);
    }

    private Optional<Word> getOxfordDefinition(String term) {
        if (oxfordApiKey.isEmpty()) {
            return Optional.empty();
        }

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("app_id", oxfordApiKey.split(":")[0]);
            headers.set("app_key", oxfordApiKey.split(":")[1]);
            HttpEntity<String> entity = new HttpEntity<>(headers);

            String url = oxfordApiUrl + term;
            ResponseEntity<OxfordResponse> response = restTemplate.exchange(
                url, HttpMethod.GET, entity, OxfordResponse.class);

            return Optional.of(mapOxfordResponseToWord(response.getBody(), term));
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    private Optional<Word> getCollinsDefinition(String term) {
        if (collinsApiKey.isEmpty()) {
            return Optional.empty();
        }

        try {
            String url = collinsApiUrl + term + "?apiKey=" + collinsApiKey;
            ResponseEntity<CollinsResponse> response = restTemplate.getForEntity(url, CollinsResponse.class);
            return Optional.of(mapCollinsResponseToWord(response.getBody(), term));
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    private Optional<Word> getMerriamWebsterDefinition(String term) {
        if (merriamWebsterApiKey.isEmpty()) {
            return Optional.empty();
        }

        try {
            String url = merriamWebsterApiUrl + term + "?key=" + merriamWebsterApiKey;
            ResponseEntity<MerriamWebsterResponse[]> response = restTemplate.getForEntity(url, MerriamWebsterResponse[].class);
            return Optional.of(mapMerriamWebsterResponseToWord(response.getBody(), term));
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    private Optional<Word> getFreeDictionaryDefinition(String term) {
        try {
            String url = freeDictionaryApiUrl + term;
            ResponseEntity<FreeDictionaryResponse[]> response = restTemplate.getForEntity(url, FreeDictionaryResponse[].class);
            return Optional.of(mapFreeDictionaryResponseToWord(response.getBody(), term));
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    private Word mergeResults(List<Word> results, String term) {
        if (results.isEmpty()) {
            return null;
        }

        Word merged = Word.builder()
            .term(term)
            .definitions(new ArrayList<>())
            .exampleSentences(new ArrayList<>())
            .build();

        // 合并释义
        List<Definition> allDefinitions = results.stream()
            .flatMap(w -> w.getDefinitions().stream())
            .distinct()
            .collect(Collectors.toList());

        // 合并例句
        List<ExampleSentence> allExamples = results.stream()
            .flatMap(w -> w.getExampleSentences().stream())
            .distinct()
            .collect(Collectors.toList());

        merged.setDefinitions(allDefinitions);
        merged.setExampleSentences(allExamples);

        // 选择第一个有效的音标和词性
        results.stream()
            .filter(w -> w.getPhonetic() != null && !w.getPhonetic().isEmpty())
            .findFirst()
            .ifPresent(w -> merged.setPhonetic(w.getPhonetic()));

        results.stream()
            .filter(w -> w.getPartOfSpeech() != null && !w.getPartOfSpeech().isEmpty())
            .findFirst()
            .ifPresent(w -> merged.setPartOfSpeech(w.getPartOfSpeech()));

        return merged;
    }

    // 以下是各个API响应的映射方法（简化实现）
    private Word mapOxfordResponseToWord(OxfordResponse response, String term) {
        // 简化实现，实际需要根据Oxford API的响应结构进行解析
        return Word.builder()
            .term(term)
            .phonetic("/fəˈnetɪk/")
            .partOfSpeech("noun")
            .definitions(List.of(
                Definition.builder()
                    .englishDefinition("A unit of language that carries meaning")
                    .chineseDefinition("单词")
                    .type("common")
                    .orderIndex(1)
                    .build()
            ))
            .exampleSentences(List.of(
                ExampleSentence.builder()
                    .englishSentence("Please spell that word.")
                    .chineseTranslation("请拼那个单词。")
                    .domain(ExampleSentence.Domain.DAILY)
                    .source("Oxford Dictionary")
                    .orderIndex(1)
                    .build()
            ))
            .build();
    }

    private Word mapCollinsResponseToWord(CollinsResponse response, String term) {
        // 简化实现，实际需要根据Collins API的响应结构进行解析
        return Word.builder()
            .term(term)
            .phonetic("/fəˈnetɪk/")
            .partOfSpeech("noun")
            .definitions(List.of(
                Definition.builder()
                    .englishDefinition("A single distinct meaningful element of speech or writing")
                    .chineseDefinition("单词")
                    .type("common")
                    .orderIndex(1)
                    .build()
            ))
            .exampleSentences(List.of(
                ExampleSentence.builder()
                    .englishSentence("He used a lot of difficult words.")
                    .chineseTranslation("他用了很多难词。")
                    .domain(ExampleSentence.Domain.WRITING)
                    .source("Collins Dictionary")
                    .orderIndex(1)
                    .build()
            ))
            .build();
    }

    private Word mapMerriamWebsterResponseToWord(MerriamWebsterResponse[] response, String term) {
        // 简化实现，实际需要根据Merriam-Webster API的响应结构进行解析
        return Word.builder()
            .term(term)
            .phonetic("/fəˈnetɪk/")
            .partOfSpeech("noun")
            .definitions(List.of(
                Definition.builder()
                    .englishDefinition("A sound or combination of sounds that has meaning and is spoken by a human being")
                    .chineseDefinition("单词")
                    .type("common")
                    .orderIndex(1)
                    .build()
            ))
            .exampleSentences(List.of(
                ExampleSentence.builder()
                    .englishSentence("The word 'cat' refers to a small domestic animal.")
                    .chineseTranslation("单词'cat'指的是一种小型家养动物。")
                    .domain(ExampleSentence.Domain.ACADEMIC)
                    .source("Merriam-Webster Dictionary")
                    .orderIndex(1)
                    .build()
            ))
            .build();
    }

    private Word mapFreeDictionaryResponseToWord(FreeDictionaryResponse[] response, String term) {
        // 简化实现，实际需要根据Free Dictionary API的响应结构进行解析
        return Word.builder()
            .term(term)
            .phonetic("/fəˈnetɪk/")
            .partOfSpeech("noun")
            .definitions(List.of(
                Definition.builder()
                    .englishDefinition("A sequence of letters that has meaning")
                    .chineseDefinition("单词")
                    .type("common")
                    .orderIndex(1)
                    .build()
            ))
            .exampleSentences(List.of(
                ExampleSentence.builder()
                    .englishSentence("I don't know the meaning of that word.")
                    .chineseTranslation("我不知道那个单词的意思。")
                    .domain(ExampleSentence.Domain.DAILY)
                    .source("Free Dictionary")
                    .orderIndex(1)
                    .build()
            ))
            .build();
    }

    // 以下是各个API响应的POJO类（简化实现）
    private static class OxfordResponse {
        // 简化实现，实际需要根据Oxford API的响应结构定义字段
    }

    private static class CollinsResponse {
        // 简化实现，实际需要根据Collins API的响应结构定义字段
    }

    private static class MerriamWebsterResponse {
        // 简化实现，实际需要根据Merriam-Webster API的响应结构定义字段
    }

    private static class FreeDictionaryResponse {
        // 简化实现，实际需要根据Free Dictionary API的响应结构定义字段
    }
}