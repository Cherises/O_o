package cn.nichenyang.websocketchat.Controller;

import cn.nichenyang.websocketchat.Entity.*;
import cn.nichenyang.websocketchat.Mapper.*;
import cn.nichenyang.websocketchat.Service.*;
import cn.nichenyang.websocketchat.Service.Component.IpUtil;
import cn.nichenyang.websocketchat.Service.Component.LoginAttemptService;
import cn.nichenyang.websocketchat.WebSocketChatApplication;
import cn.nichenyang.websocketchat.funtion.BaseFunction;
import cn.nichenyang.websocketchat.funtion.CryptFunction;
import cn.nichenyang.websocketchat.funtion.JwtFun;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.*;

@RestController
@RequestMapping("/public")
public class PublicController {

    @Autowired
    StatisticMapper statisticMapper;

    @Autowired
    UserService userService;
    @Autowired
    LogMapper logMapper;

    @Autowired
    UsersMapper usersMapper;



    @Autowired
    PracticeQuestionService practiceQuestionService;
    @Autowired
    private LoginAttemptService loginAttemptService;


    @PostMapping("/login")
    public ResultNew login(HttpServletRequest request, @RequestParam int uid, @RequestParam String password){
        String ip = IpUtil.getClientIp(request);
        //System.out.println(ip);
        // 检查IP是否被封锁
//        if (loginAttemptService.isBlocked(ip)) {
//
//            long remaining = loginAttemptService.getRemainingBlockTime(ip);
//            return ResultNew.failure("由于多次登录失败，请 " + remaining + " 秒后再试");
//        }

        Users users;
        StringBuffer requestURL = request.getRequestURL();
        String queryString = request.getQueryString();
        if (queryString != null) {
            requestURL.append("?").append(queryString);
        }

        LogEntity logEntity = new LogEntity();
        logEntity.setValue(requestURL.toString());
        logEntity.setTime(BaseFunction.getNowTimeNormal());

        try {
            users = userService.getUserInfoByUid(uid);
            if (users == null) {
                loginAttemptService.loginFailed(ip); // 登录失败记录
                return ResultNew.failure("登录失败，账号或密码错误");
            }

            // 登录状态判断
            int login_status = usersMapper.getLoginStatusSettings();
            if (login_status == 0 && users.getType().equals("User")) {
                String notification = usersMapper.getLoginNotificationSettings();
                return ResultNew.failure(notification);
            }

        } catch (Exception ignored) {
            loginAttemptService.loginFailed(ip); // 登录失败记录
            logEntity.setType("用户登录");
            logEntity.setValue("登录失败，账号不存在 " + ip + " " + requestURL.toString());
            logMapper.insertLog(logEntity);
            return ResultNew.failure("登录失败，账号或密码错误");
        }

        if (users.getStatus() > 0) {
            if (users.getBan() == 0) {
                return ResultNew.failure(users.getBan_remark());
            } else {
                int value = userService.checkPasswordByUid(uid, password);
                if (value == 1) {
                    // 登录成功
                    loginAttemptService.loginSucceeded(ip); // 清除失败记录
                    Map<String, Object> claims = new HashMap<>();
                    claims.put("id", uid);
                    claims.put("type", userService.getUserType(uid));

                    logEntity.setType("用户登录");
                    logEntity.setValue("登录成功 " + ip + " " + requestURL.toString());
                    logMapper.insertLog(logEntity);

                    return ResultNew.success(JwtFun.genToken(claims));
                } else {
                    loginAttemptService.loginFailed(ip); // 密码错误
                    userService.statusReduce(uid);
                    logEntity.setType("用户登录");
                    logEntity.setValue("登录失败，账号密码错误 " + ip + " " + requestURL.toString());
                    logMapper.insertLog(logEntity);
                    return ResultNew.failure("登录失败，账号或密码错误");
                }
            }
        } else {
            loginAttemptService.loginFailed(ip);
            logEntity.setType("用户登录");
            logEntity.setValue("登录失败，账号登录次数已用尽 " + ip + " " + requestURL.toString());
            logMapper.insertLog(logEntity);
            return ResultNew.failure("登录失败，账号或密码错误");
        }
    }

    @PostMapping("/addUser")
    public ResultNew addUser(@RequestBody Users users){
        //添加用户之前先判断是否UID已存在
        users.setStatus(3);//默认登录次数为3
        users.setType("User");//默认用户类型为普通用户
        users.setBan(1);//1为允许登陆，0为禁止登陆
        users.setBan_remark("系统维护中，暂时无法登陆");//默认禁止登陆提示语
        if(Objects.equals(users.getName(),"")){
            return ResultNew.failure("昵称不能为空");
        }
        try {
            userService.addUser(users);
            return ResultNew.success(usersMapper.getLastInsertId().toString());
        }catch (Exception e){
            return ResultNew.failure("用户注册失败"+e);
        }

    }


