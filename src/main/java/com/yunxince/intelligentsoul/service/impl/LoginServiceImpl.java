package com.yunxince.intelligentsoul.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.yunxince.intelligentsoul.common.BizException;
import com.yunxince.intelligentsoul.common.ResultCode;
import com.yunxince.intelligentsoul.constants.SystemConstants;
import com.yunxince.intelligentsoul.dto.UserTokenStateDTO;
import com.yunxince.intelligentsoul.entity.UserTokenState;
import com.yunxince.intelligentsoul.entity.dto.UserLoginDTO;
import com.yunxince.intelligentsoul.enums.EnableEnum;
import com.yunxince.intelligentsoul.enums.UserStateEnum;
import com.yunxince.intelligentsoul.helper.JWTHelper;
import com.yunxince.intelligentsoul.helper.TokenHelper;
import com.yunxince.intelligentsoul.query.UserTokenStateQuery;
import com.yunxince.intelligentsoul.service.LoginService;
import com.yunxince.intelligentsoul.service.UpperComputerRegisterService;
import com.yunxince.intelligentsoul.service.UserTokenStateService;
import com.yunxince.intelligentsoul.service.YxcUserService;
import com.yunxince.intelligentsoul.utils.BeanUtil;
import com.yunxince.intelligentsoul.vo.UserTokenStateVO;
import com.yunxince.intelligentsoul.vo.YxcUserVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * @author yangyi
 * @version v 1.0
 * @date 2025/1/12 0:05
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LoginServiceImpl implements LoginService {
    private final YxcUserService userService;
    private final UserTokenStateService userTokenStateService;
    private final UpperComputerRegisterService upperComputerRegisterService;

    @Override
    public String login(UserLoginDTO dto) {
        log.info("UserLoginDTO login:{}",dto);
        if (dto == null) {
            throw new BizException(ResultCode.BAD_REQUEST);
        }
        String username = dto.getUsername();
        String password = dto.getPassword();
        String uid = dto.getUid();


        log.info("login username:{},password:{},uid:{}",username,password,uid);
        if (StrUtil.isBlank(username)) {
            throw new BizException(ResultCode.USERNAME_NULL);
        }
        if (StrUtil.isBlank(uid)) {
            throw new BizException(ResultCode.UID_NULL);
        }
        if (StrUtil.isBlank(password)) {
            throw new BizException(ResultCode.PASSWORD_NULL);
        }
        YxcUserVO userByUserName = userService.getUserByUserName(username,uid);
        if (userByUserName == null) {
            throw new BizException(ResultCode.USER_NOT_EXIST);
        }
        if (NumberUtil.equals(UserStateEnum.DISABLE.getValue(),userByUserName.getState())) {
            throw new BizException(ResultCode.USER_DISABLED);
        }
        String md5Password = DigestUtils.md5DigestAsHex((password + userByUserName.getSalt()).getBytes(StandardCharsets.UTF_8));
        if (!ObjectUtil.equals(userByUserName.getPassword(),md5Password)) {
            throw new BizException(ResultCode.PASSWORD_ERROR);
        }
        String token = JWTHelper.generateToken(userByUserName);
        UserTokenStateQuery userTokenStateQuery = new UserTokenStateQuery();
        userTokenStateQuery.setUserId(userByUserName.getId());
        List<UserTokenStateVO> userTokenStateVOS = userTokenStateService.queryList(userTokenStateQuery);
        if (CollUtil.isEmpty(userTokenStateVOS)) {
            //生成user_token
            UserTokenStateDTO userTokenStateDTO = new UserTokenStateDTO();
            userTokenStateDTO.setToken(token);
            userTokenStateDTO.setUserId(userByUserName.getId());
            userTokenStateDTO.setCreateUserId(userByUserName.getId());
            userTokenStateDTO.setEnable(EnableEnum.ENABLE.getValue());
            userTokenStateDTO.setExpireTime(System.currentTimeMillis() + SystemConstants.EXPIRE_TIME);
            userTokenStateService.add(userTokenStateDTO);
            TokenHelper.addToken(userTokenStateDTO.getUserId(),userTokenStateDTO);
        } else {
            UserTokenStateVO userTokenStateVO = userTokenStateVOS.get(0);
            userTokenStateVO.setToken(token);
            userTokenStateVO.setExpireTime(System.currentTimeMillis() + SystemConstants.EXPIRE_TIME);
            userTokenStateService.updateById(BeanUtil.copyBeanProp(userTokenStateVO,UserTokenState.class));
            TokenHelper.addToken(userTokenStateVO.getUserId(),BeanUtil.copyBeanProp(userTokenStateVO,UserTokenStateDTO.class));
        }
        return token;
    }
    public static void main(String[] args) {
        YxcUserVO user = new YxcUserVO();
        user.setPassword("1");
        testRegister(user);
        String salt = "1";
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        boolean matches = encoder.matches("1" + salt,user.getPassword());
        System.out.println(matches);
        System.out.println(user.getPassword());
    }

    public static void testRegister(YxcUserVO user) {
        String salt = "1";
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        user.setSalt(salt);
        user.setPassword(encoder.encode(user.getPassword() + salt));
    }
}
