package com.mapmyfit.quiz_backend.quizapp.service.impl;

import com.mapmyfit.quiz_backend.constants.HttpConstants;
import com.mapmyfit.quiz_backend.payload.GenericResponse;
import com.mapmyfit.quiz_backend.quizapp.dtos.*;
import com.mapmyfit.quiz_backend.quizapp.entity.*;
import com.mapmyfit.quiz_backend.quizapp.enums.CategoryEnum;
import com.mapmyfit.quiz_backend.quizapp.repository.PyqRepository;
import com.mapmyfit.quiz_backend.quizapp.repository.QuestionRepo;
import com.mapmyfit.quiz_backend.quizapp.repository.ScoreRepository;
import com.mapmyfit.quiz_backend.quizapp.service.PyqService;
import com.mapmyfit.quiz_backend.quizapp.service.QuestionService;
import com.mapmyfit.quiz_backend.quizapp.service.UserScoreService;
import com.mapmyfit.quiz_backend.subscription.entity.UserSubscription;
import com.mapmyfit.quiz_backend.subscription.repository.UserSubscriptionRepository;
import com.mapmyfit.quiz_backend.user.entity.User;
import com.mapmyfit.quiz_backend.user.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@Slf4j
public class PyqServiceImpl implements PyqService {
    private final PyqRepository pyqRepository;
    private final QuestionRepo questionRepo;
    private final UserRepository userRepository;
    private final UserSubscriptionRepository userSubscriptionRepository;
    private final UserScoreService userScoreService;
    private final QuestionService questionService;
    private final ScoreRepository scoreRepository;

