package cn.nichenyang.websocketchat.Service;

import cn.nichenyang.websocketchat.Entity.CommentPageBean;

import cn.nichenyang.websocketchat.Entity.WD_FILE;

public interface WD_FILE_Service {
    CommentPageBean<WD_FILE> list(Integer pageNum, Integer pageSize, String f_name);
}
