package com.codequest.repository;
import com.codequest.model.InterviewQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface InterviewQuestionRepository extends JpaRepository<InterviewQuestion, Long> {
    List<InterviewQuestion> findByTopicId(Long topicId);
    long countByTopicId(Long topicId);
}
