package com.codequest;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class CodeQuestApplication {
    public static void main(String[] args) {
        SpringApplication.run(CodeQuestApplication.class, args);
        System.out.println("\n====================================================");
        System.out.println("CodeQuest is running! Open http://localhost:8080");
        System.out.println("====================================================\n");
    }
}
