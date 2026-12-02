package com.codequest.controller;

import com.codequest.model.*;
import com.codequest.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/content")
public class ContentController {

    @Autowired private TopicRepository topicRepo;
    @Autowired private QuestionRepository questionRepo;
    @Autowired private InterviewQuestionRepository interviewRepo;

    @GetMapping("/topics")
    public List<Map<String, Object>> getTopics(@RequestParam(required = false) String level) {
        List<Topic> topics = (level != null && !level.equalsIgnoreCase("ALL"))
                ? topicRepo.findByLevel(level.toUpperCase())
                : topicRepo.findAll();

        List<Map<String, Object>> result = new ArrayList<>();
        for (Topic t : topics) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", t.getId());
            item.put("title", t.getTitle());
            item.put("level", t.getLevel());
            item.put("description", t.getDescription());
            item.put("mcqCount", questionRepo.countByTopicIdAndType(t.getId(), "MCQ"));
            item.put("blankCount", questionRepo.countByTopicIdAndType(t.getId(), "FILL_BLANK"));
            item.put("puzzleCount", questionRepo.countByTopicIdAndType(t.getId(), "PUZZLE"));
            item.put("codeCount", questionRepo.countByTopicIdAndType(t.getId(), "CODE_PRACTICE"));
            item.put("interviewCount", interviewRepo.countByTopicId(t.getId()));
            result.add(item);
        }
        return result;
    }

    @GetMapping("/questions/{topicId}/{type}")
    public List<Question> getQuestions(@PathVariable Long topicId, @PathVariable String type) {
        return questionRepo.findByTopicIdAndType(topicId, type.toUpperCase());
    }

    @GetMapping("/interview/{topicId}")
    public List<InterviewQuestion> getInterviewQuestions(@PathVariable Long topicId) {
        return interviewRepo.findByTopicId(topicId);
    }

    @GetMapping("/stats")
    public Map<String, Long> getStats() {
        Map<String, Long> stats = new LinkedHashMap<>();
        stats.put("totalTopics", topicRepo.count());
        stats.put("totalQuestions", questionRepo.count());
        stats.put("totalInterview", interviewRepo.count());
        return stats;
    }
}
