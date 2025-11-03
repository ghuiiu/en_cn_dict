package com.dictionary.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "example_sentences")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExampleSentence {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "word_id", nullable = false)
    private Word word;

    @Column(columnDefinition = "TEXT")
    private String englishSentence;

    @Column(columnDefinition = "TEXT")
    private String chineseTranslation;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Domain domain; // daily, writing, academic

    @Column(length = 100)
    private String source;

    @Column(nullable = false)
    private Integer orderIndex;

    public enum Domain {
        DAILY, WRITING, ACADEMIC
    }
}