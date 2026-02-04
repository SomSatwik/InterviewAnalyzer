package com.interviewcoach.analyzer;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * NonVerbalAnalyzer - Analyzes video/vision data for non-verbal communication.
 * Uses mocked OpenCV metrics for demonstration purposes.
 * In production, would process actual video frames using OpenCV.
 */
@Slf4j
@Component
public class NonVerbalAnalyzer {

    /**
     * Analyzes non-verbal metrics from video data.
     * Currently uses simulated/mocked data for demonstration.
     *
     * @param faceDetectionData Mock data containing face detection metrics
     * @param durationSeconds Duration of the interview response in seconds
     * @return NonVerbalAnalysisResult containing all non-verbal metrics
     */
    public NonVerbalAnalysisResult analyzeVideo(VideoAnalysisData faceDetectionData, int durationSeconds) {
        NonVerbalAnalysisResult result = new NonVerbalAnalysisResult();

        // These would come from actual OpenCV processing in production
        // For now, using mocked/simulated data

        // Eye contact score (0-100)
        double eyeContactScore = calculateEyeContactScore(faceDetectionData.getAverageFaceDirection(), 
                                                          faceDetectionData.getFaceDetectionFrames(),
                                                          faceDetectionData.getTotalFrames());
        result.setEyeContactScore(eyeContactScore);

        // Posture score (0-100) - based on head tilt and body position
        double postureScore = calculatePostureScore(faceDetectionData.getAverageHeadTilt(),
                                                    faceDetectionData.getExcessiveMovementCount());
        result.setPostureScore(postureScore);

        // Body language score (0-100)
        double bodyLanguageScore = calculateBodyLanguageScore(faceDetectionData.getGestureCount(),
                                                              faceDetectionData.getSmileFrames(),
                                                              faceDetectionData.getTotalFrames());
        result.setBodyLanguageScore(bodyLanguageScore);

        // Face detection percentage
        double faceDetectionPercentage = (faceDetectionData.getFaceDetectionFrames() * 100.0) 
                                         / faceDetectionData.getTotalFrames();
        result.setFaceDetectedPercentage(faceDetectionPercentage);

        // Additional metrics
        result.setHeadTiltAverageDegrees(faceDetectionData.getAverageHeadTilt());
        result.setExcessiveMovementCount(faceDetectionData.getExcessiveMovementCount());
        result.setSmilingDetectedPercentage((faceDetectionData.getSmileFrames() * 100.0) 
                                            / faceDetectionData.getTotalFrames());
        result.setGestureCount(faceDetectionData.getGestureCount());

        // Calculate overall non-verbal score (weighted)
        double nonverbalScore = (eyeContactScore * 0.4) + (postureScore * 0.3) + (bodyLanguageScore * 0.3);
        result.setNonverbalScore(Math.min(100, Math.max(0, nonverbalScore)));

        log.info("Non-verbal analysis complete: Eye contact: {}%, Posture: {}%, Body language: {}%",
                String.format("%.2f", eyeContactScore), String.format("%.2f", postureScore), 
                String.format("%.2f", bodyLanguageScore));

        return result;
    }

    /**
     * Calculates eye contact score (0-100).
     * Based on how much the candidate looks at the camera.
     */
    private double calculateEyeContactScore(double averageFaceDirection, int faceDetectionFrames, int totalFrames) {
        // Face detection percentage
        double detectionPercentage = (faceDetectionFrames * 100.0) / totalFrames;

        if (detectionPercentage < 40) {
            return 30.0; // Poor - face not visible most of the time
        } else if (detectionPercentage < 70) {
            return 60.0; // Fair - face visible but some avoidance
        } else if (detectionPercentage < 85) {
            return 80.0; // Good - consistent face visibility
        } else {
            return 95.0; // Excellent - strong eye contact maintained
        }
    }

    /**
     * Calculates posture score (0-100).
     * Based on head tilt angle and excessive movement.
     */
    private double calculatePostureScore(double averageHeadTilt, int excessiveMovementCount) {
        // Ideal head tilt is between -15 and 15 degrees
        double headTiltScore;
        if (Math.abs(averageHeadTilt) < 10) {
            headTiltScore = 90.0; // Excellent posture
        } else if (Math.abs(averageHeadTilt) < 20) {
            headTiltScore = 70.0; // Good posture
        } else {
            headTiltScore = 50.0; // Poor posture
        }

        // Reduce score based on excessive movement
        double movementPenalty = Math.min(30, excessiveMovementCount * 3);
        double finalScore = headTiltScore - movementPenalty;

        return Math.max(0, finalScore);
    }

    /**
     * Calculates body language score (0-100).
     * Based on gestures and facial expressions.
     */
    private double calculateBodyLanguageScore(int gestureCount, int smileFrames, int totalFrames) {
        // Ideal number of gestures per minute is 10-15
        double gestureScore;
        if (gestureCount < 3) {
            gestureScore = 50.0; // Too stiff
        } else if (gestureCount <= 8) {
            gestureScore = 85.0; // Natural gestures
        } else if (gestureCount <= 15) {
            gestureScore = 95.0; // Confident gestures
        } else {
            gestureScore = 70.0; // Over-gesturing
        }

        // Smiling percentage
        double smilingPercentage = (smileFrames * 100.0) / totalFrames;
        double smileScore;
        if (smilingPercentage < 10) {
            smileScore = 60.0; // Rarely smiling
        } else if (smilingPercentage < 40) {
            smileScore = 85.0; // Natural smile frequency
        } else {
            smileScore = 75.0; // Smiling too frequently
        }

        return (gestureScore * 0.6) + (smileScore * 0.4);
    }

