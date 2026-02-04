# AI-Powered Interview Preparation Platform

An intelligent interview coaching system built with **Java 17** and **Spring Boot** that analyzes both **verbal** and **non-verbal** communication during mock interviews and generates **actionable feedback**.

## 🎯 Features

### 1. **Verbal Communication Analysis**
- **Speech Clarity Detection**: Evaluates the quality and clarity of speech
- **Filler Words Analysis**: Counts occurrences of "um", "uh", "like", etc.
- **Speaking Speed Calculation**: Measures WPM (Words Per Minute) for optimal pacing
- **Confidence Scoring**: Assesses speaker confidence based on multiple factors

### 2. **Non-Verbal Communication Analysis**
- **Eye Contact Scoring**: Tracks face detection and focus on camera
- **Posture Analysis**: Evaluates head tilt and body positioning
- **Body Language Assessment**: Analyzes gestures and facial expressions
- **Movement Detection**: Identifies excessive or fidgeting behaviors

### 3. **Intelligent Feedback Engine**
- **Rule-Based Coaching**: Generates actionable tips using switch-case logic
- **Personalized Recommendations**: Tailored advice based on assessment results
- **Strengths Identification**: Highlights what you're doing well
- **Improvement Areas**: Specific areas to focus on for better performance

### 4. **Interview Readiness Scoring**
```
Final Score = (Verbal Score × 0.4) + (Non-Verbal Score × 0.3) + (Clarity Score × 0.3)
```

**Readiness Levels:**
- 🎯 **Interview Ready** (80-100): Well-prepared
- ⚠️ **Average** (60-79): Room for improvement
- ❌ **Needs Improvement** (0-59): Significant preparation needed

### 5. **Session Management**
- Create and track interview sessions
- Store interview questions and responses
- Maintain comprehensive audit trail
- Review historical performance

## 📋 System Architecture

```
┌─────────────────────────────────────────────────┐
│           REST API Controllers                   │
│  (UserController, InterviewController)          │
└────────────────────┬────────────────────────────┘
                     │
┌────────────────────▼────────────────────────────┐
│         Service Layer                           │
│  (UserService, SessionService, AnalysisService)│
└────────────────────┬────────────────────────────┘
                     │
┌────────────────────▼────────────────────────────┐
│         Analyzer Components                     │
│  (VerbalAnalyzer, NonVerbalAnalyzer,            │
│   FeedbackEngine)                               │
└────────────────────┬────────────────────────────┘
                     │
┌────────────────────▼────────────────────────────┐
│         Data Access Layer (DAO)                 │
│  (JPA Repositories for all entities)            │
└────────────────────┬────────────────────────────┘
                     │
┌────────────────────▼────────────────────────────┐
│         MySQL Database                          │
│  (Users, Sessions, Metrics, Reports)            │
└─────────────────────────────────────────────────┘
```

## 🛠 Tech Stack

- **Language**: Java 17
- **Framework**: Spring Boot 3.2.0
- **Database**: MySQL 8.0
- **ORM**: Spring Data JPA
- **Build Tool**: Maven
- **Computer Vision**: OpenCV (Java bindings) - Ready for video processing
- **Additional**: Lombok, Jackson, Spring Webflux

## 📦 Project Structure

```
interviewshi/
├── pom.xml
├── src/main/
│   ├── java/com/interviewcoach/
│   │   ├── InterviewCoachApplication.java       # Main Spring Boot entry point
│   │   ├── controller/                           # REST API endpoints
│   │   │   ├── UserController.java
│   │   │   └── InterviewController.java
│   │   ├── service/                              # Business logic
│   │   │   ├── UserService.java
│   │   │   ├── InterviewSessionService.java
│   │   │   └── InterviewAnalysisService.java
│   │   ├── analyzer/                             # AI Analysis components
│   │   │   ├── VerbalAnalyzer.java
│   │   │   ├── NonVerbalAnalyzer.java
│   │   │   └── FeedbackEngine.java
│   │   ├── model/                                # JPA Entities
│   │   │   ├── User.java
│   │   │   ├── InterviewSession.java
│   │   │   ├── VerbalMetrics.java
│   │   │   ├── NonVerbalMetrics.java
│   │   │   └── FeedbackReport.java
│   │   ├── dao/                                  # JPA Repositories
│   │   │   ├── UserRepository.java
│   │   │   ├── InterviewSessionRepository.java
│   │   │   ├── VerbalMetricsRepository.java
│   │   │   ├── NonVerbalMetricsRepository.java
│   │   │   └── FeedbackReportRepository.java
│   │   ├── config/                               # Configuration
│   │   │   └── DataInitializer.java
│   │   └── util/                                 # Utility classes
│   │       ├── ScoreCalculator.java
│   │       └── FeedbackMessageFormatter.java
│   └── resources/
│       └── application.properties                # Application configuration
└── README.md
```

