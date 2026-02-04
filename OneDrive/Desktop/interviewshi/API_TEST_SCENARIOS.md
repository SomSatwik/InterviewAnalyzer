# Interview Coach - API Test Scenarios

This document provides detailed test scenarios and expected responses for the Interview Coach API.

## Test Environment Setup

```
Base URL: http://localhost:8080/api
Database: interview_coach
MySQL User: root / password
```

---

## Scenario 1: Complete Interview Analysis Workflow

### Step 1: Register a New User
```bash
POST /users/register
Content-Type: application/json

{
  "email": "candidate@example.com",
  "firstName": "Alex",
  "lastName": "Johnson",
  "jobTitle": "Senior Software Engineer"
}
```

**Expected Response (201 Created):**
```json
{
  "id": 4,
  "email": "candidate@example.com",
  "firstName": "Alex",
  "lastName": "Johnson",
  "jobTitle": "Senior Software Engineer",
  "createdAt": "2024-01-15T10:30:00",
  "updatedAt": "2024-01-15T10:30:00"
}
```

### Step 2: Create Interview Session
```bash
POST /interviews/sessions
Content-Type: application/json

{
  "userId": 4,
  "interviewQuestion": "Describe your experience with microservices architecture",
  "sessionTitle": "Technical Interview - Microservices"
}
```

**Expected Response (201 Created):**
```json
{
  "id": 4,
  "userId": 4,
  "sessionTitle": "Technical Interview - Microservices",
  "interviewQuestion": "Describe your experience with microservices architecture",
  "responseDurationSeconds": null,
  "startedAt": "2024-01-15T10:32:00",
  "endedAt": null,
  "status": "ACTIVE",
  "createdAt": "2024-01-15T10:32:00"
}
```

### Step 3: Analyze Interview Response (High Quality)
```bash
POST /interviews/4/analyze
Content-Type: application/json

{
  "transcription": "I have extensive experience with microservices architecture. At my previous company, I led a team that migrated from a monolithic system to microservices using Spring Cloud. The key challenges we faced were managing service communication, data consistency, and monitoring. We used API gateways for routing, message queues for asynchronous communication, and implemented comprehensive logging and tracing. The migration improved our deployment frequency from monthly to daily releases. This experience taught me the importance of proper service boundaries and API contracts. I also learned that while microservices provide scalability, they introduce complexity that requires careful planning and tooling.",
  "responseDurationSeconds": 120,
  "totalFrames": 3600,
  "faceDetectionFrames": 3480,
  "averageFaceDirection": 2.5,
  "averageHeadTilt": 7.0,
  "excessiveMovementCount": 1,
  "gestureCount": 12,
  "smileFrames": 1080
}
```

**Expected Response (200 OK):**
```json
{
  "sessionId": 4,
  "verbalResult": {
    "wordCount": 195,
    "speakingSpeedWPM": 142.5,
    "fillerWordsCount": 2,
    "speechClarityScore": 92.5,
    "confidenceScore": 85.2,
    "verbalScore": 88.5
  },
  "nonverbalResult": {
    "eyeContactScore": 90.0,
    "postureScore": 82.5,
    "bodyLanguageScore": 87.5,
    "faceDetectedPercentage": 96.67,
    "headTiltAverageDegrees": 7.0,
    "excessiveMovementCount": 1,
    "smilingDetectedPercentage": 30.0,
    "gestureCount": 12,
    "nonverbalScore": 86.75
  },
  "feedbackResult": {
    "overallScore": 87.6,
    "readinessLevel": "INTERVIEW_READY",
    "verbalScore": 88.5,
    "nonverbalScore": 86.75,
    "clarityScore": 92.5,
    "strengths": [
      "✓ EXCELLENT: No filler words detected. Maintain this clarity!",
      "Excellent speaking pace that demonstrates confidence",
      "High confidence demonstrated throughout the response",
      "Comprehensive and detailed response showing thorough thinking",
      "Strong eye contact maintained with the camera",
      "Professional posture and body positioning",
      "Effective use of body language and gestures",
      "Warm and approachable facial expressions"
    ],
    "areasForImprovement": [],
    "coachingTips": [
      "✓ EXCELLENT: No filler words detected. Maintain this clarity!",
      "GOOD: Speaking speed demonstrates confidence. Keep it up!",
      "GOOD: High confidence detected. Continue this approach.",
      "GOOD: Eye contact is strong. Maintain this focus.",
      "GOOD: Posture is excellent. Keep maintaining this professional bearing.",
      "GOOD: Body language is generally positive. Continue using natural gestures.",
      "Keep up the excellent performance!"
    ]
  }
}
```

### Step 4: Get Feedback Report
```bash
GET /interviews/4/feedback
```

