package cn.nichenyang.websocketchat;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import java.io.File;



@SpringBootApplication

public class WebSocketChatApplication {

    public static final String filePath = "file/uploadFile/";
    public static final String PublicFilePath = "file/public/";
    public static final String PrivateFilePath = "file/private/";
    public static final String UserFilePath = "file/user/";


    public static void main(String[] args) {
        System.out.println(new File(PublicFilePath).getAbsolutePath());

        SpringApplication.run(WebSocketChatApplication.class, args);
    }

}