## 🚀 Getting Started

### Prerequisites
- Java 17 or higher
- Maven 3.6 or higher
- MySQL 8.0 or higher
- IDE: IntelliJ IDEA or VS Code

### Setup Instructions

1. **Clone the Repository**
   ```bash
   cd interviewshi
   ```

2. **Create MySQL Database**
   ```sql
   CREATE DATABASE interview_coach CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   CREATE USER 'root'@'localhost' IDENTIFIED BY 'password';
   GRANT ALL PRIVILEGES ON interview_coach.* TO 'root'@'localhost';
   FLUSH PRIVILEGES;
   ```

3. **Update Database Configuration**
   Edit `src/main/resources/application.properties`:
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/interview_coach
   spring.datasource.username=root
   spring.datasource.password=password
   ```

4. **Build the Project**
   ```bash
   mvn clean install
   ```

5. **Run the Application**
   ```bash
   mvn spring-boot:run
   ```

   The application will start on `http://localhost:8080/api`

6. **Access Sample Data**
   The application automatically initializes sample users and sessions on first startup.

## 📚 API Documentation

### Base URL
```
http://localhost:8080/api
```

### User Management APIs

#### Register a New User
```http
POST /users/register
Content-Type: application/json

{
  "email": "user@example.com",
  "firstName": "John",
  "lastName": "Doe",
  "jobTitle": "Software Engineer"
}
```

**Response (201 Created):**
```json
{
  "id": 1,
  "email": "user@example.com",
  "firstName": "John",
  "lastName": "Doe",
  "jobTitle": "Software Engineer",
  "createdAt": "2024-01-15T10:30:00"
}
```

#### Get User Profile
```http
GET /users/{userId}
```

**Response (200 OK):**
```json
{
  "id": 1,
  "email": "user@example.com",
  "firstName": "John",
  "lastName": "Doe",
  "jobTitle": "Software Engineer",
  "createdAt": "2024-01-15T10:30:00"
}
```

#### Update User Profile
```http
PUT /users/{userId}
Content-Type: application/json

{
  "firstName": "Jonathan",
  "jobTitle": "Senior Software Engineer"
}
```

#### List All Users
```http
GET /users
```

### Interview Session APIs

#### Create Interview Session
```http
POST /interviews/sessions
Content-Type: application/json

{
  "userId": 1,
  "interviewQuestion": "Tell me about a challenging project you worked on",
  "sessionTitle": "Behavioral Interview - Round 1"
}
```

**Response (201 Created):**
```json
{
  "id": 101,
  "userId": 1,
  "sessionTitle": "Behavioral Interview - Round 1",
  "interviewQuestion": "Tell me about a challenging project you worked on",
  "status": "ACTIVE",
  "startedAt": "2024-01-15T14:00:00"
}
```

#### Get Interview Session
```http
GET /interviews/sessions/{sessionId}
```

#### Get User's Sessions
```http
GET /interviews/users/{userId}/sessions
```

#### Analyze Interview Response
```http
POST /interviews/{sessionId}/analyze
Content-Type: application/json

{
  "transcription": "I worked on a project where I had to implement a microservices architecture...",
  "responseDurationSeconds": 120,
  "totalFrames": 3600,
  "faceDetectionFrames": 3420,
  "averageFaceDirection": 5.0,
  "averageHeadTilt": 8.0,
  "excessiveMovementCount": 2,
  "gestureCount": 8,
  "smileFrames": 900
}
```

