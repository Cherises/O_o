package cn.nichenyang.websocketchat.Entity;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor

public class QuestionSummary {
    private String questionType;
    private boolean isCorrect;
    private int score;
    private int maxScore;
}