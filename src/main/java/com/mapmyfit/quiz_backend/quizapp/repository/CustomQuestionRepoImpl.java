package com.mapmyfit.quiz_backend.quizapp.repository;

import com.mapmyfit.quiz_backend.quizapp.entity.Question;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.aggregation.MatchOperation;
import org.springframework.data.mongodb.core.aggregation.SampleOperation;
import org.springframework.stereotype.Repository;
import org.springframework.data.mongodb.core.query.Criteria;

import java.util.List;

@Repository
public class CustomQuestionRepoImpl implements CustomQuestionRepo {

    private final MongoTemplate mongoTemplate;

    public CustomQuestionRepoImpl(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public List<String> findRandomQuestionsByCategory(String category, int numQ) {
        MatchOperation match = Aggregation.match(Criteria.where("category").is(category));
        SampleOperation sample = Aggregation.sample(numQ);
        Aggregation aggregation = Aggregation.newAggregation(match, sample);

        AggregationResults<Question> results =
                mongoTemplate.aggregate(aggregation, "question", Question.class);

        return results.getMappedResults().stream().map(Question::getId).toList();
    }
}
