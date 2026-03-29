package com.yunxince.intelligentsoul.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.yunxince.intelligentsoul.common.PageDTO;
import com.yunxince.intelligentsoul.common.util.SnowflakeIdFactory;
import com.yunxince.intelligentsoul.constants.SystemConstants;
import com.yunxince.intelligentsoul.dto.MetadataDTO;
import com.yunxince.intelligentsoul.dto.RoleDTO;
import com.yunxince.intelligentsoul.dto.YxcUserDTO;
import com.yunxince.intelligentsoul.entity.UpperComputerRegister;
import com.yunxince.intelligentsoul.entity.UserRole;
import com.yunxince.intelligentsoul.entity.YxcUser;
import com.yunxince.intelligentsoul.entity.po.ConfigPO;
import com.yunxince.intelligentsoul.enums.AuthEnum;
import com.yunxince.intelligentsoul.enums.MetaDataTypeEnum;
import com.yunxince.intelligentsoul.helper.JWTHelper;
import com.yunxince.intelligentsoul.helper.SystemHelper;
import com.yunxince.intelligentsoul.helper.TokenHelper;
import com.yunxince.intelligentsoul.query.MetadataQuery;
import com.yunxince.intelligentsoul.query.RoleQuery;
import com.yunxince.intelligentsoul.query.YxcUserQuery;
import com.yunxince.intelligentsoul.service.*;
import com.yunxince.intelligentsoul.utils.BeanUtil;
import com.yunxince.intelligentsoul.utils.RandomUtil;
import com.yunxince.intelligentsoul.utils.WlanIpFetcherUtil;
import com.yunxince.intelligentsoul.vo.MetadataVO;
import com.yunxince.intelligentsoul.vo.RoleVO;
import com.yunxince.intelligentsoul.vo.YxcUserVO;
import com.yunxince.intelligentsoul.web.AuthorizationDataUtil;
import com.yunxince.intelligentsoul.web.GlobalRequestDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Service;

import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.Enumeration;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author yangyi
 * @version v 1.0
 * @date 2025/1/12 22:53
 */
//@Service
@Slf4j
@RequiredArgsConstructor
@Order(999)
@Service
public class InitSystemServiceImpl implements InitSystemService, InitializingBean {
    private final MetadataService metadataService;
    private final YxcUserService userService;
    private final RoleService roleService;
    private final MenuService menuService;
    private final RoleMenuService roleMenuService;
    private final UserRoleService userRoleService;
    private final IConfigService iConfigService;
    private final UpperComputerRegisterService upperComputerRegisterService;
    private Boolean init = false;

    @Override
    public void afterPropertiesSet() throws Exception {
        initSystemProcess();
    }









    @Override
    public void initSuperAdminRoleAndRoleUser() {
        //PageDTO<RoleQuery> pageDTO = new PageDTO<>();
        //pageDTO.setCurrent(1);
        //pageDTO.setSize(1);
        //RoleQuery roleQuery = new RoleQuery();
        //roleQuery.setRoleCode(SystemConstants.SUPER_RULE_CODE);
        //roleQuery.setUid(AuthorizationDataUtil.getRequestData().getUid());
        //pageDTO.setSearch(roleQuery);
        //PageDTO<RoleVO> roleVOPageDTO = roleService.queryPage(pageDTO);
        if (!this.init) {
            RoleDTO roleDTO = new RoleDTO();
            roleDTO.setRoleName(SystemConstants.SUPER_RULE_NAME);
            roleDTO.setRoleCode(SystemConstants.SUPER_RULE_CODE);
            roleDTO.setId(SnowflakeIdFactory.SNOW.nextId());
            roleDTO.setUid(AuthorizationDataUtil.getRequestData().getUid());
            roleDTO.setAuth(AuthEnum.BAN.getValue());
            roleService.add(roleDTO);
            UserRole userRole = new UserRole();
            userRole.setRoleId(roleDTO.getId());
            userRole.setUserId(AuthorizationDataUtil.getRequestData().getUserId());
            userRole.setCreateUserId(AuthorizationDataUtil.getRequestData().getUserId());
            userRole.setAuth(AuthEnum.BAN.getValue());
            userRole.setCreateTime(System.currentTimeMillis());
            userRole.setUpdateUserId(System.currentTimeMillis());
            userRoleService.save(userRole);
        }
    }

