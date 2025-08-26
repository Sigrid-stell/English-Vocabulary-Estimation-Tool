package org.example.vocabtester.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "word")
@Data
public class Word {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String word;

    @Column(name = "frequency", nullable = false)
    private Long frequency;

    @Column(name = "relativefrequency", nullable = false)
    private Double relativeFrequency;

    @Column(name = "is_common", nullable = false)
    private Boolean isCommon = false;

    //
    @Column(name = "difficulty_level", nullable = true)
    private Double difficultyLevel;


}
