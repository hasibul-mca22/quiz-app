package com.mapmyfit.quiz_backend.quizapp.service.impl;

import com.mapmyfit.quiz_backend.constants.HttpConstants;
import com.mapmyfit.quiz_backend.payload.GenericResponse;
import com.mapmyfit.quiz_backend.quizapp.dtos.CalculateResultQuestion;
import com.mapmyfit.quiz_backend.quizapp.dtos.UserScoreResponseDto;
import com.mapmyfit.quiz_backend.quizapp.entity.Score;
import com.mapmyfit.quiz_backend.quizapp.entity.UserScore;
import com.mapmyfit.quiz_backend.quizapp.repository.ScoreRepository;
import com.mapmyfit.quiz_backend.quizapp.repository.UserScoreRepository;
import com.mapmyfit.quiz_backend.quizapp.service.UserScoreService;
import com.mapmyfit.quiz_backend.user.entity.User;
import com.mapmyfit.quiz_backend.user.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class UserScoreServiceImpl implements UserScoreService {
    private final UserScoreRepository userScoreRepository;
    private final UserRepository userRepository;
    private final ScoreRepository scoreRepository;

    public UserScoreServiceImpl(UserScoreRepository userScoreRepository, UserRepository userRepository, ScoreRepository scoreRepository) {
        this.userScoreRepository = userScoreRepository;
        this.userRepository = userRepository;
        this.scoreRepository = scoreRepository;
    }

    private Score createScore(String quizId, double obtainedScore, double totalScore, List<CalculateResultQuestion> submittedQuestions) {
        Score score = new Score();
        score.setQuizId(quizId);
        score.setObtainedScore(obtainedScore);
        score.setTotalScore(totalScore);
        score.setSubmittedQuestions(submittedQuestions);
        scoreRepository.save(score);
        return score;
    }

    private UserScore getUserScore(String userId) {
        UserScore userScore = userScoreRepository.findByUserId(userId);
        if (userScore == null) {
            userScore = new UserScore();
            userScore.setUserId(userId);
            userScore.setTotalScore(0);
            userScore.setObtainedScore(0);
        }
        return userScore;
    }

    @Override
    public GenericResponse<?> getUserScore() {
        try {
            String email = SecurityContextHolder.getContext().getAuthentication().getName();
            User user = userRepository.findByEmail(email);
            UserScore userScore = userScoreRepository.findByUserId(user.getId());
            if (userScore == null) {
                return new GenericResponse<>(HttpConstants.SUCCESS, "Score fetched", new UserScoreResponseDto(
                        0,
                        0
                ));
            }
            double averageScore = (userScore.getObtainedScore() / userScore.getTotalScore()) * 100;
            return new GenericResponse<>(HttpConstants.SUCCESS, "Score fetched", new UserScoreResponseDto(
                    userScore.getQuizScoreId().size() + userScore.getPyqScoreId().size(),
                    averageScore
            ));
        } catch (Exception e) {
            log.error("Error while fetching user score", e);
            return new GenericResponse<>(HttpConstants.FAILURE, "Error while fetching user score", null);
        }
    }

    @Override
    public GenericResponse<?> saveUserScoreQuiz(String userId, String quizId, double obtainedScore, double totalScore, List<CalculateResultQuestion> submittedQuestions) {
        try {
            UserScore userScore = getUserScore(userId);
            Score score = createScore(quizId, obtainedScore, totalScore, submittedQuestions);
            userScore.getQuizScoreId().add(score.getId());
            userScore.setTotalScore(userScore.getTotalScore() + totalScore);
            userScore.setObtainedScore(userScore.getObtainedScore() + obtainedScore);
            userScoreRepository.save(userScore);
            return new GenericResponse<>(HttpConstants.SUCCESS, "Scores saved", null);
        } catch (Exception e) {
            log.error("Error while saving user score", e);
            return new GenericResponse<>(HttpConstants.FAILURE, "Error while saving user score", null);
        }
    }

    @Override
    public GenericResponse<?> saveUserScorePyq(String userId, String quizId, double obtainedScore, double totalScore, List<CalculateResultQuestion> submittedQuestions) {
        try {
            UserScore userScore = getUserScore(userId);
            Score score = createScore(quizId, obtainedScore, totalScore, submittedQuestions);
            scoreRepository.save(score);
            userScore.getPyqScoreId().add(score.getId());
            userScore.setTotalScore(userScore.getTotalScore() + totalScore);
            userScore.setObtainedScore(userScore.getObtainedScore() + obtainedScore);
            userScoreRepository.save(userScore);
            return new GenericResponse<>(HttpConstants.SUCCESS, "Scores saved", null);
        } catch (Exception e) {
            log.error("Error while saving user score", e);
            return new GenericResponse<>(HttpConstants.FAILURE, "Error while saving user score", null);
        }
    }

    @Override
    public UserScore getRecentScores() {
        try {
            String email = SecurityContextHolder.getContext().getAuthentication().getName();
            User user = userRepository.findByEmail(email);
            return userScoreRepository.findByUserId(user.getId());
        } catch (Exception e) {
            log.error("Error while fetching recent quizScore", e);
            return null;
        }
    }
}
