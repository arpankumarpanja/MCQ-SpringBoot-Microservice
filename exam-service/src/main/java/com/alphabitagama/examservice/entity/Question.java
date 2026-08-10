package com.alphabitagama.examservice.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Entity
@Table(name = "questions")
@EqualsAndHashCode(exclude = {"exam", "options"})
@ToString(exclude = {"exam", "options"})
public class Question {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "exam_id", nullable = false)
    private Exam exam;

    @Column(name = "question_text", columnDefinition = "TEXT")
    private String questionText;

    @Column(name = "question_image_url")
    private String questionImageUrl;

    @Column(nullable = false)
    private Integer marks;

    @Column(name = "negative_marks", nullable = false)
    private Integer negativeMarks;

    @Column(name = "correct_option", nullable = false)
    private Integer correctOption; // Refers to options.option_id (ordinal), NOT the PK

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "question", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("optionId ASC")
    private List<Option> options = new ArrayList<>();
}
