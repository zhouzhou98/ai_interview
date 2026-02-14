package com.zhou.interview.utils;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.JWSSigner;
import com.nimbusds.jose.JWSVerifier;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import lombok.extern.slf4j.Slf4j;

import java.util.Date;

@Slf4j
public class JwtUtils {
    private static final String LOGIN_SUBJECT = "ai-interview-";


    // 必须32位以上
    private static final String SECRET_KEY = "wVrJG2wI+plIq15djefaZjYx31N9s1FeWaw4qePVeXk6HWQdL/AiREv2AnpJedk7";

    private static final long EXPIRED = 1000 * 60 * 60 * 24 * 7;

    public static String generateToken(Long userId, String username) {
        try {
            JWTClaimsSet claimsSet = new JWTClaimsSet.Builder()
                    .subject(LOGIN_SUBJECT)
                    .claim("userId", userId)
                    .claim("username", username)
                    .issueTime(new Date())
                    .expirationTime(new Date(System.currentTimeMillis() + EXPIRED))
                    .build();
            JWSHeader header = new JWSHeader(JWSAlgorithm.HS256);
            SignedJWT signedJWT = new SignedJWT(header, claimsSet);
            JWSSigner signer = new MACSigner(SECRET_KEY.getBytes());
            signedJWT.sign(signer);
            String token = signedJWT.serialize();
            return addPrefix(token, LOGIN_SUBJECT);
        } catch (Exception e) {
            log.error("生成JWT异常", e);
            e.printStackTrace();
            return null;
        }
    }

    public static JWTClaimsSet checkLoginJWT(String token) {
        try {
            log.debug("开始校验JWT: {}", token);
            if (token == null || token.trim().isEmpty()) {
                log.error("token 不能为空");
                throw new IllegalArgumentException("token 不能为空");
            }
            token = token.trim();
            token = removePrefix(token, LOGIN_SUBJECT);
            log.debug("移除前缀后的Token: {}", token);
            SignedJWT signedJWT = SignedJWT.parse(token);
            JWSVerifier verifier = new MACVerifier(SECRET_KEY.getBytes());
            if (signedJWT.verify(verifier)) {
                JWTClaimsSet claims = signedJWT.getJWTClaimsSet();
                Date expire = claims.getExpirationTime();
                if (expire == null || expire.before(new Date())) {
                    log.error("token已过期");
                    return null;
                }
                return claims;
            } else {
                log.error("JWT签名校验失败");
            }
        } catch (Exception e) {
            log.error("JWT解析异常", e);
        }
        return null;
    }

    private static String addPrefix(String token, String prefix) {
        return prefix + token;
    }

    private static String removePrefix(String token, String prefix) {
        if (token.startsWith(prefix)) {
            return token.replace(prefix, "").trim();
        }
        return token;
    }
}
