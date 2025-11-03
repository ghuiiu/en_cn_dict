package com.dictionary.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "frequency_stats")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FrequencyStat {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "word_id", nullable = false)
    private Word word;

    @Column(precision = 10, scale = 6)
    private Double cocaFrequency; // COCA corpus frequency per million words

    @Column(precision = 10, scale = 6)
    private Double bncFrequency; // British National Corpus frequency

    @Column(length = 50)
    private String frequencyRank;

    @Column(columnDefinition = "TEXT")
    private String corpusSources;

    @Column(columnDefinition = "TEXT")
    private String frequencyExplanation;
}