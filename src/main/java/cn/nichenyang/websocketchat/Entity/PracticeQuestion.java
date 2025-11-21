package cn.nichenyang.websocketchat.Entity;

import lombok.Data;

@Data
public class PracticeQuestion {
    Integer p_id;
    String p_subjects;
    String p_type;
    String p_question;

    String p_option_a;
    String p_option_b;
    String p_option_c;
    String p_option_d;
    String p_option_e;
    String p_option_f;
    String p_option_g;

    String p_answer;
    String p_explanation;
    String p_chapter;
}
