package cn.nichenyang.websocketchat.Service.Imp;

import cn.nichenyang.websocketchat.Entity.CommentPageBean;
import cn.nichenyang.websocketchat.Entity.Users;
import cn.nichenyang.websocketchat.Mapper.UsersMapper;
import cn.nichenyang.websocketchat.Service.UserService;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserServiceImp implements UserService {

    @Autowired
    UsersMapper usersMapper;
    @Override
    public int checkPasswordByUid(int uid, String password) {
        return usersMapper.checkPasswordByUid(uid,password);
    }

    @Override
    public Users getUserInfoByUid(int uid) {
        return usersMapper.getInfoByUid(uid);
    }

    @Override
    public String getUserType(int uid) {
        return usersMapper.getUserType(uid);
    }

    @Override
    public void statusReduce(int uid) {
        usersMapper.statusReduce(uid);
    }

    @Override
    public int getStatusByUid(int uid) {
        return usersMapper.getStatusByUid(uid);
    }

    @Override
    public void updateUser(Users users) {
        usersMapper.updateUser(users);
    }

    @Override
    public void addUser(Users users) {
        usersMapper.addUser(users);
    }

    @Override
    public void deleteUser(int uid) {
        usersMapper.deleteUser(uid);
    }

    @Override
    public CommentPageBean<Users> list(Integer pageNum, Integer pageSize) {
        CommentPageBean<Users> pageBean = new CommentPageBean<>();
        PageHelper.startPage(pageNum,pageSize);

        List<Users> usersList = usersMapper.list();

        Page<Users> usersPage = (Page<Users>) usersList;
        pageBean.setItems(usersPage.getResult());
        pageBean.setTotal(usersPage.getTotal());
        return pageBean;
    }
}
