package com.mapmyfit.quiz_backend.quizapp.service.impl;

import com.mapmyfit.quiz_backend.constants.HttpConstants;
import com.mapmyfit.quiz_backend.exception.UnsubscribedUserException;
import com.mapmyfit.quiz_backend.payload.GenericResponse;
import com.mapmyfit.quiz_backend.quizapp.dtos.*;
import com.mapmyfit.quiz_backend.quizapp.entity.*;
import com.mapmyfit.quiz_backend.quizapp.enums.CategoryEnum;
import com.mapmyfit.quiz_backend.quizapp.repository.QuestionRepo;
import com.mapmyfit.quiz_backend.quizapp.repository.QuizRepo;
import com.mapmyfit.quiz_backend.quizapp.repository.ScoreRepository;
import com.mapmyfit.quiz_backend.quizapp.service.QuestionService;
import com.mapmyfit.quiz_backend.quizapp.service.QuizService;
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

import java.util.*;

@Service
@Slf4j
public class QuizServiceImpl implements QuizService {

    private final QuizRepo quizDao;
    private final QuestionRepo questionRepo;
    private final UserSubscriptionRepository userSubscriptionRepository;
    private final UserRepository userRepository;
    private final UserScoreService userScoreService;
    private final QuestionService questionService;
    private final ScoreRepository scoreRepository;

