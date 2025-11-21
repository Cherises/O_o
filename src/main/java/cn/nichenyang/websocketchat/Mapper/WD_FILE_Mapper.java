package cn.nichenyang.websocketchat.Mapper;

import cn.nichenyang.websocketchat.Entity.WD_FILE;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface WD_FILE_Mapper {
    void insert(WD_FILE wd_file);
    List<WD_FILE> selectAllFileName(String f_name);


//    WD_FILE selectById(Long id);
//    void deleteById(Long id);
//    void update(WD_FILE wd_file);

}
