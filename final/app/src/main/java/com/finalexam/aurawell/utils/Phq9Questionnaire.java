package com.finalexam.aurawell.utils;

import com.finalexam.aurawell.model.Phq9Question;
import java.util.ArrayList;
import java.util.List;

/**
 * PHQ-9 Questionnaire Utility
 * Provides the complete PHQ-9 (Patient Health Questionnaire-9) for depression screening
 * 
 * Scoring Interpretation:
 * 0-4: Minimal or no depression
 * 5-9: Mild depression
 * 10-14: Moderate depression
 * 15-19: Moderately severe depression
 * 20-27: Severe depression
 */
public class Phq9Questionnaire {
    
    private static List<Phq9Question> questions;
    
    /**
     * Get all PHQ-9 questions
     */
    public static List<Phq9Question> getQuestions() {
        if (questions == null) {
            initializeQuestions();
        }
        return questions;
    }
    
    /**
     * Get a specific question by index (0-8)
     */
    public static Phq9Question getQuestion(int index) {
        if (questions == null) {
            initializeQuestions();
        }
        if (index >= 0 && index < questions.size()) {
            return questions.get(index);
        }
        return null;
    }
    
    /**
     * Get total number of questions
     */
    public static int getTotalQuestions() {
        return 9;
    }
    
    /**
     * Calculate total score from answers array
     * @param answers Array of 9 scores (0-3 each)
     * @return Total score (0-27)
     */
    public static int calculateTotalScore(int[] answers) {
        if (answers == null || answers.length != 9) {
            return -1; // Invalid
        }
        
        int total = 0;
        for (int score : answers) {
            if (score < 0 || score > 3) {
                return -1; // Invalid score
            }
            total += score;
        }
        return total;
    }
    
    /**
     * Get severity level based on total score
     */
    public static String getSeverityLevel(int totalScore) {
        if (totalScore < 0 || totalScore > 27) {
            return "Invalid Score";
        } else if (totalScore <= 4) {
            return "Minimal or No Depression";
        } else if (totalScore <= 9) {
            return "Mild Depression";
        } else if (totalScore <= 14) {
            return "Moderate Depression";
        } else if (totalScore <= 19) {
            return "Moderately Severe Depression";
        } else {
            return "Severe Depression";
        }
    }
    
    /**
     * Check if score warrants FHIR Condition creation (score >= 10)
     */
    public static boolean shouldCreateCondition(int totalScore) {
        return totalScore >= 10;
    }
    
    /**
     * Get recommended action based on score
     */
    public static String getRecommendation(int totalScore) {
        if (totalScore <= 4) {
            return "No treatment needed. Continue monitoring.";
        } else if (totalScore <= 9) {
            return "Watchful waiting. Consider follow-up screening in 2-4 weeks.";
        } else if (totalScore <= 14) {
            return "Treatment plan recommended. Consider counseling and/or medication.";
        } else if (totalScore <= 19) {
            return "Active treatment recommended. Initiate counseling and consider medication.";
        } else {
            return "Immediate treatment recommended. Consider urgent referral to mental health specialist.";
        }
    }
    
    /**
     * Initialize all 9 PHQ-9 questions
     */
    private static void initializeQuestions() {
        questions = new ArrayList<>();
        
        questions.add(new Phq9Question("1", 
            "Little interest or pleasure in doing things"));
        
        questions.add(new Phq9Question("2", 
            "Feeling down, depressed, or hopeless"));
        
        questions.add(new Phq9Question("3", 
            "Trouble falling or staying asleep, or sleeping too much"));
        
        questions.add(new Phq9Question("4", 
            "Feeling tired or having little energy"));
        
        questions.add(new Phq9Question("5", 
            "Poor appetite or overeating"));
        
        questions.add(new Phq9Question("6", 
            "Feeling bad about yourself — or that you are a failure or have let yourself or your family down"));
        
        questions.add(new Phq9Question("7", 
            "Trouble concentrating on things, such as reading the newspaper or watching television"));
        
        questions.add(new Phq9Question("8", 
            "Moving or speaking so slowly that other people could have noticed. Or the opposite — being so fidgety or restless that you have been moving around a lot more than usual"));
        
        questions.add(new Phq9Question("9", 
            "Thoughts that you would be better off dead, or of hurting yourself in some way"));
    }
}