    public QuizServiceImpl(QuizRepo quizDao, QuestionRepo questionRepo, UserSubscriptionRepository userSubscriptionRepository, UserRepository userRepository, UserScoreService userScoreService, QuestionService questionService, ScoreRepository scoreRepository) {
        this.quizDao = quizDao;
        this.questionRepo = questionRepo;
        this.userSubscriptionRepository = userSubscriptionRepository;
        this.userRepository = userRepository;
        this.userScoreService = userScoreService;
        this.questionService = questionService;
        this.scoreRepository = scoreRepository;
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email);
    }

    private void checkCurrentUserSubscription() {
        User user = getCurrentUser();
        UserSubscription subscription = userSubscriptionRepository.findUserSubscriptionByUserId(user.getId());
        if (subscription == null) {
            throw new UnsubscribedUserException();
        }
    }

    private QuizResponseDto getQuizResponseDto(Quiz quiz) {
        QuizResponseDto quizResponseDto = new QuizResponseDto();
        quizResponseDto.setId(quiz.getId());
        quizResponseDto.setTitle(quiz.getTitle());
        quizResponseDto.setDescription(quiz.getDescription());
        quizResponseDto.setCategory(quiz.getCategory().getDisplayName());
        quizResponseDto.setTimeLimit(quiz.getTimeLimit());
        quizResponseDto.setLength(quiz.getQuestionsIds().size());
        quizResponseDto.setLocked(false);
        return quizResponseDto;
    }

    @Override
    public GenericResponse<?> getQuiz(String id) {
        try {
            checkCurrentUserSubscription();
            Optional<Quiz> quiz = quizDao.findById(id);
            if (quiz.isEmpty()) {
                return new GenericResponse<>(HttpConstants.FAILURE, "Quiz not found", null);
            }

            return new GenericResponse<>(HttpConstants.SUCCESS, "Questions fetched successfully", getQuizResponseDto(quiz.get()));
        } catch (Exception e) {
            log.error("Error fetching questions: {}", e.getMessage(), e);
            return new GenericResponse<>(HttpConstants.FAILURE, "Error fetching questions: " + e.getMessage(), null);
        }
    }

    public GenericResponse<?> createQuiz(CreateQuizDto createQuizDto) {
        try {
            List<String> questions = new ArrayList<>();

            for (QuestionCategoryAndNo questionCategoryAndNo : createQuizDto.getCategoriesAndNo()){
                questions.addAll(questionRepo.findRandomQuestionsByCategory(questionCategoryAndNo.getCategory(), questionCategoryAndNo.getNumOfQuestions()));
            }

            if (questions.isEmpty()) {
                return new GenericResponse<>(HttpConstants.FAILURE, "Not enough questions for this category", null);
            }

            Quiz quiz = new Quiz();
            quiz.setTitle(createQuizDto.getTitle());
            quiz.setDescription(createQuizDto.getDescription());
            quiz.setCategory(CategoryEnum.getByDisplayName(createQuizDto.getQuizCategory()));
            quiz.setTimeLimit(createQuizDto.getTimeLimit());
            quiz.setQuestionsIds(questions);
            quizDao.save(quiz);
            return new GenericResponse<>(HttpConstants.SUCCESS, "Quiz created successfully", quiz);
        } catch (Exception e) {
            log.error("Error creating quiz: {}", e.getMessage(), e);
            return new GenericResponse<>(HttpConstants.FAILURE, "Error creating quiz: " + e.getMessage(), null);
        }
    }

    public GenericResponse<?> getQuizQuestions(String id) {
        try {
            checkCurrentUserSubscription();
            Optional<Quiz> quiz = quizDao.findById(id);
            if (quiz.isEmpty()) {
                return new GenericResponse<>(HttpConstants.FAILURE, "Quiz not found", null);
            }
            List<String> questionsFromDB = quiz.get().getQuestionsIds();
            List<QuestionWrapper> questionsForUser = new ArrayList<>();
            for(String qId : questionsFromDB){
                Question q = questionRepo.findById(qId).get();
                QuestionWrapper qw = new QuestionWrapper(q.getId(), q.getQuestionTitle(), q.getOption1(), q.getOption2(), q.getOption3(), q.getOption4());
                questionsForUser.add(qw);
            }

            QuizResponseDto quizResponseDto = getQuizResponseDto(quiz.get());
            quizResponseDto.setQuiz(questionsForUser);

            return new GenericResponse<>(HttpConstants.SUCCESS, "Questions fetched successfully", quizResponseDto);
        } catch (Exception e) {
            log.error("Error fetching questions: {}", e.getMessage(), e);
            return new GenericResponse<>(HttpConstants.FAILURE, "Error fetching questions: " + e.getMessage(), null);
        }
    }

    public GenericResponse<?> calculateResult(SubmitQuizDto submitQuizDto) {
        try {
            Optional<Quiz> quiz = quizDao.findById(submitQuizDto.getQuizId());
            if (quiz.isEmpty()) {
                return new GenericResponse<>(HttpConstants.FAILURE, "Quiz not found", null);
            }
            List<String> questionsIds = quiz.get().getQuestionsIds();
            CalculateResultResponse calculateResultResponse = questionService.calculateResult(questionsIds, submitQuizDto.getSelectedAnswers());
            String email = SecurityContextHolder.getContext().getAuthentication().getName();
            User user = userRepository.findByEmail(email);
            userScoreService.saveUserScoreQuiz(user.getId(), submitQuizDto.getQuizId(), calculateResultResponse.getRight(), quiz.get().getQuestionsIds().size(), calculateResultResponse.getQuestions());
            return new GenericResponse<>(HttpConstants.SUCCESS, "Result calculated successfully", calculateResultResponse);
        } catch (Exception e) {
            log.error("Error calculating result: {}", e.getMessage(), e);
            return new GenericResponse<>(HttpConstants.FAILURE, "Error calculating result: " + e.getMessage(), null);
        }
    }

    @Override
    public GenericResponse<?> getAllQuizzes(String category, int pageNo) {
        try {
            String email = SecurityContextHolder.getContext().getAuthentication().getName();
            User user = userRepository.findByEmail(email);
            UserSubscription subscription = userSubscriptionRepository.findUserSubscriptionByUserId(user.getId());

            int pageSize = 10;
            Pageable pageable = PageRequest.of(pageNo, pageSize);

            Page<Quiz> quizPage;

            if (category == null || category.trim().isEmpty() || category.equalsIgnoreCase("all")) {
                quizPage = quizDao.findAll(pageable);
            } else {
                CategoryEnum categoryEnum = CategoryEnum.getByDisplayName(category);
                if (categoryEnum == null) {
                    return new GenericResponse<>(HttpConstants.FAILURE, "Invalid category provided", null);
                }
                quizPage = quizDao.findByCategory(categoryEnum, pageable);
            }

            List<Quiz> quizzes = quizPage.getContent();
            boolean isSubscribed = subscription != null;

            quizzes.forEach(quiz -> {
                quiz.setLocked(!isSubscribed);
                quiz.setQuestionsIds(null);
            });

            AllQuizResponseDto allQuizResponseDto = new AllQuizResponseDto();
            allQuizResponseDto.setQuizzes(quizzes);
            allQuizResponseDto.setCurrentPage(quizPage.getNumber());
            allQuizResponseDto.setTotalPages(quizPage.getTotalPages());
            allQuizResponseDto.setTotalElements(quizPage.getTotalElements());
            allQuizResponseDto.setHasNext(quizPage.hasNext());
            allQuizResponseDto.setHasPrevious(quizPage.hasPrevious());
            allQuizResponseDto.setPageSize(quizPage.getSize());

            return new GenericResponse<>(HttpConstants.SUCCESS, "Quizzes fetched successfully", allQuizResponseDto);
        } catch (Exception e) {
            log.error("Error fetching quizzes: {}", e.getMessage(), e);
            return new GenericResponse<>(HttpConstants.FAILURE, "Error fetching quizzes: " + e.getMessage(), null);
        }
    }

    @Override
    public GenericResponse<?> getCategories() {
        try {
            CategoryEnum[] categoryEnums = CategoryEnum.values();
            List<String> categories = new ArrayList<>(Collections.singleton("All"));
            for (CategoryEnum category : categoryEnums) {
                categories.add(category.getDisplayName());
            }
            return new GenericResponse<>(HttpConstants.SUCCESS, "Categories fetched successfully", categories);
        } catch (Exception e) {
            log.error("Error fetching categories: {}", e.getMessage(), e);
            return new GenericResponse<>(HttpConstants.FAILURE, "Error fetching categories: " + e.getMessage(), null);
        }
    }

    @Override
    public GenericResponse<?> getRecentQuiz() {
        try {
            UserScore recentScores = userScoreService.getRecentScores();
            if (recentScores == null || recentScores.getQuizScoreId().isEmpty()) {
                return new GenericResponse<>(HttpConstants.FAILURE, "No recent quizzes found", null);
            }
            List<RecentQuizResponseDto> recentQuizzes = new ArrayList<>();
            for (String scoreId : recentScores.getQuizScoreId()) {
                if(recentQuizzes.size()> 5) {
                    break;
                }
                Optional<Score> score = scoreRepository.findById(scoreId);
                if (score.isPresent()){
                    Optional<Quiz> quiz = quizDao.findById(score.get().getQuizId());
                    if (quiz.isPresent()) {
                        RecentQuizResponseDto recentQuizResponseDto = getRecentQuizResponseDto(score.get(), quiz);
                        recentQuizzes.add(recentQuizResponseDto);
                    }
                }
            }

            return new GenericResponse<>(HttpConstants.SUCCESS, "Recent quizzes fetched successfully", recentQuizzes);
        } catch (Exception e) {
            log.error("Error fetching recent quizzes: {}", e.getMessage(), e);
            return new GenericResponse<>(HttpConstants.FAILURE, "Error fetching recent quizzes: " + e.getMessage(), null);
        }
    }

    private static RecentQuizResponseDto getRecentQuizResponseDto(Score score, Optional<Quiz> quiz) {
        if (quiz.isEmpty()) {
            return null;
        }
        RecentQuizResponseDto recentQuizResponseDto = new RecentQuizResponseDto();
        recentQuizResponseDto.setQuizId(quiz.get().getId());
        recentQuizResponseDto.setScoreId(score.getId());
        recentQuizResponseDto.setTitle(quiz.get().getTitle());
        recentQuizResponseDto.setDescription(quiz.get().getDescription());
        recentQuizResponseDto.setCategory(quiz.get().getCategory().getDisplayName());
        recentQuizResponseDto.setTotalQuestions(quiz.get().getQuestionsIds().size());
        recentQuizResponseDto.setObtainedScore(score.getObtainedScore());
        recentQuizResponseDto.setTotalScore(score.getTotalScore());
        return recentQuizResponseDto;
    }
}