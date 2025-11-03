package com.dictionary.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "words")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Word {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 255)
    private String term;

    @Column(length = 100)
    private String phonetic;

    @Column(length = 50)
    private String partOfSpeech;

    @Column(nullable = false)
    private Integer frequencyLevel; // 1-5, 1为最高频

    @Column(columnDefinition = "TEXT")
    private String summary;

    @OneToMany(mappedBy = "word", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Definition> definitions;

    @OneToMany(mappedBy = "word", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<ExampleSentence> exampleSentences;

    @OneToOne(mappedBy = "word", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private FrequencyStat frequencyStat;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}