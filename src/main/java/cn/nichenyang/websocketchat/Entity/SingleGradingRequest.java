package cn.nichenyang.websocketchat.Entity;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class SingleGradingRequest {
    private Integer p_id;
    private String userAnswer;
    private String questionType;
    private Integer maxScore;
}