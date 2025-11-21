package cn.nichenyang.websocketchat.Mapper;

import cn.nichenyang.websocketchat.Entity.LogEntity;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface LogMapper {

    @Insert("insert into logs(type,value,time) values(#{type},#{value},#{time})")
    void insertLog(LogEntity logEntity);

    @Select("<script>" +
            "SELECT * FROM logs " +
            "<where>" +
            "   <if test='type != null and type != \"\"'>" +
            "       AND type = #{type}" +
            "   </if>" +
            "   <if test='keyword != null and keyword != \"\"'>" +
            "       AND value LIKE '%' || #{keyword} || '%'" +
            "   </if>" +
            "</where>" +
            "ORDER BY lid DESC" +
            "</script>")
    List<LogEntity> list(@Param("type") String type, @Param("keyword") String keyword);

}
