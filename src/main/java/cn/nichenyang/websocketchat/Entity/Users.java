package cn.nichenyang.websocketchat.Entity;

import lombok.Data;

@Data
public class Users {
    private int uid;
    private String name;
    private String password;
    private String resume;
    private int status;
    private String logo;
    private String type;
    private Integer ban;
    private String ban_remark;
}