**Expected Response (200 OK):**
```json
{
  "id": 1,
  "sessionId": 4,
  "userId": 4,
  "overallScore": 87.6,
  "readinessLevel": "INTERVIEW_READY",
  "verbalScore": 88.5,
  "nonverbalScore": 86.75,
  "clarityScore": 92.5,
  "strengths": "• ✓ EXCELLENT: No filler words detected. Maintain this clarity!\n• Excellent speaking pace that demonstrates confidence\n• High confidence demonstrated throughout the response",
  "areasForImprovement": "• Continue refining your overall presentation",
  "coachingTips": "✓ EXCELLENT: No filler words detected. Maintain this clarity!\nGOOD: Speaking speed demonstrates confidence. Keep it up!",
  "createdAt": "2024-01-15T10:35:00"
}
```

---

## Scenario 2: Poor Quality Interview Response

### Test Candidate with Low Performance
```bash
POST /interviews/5/analyze
Content-Type: application/json

{
  "transcription": "Um, I think, like, microservices is, um, you know, a good thing. Like, um, we did it at, uh, my company. It was, like, really, um, complicated and, you know, we had problems with, uh, data and stuff. The, um, communication was hard, and we had, like, issues with monitoring. So, um, it was complicated.",
  "responseDurationSeconds": 60,
  "totalFrames": 1800,
  "faceDetectionFrames": 1200,
  "averageFaceDirection": 25.0,
  "averageHeadTilt": 20.0,
  "excessiveMovementCount": 15,
  "gestureCount": 2,
  "smileFrames": 100
}
```

**Expected Response Analysis:**
```json
{
  "sessionId": 5,
  "verbalResult": {
    "wordCount": 65,
    "speakingSpeedWPM": 130.0,
    "fillerWordsCount": 12,
    "speechClarityScore": 48.0,
    "confidenceScore": 35.5,
    "verbalScore": 40.8
  },
  "nonverbalResult": {
    "eyeContactScore": 35.0,
    "postureScore": 42.5,
    "bodyLanguageScore": 25.0,
    "faceDetectedPercentage": 66.67,
    "headTiltAverageDegrees": 20.0,
    "excessiveMovementCount": 15,
    "smilingDetectedPercentage": 5.56,
    "gestureCount": 2,
    "nonverbalScore": 34.17
  },
  "feedbackResult": {
    "overallScore": 39.5,
    "readinessLevel": "NEEDS_IMPROVEMENT",
    "strengths": [
      "You demonstrated effort in preparing for the interview"
    ],
    "areasForImprovement": [
      "Reduce filler words (um, uh, like) through deliberate practice",
      "Build confidence through more practice and preparation",
      "Improve eye contact by focusing on the camera lens",
      "Improve posture - sit up straight and position camera at eye level",
      "Use more natural and purposeful hand gestures",
      "Reduce fidgeting and unnecessary movement"
    ],
    "coachingTips": [
      "⚠ CRITICAL: High number of filler words detected. This indicates nervousness or lack of preparation.",
      "TIP: When you feel an 'um' or 'uh' coming, pause instead. The silence is less noticeable than filler words.",
      "⚠ CRITICAL: Low confidence detected. Work on these areas:",
      "   • Practice your answers until they become natural",
      "   • Maintain steady voice tone and volume",
      "   • Minimize hesitations and filler words",
      "⚠ ACTION ITEM: Low eye contact detected. Focus on looking directly at the camera lens.",
      "⚠ ACTION ITEM: Posture needs improvement. Sit up straight with shoulders back.",
      "⚠ ACTION ITEM: Body language is stiff. Practice natural hand gestures while speaking.",
      "⚠ ACTION ITEM: Excessive movement detected. Try to keep movements purposeful and controlled."
    ]
  }
}
```

---

## Scenario 3: Average Performance Interview

### Test with Moderate Quality
```bash
POST /interviews/6/analyze
Content-Type: application/json

{
  "transcription": "I have some experience with microservices. At my company, we used microservices in one of our projects. We encountered some challenges with data consistency and service communication. We used various tools to manage these challenges. The experience was valuable for understanding distributed systems.",
  "responseDurationSeconds": 90,
  "totalFrames": 2700,
  "faceDetectionFrames": 2160,
  "averageFaceDirection": 10.0,
  "averageHeadTilt": 12.0,
  "excessiveMovementCount": 5,
  "gestureCount": 6,
  "smileFrames": 540
}
```

