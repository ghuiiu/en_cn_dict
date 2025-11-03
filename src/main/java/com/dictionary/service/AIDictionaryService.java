package com.dictionary.service;

import com.dictionary.model.Word;
import com.dictionary.model.Definition;
import com.dictionary.model.ExampleSentence;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AIDictionaryService {
    private final ChatClient chatClient;

    @Autowired
    public AIDictionaryService(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    public Word enhanceWordDefinition(Word word) {
        String promptText = "请优化以下英文单词的释义和例句，使其更通俗易懂，并符合中文使用者的学习习惯。\n" +
                "单词: {word}\n" +
                "现有释义: {definitions}\n" +
                "现有例句: {examples}\n" +
                "请保持原有信息的准确性，同时用更自然的中文表达。\n" +
                "输出格式应包含：优化后的释义（中英文对照）、优化后的例句（按日常、写作、学术分类）。";

        PromptTemplate promptTemplate = new PromptTemplate(promptText);
        Map<String, Object> promptParams = Map.of(
                "word", word.getTerm(),
                "definitions", convertDefinitionsToString(word.getDefinitions()),
                "examples", convertExamplesToString(word.getExampleSentences())
        );

        Prompt prompt = promptTemplate.create(promptParams);
        String response = chatClient.prompt(prompt).call().content();

        return parseAIEnhancedWord(response, word);
    }

    public Word generateWordAnalysis(String term) {
        String promptText = "请分析以下英文单词或短语的用法、搭配、同义词和反义词，并提供使用建议。\n" +
                "单词/短语: {term}\n" +
                "请包含以下内容：\n" +
                "1. 常见搭配\n" +
                "2. 同义词（按相似度排序）\n" +
                "3. 反义词\n" +
                "4. 使用注意事项\n" +
                "5. 文化背景（如果有）\n" +
                "请用通俗易懂的中文表达，适合英语学习者阅读。";

        PromptTemplate promptTemplate = new PromptTemplate(promptText);
        Map<String, Object> promptParams = Map.of("term", term);
        Prompt prompt = promptTemplate.create(promptParams);
        String response = chatClient.prompt(prompt).call().content();

        return parseAIAnalyzedWord(response, term);
    }

    public List<ExampleSentence> generateExampleSentences(String term) {
        String promptText = "请为以下英文单词或短语生成三个不同场景的例句：日常、写作、学术。\n" +
                "单词/短语: {term}\n" +
                "每个例句要求：\n" +
                "1. 自然流畅，符合该场景的使用习惯\n" +
                "2. 包含中文翻译\n" +
                "3. 突出单词的典型用法\n" +
                "请按照以下格式输出：\n" +
                "日常：[英文句子]\n" +
                "翻译：[中文翻译]\n" +
                "写作：[英文句子]\n" +
                "翻译：[中文翻译]\n" +
                "学术：[英文句子]\n" +
                "翻译：[中文翻译]";

        PromptTemplate promptTemplate = new PromptTemplate(promptText);
        Map<String, Object> promptParams = Map.of("term", term);
        Prompt prompt = promptTemplate.create(promptParams);
        String response = chatClient.prompt(prompt).call().content();

        return parseAIExampleSentences(response);
    }

    private String convertDefinitionsToString(List<Definition> definitions) {
        return definitions.stream()
                .map(def -> String.format("%d. %s (%s)", def.getOrderIndex(), def.getEnglishDefinition(), def.getChineseDefinition()))
                .collect(Collectors.joining("\n"));
    }

    private String convertExamplesToString(List<ExampleSentence> examples) {
        return examples.stream()
                .map(ex -> String.format("%s: %s (%s)", ex.getDomain(), ex.getEnglishSentence(), ex.getChineseTranslation()))
                .collect(Collectors.joining("\n"));
    }

    private Word parseAIEnhancedWord(String response, Word originalWord) {
        // 简化实现，实际需要更复杂的解析逻辑
        // 这里假设AI返回的内容格式固定，可以提取优化后的释义和例句
        return originalWord;
    }

    private Word parseAIAnalyzedWord(String response, String term) {
        // 简化实现，实际需要更复杂的解析逻辑
        return Word.builder()
                .term(term)
                .summary(response)
                .build();
    }

    private List<ExampleSentence> parseAIExampleSentences(String response) {
        // 简化实现，实际需要更复杂的解析逻辑
        // 这里假设AI返回的内容格式固定，可以提取三个场景的例句
        return List.of(
                ExampleSentence.builder()
                        .domain(ExampleSentence.Domain.DAILY)
                        .englishSentence("This is a daily example.")
                        .chineseTranslation("这是一个日常例句。")
                        .orderIndex(1)
                        .build(),
                ExampleSentence.builder()
                        .domain(ExampleSentence.Domain.WRITING)
                        .englishSentence("This is a writing example.")
                        .chineseTranslation("这是一个写作例句。")
                        .orderIndex(2)
                        .build(),
                ExampleSentence.builder()
                        .domain(ExampleSentence.Domain.ACADEMIC)
                        .englishSentence("This is an academic example.")
                        .chineseTranslation("这是一个学术例句。")
                        .orderIndex(3)
                        .build()
        );
    }
}