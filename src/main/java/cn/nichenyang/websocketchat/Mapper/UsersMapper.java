package cn.nichenyang.websocketchat.Mapper;


import cn.nichenyang.websocketchat.Entity.Users;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface UsersMapper {

    int checkPasswordByUid(int uid,String password);

    Users getInfoByUid(int uid);

    String getUserType(int uid);

    void statusReduce(int uid);

    int getStatusByUid(int uid);

    void addUser(Users users);
    Long getLastInsertId();

    void updateUser(Users users);

    List<Users> list();

    void deleteUser(int uid);

    void updateStatusByUid(int uid);

    void changeLogoByUser(Users users);

    int getLoginStatusSettings();
    String getLoginNotificationSettings();
    void setLoginStatusSettings(int login_status);
    void setLoginNotificationSettings(String login_notification);

}
