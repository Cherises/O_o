package cn.nichenyang.websocketchat.funtion;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;

import javax.xml.crypto.Data;
import java.util.Date;
import java.util.Map;
import java.util.Objects;

public class JwtFun {
    private static final String Key = "nichenyang";

    public static String genToken(Map<String, Object> value){
        return JWT.create()
                .withClaim("claims",value)
                .withExpiresAt(new Date(System.currentTimeMillis()+1000*60*60*5))
                .sign(Algorithm.HMAC256(Key));
    }

    public static Map<String,Object> parseToken(String token){
        return JWT.require(Algorithm.HMAC256(Key))
                .build()
                .verify(token)
                .getClaim("claims")
                .asMap();
    }
}
