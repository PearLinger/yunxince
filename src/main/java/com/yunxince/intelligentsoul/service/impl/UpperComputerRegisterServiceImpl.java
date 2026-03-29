package com.yunxince.intelligentsoul.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.BooleanUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yunxince.intelligentsoul.common.BizException;
import com.yunxince.intelligentsoul.common.ResultCode;
import com.yunxince.intelligentsoul.constants.SystemConstants;
import com.yunxince.intelligentsoul.dto.*;
import com.yunxince.intelligentsoul.entity.UpperComputerRegister;
import com.yunxince.intelligentsoul.entity.po.AssessmentQuestionPO;
import com.yunxince.intelligentsoul.helper.JWTHelper;
import com.yunxince.intelligentsoul.helper.SynTokenHelper;
import com.yunxince.intelligentsoul.helper.SystemHelper;
import com.yunxince.intelligentsoul.helper.TokenHelper;
import com.yunxince.intelligentsoul.mapper.UpperComputerRegisterMapper;
import com.yunxince.intelligentsoul.service.UpperComputerRegisterService;
import com.yunxince.intelligentsoul.utils.IpUtils;
import com.yunxince.intelligentsoul.vo.UpperComputerRegisterVO;
import com.yunxince.intelligentsoul.query.UpperComputerRegisterQuery;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yunxince.intelligentsoul.common.PageDTO;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import com.yunxince.intelligentsoul.utils.PageUtil;
import com.yunxince.intelligentsoul.utils.BeanUtil;
import cn.hutool.core.util.StrUtil;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.swing.table.TableRowSorter;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;


/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author yangyi
 * @since 2025-01-11
 */
@Slf4j
@Service
public class UpperComputerRegisterServiceImpl extends ServiceImpl<UpperComputerRegisterMapper,UpperComputerRegister> implements UpperComputerRegisterService {
    public Map<String,UpperComputerRegisterVO> uidRegisterStatus = new HashMap<>();

    @Resource
    @Lazy
    UpperComputerRegisterService upperComputerRegisterService;


    @Resource
    @Lazy
    SynTokenHelper synTokenHelper;

    private String REGISTER_URL = "/v1/intelligentsoul/open/register";

    private Boolean REGISTER_STATUS = Boolean.FALSE;

    ScheduledExecutorService SCHEDULER_REGISTER = Executors.newSingleThreadScheduledExecutor();

    ScheduledExecutorService SCHEDULER_REGISTER_LOCAL = Executors.newSingleThreadScheduledExecutor();


    @PostConstruct
    public void init() {
        ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
        log.info("定时任务检查上下线状态启动");
        Runnable task = () -> {
            try {
                long l = System.currentTimeMillis();
                List<UpperComputerRegister> upperComputerRegisterList = upperComputerRegisterService.list();
                if (CollUtil.isNotEmpty(upperComputerRegisterList)) {
                    List<UpperComputerRegister> collect = upperComputerRegisterList.stream().filter(e -> {
                        Long updateTime = e.getUpdateTime();
                        Integer expireCycleTime = e.getExpireCycleTime();
                        if (expireCycleTime == null) {
                            expireCycleTime = 6000;
                        }
                        if (updateTime != null && updateTime + expireCycleTime < l) {
                            return true;
                        }
                        return false;
                    }).collect(Collectors.toList());
                    if (CollUtil.isNotEmpty(collect)) {
                        collect.stream().forEach(e -> {
                            e.setOnline(false);
                        });
                        this.updateBatchById(collect);
                    }
                }
            } catch (Exception e) {
                log.error("定时任务检查上下线状态异常",e);
            }
        };

        scheduler.scheduleAtFixedRate(task,0,4000,TimeUnit.MILLISECONDS);
    }

    ;