    @GetMapping("/getSubjectsPerTypeNumber")
    public List<Integer> getSubjectsPerTypeNumber(@RequestParam String p_subjects){
        PracticeQuestion practiceQuestion = new PracticeQuestion();
        practiceQuestion.setP_subjects(p_subjects);
        //System.out.println(practiceQuestionService.getSubjectsPerTypeNumber(practiceQuestion));
        return practiceQuestionService.getSubjectsPerTypeNumber(practiceQuestion);
    }












    @GetMapping("/music/")
    public List<String> list() {

        File directory = new File(WebSocketChatApplication.PublicFilePath);
        List<String> mp3Files = new ArrayList<>();

        if (directory.exists() && directory.isDirectory()) {
            File[] files = directory.listFiles((dir, name) -> name.toLowerCase().endsWith(".mp3"));
            if (files != null) {
                for (File file : files) {
                    mp3Files.add(file.getName());
                }
            }
        }
        return mp3Files;
    }

    @PostMapping("/crypto/")
    public CryptoMessage cryptoMessage(@RequestBody CryptoMessage cryptoMessage){
        try {
            if (Objects.equals(cryptoMessage.getType(),1)){
                String value = new CryptFunction().generateAESKey(cryptoMessage.getLength());
                cryptoMessage.setAeskey(value);
                System.out.println(value);
            } else if (Objects.equals(cryptoMessage.getType(),2)) {
                Map<String,String> newKey = new CryptFunction().createKeys(cryptoMessage.getLength());
                cryptoMessage.setRsapubkey(newKey.get("PUB_KEY"));
                cryptoMessage.setRsaprikey(newKey.get("PRI_KEY"));
            } else if (Objects.equals(cryptoMessage.getType(),3)) {
                System.out.println(cryptoMessage.getCleartext());
                System.out.println(cryptoMessage.getAeskey());
                cryptoMessage.setCiphertext(new CryptFunction().AESEncrypt(cryptoMessage.getCleartext(), cryptoMessage.getAeskey()));

            } else if (Objects.equals(cryptoMessage.getType(),4)) {
                cryptoMessage.setCleartext(new CryptFunction().AESDecrypt(cryptoMessage.getCiphertext(), cryptoMessage.getAeskey()));
            } else if (Objects.equals(cryptoMessage.getType(),5)) {
                cryptoMessage.setCiphertext(new CryptFunction().publicEncrypt(cryptoMessage.getCleartext(), cryptoMessage.getRsapubkey()));
            } else if (Objects.equals(cryptoMessage.getType(),6)) {
                cryptoMessage.setCleartext(new CryptFunction().privateDecrypt(cryptoMessage.getCiphertext(), cryptoMessage.getRsaprikey()));
            } else if (Objects.equals(cryptoMessage.getType(),7)) {
                cryptoMessage.setCiphertext(new CryptFunction().base64Encode(cryptoMessage.getCleartext()));
            } else if (Objects.equals(cryptoMessage.getType(),8)) {
                cryptoMessage.setCleartext(new CryptFunction().base64Decode(cryptoMessage.getCiphertext()));
            }
        }catch (Exception e){
            e.printStackTrace();
            cryptoMessage.setType(0);
            cryptoMessage.setCleartext(e.toString());
        }

        return cryptoMessage;
    }

    @GetMapping("/weather/")
    public String getWeather(@RequestParam(required = true) String c_id) throws IOException {
        String value = "";
        URL url = new URL("http://t.weather.itboy.net/api/weather/city/"+c_id);
        InputStreamReader isReader =  new InputStreamReader(url.openStream(), StandardCharsets.UTF_8);
        BufferedReader br = new BufferedReader(isReader);
        for (String line;(line = br.readLine()) != null; value+=line);
        //value = value.substring(4);
        br.close();//网上资源使用结束后，数据流及时关闭
        isReader.close();
        return value;
    }



    @GetMapping("/getStatistic")
    public ResponseEntity<Statistic> getStatistic(){
        Statistic statistic = new Statistic();
        statistic.setActive_users(statisticMapper.getActiveUsers());
        statistic.setArticle_count(statisticMapper.getArticleCount());
        statistic.setComment_count(statisticMapper.getCommentCount());
        statistic.setNote_count(statisticMapper.getNoteCount());
        statistic.setQuestion_count(statisticMapper.getQuestionCount());
        statisticMapper.plusActiveUsers();
        return new ResponseEntity<>(statistic,HttpStatus.OK);
    }


}
