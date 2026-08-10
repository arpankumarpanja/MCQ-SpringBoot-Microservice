package com.alphabitagama.executionservice.repository;

import com.alphabitagama.executionservice.entity.Result;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;

public interface ResultRepository extends JpaRepository<Result, Long> {
    long countByStudentIdAndExamId(Long studentId, Long examId);
    
    Optional<Result> findTopByStudentIdAndExamIdOrderByIdDesc(Long studentId, Long examId);
    
    Optional<Result> findByIdAndStudentId(Long id, Long studentId);
    
    List<Result> findByStudentIdOrderByStartTimeDesc(Long studentId);
}