**Response (200 OK):**
```json
{
  "sessionId": 101,
  "verbalResult": {
    "wordCount": 180,
    "speakingSpeedWPM": 135.2,
    "fillerWordsCount": 3,
    "speechClarityScore": 85.5,
    "confidenceScore": 78.3,
    "verbalScore": 81.2
  },
  "nonverbalResult": {
    "eyeContactScore": 82.5,
    "postureScore": 75.0,
    "bodyLanguageScore": 80.0,
    "faceDetectedPercentage": 95.0,
    "headTiltAverageDegrees": 8.0,
    "excessiveMovementCount": 2,
    "smilingDetectedPercentage": 25.0,
    "gestureCount": 8,
    "nonverbalScore": 79.5
  },
  "feedbackResult": {
    "overallScore": 80.4,
    "readinessLevel": "INTERVIEW_READY",
    "verbalScore": 81.2,
    "nonverbalScore": 79.5,
    "clarityScore": 85.5,
    "strengths": [
      "Strong verbal clarity with minimal filler words",
      "Excellent speaking pace that demonstrates confidence",
      "Strong eye contact maintained with the camera"
    ],
    "areasForImprovement": [
      "Reduce fidgeting and unnecessary movement"
    ],
    "coachingTips": [
      "✓ EXCELLENT: No filler words detected. Maintain this clarity!",
      "GOOD: Eye contact is present. Keep maintaining focus on the camera.",
      "GOOD: Posture is acceptable. Maintain this professional bearing."
    ]
  }
}
```

#### Get Feedback Report
```http
GET /interviews/{sessionId}/feedback
```

**Response (200 OK):**
```json
{
  "id": 1,
  "sessionId": 101,
  "userId": 1,
  "overallScore": 80.4,
  "readinessLevel": "INTERVIEW_READY",
  "verbalScore": 81.2,
  "nonverbalScore": 79.5,
  "clarityScore": 85.5,
  "strengths": "• Strong verbal clarity with minimal filler words\n• Excellent speaking pace that demonstrates confidence",
  "areasForImprovement": "• Reduce fidgeting and unnecessary movement",
  "coachingTips": "✓ EXCELLENT: No filler words detected. Maintain this clarity!\nGOOD: Eye contact is present. Keep maintaining focus on the camera.",
  "createdAt": "2024-01-15T14:15:00"
}
```

## 🔍 Analysis Details

### Verbal Analysis Metrics

| Metric | Range | Ideal Range | Weight |
|--------|-------|-------------|--------|
| Speech Clarity | 0-100 | 85-100 | 30% |
| Filler Words | 0+ | 0-3 | Penalizes |
| Speaking Speed | 0-200 WPM | 120-150 WPM | 40% |
| Confidence | 0-100 | 75+ | 40% |

### Non-Verbal Analysis Metrics

| Metric | Range | Ideal Range | Weight |
|--------|-------|-------------|--------|
| Eye Contact | 0-100 | 80+ | 40% |
| Posture | 0-100 | 70+ | 30% |
| Body Language | 0-100 | 75+ | 30% |

### Final Score Calculation

```
Final Score = (Verbal Score × 0.4) + (Non-Verbal Score × 0.3) + (Clarity Score × 0.3)
```

## 💡 Key Implementation Highlights

### 1. Switch-Case Logic in FeedbackEngine
```java
return switch ((int) (overallScore / 10)) {
    case 9, 10 -> "INTERVIEW_READY";
    case 7, 8 -> "AVERAGE";
    default -> "NEEDS_IMPROVEMENT";
};
```

### 2. Rule-Based Feedback Generation
The system uses if-else and switch-case logic to generate contextual coaching tips based on scores:
- Low eye contact → Suggest camera focus techniques
- High filler words → Suggest pausing techniques
- Low confidence → Suggest preparation strategies

### 3. Modular Architecture
- Clean separation of concerns
- Reusable service classes
- Easy to extend with new analyzers

### 4. Database Integration
- JPA for entity management
- PreparedStatements for security
- Transaction management for data integrity

## 🧪 Testing the API

### Using cURL

```bash
# Create a user
curl -X POST http://localhost:8080/api/users/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "test@example.com",
    "firstName": "Test",
    "lastName": "User",
    "jobTitle": "Software Engineer"
  }'

# Create an interview session
curl -X POST http://localhost:8080/api/interviews/sessions \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 1,
    "interviewQuestion": "What is your biggest strength?",
    "sessionTitle": "Technical Interview"
  }'

# Analyze the interview
curl -X POST http://localhost:8080/api/interviews/1/analyze \
  -H "Content-Type: application/json" \
  -d '{
    "transcription": "I am very good at problem solving and working with teams...",
    "responseDurationSeconds": 60,
    "totalFrames": 1800,
    "faceDetectionFrames": 1700,
    "averageFaceDirection": 2.0,
    "averageHeadTilt": 5.0,
    "excessiveMovementCount": 1,
    "gestureCount": 5,
    "smileFrames": 450
  }'
```

