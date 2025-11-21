package cn.nichenyang.websocketchat.Mapper;

import cn.nichenyang.websocketchat.Entity.Files;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface FilesMapper {
    List<Files> list(String name);

    Files getFile(int fid);

    void addFile(Files files);

    void updateFile(Files files);

    void deleteAllFile();

    void deleteFile(int fid);
}
