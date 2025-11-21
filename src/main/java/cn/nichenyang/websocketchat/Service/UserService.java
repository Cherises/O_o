package cn.nichenyang.websocketchat.Service;

import cn.nichenyang.websocketchat.Entity.CommentPageBean;
import cn.nichenyang.websocketchat.Entity.Users;

public interface UserService {
    int checkPasswordByUid(int uid,String password);

    Users getUserInfoByUid(int uid);

    String getUserType(int uid);

    void statusReduce(int uid);

    int getStatusByUid(int uid);

    void updateUser(Users users);

    void addUser(Users users);

    void deleteUser(int uid);

    CommentPageBean<Users> list(Integer pageNum,Integer pageSize);
}
