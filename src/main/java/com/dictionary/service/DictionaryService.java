package com.dictionary.service;

import com.dictionary.model.Word;
import java.util.List;

public interface DictionaryService {
    Word getWord(String term);
    Word updateWord(String term, Word word);
    void deleteWord(String term);
    List<Word> searchWords(String query);
    Word addWord(Word word);
}