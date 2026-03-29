package com.yunxince.intelligentsoul.service.impl;

import cn.hutool.extra.spring.SpringUtil;
import cn.hutool.jwt.JWTPayload;
import cn.hutool.jwt.JWTUtil;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.conditions.query.QueryChainWrapper;
import com.yunxince.intelligentsoul.common.BizException;
import com.yunxince.intelligentsoul.common.util.JsonUtils;
import com.yunxince.intelligentsoul.common.util.SnowflakeIdFactory;
import com.yunxince.intelligentsoul.common.util.ZipUtil;
import com.yunxince.intelligentsoul.dto.RemoteServerDTO;
import com.yunxince.intelligentsoul.dto.SyncAssessmentUserDTO;
import com.yunxince.intelligentsoul.entity.DataTree;
import com.yunxince.intelligentsoul.entity.dto.SyncAssessmentUserDataDTO;
import com.yunxince.intelligentsoul.entity.po.AssessmentUserPO;
import com.yunxince.intelligentsoul.entity.po.ConfigPO;
import com.yunxince.intelligentsoul.entity.po.SyncTableLogPO;
import com.yunxince.intelligentsoul.entity.po.SyncTableRecordPO;
import com.yunxince.intelligentsoul.mapper.AssessmentUserMapper;
import com.yunxince.intelligentsoul.mapper.DataTreeMapper;
import com.yunxince.intelligentsoul.mapper.SyncTableLogMapper;
import com.yunxince.intelligentsoul.mapper.SyncTableRecordMapper;
import com.yunxince.intelligentsoul.service.AssessmentUserService;
import com.yunxince.intelligentsoul.service.IConfigService;
import com.yunxince.intelligentsoul.service.ISyncService;
import com.yunxince.intelligentsoul.web.GlobalRequestConstant;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.Pair;
import org.reflections.Reflections;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.MediaType;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import static com.yunxince.intelligentsoul.enums.DataTreeDataTypeEnum.PEOPLE;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author tsq
 * @since 2025-01-04
 */
@Slf4j
@Service
public class SyncServiceImpl implements ISyncService {

    @Resource
    private IConfigService configService;

    @Resource
    private SyncTableRecordMapper syncTableRecordMapper;

    @Resource
    private AssessmentUserService assessmentUserService;

    @Resource
    private AssessmentUserMapper assessmentUserMapper;

    @Resource
    private SyncTableLogMapper syncTableLogMapper;

    @Resource
    private DataTreeMapper dataTreeMapper;

    @Value("${file.path}")
    private String uploadPath;

    private Map<String, Map.Entry<Class<?>, ? extends BaseMapper>> TABLE_TO_MAPPER_MAP = new ConcurrentHashMap<>(128);


