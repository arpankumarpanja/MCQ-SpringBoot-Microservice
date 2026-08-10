package com.alphabitagama.examservice.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Entity
@Table(name = "exams")
@EqualsAndHashCode(exclude = "questions")
public class Exam {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "exam_key")
    private Long examKey = 0L;

    @Column(name = "exam_name", nullable = false)
    private String examName;

    @Column(name = "total_marks", nullable = false)
    private Integer totalMarks;

    @Column(name = "max_attempt", nullable = false)
    private Integer maxAttempt;

    @Column(name = "education_level", nullable = false)
    private String educationLevel;

    @Column(name = "course_section", nullable = false)
    private String courseSection;

    @Column(nullable = false)
    private Integer duration;

    @Column(name = "exam_status", nullable = false)
    private String examStatus = "hide";

    @Column(name = "answer_status", nullable = false)
    private String answerStatus = "hide";

    @Column(name = "exam_type", nullable = false)
    private String examType = "original";

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    // Preserving order via DB creation time like legacy
    @OneToMany(mappedBy = "exam", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("createdAt ASC")
    private List<Question> questions = new ArrayList<>();
}