    @Override
    public Boolean request(UpperComputerRegisterRequestDTO dto,HttpServletRequest request) {
        UpperComputerRegisterDTO upperComputerRegisterDTO = BeanUtil.copyBeanProp(dto,UpperComputerRegisterDTO.class);
        upperComputerRegisterDTO.setOnline(true);
        upperComputerRegisterDTO.setAgree(false);
        upperComputerRegisterDTO.setUid(dto.getUid());
        upperComputerRegisterDTO.setName(dto.getUid());
        upperComputerRegisterDTO.setIp(IpUtils.getIpAddr(request));
        upperComputerRegisterDTO.setSourceData(SystemConstants.CLIENT);
        long tokenExpireTime = System.currentTimeMillis() + SystemConstants.EXPIRE_TIME;
        upperComputerRegisterDTO.setToken(JWTHelper.generateDeviceToken(dto.getUid(),tokenExpireTime));
        upperComputerRegisterDTO.setTokenExpireTime(tokenExpireTime);
        this.add(BeanUtil.copyBeanProp(upperComputerRegisterDTO,UpperComputerRegisterDTO.class));
        return true;
    }

    @Override
    public Boolean updateAgree(UpperComputerRegisterAgreeDTO dto) {
        if (ObjectUtil.isNull(dto.getId()) || ObjectUtil.isNull(dto.getAgree())) {
            throw new BizException(ResultCode.BAD_REQUEST);
        }
        if (!dto.getAgree()) {
            UpperComputerRegisterVO byId = this.getById(dto.getId());
            if (byId != null) {
                synTokenHelper.removeToken(byId.getUid());
            }

        }
        this.updateById(BeanUtil.copyBeanProp(dto,UpperComputerRegister.class));
        return true;
    }

    @Override
    public PageDTO<UpperComputerRegisterVO> queryPage(PageDTO<UpperComputerRegisterQuery> pageDTO) {
        Page<UpperComputerRegister> page = PageUtil.query(pageDTO);
        LambdaQueryWrapper<UpperComputerRegister> lqw = getWrapper(pageDTO.getSearch());

        page = this.page(page,lqw);
        return PageUtil.build(page,UpperComputerRegisterVO.class,(source,target) -> setOther(target));
    }

    @Override
    public List<UpperComputerRegisterVO> queryList(UpperComputerRegisterQuery query) {
        LambdaQueryWrapper<UpperComputerRegister> lqw = getWrapper(query);
        List<UpperComputerRegister> list = this.list(lqw);
        return BeanUtil.copyListAndOperator(list,UpperComputerRegisterVO.class,(source,target) -> setOther(target));
    }

    private void setOther(UpperComputerRegisterVO target) {
    }

    @Override
    public UpperComputerRegisterVO getById(Long id) {
        if (ObjectUtil.isNull(id)) {
            throw new BizException(ResultCode.BAD_REQUEST);
        }
        UpperComputerRegisterVO result = null;
        UpperComputerRegister record = super.getById(id);
        if (record != null) {
            result = new UpperComputerRegisterVO();
            BeanUtil.copyProperties(record,result);
        }
        return result;
    }

    @Override
    public Boolean add(UpperComputerRegisterDTO dto) {
        valParams(dto);
        UpperComputerRegister record = new UpperComputerRegister();
        BeanUtil.copyProperties(dto,record);
        return this.save(record);
    }

    @Override
    public Boolean updateById(UpperComputerRegisterDTO dto) {
        if (ObjectUtil.isNull(dto.getId())) {
            throw new BizException(ResultCode.BAD_REQUEST);
        }
        valParams(dto);
        UpperComputerRegister record = new UpperComputerRegister();
        BeanUtil.copyProperties(dto,record);
        return this.updateById(record);
    }

    private void valParams(UpperComputerRegisterDTO dto) {
    }

    @Override
    public Boolean removeById(Long id) {
        if (ObjectUtil.isNull(id)) {
            throw new BizException(ResultCode.BAD_REQUEST);
        }
        return super.removeById(id);
    }

