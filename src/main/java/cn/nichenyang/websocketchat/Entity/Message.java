package cn.nichenyang.websocketchat.Entity;


public class Message {
    private int UserId;
    private String UserName;
    private String UserLogo;
    private String MessageType;
    private String MessageValue;

    public int getUserId() {
        return UserId;
    }

    public String getMessageType() {
        return MessageType;
    }

    public String getMessageValue() {
        return MessageValue;
    }

    public String getUserLogo() {
        return UserLogo;
    }

    public String getUserName() {
        return UserName;
    }

    public void setMessageType(String messageType) {
        MessageType = messageType;
    }

    public void setMessageValue(String messageValue) {
        MessageValue = messageValue;
    }

    public void setUserId(int userId) {
        UserId = userId;
    }

    public void setUserLogo(String userLogo) {
        UserLogo = userLogo;
    }

    public void setUserName(String userName) {
        UserName = userName;
    }



}
