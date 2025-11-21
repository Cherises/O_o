package cn.nichenyang.websocketchat.Entity;

import lombok.Data;

@Data
public class Score_Rank {
    Long sr_id;
    String sr_subject;
    String sr_use_time;
    Integer sr_score;
    String sr_start_time;
    Integer sr_uid;
}
