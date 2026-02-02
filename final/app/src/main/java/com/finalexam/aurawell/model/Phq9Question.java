package com.finalexam.aurawell.model;

/**
 * PHQ-9 Question Model
 * Represents a single question in the PHQ-9 depression screening questionnaire
 */
public class Phq9Question {
    
    private final String linkId;
    private final String questionText;
    private final String[] answerOptions;
    private final int[] answerScores;
    
    public Phq9Question(String linkId, String questionText) {
        this.linkId = linkId;
        this.questionText = questionText;
        
        // Standard PHQ-9 answer options (same for all questions)
        this.answerOptions = new String[]{
            "Not at all",
            "Several days",
            "More than half the days",
            "Nearly every day"
        };
        
        // Corresponding scores (0-3)
        this.answerScores = new int[]{0, 1, 2, 3};
    }
    
    public String getLinkId() {
        return linkId;
    }
    
    public String getQuestionText() {
        return questionText;
    }
    
    public String[] getAnswerOptions() {
        return answerOptions;
    }
    
    public int[] getAnswerScores() {
        return answerScores;
    }
    
    public int getScoreForOption(int optionIndex) {
        if (optionIndex >= 0 && optionIndex < answerScores.length) {
            return answerScores[optionIndex];
        }
        return -1; // Invalid
    }
}