**Expected Response Analysis:**
```json
{
  "sessionId": 6,
  "verbalResult": {
    "wordCount": 75,
    "speakingSpeedWPM": 100.0,
    "fillerWordsCount": 4,
    "speechClarityScore": 62.0,
    "confidenceScore": 68.5,
    "verbalScore": 65.2
  },
  "nonverbalResult": {
    "eyeContactScore": 72.5,
    "postureScore": 65.0,
    "bodyLanguageScore": 68.75,
    "faceDetectedPercentage": 80.0,
    "headTiltAverageDegrees": 12.0,
    "excessiveMovementCount": 5,
    "smilingDetectedPercentage": 20.0,
    "gestureCount": 6,
    "nonverbalScore": 68.75
  },
  "feedbackResult": {
    "overallScore": 66.8,
    "readinessLevel": "AVERAGE",
    "strengths": [
      "Good eye contact - Generally focused on the camera",
      "Good confidence level. Your delivery is professional"
    ],
    "areasForImprovement": [
      "Increase speaking pace to convey more confidence",
      "Improve posture - sit up straight and position camera at eye level",
      "Use more natural and purposeful hand gestures",
      "Reduce fidgeting and unnecessary movement"
    ],
    "coachingTips": [
      "GOOD: Minimal filler words detected. Continue this practice.",
      "⚠ OBSERVATION: Speaking speed is slower than ideal (100 WPM). Professional pace is 120-150 WPM.",
      "⚠ ACTION ITEM: Moderate confidence level. Continue building on strong foundations"
    ]
  }
}
```

---

## Scenario 4: Error Scenarios

### Test Case 1: Non-existent User
```bash
POST /interviews/sessions
Content-Type: application/json

{
  "userId": 999,
  "interviewQuestion": "Test question",
  "sessionTitle": "Test"
}
```

**Expected Response (400 Bad Request):**
```json
{
  "error": "User not found with ID: 999"
}
```

### Test Case 2: Non-existent Session
```bash
GET /interviews/sessions/999
```

**Expected Response (404 Not Found):**
```json
{
  "error": "Interview session not found with ID: 999"
}
```

### Test Case 3: Duplicate Email
```bash
POST /users/register
Content-Type: application/json

{
  "email": "john.doe@example.com",
  "firstName": "John",
  "lastName": "Doe",
  "jobTitle": "Software Engineer"
}
```

**Expected Response (400 Bad Request):**
```json
{
  "error": "User with email already exists: john.doe@example.com"
}
```

---

## Performance Testing

### Load Testing Scenario
Simulate 100 concurrent users creating sessions and submitting analyses.

```bash
# Using Apache JMeter or similar tool
# Create test plan with:
# - User registration: 100 threads
# - Session creation: 100 threads
# - Analysis submission: 100 threads

# Expected metrics:
# - Average response time: <500ms
# - 95th percentile: <1000ms
# - Error rate: <1%
```

---

## Data Validation Tests

### Test Case: Invalid JSON
```bash
POST /users/register
Content-Type: application/json

{
  "email": "invalid-json"
  "firstName": "Test"
}
```

**Expected Response (400 Bad Request):**
```json
{
  "error": "Invalid request format"
}
```

### Test Case: Missing Required Fields
```bash
POST /users/register
Content-Type: application/json

{
  "email": "test@example.com"
}
```

**Expected Response (400 Bad Request):**
```json
{
  "error": "Missing required fields: firstName, lastName"
}
```

---

## Concurrent Request Testing

### Test Concurrent Analysis Submissions
```bash
# Submit 10 analyses simultaneously for different sessions
for i in {1..10}; do
  curl -X POST http://localhost:8080/api/interviews/$i/analyze \
    -H "Content-Type: application/json" \
    -d '{"transcription": "test...", "responseDurationSeconds": 60, ...}' &
done
wait
```

**Expected Behavior:**
- All requests should succeed
- No data corruption
- Consistent database state

---

## API Response Time Benchmarks

| Endpoint | Expected Time | Max Time |
|----------|---------------|----------|
| POST /users/register | 100ms | 500ms |
| GET /users/{userId} | 50ms | 300ms |
| POST /interviews/sessions | 150ms | 600ms |
| POST /interviews/{id}/analyze | 500ms | 2000ms |
| GET /interviews/{id}/feedback | 100ms | 500ms |

---

## Database Consistency Tests

### Test Case: Transaction Rollback
If analysis fails midway, verify:
1. Session remains in ACTIVE state
2. No orphaned metrics in database
3. No partial feedback reports

### Test Case: Cascade Operations
```sql
-- Delete a user and verify:
-- 1. Associated sessions are deleted
-- 2. Associated metrics are deleted
-- 3. Associated feedback reports are deleted
DELETE FROM users WHERE id = 4;
SELECT COUNT(*) FROM interview_sessions WHERE user_id = 4;  -- Should be 0
```

---

## Summary Checklist

- [x] User registration and management
- [x] Interview session creation and retrieval
- [x] High-quality interview analysis
- [x] Average-quality interview analysis
- [x] Low-quality interview analysis
- [x] Error handling and validation
- [x] Concurrent request handling
- [x] Database consistency
- [x] Response time performance
- [x] Data persistence verification

**All test scenarios should pass for production deployment.**