    @Override
    public void initNormalAccount() {
        log.info("###########init normal account start###########");
        if (!this.init) {
            List<YxcUser> yxcUsers = new ArrayList<>();
            for (int i = 0; i < SystemConstants.DEFAULT_ACCOUNT_NUMBER; i++) {
                YxcUser user = new YxcUser();
                String username = SystemConstants.INIT_USERNAME + i;
                user.setAuth(AuthEnum.EDIT_DELETE.getValue());
                user.setId(SnowflakeIdFactory.SNOW.nextId());
                user.setNickName(username);
                user.setUsername(username);
                String salt = RandomUtil.randomChar(6);
                user.setPassword(userService.generateEncryptPassword(SystemConstants.INIT_PASSWORD,salt));
                user.setSalt(salt);
                user.setUid(AuthorizationDataUtil.getRequestData().getUid());
                user.setCreateUserId(AuthorizationDataUtil.getRequestData().getUserId());
                user.setCreateTime(System.currentTimeMillis());
                user.setUpdateUserId(System.currentTimeMillis());
                yxcUsers.add(user);
            }
            userService.saveBatch(yxcUsers);
        }
    }

    @Override
    public void initNormalRole() {
        //PageDTO<RoleQuery> pageDTO = new PageDTO<>();
        //pageDTO.setCurrent(1);
        //pageDTO.setSize(1);
        //RoleQuery roleQuery = new RoleQuery();
        //roleQuery.setRoleCode(SystemConstants.REGULAR_RULE_CODE);
        //roleQuery.setUid(AuthorizationDataUtil.getRequestData().getUid());
        //pageDTO.setSearch(roleQuery);
        //PageDTO<RoleVO> roleVOPageDTO = roleService.queryPage(pageDTO);
        if (!this.init) {
            RoleDTO roleDTO = new RoleDTO();
            roleDTO.setRoleName(SystemConstants.REGULAR_RULE_NAME);
            roleDTO.setRoleCode(SystemConstants.REGULAR_RULE_CODE);
            roleDTO.setId(SnowflakeIdFactory.SNOW.nextId());
            roleDTO.setUid(AuthorizationDataUtil.getRequestData().getUid());
            roleDTO.setAuth(AuthEnum.BAN.getValue());
            roleDTO.setCreateTime(System.currentTimeMillis());
            roleDTO.setUpdateUserId(System.currentTimeMillis());
            roleService.add(roleDTO);
        }
        log.info("###########init normal role start###########");
    }

    @Override
    public void initNormalMenu() {

    }

    @Override
    public void initNormalRoleMenu() {

    }

    @Override
    public void initNormalRoleUser(String uid) {
        if (StrUtil.isNotBlank(uid)) {
            RoleQuery roleQuery = new RoleQuery();
            roleQuery.setUid(uid);
            roleQuery.setRoleCode(SystemConstants.REGULAR_RULE_CODE);
            List<RoleVO> roleVOS = roleService.queryList(roleQuery);
            if (CollUtil.isNotEmpty(roleVOS)) {
                RoleVO roleVO = roleVOS.get(0);
                YxcUserQuery yxcUserQuery = new YxcUserQuery();
                yxcUserQuery.setUid(uid);
                yxcUserQuery.setRoleInitUserQuery(true);
                List<YxcUserVO> yxcUserVOS = userService.queryList(yxcUserQuery);
                if (CollUtil.isNotEmpty(yxcUserVOS)) {
                    List<UserRole> initUserRoles = new ArrayList<>();
                    for (YxcUserVO yxcUserVO : yxcUserVOS) {
                        UserRole role = new UserRole();
                        role.setRoleId(roleVO.getId());
                        role.setUserId(yxcUserVO.getId());
                        role.setCreateUserId(AuthorizationDataUtil.getRequestData().getUserId());
                        role.setAuth(AuthEnum.EDIT_DELETE.getValue());
                        role.setCreateTime(System.currentTimeMillis());
                        role.setUpdateUserId(System.currentTimeMillis());
                        initUserRoles.add(role);
                    }
                    userRoleService.saveBatch(initUserRoles);
                }
            }
        }


    }

