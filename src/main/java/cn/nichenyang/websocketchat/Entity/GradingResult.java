package cn.nichenyang.websocketchat.Entity;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
    public class GradingResult {
        private boolean correct;
        private int score;
        private String comment;
    }