    @Override
    public Boolean tokenExpired(String uid) {
        if (StrUtil.isBlank(uid)) {
            log.warn("uid为空:{}",uid);
            return false;
        }
        UpperComputerRegisterVO upperComputerRegisterVO = uidRegisterStatus.get(uid);
        if (upperComputerRegisterVO == null) {
            log.warn("注册机器uid不存在,uid:{}",uid);
            return false;
        }
        if (!upperComputerRegisterVO.getAgree()) {
            log.warn("token已禁用,uid:{}");
            return false;
        }
        if (System.currentTimeMillis() > upperComputerRegisterVO.getTokenExpireTime()) {
            log.warn("token已过期,uid:{}");
            return false;
        }
        return true;
    }

    @Override
    public void initLocal(String uid) {
        PageDTO<UpperComputerRegisterQuery> query = new PageDTO<>();
        query.setSize(1);
        query.setCurrent(1);
        UpperComputerRegisterQuery search = new UpperComputerRegisterQuery();
        search.setUid(uid);
        query.setSearch(search);
        PageDTO<UpperComputerRegisterVO> upperComputerRegisterVOPageDTO = this.queryPage(query);
        if (upperComputerRegisterVOPageDTO.getTotal() == 0) {
            UpperComputerRegister upperComputerRegister = new UpperComputerRegister();
            upperComputerRegister.setUid(uid);
            upperComputerRegister.setOnline(true);
            upperComputerRegister.setAgree(true);
            upperComputerRegister.setIp(SystemConstants.internet_ip);
            upperComputerRegister.setName("设备-" + uid);
            upperComputerRegister.setSourceData(SystemConstants.SERVER);
            upperComputerRegister.setTokenExpireTime(System.currentTimeMillis() + SystemConstants.EXPIRE_TIME);
            this.save(upperComputerRegister);
        }
    }

    @Override
    public void scheduleRegister(String url) {
        if (StrUtil.isBlank(url)) {
            log.warn("定时注册url为空:{}",url);
            return;
        }
        Runnable task = () -> {
                log.info("定时注册:{}",url);
                HttpRequest get = HttpUtil.createGet(url+REGISTER_URL);
                MetadataDTO localMetadata = SystemHelper.getLocalMetadata();
                String uid = localMetadata.getUid();
                get.form("uid",uid).execute();
        };
        if (!REGISTER_STATUS) {
            log.info("定时注册未开启:{}",url);
            REGISTER_STATUS = Boolean.TRUE;
        }else{
            log.info("定时注册重新生成:{}",url);
            SCHEDULER_REGISTER.shutdown();
            SCHEDULER_REGISTER = Executors.newSingleThreadScheduledExecutor();
        }

        SCHEDULER_REGISTER.scheduleAtFixedRate(task,0,3000,TimeUnit.MILLISECONDS);

    }

    @Override
    public void scheduleLocalRegister() {
        Runnable task = () -> {
            try {
                log.info("定时注册本地:{}",SystemHelper.getLocalMetadata().getUid());
                upperComputerRegisterService.register(SystemHelper.getLocalMetadata().getUid(),null);
            } catch (Exception e) {
                log.error("定时注册本地异常",e);
            }
        };
        SCHEDULER_REGISTER_LOCAL.scheduleAtFixedRate(task,0,10000,TimeUnit.MILLISECONDS);
    }

