package org.example.vocabtester.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "test_result")
@Data
public class TestResult {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "session_id", nullable = false, length = 255)
    private String sessionId;

    @Column(name = "test_date", nullable = false)
    private LocalDateTime testDate = LocalDateTime.now();

    @Column(name = "common_known", nullable = false)
    private Integer commonKnown;

    @Column(name = "uncommon_known", nullable = false)
    private Integer uncommonKnown;

    @Column(name = "estimated_vocabulary", nullable = false)
    private Long estimatedVocabulary;
}