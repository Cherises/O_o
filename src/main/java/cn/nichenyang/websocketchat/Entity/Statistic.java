package cn.nichenyang.websocketchat.Entity;

import lombok.Data;

@Data
public class Statistic {
    Integer active_users;
    Integer comment_count;
    Integer article_count;
    Integer note_count;
    Integer question_count;
}
