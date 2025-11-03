package com.dictionary.service;

import com.dictionary.entity.Word;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * 收藏服务类，用于管理用户收藏的单词
 */
@Service
public class FavoriteService {

    // 模拟收藏数据存储，实际项目中应该使用数据库
    private final List<Word> favoriteWords = new ArrayList<>();

    /**
     * 添加单词到收藏夹
     * @param word 要收藏的单词
     * @return 收藏成功返回true，已存在返回false
     */
    public boolean addToFavorites(Word word) {
        Optional<Word> existingWord = favoriteWords.stream()
                .filter(w -> w.getTerm().equalsIgnoreCase(word.getTerm()))
                .findFirst();
        
        if (existingWord.isPresent()) {
            return false; // 已存在，不重复添加
        }
        
        favoriteWords.add(word);
        return true;
    }

    /**
     * 从收藏夹中移除单词
     * @param term 要移除的单词术语
     * @return 移除成功返回true，不存在返回false
     */
    public boolean removeFromFavorites(String term) {
        return favoriteWords.removeIf(word -> word.getTerm().equalsIgnoreCase(term.trim()));
    }

    /**
     * 检查单词是否在收藏夹中
     * @param term 要检查的单词术语
     * @return 在收藏夹中返回true，否则返回false
     */
    public boolean isFavorite(String term) {
        return favoriteWords.stream()
                .anyMatch(word -> word.getTerm().equalsIgnoreCase(term.trim()));
    }

    /**
     * 获取所有收藏的单词
     * @return 收藏的单词列表
     */
    public List<Word> getFavoriteWords() {
        return new ArrayList<>(favoriteWords); // 返回副本，避免外部修改
    }

    /**
     * 获取收藏的单词数量
     * @return 收藏单词数量
     */
    public int getFavoriteCount() {
        return favoriteWords.size();
    }

    /**
     * 清空收藏夹
     */
    public void clearFavorites() {
        favoriteWords.clear();
    }
}