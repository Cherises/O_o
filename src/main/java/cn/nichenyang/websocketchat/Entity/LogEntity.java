package cn.nichenyang.websocketchat.Entity;


import lombok.Data;

@Data
public class LogEntity {
    private int lid;
    private String type;
    private String value;
    private String time;
}
