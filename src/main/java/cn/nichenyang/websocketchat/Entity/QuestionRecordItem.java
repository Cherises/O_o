package cn.nichenyang.websocketchat.Entity;

import lombok.Data;


@Data
public class QuestionRecordItem {
    private Integer qr_id;
    private Integer p_id; //题目ID
    private Integer u_id;
    private String q_answer;
    private String qri_user_answer;
    private Integer qri_is_correct;
    private Integer qri_get_score;
    //批语
    private String qri_comments;
}
