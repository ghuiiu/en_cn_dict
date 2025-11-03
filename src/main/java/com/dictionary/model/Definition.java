package com.dictionary.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "definitions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Definition {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "word_id", nullable = false)
    private Word word;

    @Column(columnDefinition = "TEXT")
    private String englishDefinition;

    @Column(columnDefinition = "TEXT")
    private String chineseDefinition;

    @Column(length = 50)
    private String type; // common, technical, slang, etc.

    @Column(nullable = false)
    private Integer orderIndex;
}