    @PostConstruct
    public void init() {
        // 创建一个Reflections对象，用于扫描指定包下的所有类
        Reflections reflections = new Reflections("com.yunxince.intelligentsoul.mapper");
        // 获取所有继承自BaseMapper的接口
        Set<Class<? extends BaseMapper>> mappers = reflections.getSubTypesOf(BaseMapper.class);
        // 遍历所有的Mapper接口
        for (Class<? extends BaseMapper> mapper : mappers) {
            // 获取Mapper接口的泛型参数类型
            Type[] genericInterfaces = mapper.getGenericInterfaces();
            for (Type genericInterface : genericInterfaces) {
                if (!(genericInterface instanceof ParameterizedType)) {
                    continue;
                }
                ParameterizedType parameterizedType = (ParameterizedType) genericInterface;
                Type[] actualTypeArguments = parameterizedType.getActualTypeArguments();
                for (Type actualTypeArgument : actualTypeArguments) {
                    if (!(actualTypeArgument instanceof Class)) {
                        continue;
                    }
                    Class<?> entityClass = (Class<?>) actualTypeArgument;
                    // 检查实体类是否是AssessmentFilePO
                    // 获取实体类上的@TableName注解的值
                    TableName tableNameAnnotation = entityClass.getAnnotation(TableName.class);
                    if (tableNameAnnotation == null) {
                        continue;
                    }
                    String tableName = tableNameAnnotation.value();
                    // 将Mapper接口和表名映射起来
                    TABLE_TO_MAPPER_MAP.put(tableName, new AbstractMap.SimpleEntry<>(entityClass, SpringUtil.getBean(mapper)));
                }
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String acceptSyncAssessmentUserData(SyncAssessmentUserDataDTO syncAssessmentUserDataDTO, MultipartFile file) {
        assessmentUserService.updateSyncAssessmentUserData(syncAssessmentUserDataDTO);
        try (java.io.InputStream inputStream = file.getInputStream()) {
            ZipUtil.unzipUserDataFolder(inputStream, uploadPath, syncAssessmentUserDataDTO.getDataTreeId(), syncAssessmentUserDataDTO.getAssessmentUserPO().getId());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return "success";
    }

    @Scheduled(fixedDelay = 6000000)
    public void sendSyncDataToRemoteServer() {
        String[] tables = new String[]{"yxc_user", "role", "user_role", "role_menu", "data_tree"};
        log.info("[SYNC] DATA_TREE 开始同步数据 ==========================================================");
        Pair<ConfigPO, RemoteServerDTO> syncConfig = getSyncConfig();
        if (syncConfig == null) {
            return;
        }
        RemoteServerDTO remoteServerDTO = syncConfig.getRight();
        ConfigPO localUidConfig = syncConfig.getLeft();
        WebClient webClient = WebClient.create();

        log.info("[SYNC] DATA_TREE 开始同步数据到remote:{}", remoteServerDTO);
        String remoteUid = remoteServerDTO.getUid();
        String url = remoteServerDTO.getUrl();
        if (isInvalidUid(remoteUid, url, localUidConfig)) {
            log.error("[SYNC] DATA_TREE 同步服务器配置错误:{}", remoteServerDTO);
            return;
        }
        for (String table : tables) {
            while (true) {
                long start = System.currentTimeMillis();
                SyncTableRecordPO syncTableRecordPO = getSyncRecord(table, remoteUid);
                long lastSyncTime = syncTableRecordPO.getLastSyncUpdateTime();
                BaseMapper mapper = TABLE_TO_MAPPER_MAP.get(table).getValue();
                QueryChainWrapper<?> queryWrapper = new QueryChainWrapper<>(TABLE_TO_MAPPER_MAP.get(table).getValue());
                queryWrapper.gt("update_time", lastSyncTime).orderByAsc("update_time").last("LIMIT 1");
                Object syncObject = mapper.selectOne(queryWrapper.getWrapper());
                if (syncObject == null) {
                    log.warn("[SYNC] DATA_TREE 没有新的数据需要同步");
                    break;
                }
                long objectUpdateTime;
                long id;
                try {
                    Field updateTimeField = syncObject.getClass().getDeclaredField("updateTime");
                    updateTimeField.setAccessible(true);
                    objectUpdateTime = (long) updateTimeField.get(syncObject);

                    Field idField = syncObject.getClass().getDeclaredField("id");
                    idField.setAccessible(true);
                    id = (long) idField.get(syncObject);
                } catch (NoSuchFieldException | IllegalAccessException e) {
                    log.warn("[SYNC] DATA_TREE 无主键和update_time字段");
                    break;
                }

                log.info("[SYNC] DATA_TREE 开始向uid:{} 同步数据:{}", remoteUid, syncObject);
                boolean isSuccess;
                long finalObjectUpdateTime = objectUpdateTime;
                long finalId = id;
                Mono<Boolean> resultMono = webClient.post()
                        .uri(url + "/v1/intelligentsoul/sync/table")
                        .header("Authorization", "Bearer " + remoteServerDTO.getToken())
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .bodyValue(syncObject)
                        .retrieve()
                        .toBodilessEntity()
                        .map(response -> {
                            if (response.getStatusCode().is2xxSuccessful()) {
                                log.info("[SYNC] DATA_TREE 同步成功:{}", finalId);
                                return true;
                            }
                            log.error("[SYNC] DATA_TREE 同步失败,状态码:{}", response.getStatusCode());
                            errorLog(table, finalObjectUpdateTime, remoteUid, finalId, "[调用同步接口错误] " + response.getStatusCode());
                            return false;
                        })
                        .onErrorResume(error -> {
                            log.error("[SYNC] DATA_TREE 同步失败,连接服务器发生异常:{}", error.getMessage());
                            errorLog("data_tree", finalObjectUpdateTime, remoteUid, finalId, "[连接远程服务出错] " + error);
                            return Mono.just(false);
                        });
                isSuccess = Boolean.TRUE.equals(resultMono.block());
                if (isSuccess) {
                    syncTableRecordMapper.update(null, new LambdaUpdateWrapper<SyncTableRecordPO>()
                            .eq(SyncTableRecordPO::getId, syncTableRecordPO.getId())
                            .set(SyncTableRecordPO::getDataId, id)
                            .set(SyncTableRecordPO::getLastSyncUpdateTime, objectUpdateTime));
                    okLog("data_tree", objectUpdateTime, remoteUid, id);
                } else {
                    break;
                }
                long end = System.currentTimeMillis();
                log.info("[SYNC] DATA_TREE 结束向uid:{} 同步数据:{} 耗时:{}", remoteUid, id, end - start);
            }
        }
        log.info("[SYNC] DATA_TREE 结束同步数据到remote:{}", remoteServerDTO);
        log.info("[SYNC] DATA_TREE 结束同步数据 ==========================================================");
    }


    @Override
    public String acceptSyncTableRecord(String table, String data) {
        if (TABLE_TO_MAPPER_MAP.get(table) == null || TABLE_TO_MAPPER_MAP.get(table).getKey() == null || TABLE_TO_MAPPER_MAP.get(table).getValue() == null) {
            throw new BizException("TABLE_NOT_EXIST", "表不存在");
        }
        Object entity;
        try {
            // 反序列化数据
            Class<?> entityClass = TABLE_TO_MAPPER_MAP.get(table).getKey();
            entity = JsonUtils.fromJson(data, entityClass);

            Field idField = entityClass.getDeclaredField("id");
            idField.setAccessible(true);
            long id = (long) idField.get(entity);
            // 插入数据
            Object old = TABLE_TO_MAPPER_MAP.get(table).getValue().selectById(id);
            if (old == null) {
                TABLE_TO_MAPPER_MAP.get(table).getValue().insert(entity);
            } else {
                TABLE_TO_MAPPER_MAP.get(table).getValue().updateById(entity);
            }
            return "OK";
        } catch (Exception e) {
            log.error("反序列化数据失败", e);
            throw new BizException("SYNC_ERROR", e.getMessage());
        }
    }

    @Override
    public SyncAssessmentUserDTO sendSyncUserDataPackageToRemoteServer(Long assessmentUserId) {
        log.info("[SYNC] USER_DATA 开始同步数据 ==========================================================");
        Pair<ConfigPO, RemoteServerDTO> syncConfig = getSyncConfig();
        if (syncConfig == null) {
            return SyncAssessmentUserDTO.fail("同步配置错误", null);
        }
        AssessmentUserPO assessmentUserPO = assessmentUserMapper.selectById(assessmentUserId);
        if (assessmentUserPO == null) {
            log.warn("[SYNC] USER_DATA 用户不存在");
            return SyncAssessmentUserDTO.fail("测评用户不存在", syncConfig.getRight(), assessmentUserId);
        }
        RemoteServerDTO remoteServerDTO = syncConfig.getRight();
        ConfigPO localUidConfig = syncConfig.getLeft();
        WebClient webClient = WebClient.create();
        log.info("[SYNC] USER_DATA 开始同步数据到remote:{}", remoteServerDTO);
        String remoteUid = remoteServerDTO.getUid();
        String url = remoteServerDTO.getUrl();
        if (isInvalidUid(remoteUid, url, localUidConfig)) {
            log.error("[SYNC] USER_DATA 同步服务器配置错误:{}", remoteServerDTO);
            return SyncAssessmentUserDTO.fail("远程服务器配置错误", syncConfig.getRight());
        }
        String zipPath = null;
        try {
            long start = System.currentTimeMillis();
            SyncAssessmentUserDataDTO syncAssessmentUserDataDTO = assessmentUserService.getSyncAssessmentUserData(assessmentUserPO);
            try {
                zipPath = ZipUtil.zipUserDataFolder(uploadPath, syncAssessmentUserDataDTO.getDataTreeId(), syncAssessmentUserDataDTO.getAssessmentUserPO().getId());
            } catch (IOException e) {
                log.error("[SYNC] DATA_TREE 同步失败,压缩文件出错:", e);
                errorLog("assessment_user", assessmentUserPO.getUpdateTime(), remoteUid, assessmentUserPO.getId(), "[压缩文件出错] " + e.getMessage());
                return SyncAssessmentUserDTO.fail("同步数据处理失败请联系管理员", syncConfig.getRight());
            }
            log.info("[SYNC] DATA_TREE 开始向uid:{} 同步数据:{},文件:{}", remoteUid, syncAssessmentUserDataDTO, zipPath);
            // 创建 MultipartBodyBuilder 来构建多部分表单数据
            MultipartBodyBuilder builder = new MultipartBodyBuilder();
            builder.part("syncAssessmentUserData", syncAssessmentUserDataDTO);
            builder.part("file", new FileSystemResource(zipPath));
            boolean isSuccess;
            Mono<Boolean> resultMono = webClient.post()
                    .uri(url + "/v1/intelligentsoul/sync/user-data")
                    .header("Authorization", "Bearer " + remoteServerDTO.getToken())
                    .contentType(MediaType.parseMediaType("multipart/form-data"))
                    .body(BodyInserters.fromMultipartData(builder.build()))
                    .retrieve()
                    .toBodilessEntity()
                    .map(response -> {
                        if (response.getStatusCode().is2xxSuccessful()) {
                            log.info("[SYNC] DATA_TREE 同步成功:{}", assessmentUserPO.getId());
                            return true;
                        }
                        log.error("[SYNC] DATA_TREE 同步失败,状态码:{}", response.getStatusCode());
                        errorLog("assessment_user", assessmentUserPO.getUpdateTime(), remoteUid, assessmentUserPO.getId(), "[调用同步接口错误] " + response.getStatusCode());
                        return false;
                    })
                    .onErrorResume(error -> {
                        log.error("[SYNC] DATA_TREE 同步失败,连接服务器发生异常:{}", error.getMessage(), error);
                        errorLog("assessment_user", assessmentUserPO.getUpdateTime(), remoteUid, assessmentUserPO.getId(), "[连接远程服务出错] " + error);
                        return Mono.just(false);
                    });
            isSuccess = Boolean.TRUE.equals(resultMono.block());
            if (isSuccess) {
                okLog("assessment_user", assessmentUserPO.getUpdateTime(), remoteUid, assessmentUserPO.getId());
                log.info("[SYNC] DATA_TREE 结束向uid:{} 同步数据:{} 耗时:{} 结果：成功", remoteUid, assessmentUserPO.getId(), System.currentTimeMillis() - start);
                log.info("[SYNC] USER_DATA 结束同步数据 ==========================================================");
                return SyncAssessmentUserDTO.success(syncConfig.getRight(), assessmentUserPO);
            }
            log.info("[SYNC] DATA_TREE 结束向uid:{} 同步数据:{} 耗时:{} 结果：失败", remoteUid, assessmentUserPO.getId(), System.currentTimeMillis() - start);
            log.info("[SYNC] USER_DATA 结束同步数据 ==========================================================");
            return SyncAssessmentUserDTO.fail("远程服务器配置错误", syncConfig.getRight());
        } finally {
            if (zipPath != null) {
                try {
                    Files.deleteIfExists(new File(zipPath).toPath());
                } catch (IOException e) {
                    log.info("[SYNC] 删除压缩文件 {} 失败: {}", zipPath, e.getMessage(), e);
                }
            }
        }
    }


    /**
     * 获取最新同步记录时间点
     *
     * @param tableName       表名
     * @param remoteServerUid 远程服务器uid
     * @return {@link SyncTableRecordPO} 同步记录
     */
    private SyncTableRecordPO getSyncRecord(String tableName, String remoteServerUid) {
        // 获取表的最后一次同步时间
        SyncTableRecordPO syncTableRecordPO = syncTableRecordMapper.selectOne(new LambdaQueryWrapper<SyncTableRecordPO>()
                .eq(SyncTableRecordPO::getTableName, tableName)
                .eq(SyncTableRecordPO::getRemoteServerUid, remoteServerUid)
                .orderByAsc(SyncTableRecordPO::getLastSyncUpdateTime)
                .last("LIMIT 1"));
        if (syncTableRecordPO != null) {
            return syncTableRecordPO;
        }
        SyncTableRecordPO syncTableRecord = new SyncTableRecordPO();
        syncTableRecord.setId(SnowflakeIdFactory.SNOW.nextId());
        syncTableRecord.setTableName(tableName);
        syncTableRecord.setRemoteServerUid(remoteServerUid);
        syncTableRecord.setLastSyncUpdateTime(0L);
        syncTableRecord.setDataId(0L);
        syncTableRecordMapper.insert(syncTableRecord);
        return syncTableRecord;
    }

    /**
     * 获取同步配置
     *
     * @return
     */
    public Pair<ConfigPO, RemoteServerDTO> getSyncConfig() {
        ConfigPO remoteServerListConfig = configService.getConfig("REMOTE_SERVER");
        ConfigPO localUidConfig = configService.getConfig("LOCAL_UID");
        if (localUidConfig == null || localUidConfig.getConfigValue() == null || localUidConfig.getConfigValue().isEmpty()) {
            log.warn("[SYNC] 当前系统初始化未完成, 未配置本地uid");
            return null;
        }
        if (remoteServerListConfig == null || remoteServerListConfig.getConfigValue() == null || remoteServerListConfig.getConfigValue().isEmpty()) {
            log.info("[SYNC] 未配置远程服务器地址");
            return null;
        }
        RemoteServerDTO remoteServerDTO = JsonUtils.fromJson(remoteServerListConfig.getConfigValue(), RemoteServerDTO.class);
        if (remoteServerDTO == null) {
            log.info("[SYNC] 未配置远程服务器地址");
            return null;
        }

        try {
            String token = remoteServerDTO.getToken();
            JWTPayload payload = JWTUtil.parseToken(token).getPayload();
            String uid = (String) payload.getClaim(GlobalRequestConstant.UID);
            remoteServerDTO.setUid(uid);
        } catch (Exception e) {
            log.error("[SYNC] Token解析失败, 跳过该服务器: {}", remoteServerDTO, e);
        }

        return Pair.of(localUidConfig, remoteServerDTO);
    }


    /**
     * 同步成功日志
     *
     * @param tableName       表名
     * @param syncUpdateTime  同步数据更新时间
     * @param remoteServerUid 远程服务器uid
     * @param dataId          数据id
     */
    public void okLog(String tableName, long syncUpdateTime, String remoteServerUid, Long dataId) {
        log(tableName, syncUpdateTime, remoteServerUid, dataId, true, "");
    }

    /**
     * 失败日志记录
     *
     * @param tableName       表名
     * @param syncUpdateTime  同步数据更新时间
     * @param remoteServerUid 远程服务器uid
     * @param dataId          数据id
     * @param reason          失败原因
     */
    public void errorLog(String tableName, long syncUpdateTime, String remoteServerUid, Long dataId, String reason) {
        log(tableName, syncUpdateTime, remoteServerUid, dataId, false, reason);
    }

    /**
     * 同步日志
     *
     * @param tableName       表名
     * @param syncUpdateTime  同步数据更新时间
     * @param remoteServerUid 远程服务器uid
     * @param dataId          数据id
     * @param status          同步状态
     * @param reason          失败原因
     */
    public void log(String tableName, long syncUpdateTime, String remoteServerUid, Long dataId, Boolean status, String reason) {
        SyncTableLogPO syncTableLogPO = new SyncTableLogPO();
        syncTableLogPO.setId(SnowflakeIdFactory.SNOW.nextId());
        syncTableLogPO.setTableName(tableName);
        syncTableLogPO.setRemoteServerUid(remoteServerUid);
        syncTableLogPO.setDataId(dataId);
        syncTableLogPO.setSyncUpdateTime(syncUpdateTime);
        syncTableLogPO.setStatus(status);
        syncTableLogPO.setReason(reason);
        syncTableLogPO.setCreateTime(System.currentTimeMillis());
        syncTableLogMapper.insert(syncTableLogPO);
    }

    /**
     * 判断uid是否有效
     *
     * @param uid            远程服务器uid
     * @param url            远程服务器url
     * @param localUidConfig 本地uid
     * @return boolean
     */
    public boolean isInvalidUid(String uid, String url, ConfigPO localUidConfig) {
        if (uid == null || uid.isEmpty() || url == null || url.isEmpty()) {
            return true;
        }
        if (url.contains("localhost") || url.contains("127.0.0.1")) {
            return true;
        }
        return false;
    }

    @Override
    public SyncTableLogPO latestSyncLog(Long assessmentUserId) {
        return syncTableLogMapper.selectOne(new LambdaQueryWrapper<SyncTableLogPO>().eq(SyncTableLogPO::getDataId, assessmentUserId)
                .eq(SyncTableLogPO::getTableName, "assessment_user").orderByDesc(SyncTableLogPO::getId).last("LIMIT 1"));
    }

    @Override
    public List<SyncAssessmentUserDTO> syncTreeUser(Long dataTreeId) {
        List<SyncAssessmentUserDTO> result = new ArrayList<>();
        DataTree dataTree = dataTreeMapper.selectOne(new LambdaQueryWrapper<DataTree>().eq(DataTree::getId, dataTreeId).eq(DataTree::getDeleted, 0L));
        if (dataTree == null) {
            throw new BizException("DATA_TREE_NOT_EXIST", "节点不存在");
        }
        String path = dataTree.getPath();
        List<DataTree> userList = dataTree.selectList(new LambdaQueryWrapper<DataTree>().like(DataTree::getPath, path).eq(DataTree::getDataType, PEOPLE.getValue()));
        for (DataTree user : userList) {
            result.add(sendSyncUserDataPackageToRemoteServer(user.getId()));
        }
        Map<Long, String> idToNameMap = userList.stream().collect(Collectors.toMap(DataTree::getId, DataTree::getName, (o, n) -> o));
        for (SyncAssessmentUserDTO syncAssessmentUserDTO : result) {
            String name = idToNameMap.get(syncAssessmentUserDTO.getAssessmentUserId());
            if (name != null) {
                syncAssessmentUserDTO.setAssessmentUserName(name);
            }
        }
        return result;
    }

}
