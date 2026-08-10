package com.alphabitagama.executionservice.repository;

import com.alphabitagama.executionservice.entity.StudentAnswer;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface StudentAnswerRepository extends JpaRepository<StudentAnswer, Long> {
    @Modifying
    @Query(value = "INSERT INTO student_answers (student_id, result_id, question_id, selected_option) " +
                   "VALUES (:studentId, :resultId, :questionId, :selectedOption) " +
                   "ON DUPLICATE KEY UPDATE selected_option = VALUES(selected_option)", nativeQuery = true)
    void upsertAnswer(@Param("studentId") Long studentId, @Param("resultId") Long resultId, @Param("questionId") Long questionId, @Param("selectedOption") Integer selectedOption);
    Optional<StudentAnswer> findByResultIdAndQuestionId(Long resultId, Long questionId);
    
    List<StudentAnswer> findByResultId(Long resultId);
}
