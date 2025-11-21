package cn.nichenyang.websocketchat.Entity;

import lombok.Data;

@Data
public class QuestionRecord {
    private Integer qr_id;
    private Integer u_id;
    private String p_subject;
    private Integer qr_user_score;
    private Integer qr_total_score;
    private Integer qr_right_count;
    private Integer qr_error_count;
    private String qr_start_time;
    private String qr_end_time;
    private String qr_submit_time;
    private Integer qr_status;

    private Integer qr_single_score;
    private Integer qr_multiple_score;
    private Integer qr_judge_score;
    private Integer qr_short_score;
    private Integer qr_blank_score;

    private Integer qr_is_analyzed;

    private String qr_ai_summary; // AI生成的考试总结

}