### Using Postman

1. Import the provided API collection
2. Set base URL to `http://localhost:8080/api`
3. Execute requests with sample data

## 📊 Database Schema

### users
```sql
CREATE TABLE users (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  email VARCHAR(255) UNIQUE NOT NULL,
  first_name VARCHAR(100),
  last_name VARCHAR(100),
  phone_number VARCHAR(20),
  job_title VARCHAR(150),
  created_at TIMESTAMP,
  updated_at TIMESTAMP
);
```

### interview_sessions
```sql
CREATE TABLE interview_sessions (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  session_title VARCHAR(255),
  question LONGTEXT,
  response_duration_seconds INT,
  started_at TIMESTAMP,
  ended_at TIMESTAMP,
  status VARCHAR(20),
  created_at TIMESTAMP,
  FOREIGN KEY (user_id) REFERENCES users(id)
);
```

### verbal_metrics
```sql
CREATE TABLE verbal_metrics (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  session_id BIGINT NOT NULL,
  transcription LONGTEXT,
  speech_clarity_score DOUBLE,
  filler_words_count INT,
  speaking_speed_wpm DOUBLE,
  confidence_score DOUBLE,
  average_volume DOUBLE,
  pause_count INT,
  verbal_score DOUBLE,
  FOREIGN KEY (session_id) REFERENCES interview_sessions(id)
);
```

### nonverbal_metrics
```sql
CREATE TABLE nonverbal_metrics (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  session_id BIGINT NOT NULL,
  face_detected_percentage DOUBLE,
  eye_contact_score DOUBLE,
  posture_score DOUBLE,
  body_language_score DOUBLE,
  head_tilt_average_degrees DOUBLE,
  excessive_movement_count INT,
  smiling_detected_percentage DOUBLE,
  gesture_count INT,
  nonverbal_score DOUBLE,
  FOREIGN KEY (session_id) REFERENCES interview_sessions(id)
);
```

### feedback_reports
```sql
CREATE TABLE feedback_reports (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  session_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  overall_score DOUBLE,
  readiness_level VARCHAR(50),
  verbal_score DOUBLE,
  nonverbal_score DOUBLE,
  clarity_score DOUBLE,
  strengths LONGTEXT,
  areas_for_improvement LONGTEXT,
  coaching_tips LONGTEXT,
  created_at TIMESTAMP,
  FOREIGN KEY (session_id) REFERENCES interview_sessions(id),
  FOREIGN KEY (user_id) REFERENCES users(id)
);
```

## 🚀 Future Enhancements

1. **Real OpenCV Integration**: Integrate actual video processing instead of mocked data
2. **Audio Processing**: Real-time speech-to-text conversion with Whisper API
3. **ML Models**: Machine learning models for deeper analysis
4. **UI Dashboard**: React/Vue frontend for visualization
5. **Mobile App**: Native mobile application
6. **Advanced Metrics**: Sentiment analysis, emotion detection
7. **Interview Simulation**: AI-generated interviewer for practice
8. **Performance Tracking**: Historical trend analysis and progress tracking
9. **Export Reports**: PDF/Email report generation
10. **Multi-language Support**: Support for different languages

## 📝 Code Quality

- **Clean Code**: Well-commented, follows Java conventions
- **Error Handling**: Comprehensive exception handling
- **Logging**: Detailed logging for debugging and monitoring
- **Scalability**: Designed to handle multiple concurrent sessions
- **Security**: Input validation, prepared statements

## 🤝 Contributing

This is a prototype suitable for hackathons and educational purposes. For improvements:

1. Add more sophisticated analysis algorithms
2. Integrate real audio/video processing
3. Implement machine learning models
4. Add comprehensive unit and integration tests
5. Create frontend interface

## 📄 License

This project is provided for educational and prototype purposes.

## ✉️ Support

For issues or questions, please refer to the code comments and documentation within the classes.

---

**Built with ❤️ for aspiring professionals preparing for interviews**