    public PyqServiceImpl(PyqRepository pyqRepository, QuestionRepo questionRepo, UserRepository userRepository, UserSubscriptionRepository userSubscriptionRepository, UserScoreService userScoreService, QuestionService questionService, ScoreRepository scoreRepository) {
        this.pyqRepository = pyqRepository;
        this.questionRepo = questionRepo;
        this.userRepository = userRepository;
        this.userSubscriptionRepository = userSubscriptionRepository;
        this.userScoreService = userScoreService;
        this.questionService = questionService;
        this.scoreRepository = scoreRepository;
    }


    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email);
    }

    private UserSubscription getCurrentUserSubscription() {
        User user = getCurrentUser();
        return userSubscriptionRepository.findUserSubscriptionByUserId(user.getId());
    }

    private QuizResponseDto getQuizResponseDto(Pyq pyq) {
        QuizResponseDto responseDto = new QuizResponseDto();
        responseDto.setId(pyq.getId());
        responseDto.setTitle(pyq.getTitle());
        responseDto.setDescription(pyq.getDescription());
        responseDto.setCategory(pyq.getCategory().getDisplayName());
        responseDto.setTimeLimit(pyq.getTimeLimit());
        responseDto.setLength(pyq.getQuestionsIds().size());
        responseDto.setYear(pyq.getYear());
        return responseDto;
    }

    @Override
    public GenericResponse<?> createPyq(CreatePyqDto createPyqDto) {
        try {
            List<String> questions = questionRepo.findRandomQuestionsByCategory(createPyqDto.getCategory(), createPyqDto.getNumOfQuestions());

            if (questions.isEmpty()){
                return new GenericResponse<>(HttpConstants.FAILURE, "No questions found for the specified category", null);
            }

            Pyq pyq = new Pyq();
            pyq.setTitle(createPyqDto.getTitle());
            pyq.setDescription(createPyqDto.getDescription());
            pyq.setCategory(CategoryEnum.getByDisplayName(createPyqDto.getCategory()));
            pyq.setQuestionsIds(questions);
            pyq.setTimeLimit(createPyqDto.getTimeLimit());
            pyq.setQuestionsIds(questions);
            pyq.setYear(createPyqDto.getYear());
            pyqRepository.save(pyq);
            return new GenericResponse<>(HttpConstants.SUCCESS, "Quiz created successfully", pyq);
        } catch (Exception e) {
            log.error("Error creating PYQ: {}", e.getMessage(), e);
            return new GenericResponse<>(HttpConstants.FAILURE, "Error creating PYQ: " + e.getMessage(), null);
        }
    }

    @Override
    public GenericResponse<?> getPyqQuestions(String id) {
        try {
            UserSubscription userSubscription = getCurrentUserSubscription();
            if (userSubscription == null) {
                return new GenericResponse<>(HttpConstants.FAILURE, "You need an active subscription to access PYQs", null);
            }
            Optional<Pyq> pyq = pyqRepository.findById(id);
            if(pyq.isEmpty()){
                return new GenericResponse<>(HttpConstants.FAILURE, "PYQ not found", null);
            }
            List<String> questionsFromDB = pyq.get().getQuestionsIds();
            List<QuestionWrapper> questionsForUser = new ArrayList<>();
            for(String qId : questionsFromDB){
                Question q = questionRepo.findById(qId).get();
                QuestionWrapper qw = new QuestionWrapper(q.getId(), q.getQuestionTitle(), q.getOption1(), q.getOption2(), q.getOption3(), q.getOption4());
                questionsForUser.add(qw);
            }
            QuizResponseDto quizResponseDto = getQuizResponseDto(pyq.get());
            quizResponseDto.setQuiz(questionsForUser);
            return new GenericResponse<>(HttpConstants.SUCCESS, "PYQ questions retrieved successfully", quizResponseDto);
        } catch (Exception e) {
            log.error("Error retrieving PYQ questions: {}", e.getMessage(), e);
            return new GenericResponse<>(HttpConstants.FAILURE, "Error retrieving PYQ questions: " + e.getMessage(), null);
        }
    }

    @Override
    public GenericResponse<?> getPyq(String id) {
        try{
            UserSubscription userSubscription = getCurrentUserSubscription();
            if (userSubscription == null) {
                return new GenericResponse<>(HttpConstants.FAILURE, "You need an active subscription to access PYQs", null);
            }
            Optional<Pyq> pyq = pyqRepository.findById(id);
            if(pyq.isEmpty()){
                return new GenericResponse<>(HttpConstants.FAILURE, "PYQ not found", null);
            }
            return new GenericResponse<>(HttpConstants.SUCCESS, "PYQ retrieved successfully", getQuizResponseDto(pyq.get()));
        } catch (Exception e) {
            log.error("Error retrieving PYQ: {}", e.getMessage(), e);
            return new GenericResponse<>(HttpConstants.FAILURE, "Error retrieving PYQ: " + e.getMessage(), null);
        }
    }

    @Override
    public GenericResponse<?> calculateResult(SubmitPyqDto submitPyqDto) {
        try {
            Optional<Pyq> pyq = pyqRepository.findById(submitPyqDto.getPyqId());
            if (pyq.isEmpty()) {
                return new GenericResponse<>(HttpConstants.FAILURE, "PYQ not found", null);
            }
            List<String> questionsIds = pyq.get().getQuestionsIds();
            CalculateResultResponse calculateResultResponse = questionService.calculateResult(questionsIds, submitPyqDto.getSelectedAnswers());
            User user = getCurrentUser();
            userScoreService.saveUserScorePyq(user.getId(), pyq.get().getId(), calculateResultResponse.getRight(), questionsIds.size(), calculateResultResponse.getQuestions());
            return new GenericResponse<>(HttpConstants.SUCCESS, "PYQ calculated successfully", calculateResultResponse);
        } catch (Exception e) {
            log.error("Error calculating PYQ result: {}", e.getMessage(), e);
            return new GenericResponse<>(HttpConstants.FAILURE, "Error calculating PYQ result: " + e.getMessage(), null);
        }
    }

    @Override
    public GenericResponse<?> getAllPyq(String category, int pageNo) {
        try {
            UserSubscription userSubscription = getCurrentUserSubscription();
            if (userSubscription == null) {
                return new GenericResponse<>(HttpConstants.FAILURE, "You need an active subscription to access PYQs", null);
            }
            int pageSize = 10;
            Pageable pageable = PageRequest.of(pageNo, pageSize);
            Page<Pyq> pyqPage;
            if (category == null || category.trim().isEmpty() || category.equalsIgnoreCase("all")) {
                pyqPage = pyqRepository.findAll(pageable);
            } else {
                CategoryEnum categoryEnum = CategoryEnum.getByDisplayName(category);
                if (categoryEnum == null) {
                    return new GenericResponse<>(HttpConstants.FAILURE, "Invalid category provided", null);
                }
                pyqPage = pyqRepository.findByCategory(categoryEnum, pageable);
            }
            List<Pyq> pyq = pyqPage.getContent();

            pyq.forEach(pyq1 -> {
                pyq1.setLocked(false);
                pyq1.setQuestionsIds(null);
            });

            AllPyqResponseDto allPyqResponseDto = new AllPyqResponseDto();
            allPyqResponseDto.setPyqs(pyq);
            allPyqResponseDto.setTotalPages(pyqPage.getTotalPages());
            allPyqResponseDto.setCurrentPage(pyqPage.getNumber());
            allPyqResponseDto.setTotalElements(pyqPage.getTotalElements());
            allPyqResponseDto.setPageSize(pyqPage.getSize());
            allPyqResponseDto.setHasNext(pyqPage.hasNext());
            allPyqResponseDto.setHasPrevious(pyqPage.hasPrevious());

            return new GenericResponse<>(HttpConstants.SUCCESS, "PYQs retrieved successfully", allPyqResponseDto);
        } catch (Exception e) {
            log.error("Error retrieving PYQs: {}", e.getMessage(), e);
            return new GenericResponse<>(HttpConstants.FAILURE, "Error retrieving PYQs: " + e.getMessage(), null);
        }
    }

    @Override
    public GenericResponse<?> getRecentPyq() {
        try {
            UserScore recentScores = userScoreService.getRecentScores();
            if (recentScores == null || recentScores.getQuizScoreId().isEmpty()) {
                return new GenericResponse<>(HttpConstants.FAILURE, "No recent quizzes found", null);
            }
            List<RecentQuizResponseDto> recentQuizzes = new ArrayList<>();
            for (String scoreId : recentScores.getPyqScoreId()) {
                if(recentQuizzes.size()> 5) {
                    break;
                }
                Optional<Score> score = scoreRepository.findById(scoreId);
                if (score.isPresent()) {
                    Optional<Pyq> pyq = pyqRepository.findById(score.get().getQuizId());
                    if (pyq.isPresent()) {
                        RecentQuizResponseDto recentQuizResponseDto = getRecentQuizResponseDto(score.get(), pyq.get());
                        recentQuizzes.add(recentQuizResponseDto);
                    }
                }
            }

            return new GenericResponse<>(HttpConstants.SUCCESS, "Recent PYQs retrieved successfully", recentQuizzes);
        }
        catch (Exception e) {
            log.error("Error retrieving recent PYQs: {}", e.getMessage(), e);
            return new GenericResponse<>(HttpConstants.FAILURE, "Error retrieving recent PYQs: " + e.getMessage(), null);
        }
    }

    private static RecentQuizResponseDto getRecentQuizResponseDto(Score score, Pyq pyq) {
        RecentQuizResponseDto recentQuizResponseDto = new RecentQuizResponseDto();
        recentQuizResponseDto.setQuizId(score.getQuizId());
        recentQuizResponseDto.setScoreId(score.getId());
        recentQuizResponseDto.setTitle(pyq.getTitle());
        recentQuizResponseDto.setDescription(pyq.getDescription());
        recentQuizResponseDto.setCategory(pyq.getCategory().getDisplayName());
        recentQuizResponseDto.setTotalQuestions(pyq.getQuestionsIds().size());
        recentQuizResponseDto.setObtainedScore(score.getObtainedScore());
        recentQuizResponseDto.setTotalScore(score.getTotalScore());
        return recentQuizResponseDto;
    }
}
