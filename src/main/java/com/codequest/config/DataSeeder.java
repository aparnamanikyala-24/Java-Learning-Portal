package com.codequest.config;

import com.codequest.model.*;
import com.codequest.repository.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import java.io.InputStream;
import java.util.*;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner initDatabase(TopicRepository topicRepo,
                                   QuestionRepository questionRepo,
                                   InterviewQuestionRepository interviewRepo) {
        return args -> {
            if (topicRepo.count() > 0) return;

            ObjectMapper mapper = new ObjectMapper();
            try (InputStream is = new ClassPathResource("curriculum.json").getInputStream()) {
                JsonNode root = mapper.readTree(is);

                Map<String, Long> topicKeyToId = new HashMap<>();

                // 1. Seed Topics
                for (JsonNode tNode : root.get("topics")) {
                    Topic saved = topicRepo.save(new Topic(
                            tNode.get("title").asText(),
                            tNode.get("level").asText(),
                            tNode.get("description").asText()
                    ));
                    topicKeyToId.put(tNode.get("key").asText(), saved.getId());
                }

                List<Question> allQuestions = new ArrayList<>();

                // 2. Seed 100 Puzzles (10 per topic)
                JsonNode puzzlesObj = root.get("puzzles");
                Iterator<Map.Entry<String, JsonNode>> fields = puzzlesObj.fields();
                while (fields.hasNext()) {
                    Map.Entry<String, JsonNode> entry = fields.next();
                    Long topicId = topicKeyToId.get(entry.getKey());
                    for (JsonNode pArr : entry.getValue()) {
                        allQuestions.add(new Question(
                                topicId,
                                "PUZZLE",
                                pArr.get(0).asText(),
                                pArr.get(1).asText(),
                                null, null, null, null,
                                pArr.get(2).asText(),
                                pArr.get(3).asText()
                        ));
                    }
                }

                // 3. Seed MCQs
                for (JsonNode mArr : root.get("mcqs")) {
                    Long topicId = topicKeyToId.get(mArr.get(0).asText());
                    allQuestions.add(new Question(
                            topicId,
                            "MCQ",
                            mArr.get(1).asText(),
                            null,
                            mArr.get(2).asText(),
                            mArr.get(3).asText(),
                            mArr.get(4).asText(),
                            mArr.get(5).asText(),
                            mArr.get(6).asText(),
                            mArr.get(7).asText()
                    ));
                }

                // 4. Seed Fill in the Blanks
                for (JsonNode bArr : root.get("blanks")) {
                    Long topicId = topicKeyToId.get(bArr.get(0).asText());
                    allQuestions.add(new Question(
                            topicId,
                            "FILL_BLANK",
                            bArr.get(1).asText(),
                            bArr.get(2).asText(),
                            null, null, null, null,
                            bArr.get(3).asText(),
                            bArr.get(4).asText()
                    ));
                }

                // 5. Seed Code Practice
                for (JsonNode cArr : root.get("codePractice")) {
                    Long topicId = topicKeyToId.get(cArr.get(0).asText());
                    allQuestions.add(new Question(
                            topicId,
                            "CODE_PRACTICE",
                            cArr.get(1).asText(),
                            cArr.get(2).asText(),
                            null, null, null, null,
                            cArr.get(3).asText(),
                            cArr.get(4).asText()
                    ));
                }

                questionRepo.saveAll(allQuestions);

                // 6. Seed Interview Questions
                List<InterviewQuestion> allInterviews = new ArrayList<>();
                for (JsonNode iArr : root.get("interviewQuestions")) {
                    Long topicId = topicKeyToId.get(iArr.get(0).asText());
                    allInterviews.add(new InterviewQuestion(
                            topicId,
                            iArr.get(1).asText(),
                            iArr.get(2).asText(),
                            iArr.get(3).asText(),
                            iArr.get(4).asText()
                    ));
                }
                interviewRepo.saveAll(allInterviews);

                System.out.println("Seeded " + topicRepo.count() + " topics, "
                        + questionRepo.count() + " interactive challenges (including 100 puzzles), and "
                        + interviewRepo.count() + " interview questions!");
            }
        };
    }
}
