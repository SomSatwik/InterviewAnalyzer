# Quick Start Guide

## 5-Minute Setup

### 1. Prerequisites Check
```bash
java -version          # Should be Java 17+
mvn --version          # Should be Maven 3.6+
mysql --version        # Should be MySQL 8.0+
```

### 2. Database Setup
```sql
-- Connect to MySQL
mysql -u root -p

-- Create database
CREATE DATABASE interview_coach CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- Create user (optional, if not using root)
CREATE USER 'interview_user'@'localhost' IDENTIFIED BY 'interview_pass';
GRANT ALL PRIVILEGES ON interview_coach.* TO 'interview_user'@'localhost';
FLUSH PRIVILEGES;
```

### 3. Update Configuration
Edit `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/interview_coach
spring.datasource.username=root
spring.datasource.password=password
```

### 4. Build and Run
```bash
cd interviewshi

# Build the project
mvn clean install

# Run the application
mvn spring-boot:run

# Application starts on http://localhost:8080/api
```

### 5. Test the API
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
    "interviewQuestion": "Tell me about yourself",
    "sessionTitle": "Practice Interview"
  }'

# Analyze the interview
curl -X POST http://localhost:8080/api/interviews/1/analyze \
  -H "Content-Type: application/json" \
  -d '{
    "transcription": "I am a software engineer with 5 years of experience...",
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

## Project Structure at a Glance

```
interviewshi/
├── pom.xml                          # Maven configuration
├── README.md                        # Full documentation
├── IMPLEMENTATION_GUIDE.md          # Architecture details
├── QUICK_START.md                   # This file
├── Interview_Coach_API.postman_collection.json
├── .gitignore
└── src/
    ├── main/
    │   ├── java/com/interviewcoach/
    │   │   ├── controller/          # REST endpoints
    │   │   ├── service/             # Business logic
    │   │   ├── analyzer/            # AI components
    │   │   ├── model/               # Database entities
    │   │   ├── dao/                 # Repositories
    │   │   ├── config/              # Configuration
    │   │   └── util/                # Utilities
    │   └── resources/
    │       └── application.properties
    └── test/
        └── java/com/interviewcoach/analyzer/  # Tests
```

## Key Features

### 1. Verbal Analysis
- Speech clarity detection
- Filler word counting
- Speaking speed (WPM) measurement
- Confidence scoring

### 2. Non-Verbal Analysis
- Eye contact scoring
- Posture evaluation
- Body language assessment
- Movement detection

### 3. Intelligent Feedback
- Personalized coaching tips
- Strengths identification
- Areas for improvement
- Readiness classification

### 4. Data Persistence
- User profiles
- Interview sessions
- Metrics storage
- Feedback reports

## API Endpoints Quick Reference

```
# User Management
POST   /api/users/register            # Create user
GET    /api/users/{userId}            # Get user
PUT    /api/users/{userId}            # Update user
GET    /api/users                     # List all users

# Interview Sessions
POST   /api/interviews/sessions                    # Create session
GET    /api/interviews/sessions/{sessionId}        # Get session
GET    /api/interviews/users/{userId}/sessions     # User's sessions
POST   /api/interviews/{sessionId}/analyze         # Analyze
GET    /api/interviews/{sessionId}/feedback        # Get report
```

## Sample Data

The system automatically creates 3 sample users on startup:
1. John Doe (john.doe@example.com) - Software Engineer
2. Jane Smith (jane.smith@example.com) - Product Manager
3. Mike Johnson (mike.johnson@example.com) - Data Scientist

And 3 completed interview sessions for testing.

## Troubleshooting

| Problem | Solution |
|---------|----------|
| Port 8080 already in use | Change port in application.properties: `server.port=8081` |
| Database connection failed | Check MySQL is running and credentials are correct |
| Build fails | Run `mvn clean` then `mvn install` |
| Lombok not recognized | Install Lombok plugin in your IDE |

## Next Steps

1. **Review the code**: Check `src/main/java/com/interviewcoach/` for implementation
2. **Read the docs**: See `IMPLEMENTATION_GUIDE.md` for detailed architecture
3. **Test the API**: Use the Postman collection provided
4. **Run tests**: `mvn test`
5. **Extend functionality**: Add more analyzers or feedback rules

## Performance Tips

- Database queries are optimized with proper indexing
- Lazy loading prevents N+1 queries
- Caching ready for future implementation
- Scalable architecture for concurrent sessions

## Next Development Steps

1. **Real Speech-to-Text**: Integrate Whisper API or Google Speech-to-Text
2. **Video Processing**: Implement real OpenCV analysis
3. **Frontend Dashboard**: Create React/Vue UI
4. **Authentication**: Add JWT for user sessions
5. **Advanced ML**: Integrate sentiment analysis and emotion detection

## Support

- Full source code with comments
- Comprehensive documentation
- Sample data for testing
- Unit tests for key components

**Happy interviewing! 🎯**
