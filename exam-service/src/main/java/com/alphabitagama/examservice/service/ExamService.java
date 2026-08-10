package com.alphabitagama.examservice.service;

import com.alphabitagama.common.exception.BaseException;
import com.alphabitagama.common.exception.ResourceNotFoundException;
import com.alphabitagama.examservice.dto.ExamDtos.*;
import com.alphabitagama.examservice.entity.Exam;
import com.alphabitagama.examservice.entity.Option;
import com.alphabitagama.examservice.entity.Question;
import com.alphabitagama.examservice.repository.ExamRepository;
import com.alphabitagama.examservice.repository.OptionRepository;
import com.alphabitagama.examservice.repository.QuestionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ExamService {

    private final ExamRepository examRepository;
    private final QuestionRepository questionRepository;
    private final OptionRepository optionRepository;

    // --- ADMIN METHODS ---

    @Transactional
    public ExamResponse createExam(ExamRequest request) {
        Exam exam = new Exam();
        mapExamRequestToEntity(request, exam);
        exam = examRepository.save(exam);
        return mapToExamResponse(exam);
    }

    @Transactional
    public ExamResponse updateExam(Long id, ExamRequest request) {
        Exam exam = examRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Exam not found"));
        mapExamRequestToEntity(request, exam);
        return mapToExamResponse(examRepository.save(exam));
    }

    @Transactional
    public void deleteExam(Long id) {
        examRepository.deleteById(id);
    }

    @Transactional
    public void addQuestion(Long examId, QuestionRequest request) {
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new ResourceNotFoundException("Exam not found"));

        Question question = new Question();
        question.setExam(exam);
        question.setQuestionText(request.getQuestionText());
        question.setQuestionImageUrl(request.getQuestionImageUrl());
        question.setMarks(request.getMarks());
        question.setNegativeMarks(request.getNegativeMarks());
        question.setCorrectOption(request.getCorrectOption());
        
        List<Option> options = new ArrayList<>();
        if (request.getOptions() != null) {
            for (OptionRequest optReq : request.getOptions()) {
                Option opt = new Option();
                opt.setQuestion(question);
                opt.setOptionId(optReq.getOptionId());
                opt.setOptionText(optReq.getOptionText());
                opt.setOptionImageUrl(optReq.getOptionImageUrl());
                options.add(opt);
            }
        }
        question.setOptions(options);
        questionRepository.save(question);
    }

    @Transactional
    public void deleteQuestion(Long questionId) {
        questionRepository.deleteById(questionId);
    }

    @Transactional
    public void updateQuestion(Long questionId, QuestionRequest request) {
        // 1. Fetch the existing question and all its current options from the database.
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new ResourceNotFoundException("Question not found"));
        
        // 2. Update the basic "scalar" fields directly on the Question entity.
        question.setQuestionText(request.getQuestionText());
        question.setQuestionImageUrl(request.getQuestionImageUrl());
        question.setMarks(request.getMarks());
        question.setNegativeMarks(request.getNegativeMarks());
        question.setCorrectOption(request.getCorrectOption());

        // 3. Handle the nested List of Options
        if (request.getOptions() != null) {
            // Get IDs of incoming options
            // Step A: Extract just the optionIds (e.g., [1, 2, 3]) coming from the JSON payload.
            List<Integer> incomingOptionIds = request.getOptions().stream()
                    .map(OptionRequest::getOptionId)
                    .collect(Collectors.toList());
            
            // Delete removed options (orphanRemoval handles the actual DB deletion)
            // Step B: Remove options from the existing JPA collection that are NOT in the incoming JSON.
            // MAGIC HAPPENS HERE: Because the `Question` entity has `orphanRemoval = true` on the options list, 
            // simply removing an Option from this Java List tells Hibernate to execute an SQL DELETE statement for that row.
            question.getOptions().removeIf(o -> !incomingOptionIds.contains(o.getOptionId()));

            // Update existing or add new options
            // Step C: Loop through the options provided in the incoming JSON Request
            for (OptionRequest optReq : request.getOptions()) {

                // Try to find if this incoming option already exists in our database collection
                Option existingOption = question.getOptions().stream()
                        .filter(o -> o.getOptionId().equals(optReq.getOptionId()))
                        .findFirst()
                        .orElse(null);

                if (existingOption != null) {
                    // If it exists, we just update the text and image. 
                    // Hibernate tracks this change and will execute an SQL UPDATE.
                    existingOption.setOptionText(optReq.getOptionText());
                    existingOption.setOptionImageUrl(optReq.getOptionImageUrl());
                } else {
                    // If it DOES NOT exist, it's a new option. We create a new Java Object.
                    Option newOption = new Option();

                    // CRITICAL: We must set the parent Question on the Option (maintaining the bi-directional relationship)
                    newOption.setQuestion(question);
                    newOption.setOptionId(optReq.getOptionId());
                    newOption.setOptionText(optReq.getOptionText());
                    newOption.setOptionImageUrl(optReq.getOptionImageUrl());

                    // We add the new option to the list. Because of `CascadeType.ALL`, 
                    // Hibernate knows to execute an SQL INSERT for this new object.
                    question.getOptions().add(newOption);
                }
            }
        }
        // 4. Save the parent Question. 
        // Hibernate analyzes the differences between the original state and the new state,
        // and automatically fires all necessary SQL UPDATE, INSERT, and DELETE statements in one transaction.
        questionRepository.save(question);
    }

    @Transactional
    public void addOptionToQuestion(Long questionId, OptionRequest request) {
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new ResourceNotFoundException("Question not found"));
        Option option = new Option();
        option.setQuestion(question);
        option.setOptionId(request.getOptionId());
        option.setOptionText(request.getOptionText());
        option.setOptionImageUrl(request.getOptionImageUrl());
        optionRepository.save(option);
    }

    @Transactional
    public void updateOption(Long optionId, OptionRequest request) {
        Option option = optionRepository.findById(optionId)
                .orElseThrow(() -> new ResourceNotFoundException("Option not found"));
        option.setOptionId(request.getOptionId());
        option.setOptionText(request.getOptionText());
        option.setOptionImageUrl(request.getOptionImageUrl());
        optionRepository.save(option);
    }

    @Transactional
    public void deleteOption(Long optionId) {
        optionRepository.deleteById(optionId);
    }

    @Transactional(readOnly = true)
    public List<ExamResponse> getAllExamsForAdmin() {
        return examRepository.findAll()
                .stream()
                .map(this::mapToExamResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<QuestionAdminResponse> getQuestionsForExam(Long examId) {
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new ResourceNotFoundException("Exam not found"));
        
        return exam.getQuestions().stream().map(q -> {
            QuestionAdminResponse resp = new QuestionAdminResponse();
            resp.setId(q.getId());
            resp.setQuestionText(q.getQuestionText());
            resp.setQuestionImageUrl(q.getQuestionImageUrl());
            resp.setMarks(q.getMarks());
            resp.setNegativeMarks(q.getNegativeMarks());
            resp.setCorrectOption(q.getCorrectOption());
            
            resp.setOptions(q.getOptions().stream().map(o -> {
                OptionAdminResponse opt = new OptionAdminResponse();
                opt.setId(o.getId());
                opt.setOptionId(o.getOptionId());
                opt.setOptionText(o.getOptionText());
                opt.setOptionImageUrl(o.getOptionImageUrl());
                return opt;
            }).collect(Collectors.toList()));
            
            return resp;
        }).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<OptionAdminResponse> getOptionsForQuestion(Long questionId) {
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new ResourceNotFoundException("Question not found"));
                
        return question.getOptions().stream().map(o -> {
            OptionAdminResponse opt = new OptionAdminResponse();
            opt.setId(o.getId());
            opt.setOptionId(o.getOptionId());
            opt.setOptionText(o.getOptionText());
            opt.setOptionImageUrl(o.getOptionImageUrl());
            return opt;
        }).collect(Collectors.toList());
    }

    // --- STUDENT METHODS ---

    @Transactional(readOnly = true)
    public List<ExamResponse> getAllocatedExams(String educationLevel, String courseSection) {
        return examRepository.findByExamStatusAndEducationLevelAndCourseSection("publish", educationLevel, courseSection)
                .stream()
                .map(this::mapToExamResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ExamPaperResponse getExamPaper(Long examId) {
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new ResourceNotFoundException("Exam not found"));

        ExamPaperResponse paper = new ExamPaperResponse();
        paper.setId(exam.getId());
        paper.setExamName(exam.getExamName());
        paper.setTotalMarks(exam.getTotalMarks());
        paper.setDuration(exam.getDuration());

        List<QuestionPaperResponse> questionPapers = exam.getQuestions().stream().map(q -> {
            QuestionPaperResponse qp = new QuestionPaperResponse();
            qp.setId(q.getId());
            qp.setQuestionText(q.getQuestionText());
            qp.setQuestionImageUrl(q.getQuestionImageUrl());
            qp.setMarks(q.getMarks());
            qp.setNegativeMarks(q.getNegativeMarks());
            
            List<OptionPaperResponse> optionPapers = q.getOptions().stream().map(o -> {
                OptionPaperResponse op = new OptionPaperResponse();
                op.setId(o.getId());
                op.setOptionId(o.getOptionId());
                op.setOptionText(o.getOptionText());
                op.setOptionImageUrl(o.getOptionImageUrl());
                return op;
            }).collect(Collectors.toList());
            
            qp.setOptions(optionPapers);
            return qp;
        }).collect(Collectors.toList());

        paper.setQuestions(questionPapers);
        return paper;
    }

    // --- INTERNAL METHODS ---

    @Transactional(readOnly = true)
    public ExamMetadataDto getExamMetadata(Long examId) {
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new ResourceNotFoundException("Exam not found"));
        return ExamMetadataDto.builder()
                .id(exam.getId())
                .duration(exam.getDuration())
                .maxAttempt(exam.getMaxAttempt())
                .examStatus(exam.getExamStatus())
                .educationLevel(exam.getEducationLevel())
                .courseSection(exam.getCourseSection())
                .build();
    }

    @Transactional(readOnly = true)
    public AnswerKeyResponse getAnswerKey(Long examId) {
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new ResourceNotFoundException("Exam not found"));

        Map<Long, QuestionAnswerDto> answers = new HashMap<>();
        for (Question q : exam.getQuestions()) {
            answers.put(q.getId(), new QuestionAnswerDto(q.getCorrectOption(), q.getMarks(), q.getNegativeMarks()));
        }

        return AnswerKeyResponse.builder()
                .examId(exam.getId())
                .answers(answers)
                .build();
    }

    // --- MAPPERS ---

    private void mapExamRequestToEntity(ExamRequest request, Exam exam) {
        exam.setExamName(request.getExamName());
        exam.setTotalMarks(request.getTotalMarks());
        exam.setMaxAttempt(request.getMaxAttempt());
        exam.setEducationLevel(request.getEducationLevel());
        exam.setCourseSection(request.getCourseSection());
        exam.setDuration(request.getDuration());
        exam.setExamStatus(request.getExamStatus());
        exam.setAnswerStatus(request.getAnswerStatus() != null ? request.getAnswerStatus() : "hide");
        exam.setExamType(request.getExamType() != null ? request.getExamType() : "original");
    }

    private ExamResponse mapToExamResponse(Exam exam) {
        ExamResponse resp = new ExamResponse();
        resp.setId(exam.getId());
        resp.setExamName(exam.getExamName());
        resp.setTotalMarks(exam.getTotalMarks());
        resp.setMaxAttempt(exam.getMaxAttempt());
        resp.setEducationLevel(exam.getEducationLevel());
        resp.setCourseSection(exam.getCourseSection());
        resp.setDuration(exam.getDuration());
        resp.setExamStatus(exam.getExamStatus());
        resp.setAnswerStatus(exam.getAnswerStatus());
        resp.setExamType(exam.getExamType());
        resp.setCreatedAt(exam.getCreatedAt());
        return resp;
    }
}
