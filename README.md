# CodeQuest - Interactive Java Learning & Interview Prep Platform

Full-stack Java learning application built with **Java 17**, **Spring Boot 3.3.5**, **Spring Data JPA**, **MySQL**, and vanilla **HTML/CSS/JavaScript**.

## Features Included
- **User Authentication**: Sign Up for new users and Login for existing users with XP tracking.
- **10 Structured Java Topics (Basic to Advanced)**:
  1. Java Basics, Variables & Operators (Basic)
  2. Control Flow & Loops (Basic)
  3. Arrays & Strings (Basic)
  4. Object-Oriented Programming (Intermediate)
  5. Abstraction, Interfaces & Packages (Intermediate)
  6. Exception Handling & File I/O (Intermediate)
  7. Java Collections Framework (Intermediate)
  8. Java 8+ Lambdas, Streams & Optional (Advanced)
  9. Multithreading & Concurrency (Advanced)
  10. JVM Internals, Memory & Spring Core Concepts (Advanced)
- **5 Separate Learning Modes per Topic**:
  - **100 Code & Output Puzzles** (10 per topic)
  - **40 Multiple Choice Questions (MCQs)**
  - **40 Fill in the Blanks**
  - **20 Coding Practice Exercises**
  - **30 Technical Interview Questions with Model Answers**

## How to Run in VS Code
1. Extract this ZIP folder and open the `codequest` folder in **VS Code**.
2. Make sure **MySQL Server** is running locally.
3. Open `src/main/resources/application.properties` and update your MySQL username and password:
   ```properties
   spring.datasource.username=root
   spring.datasource.password=your_mysql_password
   ```
   *(The database `codequest_db` will be created automatically on startup.)*
4. Open `src/main/java/com/codequest/CodeQuestApplication.java` and click **Run** above the `main` method (or run `mvn spring-boot:run` in the VS Code terminal).
5. Open your browser to **http://localhost:8080**.
