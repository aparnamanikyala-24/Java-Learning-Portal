package com.codequest.model;

import jakarta.persistence.*;

@Entity
@Table(name = "interview_questions")
public class InterviewQuestion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long topicId;
    private String difficulty;

    @Column(length = 1000)
    private String question;

    @Column(length = 2500)
    private String modelAnswer;

    @Column(length = 1000)
    private String keyPoints;

    public InterviewQuestion() {}

    public InterviewQuestion(Long topicId, String difficulty, String question, String modelAnswer, String keyPoints) {
        this.topicId = topicId;
        this.difficulty = difficulty;
        this.question = question;
        this.modelAnswer = modelAnswer;
        this.keyPoints = keyPoints;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getTopicId() { return topicId; }
    public void setTopicId(Long topicId) { this.topicId = topicId; }
    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }
    public String getQuestion() { return question; }
    public void setQuestion(String question) { this.question = question; }
    public String getModelAnswer() { return modelAnswer; }
    public void setModelAnswer(String modelAnswer) { this.modelAnswer = modelAnswer; }
    public String getKeyPoints() { return keyPoints; }
    public void setKeyPoints(String keyPoints) { this.keyPoints = keyPoints; }
}
