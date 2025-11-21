package cn.nichenyang.websocketchat.Service.Component;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class LoginAttemptService {

    private final int MAX_ATTEMPT = 10;
    private final long BLOCK_TIME = 15 * 60 * 1000; // 15分钟，单位：毫秒

    // 保存登录失败次数
    private final Map<String, Integer> attemptsCache = new ConcurrentHashMap<>();
    // 保存被封锁的IP和封锁时间戳
    private final Map<String, Long> blockedIPs = new ConcurrentHashMap<>();

    public void loginFailed(String ip) {
        attemptsCache.put(ip, attemptsCache.getOrDefault(ip, 0) + 1);
        if (attemptsCache.get(ip) >= MAX_ATTEMPT) {
            blockedIPs.put(ip, System.currentTimeMillis());
        }
    }

    public void loginSucceeded(String ip) {
        attemptsCache.remove(ip);
        blockedIPs.remove(ip);
    }

    public boolean isBlocked(String ip) {
        if (blockedIPs.containsKey(ip)) {
            long blockedAt = blockedIPs.get(ip);
            if (System.currentTimeMillis() - blockedAt < BLOCK_TIME) {
                return true;
            } else {
                // 解封该IP
                blockedIPs.remove(ip);
                attemptsCache.remove(ip);
            }
        }
        return false;
    }

    public long getRemainingBlockTime(String ip) {
        if (!blockedIPs.containsKey(ip)) return 0;
        long blockedAt = blockedIPs.get(ip);
        long remaining = BLOCK_TIME - (System.currentTimeMillis() - blockedAt);
        return Math.max(remaining / 1000, 0);
    }
}
