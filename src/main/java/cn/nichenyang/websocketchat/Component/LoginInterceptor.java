package cn.nichenyang.websocketchat.Component;

import cn.nichenyang.websocketchat.Entity.LogEntity;
import cn.nichenyang.websocketchat.Mapper.LogMapper;
import cn.nichenyang.websocketchat.funtion.BaseFunction;
import cn.nichenyang.websocketchat.funtion.JwtFun;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Enumeration;
import java.util.Map;
import java.util.Objects;

@Component
public class LoginInterceptor implements HandlerInterceptor {
    @Autowired
    private LogMapper logMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String token = request.getHeader("Authorization");
        if (token == null || token.isEmpty()) {
            // 如果请求头中没有 Token，则尝试从请求参数中获取 Token
            token = request.getParameter("token");
        }

        if (token != null && !token.isEmpty()) {
            try {
                Map<String, Object> claims = JwtFun.parseToken(token);
                String type = (String) claims.get("type");
                LogEntity logEntity = new LogEntity();
                String clientIP = request.getRemoteAddr();
                StringBuffer requestURL = request.getRequestURL();
                String queryString = request.getQueryString(); // 获取请求参数
                if (queryString != null) {
                    requestURL.append("?").append(queryString);
                }

                logEntity.setValue(clientIP+" URL:"+ requestURL.toString());
                logEntity.setType("资源请求");
                logEntity.setTime(BaseFunction.getNowTimeNormal());
                logMapper.insertLog(logEntity);

                if (Objects.equals(type, "Admin")){
                    return true;
                } else {
                    //这样创建的用户管理权限太简单了，应该添加一个用户专用路径/user
                    //用户只能访问/user下的路径内容
                    if (Objects.equals(type,"User") && (!request.getRequestURI().startsWith("/manage/"))) {
                        return true;
                    }else {
                        response.setStatus(403);
                        return false;
                    }

                }
            } catch (Exception e) {
                // Token 验证失败，返回 401 错误
                response.setStatus(401);
                return false;
            }
        } else {
            // 如果请求头和请求参数中都没有 Token，则返回 401 错误
            response.setStatus(401);
            return false;
        }
    }
}
