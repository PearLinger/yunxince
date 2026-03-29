package com.yunxince.intelligentsoul.helper;

import cn.hutool.crypto.digest.HmacAlgorithm;
import cn.hutool.jwt.JWTUtil;
import cn.hutool.jwt.signers.HMacJWTSigner;
import com.yunxince.intelligentsoul.vo.YxcUserVO;
import com.yunxince.intelligentsoul.web.GlobalRequestConstant;

import java.security.Key;
import java.util.HashMap;
import java.util.Map;

/**
 * @author yangyi
 * @version v 1.0
 * @date 2025/1/12 0:30
 */
public class JWTHelper {
    public static String generateToken(YxcUserVO userVO) {
        Map<String, Object> claims = new HashMap<>();
        claims.put(GlobalRequestConstant.USER_ID, userVO.getId() + "");
        claims.put(GlobalRequestConstant.USERNAME, userVO.getUsername());
        claims.put(GlobalRequestConstant.UID,  userVO.getUid());
        claims.put(GlobalRequestConstant.TIME,System.currentTimeMillis() + "");
        Key key = null;
        HMacJWTSigner hMacJWTSigner = new HMacJWTSigner(HmacAlgorithm.HmacSHA256.getValue(),key);
        String token = JWTUtil.createToken(claims,hMacJWTSigner);
        return token;
    }

    public static String generateDeviceToken(String uid,Long utcTime) {
        Map<String,Object> claims = new HashMap<>();
        claims.put("uid", uid);
        claims.put("time", utcTime+"");
        Key key = null;
        HMacJWTSigner hMacJWTSigner = new HMacJWTSigner(HmacAlgorithm.HmacSHA256.getValue(),key);
        String token = JWTUtil.createToken(claims,hMacJWTSigner);
        return token;
    }


    public static void main(String[] args) {
        System.out.println(generateDeviceToken("uid20250211103559",System.currentTimeMillis() + 1000L*60*60*24*365*100));
    }


}
