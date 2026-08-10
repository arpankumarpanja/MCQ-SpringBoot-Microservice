package com.alphabitagama.executionservice.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "results")
@Data
@NoArgsConstructor
public class Result {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long studentId;

    @Column(nullable = false)
    private Long examId;

    @Column(nullable = false)
    private Integer totalScore = 0;

    @Column(nullable = false)
    private LocalDateTime startTime;

    @Column(nullable = false)
    private String status; // e.g. IN_PROGRESS, PENDING_GRADING, GRADED

    private LocalDateTime submittedAt;

    public Result(Long studentId, Long examId, String status, LocalDateTime startTime) {
        this.studentId = studentId;
        this.examId = examId;
        this.status = status;
        this.startTime = startTime;
    }
}
