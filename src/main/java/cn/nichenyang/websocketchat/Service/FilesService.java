package cn.nichenyang.websocketchat.Service;

import cn.nichenyang.websocketchat.Entity.CommentPageBean;
import cn.nichenyang.websocketchat.Entity.Files;
import org.springframework.stereotype.Service;


public interface FilesService {

    CommentPageBean<Files> list(Integer pageNum,Integer pageSize,String title);
    Files getFile(int fid);
    void addFile(Files files);

    void updateFile(Files files);

    void deleteFile(int fid);

    void deleteAllFile();

}