    @Override
    public void register(String uid,HttpServletRequest request) {
        if (StrUtil.isBlank(uid)) {
            log.warn("uid为空:{}",uid);
            return;
        }
        UpperComputerRegisterQuery upperComputerRegisterQuery = new UpperComputerRegisterQuery();
        upperComputerRegisterQuery.setUid(uid);
        List<UpperComputerRegisterVO> upperComputerRegisterVOS = this.queryList(upperComputerRegisterQuery);
        if (CollUtil.isEmpty(upperComputerRegisterVOS)) {
            UpperComputerRegisterDTO upperComputerRegisterDTO = new UpperComputerRegisterDTO();
            upperComputerRegisterDTO.setUid(uid);
            upperComputerRegisterDTO.setOnline(true);
            if (request == null) {
                upperComputerRegisterDTO.setIp("127.0.0.1");
            }else{
                upperComputerRegisterDTO.setIp(IpUtils.getIpAddr(request));
            }
            upperComputerRegisterDTO.setName("设备-" + uid);
            upperComputerRegisterDTO.setToken(JWTHelper.generateDeviceToken(uid,System.currentTimeMillis()));
            upperComputerRegisterDTO.setUpdateTime(System.currentTimeMillis());
            if (uid.equals(SystemHelper.getLocalMetadata().getUid())) {
                upperComputerRegisterDTO.setSourceData(SystemConstants.SERVER);
                upperComputerRegisterDTO.setAgree(true);
                upperComputerRegisterDTO.setTokenExpireTime(System.currentTimeMillis() + SystemConstants.EXPIRE_TIME);
            } else {
                upperComputerRegisterDTO.setSourceData(SystemConstants.CLIENT);
            }
            this.add(upperComputerRegisterDTO);
        } else {
            UpperComputerRegisterVO upperComputerRegisterVO = upperComputerRegisterVOS.get(0);
            upperComputerRegisterVO.setOnline(true);
            upperComputerRegisterVO.setUpdateTime(System.currentTimeMillis());
            this.updateById(BeanUtil.copyBeanProp(upperComputerRegisterVO,UpperComputerRegister.class));
        }
    }

    private LambdaQueryWrapper<UpperComputerRegister> getWrapper(UpperComputerRegisterQuery query) {
        LambdaQueryWrapper<UpperComputerRegister> lqw = new LambdaQueryWrapper<>();
        if (query != null) {
            if (query.getId() != null) {
                lqw.eq(UpperComputerRegister::getId,query.getId());
            }
            if (StrUtil.isNotEmpty(query.getUid())) {
                lqw.eq(UpperComputerRegister::getUid,query.getUid());
            }
            if (query.getOnline() != null) {
                lqw.eq(UpperComputerRegister::getOnline,query.getOnline());
            }
            if (StrUtil.isNotEmpty(query.getName())) {
                lqw.eq(UpperComputerRegister::getName,query.getName());
            }
            if (StrUtil.isNotEmpty(query.getIp())) {
                lqw.eq(UpperComputerRegister::getIp,query.getIp());
            }
            if (query.getAgree() != null) {
                lqw.eq(UpperComputerRegister::getAgree,query.getAgree());
            }
            if (StrUtil.isNotEmpty(query.getToken())) {
                lqw.eq(UpperComputerRegister::getToken,query.getToken());
            }
            if (query.getUpdateTime() != null) {
                lqw.eq(UpperComputerRegister::getUpdateTime,query.getUpdateTime());
            }
            if (query.getCreateUserId() != null) {
                lqw.eq(UpperComputerRegister::getCreateUserId,query.getCreateUserId());
            }
            if (query.getTokenExpireTime() != null) {
                lqw.eq(UpperComputerRegister::getTokenExpireTime,query.getTokenExpireTime());
            }
        }
        lqw.orderByDesc(UpperComputerRegister::getId);
        return lqw;
    }

    @Override
    public Boolean updateName(UpperComputerRegisterReqDTO dto) {
        if (dto.getId() != null && StrUtil.isNotBlank(dto.getName())) {
            LambdaUpdateWrapper<UpperComputerRegister> lambdaUpdateWrapper = new LambdaUpdateWrapper();
            lambdaUpdateWrapper.set(UpperComputerRegister::getName,dto.getName()).
                    eq(UpperComputerRegister::getId,dto.getId());
            return this.update(lambdaUpdateWrapper);
        }
        return false;
    }
}