    /**
     * Inner class to hold video analysis input data
     */
    public static class VideoAnalysisData {
        private int totalFrames;
        private int faceDetectionFrames;
        private double averageFaceDirection; // 0 = looking at camera, ±90 = looking away
        private double averageHeadTilt; // in degrees
        private int excessiveMovementCount;
        private int gestureCount;
        private int smileFrames;

        // Constructors
        public VideoAnalysisData() {}

        public VideoAnalysisData(int totalFrames, int faceDetectionFrames, double averageFaceDirection,
                                double averageHeadTilt, int excessiveMovementCount, int gestureCount, int smileFrames) {
            this.totalFrames = totalFrames;
            this.faceDetectionFrames = faceDetectionFrames;
            this.averageFaceDirection = averageFaceDirection;
            this.averageHeadTilt = averageHeadTilt;
            this.excessiveMovementCount = excessiveMovementCount;
            this.gestureCount = gestureCount;
            this.smileFrames = smileFrames;
        }

        // Getters and Setters
        public int getTotalFrames() {
            return totalFrames;
        }

        public void setTotalFrames(int totalFrames) {
            this.totalFrames = totalFrames;
        }

        public int getFaceDetectionFrames() {
            return faceDetectionFrames;
        }

        public void setFaceDetectionFrames(int faceDetectionFrames) {
            this.faceDetectionFrames = faceDetectionFrames;
        }

        public double getAverageFaceDirection() {
            return averageFaceDirection;
        }

        public void setAverageFaceDirection(double averageFaceDirection) {
            this.averageFaceDirection = averageFaceDirection;
        }

        public double getAverageHeadTilt() {
            return averageHeadTilt;
        }

        public void setAverageHeadTilt(double averageHeadTilt) {
            this.averageHeadTilt = averageHeadTilt;
        }

        public int getExcessiveMovementCount() {
            return excessiveMovementCount;
        }

        public void setExcessiveMovementCount(int excessiveMovementCount) {
            this.excessiveMovementCount = excessiveMovementCount;
        }

        public int getGestureCount() {
            return gestureCount;
        }

        public void setGestureCount(int gestureCount) {
            this.gestureCount = gestureCount;
        }

        public int getSmileFrames() {
            return smileFrames;
        }

        public void setSmileFrames(int smileFrames) {
            this.smileFrames = smileFrames;
        }
    }

    /**
     * Inner class to hold non-verbal analysis results
     */
    public static class NonVerbalAnalysisResult {
        private double eyeContactScore;
        private double postureScore;
        private double bodyLanguageScore;
        private double faceDetectedPercentage;
        private double headTiltAverageDegrees;
        private int excessiveMovementCount;
        private double smilingDetectedPercentage;
        private int gestureCount;
        private double nonverbalScore;

        // Getters and Setters
        public double getEyeContactScore() {
            return eyeContactScore;
        }

        public void setEyeContactScore(double eyeContactScore) {
            this.eyeContactScore = eyeContactScore;
        }

        public double getPostureScore() {
            return postureScore;
        }

        public void setPostureScore(double postureScore) {
            this.postureScore = postureScore;
        }

        public double getBodyLanguageScore() {
            return bodyLanguageScore;
        }

        public void setBodyLanguageScore(double bodyLanguageScore) {
            this.bodyLanguageScore = bodyLanguageScore;
        }

        public double getFaceDetectedPercentage() {
            return faceDetectedPercentage;
        }

        public void setFaceDetectedPercentage(double faceDetectedPercentage) {
            this.faceDetectedPercentage = faceDetectedPercentage;
        }

        public double getHeadTiltAverageDegrees() {
            return headTiltAverageDegrees;
        }

        public void setHeadTiltAverageDegrees(double headTiltAverageDegrees) {
            this.headTiltAverageDegrees = headTiltAverageDegrees;
        }

        public int getExcessiveMovementCount() {
            return excessiveMovementCount;
        }

        public void setExcessiveMovementCount(int excessiveMovementCount) {
            this.excessiveMovementCount = excessiveMovementCount;
        }

        public double getSmilingDetectedPercentage() {
            return smilingDetectedPercentage;
        }

        public void setSmilingDetectedPercentage(double smilingDetectedPercentage) {
            this.smilingDetectedPercentage = smilingDetectedPercentage;
        }

        public int getGestureCount() {
            return gestureCount;
        }

        public void setGestureCount(int gestureCount) {
            this.gestureCount = gestureCount;
        }

        public double getNonverbalScore() {
            return nonverbalScore;
        }

        public void setNonverbalScore(double nonverbalScore) {
            this.nonverbalScore = nonverbalScore;
        }
    }
}