    @Override
    public void initSystemProcess() {
        log.info("###########init system process start###########");
        SystemConstants.internet_ip = WlanIpFetcherUtil.extractFirstIpAddress(WlanIpFetcherUtil.getWlanOrEthernetIpAddresses());
        log.info("#################ip################{}", SystemConstants.internet_ip);
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        String formattedTime = now.format(formatter);
        PageDTO<MetadataQuery> pageDTO = new PageDTO<>();
        pageDTO.setCurrent(1);
        pageDTO.setSize(1);
        MetadataQuery metadataQuery = new MetadataQuery();
        metadataQuery.setType("uid");
        metadataQuery.setDataSource("server");
        pageDTO.setSearch(metadataQuery);
        PageDTO<MetadataVO> metadataVOPageDTO = metadataService.queryPage(pageDTO);
        if (CollUtil.isEmpty(metadataVOPageDTO.getRecords())) {
            String uid = SystemConstants.UID + formattedTime;
            //初始化uid //初始化admin 账号 与角色 初始化菜单 初始化账号
            MetadataDTO metadataDTO = new MetadataDTO();
            metadataDTO.setUid(uid);
            metadataDTO.setType("uid");
            metadataDTO.setDataSource("server");
            metadataDTO.setData(uid);
            metadataService.add(metadataDTO);
            MetadataDTO metadataDTOSynToken = new MetadataDTO();
            metadataDTOSynToken.setUid(uid);
            metadataDTOSynToken.setType(MetaDataTypeEnum.SYN_TOKEN.getValue());
            metadataDTOSynToken.setDataSource("server");
            metadataDTOSynToken.setData(JWTHelper.generateDeviceToken(uid,System.currentTimeMillis()));
            metadataService.add(metadataDTO);
            iConfigService.saveLocalNameAndLocalUid(metadataDTO.getUid(),metadataDTO.getUid());
            SystemHelper.setLocalMetadata(metadataDTO);
            log.info("###########init metadataDTO  end###########");
            //初始化超管账号
            YxcUserDTO userDTO = new YxcUserDTO();
            userDTO.setUsername(SystemConstants.ADMIN_USER);
            userDTO.setNickName(SystemConstants.ADMIN_USER);
            String salt = RandomUtil.randomChar(6);
            userDTO.setPassword(userService.generateEncryptPassword(SystemConstants.INIT_ADMIN_PASSWORD,salt));
            userDTO.setUid(uid);
            userDTO.setAuth(AuthEnum.BAN.getValue());
            long userId = SnowflakeIdFactory.SNOW.nextId();
            userDTO.setId(userId);
            userDTO.setSalt(salt);
            userDTO.setCreateTime(System.currentTimeMillis());
            userDTO.setUpdateUserId(System.currentTimeMillis());
            userService.add(userDTO);
            GlobalRequestDTO globalRequestDTO = new GlobalRequestDTO();
            globalRequestDTO.setUsername(SystemConstants.ADMIN_USER);
            globalRequestDTO.setUserId(userId);
            globalRequestDTO.setUid(uid);
            AuthorizationDataUtil.setRequestData(globalRequestDTO);
            //初始化超管角色
            initSuperAdminRoleAndRoleUser();
            //初始化普通角色
            initNormalRole();
            //初始化普通账号
            initNormalAccount();
            //初始化普通角色与账号的关系
            initNormalRoleUser(uid);
            //初始化菜单
            //初始化角色和菜单对应关系
            log.info("###########init ADMIN USER process end#");
        }else{
            SystemHelper.setLocalMetadata(BeanUtil.copyBeanProp(metadataVOPageDTO.getRecords().get(0), MetadataDTO.class));
            this.init = true;
        }
        upperComputerRegisterService.scheduleLocalRegister();
    }

    public static void main(String[] args) {
        log.info("###########init system process start###########");
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        String formattedTime = now.format(formatter);
        String uid = SystemConstants.UID + formattedTime;
        log.info("uid: " + uid);
    }
}
