package com.alphabitagama.executionservice.service;

import com.alphabitagama.executionservice.client.AnswerKeyResponse;
import com.alphabitagama.executionservice.client.ExamMetadataDto;
import com.alphabitagama.executionservice.client.ExamPaperResponse;
import com.alphabitagama.executionservice.client.ExamServiceClient;
import com.alphabitagama.executionservice.dto.ExecutionDtos.*;
import com.alphabitagama.executionservice.entity.Result;
import com.alphabitagama.executionservice.entity.StudentAnswer;
import com.alphabitagama.executionservice.repository.ResultRepository;
import com.alphabitagama.executionservice.repository.StudentAnswerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.alphabitagama.common.exception.BaseException;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ExecutionService {

    private final ResultRepository resultRepository;
    private final StudentAnswerRepository studentAnswerRepository;
    private final ExamServiceClient examServiceClient;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public ExamPaperResponse getExamPaper(Long userId, Long examId) {
        // Verify active attempt
        Optional<Result> result = resultRepository.findTopByStudentIdAndExamIdOrderByIdDesc(userId, examId);
        if (result.isEmpty() || !"IN_PROGRESS".equals(result.get().getStatus())) {
            throw new BaseException("No active attempt found for this exam.", HttpStatus.FORBIDDEN);
        }
        return examServiceClient.getExamPaper(examId);
    }


    @Transactional
    public StartResponse startAttempt(Long studentId, Long examId, String educationLevel) {
        ExamMetadataDto metadata = examServiceClient.getExamMetadata(examId);

        if (!"publish".equals(metadata.getExamStatus())) {
            throw new BaseException("Exam is not published.", HttpStatus.BAD_REQUEST);
        }

        if (metadata.getEducationLevel() != null && !metadata.getEducationLevel().equals(educationLevel)) {
            throw new BaseException("Cohort mismatch.", HttpStatus.FORBIDDEN);
        }

        long count = resultRepository.countByStudentIdAndExamId(studentId, examId);
        
        if (count >= metadata.getMaxAttempt()) {
            Result existing = resultRepository.findTopByStudentIdAndExamIdOrderByIdDesc(studentId, examId)
                    .orElseThrow(() -> new BaseException("Result not found", HttpStatus.NOT_FOUND));
            return new StartResponse("exists", existing.getId(), examId);
        }

        Result result = new Result(studentId, examId, "IN_PROGRESS", LocalDateTime.now());
        resultRepository.save(result);
        
        return new StartResponse("success", result.getId(), examId);
    }


    public SyncResponse syncAttempt(Long studentId, SyncRequest request) {
        Result result = resultRepository.findByIdAndStudentId(request.getResultId(), studentId)
                .orElseThrow(() -> new BaseException("Result not found", HttpStatus.NOT_FOUND));
                
        ExamMetadataDto metadata = examServiceClient.getExamMetadata(request.getExamId());

        long elapsedSeconds = Duration.between(result.getStartTime(), LocalDateTime.now()).getSeconds();
        long remainingSeconds = (metadata.getDuration() * 60) - elapsedSeconds;

        if (remainingSeconds < -120) {
            return new SyncResponse("time_over", 0L, 0);
        }

        int savedCount = 0;
        if (request.getAnswers() != null && !request.getAnswers().isEmpty()) {
            SyncMessage msg = new SyncMessage(result.getId(), studentId, request.getExamId(), request.getAnswers());
            
            kafkaTemplate.send("answer-sync-topic", msg);
            savedCount = request.getAnswers().size();
        }

        return new SyncResponse("active", remainingSeconds, savedCount);
    }


    /*
     * FINAL EXAM SUBMISSION
     *
     * Important changes:
     * 1. Validate that the exam is still IN_PROGRESS.
     * 2. Set PENDING_GRADING.
     * 3. saveAndFlush() to make sure the status is persisted immediately.
     * 4. Send submission to Kafka.
     * 5. Log Kafka success/failure.
     */
    @Transactional
    public void submitAttempt(Long studentId, SubmitRequest request) {
        Result result = resultRepository.findByIdAndStudentId(request.getResultId(), studentId)
                .orElseThrow(() -> new BaseException("Result not found", HttpStatus.NOT_FOUND));
                
        /* Prevent duplicate submission. */
        if (!"IN_PROGRESS".equals(result.getStatus())) {
            throw new BaseException("Exam has already been submitted.", HttpStatus.BAD_REQUEST);
        }

        /* Check if the time has exceeded the duration + 120 seconds */
        ExamMetadataDto metadata = examServiceClient.getExamMetadata(request.getExamId());
        long elapsedSeconds = Duration.between(result.getStartTime(), LocalDateTime.now()).getSeconds();
        long remainingSeconds = (metadata.getDuration() * 60) - elapsedSeconds;

        /* Mark the result as waiting for grading. */
        result.setStatus("PENDING_GRADING");
        result.setSubmittedAt(LocalDateTime.now());

        /* saveAndFlush() makes sure PENDING_GRADING
         * is actually written to the database before
         * continuing. */
        resultRepository.saveAndFlush(result);

        /* If time has exceeded the limit, discard the final submitted answers payload. 
         * This ensures only the previously auto-saved answers are graded. */
        Map<Long, Integer> finalAnswersToSubmit = (remainingSeconds < -120) ? null : request.getAnswers();

        /* Send the final submission to Kafka. */
        SubmitMessage msg = new SubmitMessage(result.getId(), finalAnswersToSubmit, studentId, request.getExamId());

        kafkaTemplate.send("exam-submission-topic", msg)
                .whenComplete((sendResult, exception) -> {
                    if (exception != null) {
                        System.err.println(
                                "================================================" +
                                "\nFAILED TO SEND EXAM SUBMISSION TO KAFKA" +
                                "\nResult ID: " + result.getId() +
                                "\nStudent ID: " + studentId +
                                "\nExam ID: " + request.getExamId() +
                                "\nError: " + exception.getMessage() +
                                "\n================================================"
                        );
                    } else {
                        System.out.println(
                                "================================================" +
                                "\nEXAM SUBMISSION SENT TO KAFKA SUCCESSFULLY" +
                                "\nResult ID: " + result.getId() +
                                "\nStudent ID: " + studentId +
                                "\nExam ID: " + request.getExamId() +
                                "\n================================================"
                        );
                    }
                });
    }


    /*
     * AUTO-SAVE ANSWERS
     *
     * No changes to the basic logic here.
     */
    @KafkaListener(topics = "answer-sync-topic", groupId = "alphabitagama-group")
    @Transactional
    public void processAnswerSync(SyncMessage message) {
        System.out.println("Kafka Listener: Received answer sync for Result ID: " + message.getResultId());
        
        for (Map.Entry<Long, Integer> entry : message.getAnswers().entrySet()) {
            studentAnswerRepository.upsertAnswer(
                    message.getStudentId(), message.getResultId(), entry.getKey(), entry.getValue());
        }
    }


    /* FINAL SUBMISSION + GRADING
     * This is the important part for the PENDING_GRADING issue.  */
    @KafkaListener(topics = "exam-submission-topic", groupId = "alphabitagama-group")
    @Transactional
    public void processExamSubmission(SubmitMessage message) {
        System.out.println(
            "================================================" +
            "\nKafka Listener: Received exam submission for: " +
            "\nResult ID: " + message.getResultId() +
            "\nStudent ID: " + message.getStudentId() +
            "\nExam ID: " + message.getExamId() +
            "\n================================================"
        );
        try {
            /* 1. Find result. */
            Result result = resultRepository.findById(message.getResultId())
                            .orElseThrow(() -> new BaseException("Result not found", HttpStatus.NOT_FOUND));

            /* 2. Prevent duplicate grading. */
            if ("GRADED".equals(result.getStatus())) {
                System.out.println("Result already graded. Result ID: " + message.getResultId());
                return;
            }

            /* 3. Save the final answers from the submission.
             * This is important because the last autosave request
             * may not have reached the database yet. */
            if (message.getAnswers() != null && !message.getAnswers().isEmpty()) {
                for (Map.Entry<Long, Integer> entry : message.getAnswers().entrySet()) {
                    studentAnswerRepository.upsertAnswer(
                            message.getStudentId(), message.getResultId(), entry.getKey(), entry.getValue());
                }
            }
        

            /*
             * 4. Get answer key from exam-service.
             */
            System.out.println("Fetching answer key for Exam ID: " + message.getExamId());

            AnswerKeyResponse answerKey = examServiceClient.getAnswerKey(message.getExamId());

            /* 5. Validate answer key. */
            if (answerKey == null || answerKey.getAnswers() == null) {
                throw new BaseException("Answer key is empty for exam: "  + message.getExamId(), HttpStatus.INTERNAL_SERVER_ERROR);
            }

            /* 6. Fetch all student answers. */
            List<StudentAnswer> answers = studentAnswerRepository.findByResultId(message.getResultId());

            /* 7. Calculate total score. */
            int totalScore = 0;

            for (StudentAnswer answer : answers) {
                AnswerKeyResponse.QuestionAnswerDto key = answerKey.getAnswers().get(answer.getQuestionId());
                if (key != null && answer.getSelectedOption() != null && answer.getSelectedOption() != 0) {

                    /* Correct answer. */
                    if (answer.getSelectedOption().equals(key.getCorrectOption())) {
                        totalScore += key.getMarks();
                        }

                    /* Wrong answer. */
                    else {
                        totalScore -= key.getNegativeMarks();
                    }
                }
            }

            /*  8. Mark result as graded. */
            result.setTotalScore(totalScore);
            result.setStatus("GRADED");
            resultRepository.save(result);

            /*  9. Success log. */
            System.out.println(
                    "================================================" +
                    "\nEXAM GRADED SUCCESSFULLY" +
                    "\nResult ID: " + message.getResultId() +
                    "\nStudent ID: " + message.getStudentId() +
                    "\nExam ID: " + message.getExamId() +
                    "\nTotal Score: " + totalScore +
                    "\nStatus: GRADED" +
                    "\n================================================"
            );


        } catch (Exception e) {
            /*
             * This is intentionally logged and re-thrown.
             * Re-throwing allows Spring Kafka's error handling
             * mechanism to know that processing failed.
             */
            System.err.println(
                    "================================================" +
                    "\nERROR WHILE GRADING EXAM" +
                    "\nResult ID: " + message.getResultId() +
                    "\nStudent ID: " + message.getStudentId() +
                    "\nExam ID: " + message.getExamId() +
                    "\nError: " + e.getMessage() +
                    "\n================================================"
            );
            throw e;
        }
    }
}
