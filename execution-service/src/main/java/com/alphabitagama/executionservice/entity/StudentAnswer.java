package com.alphabitagama.executionservice.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(
    name = "student_answers", 
    uniqueConstraints = @UniqueConstraint(columnNames = {"result_id", "question_id"})
)
@Data
@NoArgsConstructor
public class StudentAnswer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "result_id", nullable = false)
    private Long resultId;

    @Column(name = "question_id", nullable = false)
    private Long questionId;

    @Column(name = "selected_option")
    private Integer selectedOption;

    public StudentAnswer(Long studentId, Long resultId, Long questionId, Integer selectedOption) {
        this.studentId = studentId;
        this.resultId = resultId;
        this.questionId = questionId;
        this.selectedOption = selectedOption;
    }
}
