package cn.nichenyang.websocketchat.Entity;

import lombok.Data;

@Data
public class WD_FILE {
    Integer f_id;
    String f_name;
    String f_path;
    String f_size;
    String f_create_time;
    String f_modify_time;
    String f_update_time;
    String f_type;
}
