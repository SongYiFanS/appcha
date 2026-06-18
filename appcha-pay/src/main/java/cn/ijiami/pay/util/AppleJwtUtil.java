package cn.ijiami.pay.util;

import cn.ijiami.pay.config.AppleConfig;
import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;

import java.security.KeyFactory;
import java.security.interfaces.ECPrivateKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.Base64;
import java.util.Date;

public class AppleJwtUtil {

    public static String generateToken(AppleConfig config) {
        try {
            long now = System.currentTimeMillis();
            long exp = now + 1000 * 60 * 55; // 55分钟

            Algorithm algorithm = Algorithm.ECDSA256(null, loadPrivateKey(config.getPrivateKey()));

            return JWT.create()
                    .withIssuer(config.getIssuerId())
                    .withIssuedAt(new Date(now))
                    .withExpiresAt(new Date(exp))
                    .withAudience("appstoreconnect-v1")
                    .withClaim("bid", config.getBundleId())
                    .withKeyId(config.getKeyId())
                    .sign(algorithm);
        } catch (Exception e) {
            throw new RuntimeException("Generate Apple JWT failed", e);
        }
    }

    private static ECPrivateKey loadPrivateKey(String privateKey) throws Exception {
        String key = privateKey
                .replaceAll("\\s+", "");

        byte[] keyBytes = Base64.getDecoder().decode(key);
        PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(keyBytes);
        return (ECPrivateKey) KeyFactory.getInstance("EC").generatePrivate(spec);
    }
}
