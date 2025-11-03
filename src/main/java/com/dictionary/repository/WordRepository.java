package com.dictionary.repository;

import com.dictionary.model.Word;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface WordRepository extends JpaRepository<Word, Long> {
    Optional<Word> findByTermIgnoreCase(String term);

    @Query("SELECT w FROM Word w WHERE LOWER(w.term) LIKE LOWER(CONCAT('%', :query, '%'))")
    java.util.List<Word> searchWords(String query);
}