package com.example.yangjing;

import java.io.Serializable;
import java.util.List;

public class ExerciseData implements Serializable {
    private List<ExerciseActivity.UserAnswer> userAnswers;
    private String message;

    public ExerciseData(List<ExerciseActivity.UserAnswer> userAnswers, String message) {
        this.userAnswers = userAnswers;
        this.message = message;
    }

    public List<ExerciseActivity.UserAnswer> getUserAnswers() {
        return userAnswers;
    }

    public String getMessage() {
        return message;
    }
}
