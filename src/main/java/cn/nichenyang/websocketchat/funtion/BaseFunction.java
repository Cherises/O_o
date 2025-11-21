package cn.nichenyang.websocketchat.funtion;

import java.text.SimpleDateFormat;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;

public class BaseFunction {
    public static String getNowTime() {
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy_MM_dd_HH_mm_ss");
        Date date = new Date(System.currentTimeMillis());
        return formatter.format(date)+"_";
    }

    public static String getNowTimeNormal(){
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date date = new Date(System.currentTimeMillis());
        return formatter.format(date);
    }

    public static String calcDuration(String startTimeStr, String endTimeStr){
        // 定义日期时间格式


        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        // 解析为 LocalDateTime 对象
        LocalDateTime startTime = LocalDateTime.parse(startTimeStr, formatter);
        LocalDateTime endTime = LocalDateTime.parse(endTimeStr, formatter);

        // 计算时间差
        Duration duration = Duration.between(startTime, endTime);

        // 转换为小时、分钟、秒
        long hours = duration.toHours();
        long minutes = duration.toMinutes() % 60;
        long seconds = duration.getSeconds() % 60;

        // 格式化为 HH:mm:ss

        // 输出结果
        return String.format("%02d:%02d:%02d", hours, minutes, seconds);
    }
}
