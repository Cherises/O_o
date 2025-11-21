package cn.nichenyang.websocketchat.Entity;


import lombok.Data;

@Data
public class Phrases {
    Integer p_id;
    String p_english;
    String p_chinese;
    String p_analysis;
    Integer p_type;//0:words, 1:phrases, 2:sentences
    Integer p_key;
}
