package com.dictionary.service;

import com.dictionary.model.Word;

public interface DictionaryApiService {
    Word fetchWordFromApi(String term);
    Word fetchWordFromMultipleApis(String term);
}