package com.dictionary.service;

import com.dictionary.entity.Word;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.CacheManager;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
public class DictionaryServiceTest {

    @Autowired
    private DictionaryService dictionaryService;

    @Autowired
    private FavoriteService favoriteService;

    @Autowired
    private CacheManager cacheManager;

    @BeforeEach
    public void setUp() {
        // 清空缓存和收藏夹
        cacheManager.getCacheNames().forEach(cacheName -> cacheManager.getCache(cacheName).clear());
        favoriteService.clearFavorites();
    }

    @Test
    public void testGetWord() {
        // 测试查询单词
        Word word = dictionaryService.getWord("apple");
        assertNotNull(word);
        assertEquals("apple", word.getTerm());
        assertNotNull(word.getDefinitions());
        assertFalse(word.getDefinitions().isEmpty());
        assertNotNull(word.getFrequencyLevel());
        assertTrue(word.getFrequencyLevel() >= 1 && word.getFrequencyLevel() <= 5);
    }

    @Test
    public void testAddWord() {
        // 测试添加单词
        Word word = new Word();
        word.setTerm("testword");
        word.setPartOfSpeech("noun");
        word.setDefinitions("A test word");
        word.setFrequencyLevel(3);

        Word savedWord = dictionaryService.addWord(word);
        assertNotNull(savedWord);
        assertNotNull(savedWord.getId());
        assertEquals("testword", savedWord.getTerm());
    }

    @Test
    public void testSearchWords() {
        // 测试搜索单词
        var searchResults = dictionaryService.searchWords("app");
        assertNotNull(searchResults);
        assertFalse(searchResults.isEmpty());
        searchResults.forEach(word -> assertTrue(word.getTerm().toLowerCase().contains("app")));
    }

    @Test
    public void testFavoriteService() {
        // 测试收藏服务
        Word word = dictionaryService.getWord("apple");
        boolean added = favoriteService.addToFavorites(word);
        assertTrue(added);

        boolean isFavorite = favoriteService.isFavorite("apple");
        assertTrue(isFavorite);

        var favorites = favoriteService.getFavoriteWords();
        assertEquals(1, favorites.size());
        assertEquals("apple", favorites.get(0).getTerm());

        boolean removed = favoriteService.removeFromFavorites("apple");
        assertTrue(removed);

        isFavorite = favoriteService.isFavorite("apple");
        assertFalse(isFavorite);
    }

    @Test
    public void testFrequencyAnalysis() {
        // 测试频率分析
        Word word = dictionaryService.getWord("apple");
        assertNotNull(word.getFrequencyLevel());
        assertTrue(word.getFrequencyLevel() >= 1 && word.getFrequencyLevel() <= 5);
        assertNotNull(word.getFrequencyExplanation());
    }

    @Test
    public void testCache() {
        // 测试缓存
        Word word1 = dictionaryService.getWord("apple");
        assertNotNull(word1);

        // 再次查询同一单词，应该从缓存获取
        Word word2 = dictionaryService.getWord("apple");
        assertNotNull(word2);
        assertEquals(word1.getId(), word2.getId());
    }
}