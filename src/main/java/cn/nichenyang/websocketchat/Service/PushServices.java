package cn.nichenyang.websocketchat.Service;

public interface PushServices {

    void pushMsgToOne(String userID,String msg);

    void pushMesToAll(String msg);
}
