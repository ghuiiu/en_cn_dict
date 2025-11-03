package com.dictionary.controller;

import com.dictionary.model.Word;
import com.dictionary.service.DictionaryService;
import com.dictionary.service.AIDictionaryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/dictionary")
@CrossOrigin(origins = "*") // 允许所有来源的跨域请求
public class DictionaryController {
    private final DictionaryService dictionaryService;
    private final AIDictionaryService aiDictionaryService;

    @Autowired
    public DictionaryController(DictionaryService dictionaryService, AIDictionaryService aiDictionaryService) {
        this.dictionaryService = dictionaryService;
        this.aiDictionaryService = aiDictionaryService;
    }

    @GetMapping("/word/{term}")
    public ResponseEntity<Word> getWord(@PathVariable String term) {
        Word word = dictionaryService.getWord(term);
        if (word == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(word);
    }

    @PostMapping("/word")
    public ResponseEntity<Word> addWord(@RequestBody Word word) {
        Word savedWord = dictionaryService.addWord(word);
        return ResponseEntity.ok(savedWord);
    }

    @PutMapping("/word/{term}")
    public ResponseEntity<Word> updateWord(@PathVariable String term, @RequestBody Word word) {
        Word updatedWord = dictionaryService.updateWord(term, word);
        if (updatedWord == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(updatedWord);
    }

    @DeleteMapping("/word/{term}")
    public ResponseEntity<Void> deleteWord(@PathVariable String term) {
        dictionaryService.deleteWord(term);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search")
    public ResponseEntity<List<Word>> searchWords(@RequestParam String query) {
        List<Word> words = dictionaryService.searchWords(query);
        return ResponseEntity.ok(words);
    }

    @PostMapping("/enhance/{term}")
    public ResponseEntity<Word> enhanceWord(@PathVariable String term) {
        Word word = dictionaryService.getWord(term);
        if (word == null) {
            return ResponseEntity.notFound().build();
        }
        Word enhancedWord = aiDictionaryService.enhanceWordDefinition(word);
        return ResponseEntity.ok(enhancedWord);
    }

    @PostMapping("/analyze/{term}")
    public ResponseEntity<Word> analyzeWord(@PathVariable String term) {
        Word analyzedWord = aiDictionaryService.generateWordAnalysis(term);
        return ResponseEntity.ok(analyzedWord);
    }

    @PostMapping("/generate-examples/{term}")
    public ResponseEntity<List> generateExamples(@PathVariable String term) {
        List examples = aiDictionaryService.generateExampleSentences(term);
        return ResponseEntity.ok(examples);
    }
}