package com.yunxince.intelligentsoul.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yunxince.intelligentsoul.common.BizException;
import com.yunxince.intelligentsoul.common.PageDTO;
import com.yunxince.intelligentsoul.common.ResultCode;
import com.yunxince.intelligentsoul.common.util.SnowflakeIdFactory;
import com.yunxince.intelligentsoul.constants.SystemConstants;
import com.yunxince.intelligentsoul.dto.DataTreeAddDTO;
import com.yunxince.intelligentsoul.dto.DataTreeAddUserDTO;
import com.yunxince.intelligentsoul.dto.DataTreeDTO;
import com.yunxince.intelligentsoul.dto.DataTreeUpdateDTO;
import com.yunxince.intelligentsoul.entity.DataTree;
import com.yunxince.intelligentsoul.entity.UpperComputerRegister;
import com.yunxince.intelligentsoul.entity.UserRole;
import com.yunxince.intelligentsoul.enums.DataTreeDataTypeEnum;
import com.yunxince.intelligentsoul.mapper.DataTreeMapper;
import com.yunxince.intelligentsoul.query.DataTreeQuery;
import com.yunxince.intelligentsoul.query.RoleQuery;
import com.yunxince.intelligentsoul.service.*;
import com.yunxince.intelligentsoul.utils.BeanUtil;
import com.yunxince.intelligentsoul.utils.PageUtil;
import com.yunxince.intelligentsoul.utils.RandomUtil;
import com.yunxince.intelligentsoul.vo.*;
import com.yunxince.intelligentsoul.web.AuthorizationDataUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;


/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author yangyi
 * @since 2025-02-12
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DataTreeServiceImpl extends ServiceImpl<DataTreeMapper, DataTree> implements DataTreeService {
    @Resource
    UpperComputerRegisterService upperComputerRegisterService;

    @Resource
    MetadataService metadataService;

    @Resource
    UserRoleService userRoleService;

    @Resource
    RoleService roleService;

    @Resource
    AssessmentUserService assessmentUserService;

    @Resource
    DataTreeMapper dataTreeMapper;


    @Override
    public PageDTO<DataTreeVO> queryPage(PageDTO<DataTreeQuery> pageDTO) {
        Page<DataTree> page = PageUtil.query(pageDTO);
        LambdaQueryWrapper<DataTree> lqw = getWrapper(pageDTO.getSearch());

        page = this.page(page, lqw);
        return PageUtil.build(page, DataTreeVO.class, (source, target) -> setOther(target));
    }

    private Boolean isSuperAdmin(List<RoleVO> roleVOS) {
        if (CollUtil.isEmpty(roleVOS))
            return false;
        return roleVOS.stream().anyMatch(roleVO -> SystemConstants.SUPER_RULE_CODE.equals(roleVO.getRoleCode()));
    }

    private Boolean isAdmin(List<RoleVO> roleVOS) {
        if (CollUtil.isEmpty(roleVOS))
            return false;
        return roleVOS.stream().anyMatch(roleVO -> SystemConstants.ADMIN_RULE_CODE.equals(roleVO.getRoleCode()));
    }

    private List<UpperComputerRegister> getUpperComputerRegisterS(List<UpperComputerRegister> upperComputerRegisters, Boolean isSuperAdmin) {
        if (CollUtil.isEmpty(upperComputerRegisters)) {
            return null;
        }
        int size = upperComputerRegisters.size();
        if (size == 1) {
            return null;
        }
        if (isSuperAdmin) {
            return upperComputerRegisters;
        }
        List<UpperComputerRegister> collect = upperComputerRegisters.stream().filter(u -> u.getUid().equals(AuthorizationDataUtil.getRequestData().getUid())).collect(Collectors.toList());
        if (CollUtil.isEmpty(collect)) {
            return null;
        }
        return collect;
    }


    private static void printChildren(DataTreeListVO node, int level) {
        List<DataTreeListVO> children = node.getSonDataTrees();
        if (children != null) {
            for (DataTreeListVO child : children) {
                StringBuilder indent = new StringBuilder();
                for (int i = 0; i < level; i++) {
                    indent.append("  ");
                }
                System.out.println(indent + "Child node: " + child.getId());
                printChildren(child, level + 1);
            }
        }
    }

    public static List<DataTreeListVO> buildTree(List<DataTreeListVO> allNodes, Map<String, DataTreeListVO> registerVO) {
        // 用于快速查找节点
        Map<Long, DataTreeListVO> nodeMap = new HashMap<>();
        // 存储根节点
        List<DataTreeListVO> rootNodes = new ArrayList<>();

        if (allNodes == null) {
            allNodes = new ArrayList<>();
        }
        // 首先将所有节点放入 map 中，方便后续查找
        for (DataTreeListVO node : allNodes) {
            nodeMap.put(node.getId(), node);
        }
        // 遍历所有节点，构建树形结构
        for (DataTreeListVO node : allNodes) {
            Long parentId = node.getParentId();
            DataTreeListVO dataTreeListVO = registerVO.get(node.getUid());
            //初始节点或者是上位机下属节点
            if (parentId == 0 || (dataTreeListVO != null && dataTreeListVO.getId().equals(parentId))) {
                // 如果 parentId 为 0，说明是根节点
                if (dataTreeListVO != null) {
                    node.setPath(dataTreeListVO.getPath() + "/" + node.getPath());
                    node.setPathName(dataTreeListVO.getPathName() + "/" + node.getName());
                    node.setParentId(dataTreeListVO.getId());
                    // 如果父节点存在，将当前节点添加到父节点的子节点列表中
                    if (dataTreeListVO.getSonDataTrees() == null) {
                        dataTreeListVO.setSonDataTrees(new ArrayList<>());
                    }
                    dataTreeListVO.getSonDataTrees().add(node);
                }
                rootNodes.add(node);
            } else {
                // 找到父节点
                DataTreeListVO parentNode = nodeMap.get(parentId);
                if (parentNode != null) {
                    // 如果父节点存在，将当前节点添加到父节点的子节点列表中
                    if (parentNode.getSonDataTrees() == null) {
                        parentNode.setSonDataTrees(new ArrayList<>());
                    }
                    if (dataTreeListVO != null) {
                        node.setPath(dataTreeListVO.getPath() + "/" + node.getPath());
                        node.setPathName(dataTreeListVO.getPathName() + "/" + node.getPathName());
                    }
                    parentNode.getSonDataTrees().add(node);
                }
            }
        }
        if (CollUtil.isNotEmpty(registerVO)) {
            return ListUtil.toList(registerVO.values());
        }
        return rootNodes;
    }

    private List<DataTreeListVO> builderDataTreeListVO(List<UpperComputerRegister> upperComputerRegisterS, List<DataTreeListVO> dataTreeVOS) {
        List<DataTreeListVO> dataTreeListVOS = new ArrayList<>();
        if (CollUtil.isNotEmpty(upperComputerRegisterS)) {
            for (UpperComputerRegister upperComputerRegister : upperComputerRegisterS) {
                DataTreeListVO dataTreeListVO = new DataTreeListVO();
                dataTreeListVO.setUid(upperComputerRegister.getUid());
                dataTreeListVO.setLevel(0);
                dataTreeListVO.setName(upperComputerRegister.getName());
                dataTreeListVO.setPath(upperComputerRegister.getId() + "");
                dataTreeListVO.setPathName(upperComputerRegister.getName());
                dataTreeListVO.setId(upperComputerRegister.getId());
                dataTreeListVO.setParentId(0L);
                dataTreeListVO.setDataType(DataTreeDataTypeEnum.UPPER_COMPUTER.getValue());
                dataTreeListVO.setOnline(upperComputerRegister.getOnline());
                dataTreeListVOS.add(dataTreeListVO);
            }
        }
        Map<String, DataTreeListVO> registerMap = new LinkedHashMap<>();
        dataTreeListVOS.forEach(e -> registerMap.put(e.getUid(), e));
        return buildTree(dataTreeVOS, registerMap);
    }


    @Override
    public List<DataTreeListVO> queryListDataTreeByTree() {
        List<UserRole> userRoleVOByUserId = userRoleService.getUserRoleVOByUserId(AuthorizationDataUtil.getRequestData().getUserId());
        List<Long> roleIds = null;
        if (CollUtil.isNotEmpty(userRoleVOByUserId)) {
            roleIds = userRoleVOByUserId.stream().map(UserRole::getRoleId).collect(Collectors.toList());
        }
        List<UpperComputerRegister> upperComputerRegisters = upperComputerRegisterService.list(Wrappers.<UpperComputerRegister>lambdaQuery().orderByAsc(UpperComputerRegister::getId));
        List<DataTreeVO> dataTreeVOS;
        if (CollUtil.isEmpty(roleIds)) {
            // 没有角色,查询自己的数据
            upperComputerRegisters = getUpperComputerRegisterS(upperComputerRegisters, false);
            dataTreeVOS = this.queryList(DataTreeQuery.builder().uid(AuthorizationDataUtil.getRequestData().getUid()).createUserId(AuthorizationDataUtil.getRequestData().getUserId()).build());
        } else {
            RoleQuery query = new RoleQuery();
            query.setIds(roleIds);
            List<RoleVO> roleVOS = roleService.queryList(query);
            if (isSuperAdmin(roleVOS)) {
                upperComputerRegisters = getUpperComputerRegisterS(upperComputerRegisters, true);
                dataTreeVOS = this.queryList(DataTreeQuery.builder().build());
            } else if (isAdmin(roleVOS)) {
                upperComputerRegisters = getUpperComputerRegisterS(upperComputerRegisters, false);
                dataTreeVOS = this.queryList(DataTreeQuery.builder().uid(AuthorizationDataUtil.getRequestData().getUid()).build());
            } else {
                upperComputerRegisters = getUpperComputerRegisterS(upperComputerRegisters, false);
                dataTreeVOS = this.queryList(DataTreeQuery.builder().uid(AuthorizationDataUtil.getRequestData().getUid()).createUserId(AuthorizationDataUtil.getRequestData().getUserId()).build());
            }
        }
        List<DataTreeListVO> dataTreeListVOS = builderDataTreeListVO(upperComputerRegisters, BeanUtil.copyList(dataTreeVOS, DataTreeListVO.class));
        sortDataTreeList(dataTreeListVOS);
        return dataTreeListVOS;
    }

    public static void sortDataTreeList(List<DataTreeListVO> dataTreeList) {
        if (dataTreeList == null || dataTreeList.isEmpty()) {
            return;
        }
        // 对当前列表按 treeSort 从大到小排序，treeSort 相同则按 id 从大到小排序
        dataTreeList.stream().sorted(Comparator.comparing(DataTreeListVO::getTreeSort).reversed()
                .thenComparing(DataTreeListVO::getId, Comparator.reverseOrder()));

        Collections.sort(dataTreeList, (arg0, arg1) -> {
                    Integer treeSort0 = arg0.getTreeSort();
                    Integer treeSort1 = arg1.getTreeSort();
                    if (Objects.equals(treeSort0, treeSort1)) {
                        Long id0 = arg0.getId();
                        Long id1 = arg1.getId();
                        return id1.compareTo(id0);
                    } else {
                        return treeSort1.compareTo(treeSort0);
                    }
                }
        );


        // 递归排序子列表
        for (DataTreeListVO item : dataTreeList) {
            sortDataTreeList(item.getSonDataTrees());
        }
    }


    @Override
    public List<DataTreeVO> queryList(DataTreeQuery query) {
        LambdaQueryWrapper<DataTree> lqw = getWrapper(query);
        List<DataTree> list = this.list(lqw);
        return BeanUtil.copyListAndOperator(list, DataTreeVO.class, (source, target) -> setOther(target));
    }

    private void setOther(DataTreeVO target) {
    }

    @Override
    public DataTreeVO getDataTreeVoById(Long id) {
        if (ObjectUtil.isNull(id)) {
            throw new BizException(ResultCode.BAD_REQUEST);
        }
        DataTreeVO result = null;
        DataTree record = super.getById(id);
        if (record != null) {
            result = new DataTreeVO();
            BeanUtil.copyProperties(record, result);
            AssessmentUserRetVO byDataTreeId = assessmentUserService.getByDataTreeId(result.getId());
            result.setAssessmentUserVO(byDataTreeId);
        }
        return result;
    }

    @Override
    public Boolean add(DataTreeDTO dto) {
        valParams(dto);
        DataTree record = new DataTree();
        BeanUtil.copyProperties(dto, record);
        return this.save(record);
    }

    @Override
    public Boolean updateNameAndNoteById(Long id, String name, String note) {
        if (StrUtil.isBlank(name) || id == null) {
            return false;
        }
        if (note == null) {
            note = "";
        }
        DataTreeVO byId = this.getDataTreeVoById(id);
        if (byId == null) return false;
        String pathName = byId.getPathName();
        String[] split = pathName.split("/");
        StringJoiner stringJoiner = new StringJoiner("/");
        if (split.length > 1) {
            for (int i = 0; i < split.length - 1; i++) {
                stringJoiner.add(split[i]);
            }

        }
        stringJoiner.add(name);
        return this.update(Wrappers.<DataTree>lambdaUpdate().set(DataTree::getName, name)
                .set(DataTree::getPathName, stringJoiner.toString())
                .set(DataTree::getNote, note)
                .eq(DataTree::getId, id));

    }


    public static void main(String[] args) {
        String name = "佛山测试人员2";
        String path = "佛山一号案件";
    }

    @Override
    public Boolean updateById(DataTreeUpdateDTO dto) {
        if (ObjectUtil.isNull(dto.getId())) {
            throw new BizException(ResultCode.BAD_REQUEST);
        }
        valParams(BeanUtil.copyBeanProp(dto, DataTreeDTO.class));
        DataTreeVO byId = this.getDataTreeVoById(dto.getId());
        if (byId == null) return false;
        byId.setUpdateTime(System.currentTimeMillis());
        byId.setName(dto.getName());
        byId.setNote(dto.getNote());
        byId.setPathName(changeLastValue(byId.getPathName(), dto.getName()));
        assessmentUserService.updateUserName(byId.getId(), dto.getName(), dto.getNote());
        return this.updateById(BeanUtil.copyBeanProp(byId, DataTree.class));
    }

    public static String changeLastValue(String input, String newValue) {
        // 找到最后一个 / 的位置
        int lastIndex = input.lastIndexOf("/");
        // 截取前面的部分
        String prefix = input.substring(0, lastIndex + 1);
        // 拼接新的值
        return prefix + newValue;
    }

    private void valParams(DataTreeDTO dto) {
        if (dto == null) {
            throw new BizException(ResultCode.BAD_REQUEST);
        }
        if (StrUtil.isBlank(dto.getName())) {
            throw new BizException(ResultCode.BAD_REQUEST);
        }
    }

    @Override
    public Boolean removeById(Long id) {
        if (ObjectUtil.isNull(id)) {
            throw new BizException(ResultCode.BAD_REQUEST);
        }
        DataTreeVO byId = this.getDataTreeVoById(id);
        if (byId == null) return false;
        if (DataTreeDataTypeEnum.PEOPLE.getValue().equals(byId.getDataType())) {
            assessmentUserService.removeByDataTreeId(id);
        }
        removeDataTreeByPath(byId.getPath());
        return true;
    }

    void removeDataTreeByPath(String path) {
        if (StrUtil.isBlank(path)) {
            return;
        }
        //可能需要根据数据类型查询数据进行删除，可以发送事件进行监听后进行业务处理
        List<DataTree> list = this.list(Wrappers.<DataTree>lambdaQuery().like(DataTree::getPath, path));
        if (CollUtil.isNotEmpty(list)) {
            this.removeBatchByIds(list.stream().map(DataTree::getId).collect(Collectors.toList()));
            for (DataTree dataTree : list) {
                if (DataTreeDataTypeEnum.PEOPLE.getValue().equals(dataTree.getDataType())) {
                    assessmentUserService.removeByDataTreeId(dataTree.getId());
                }
            }
        }
    }

    void removeDataTreeByParentId(List<DataTreeVO> sonDataTreeVOS) {
        if (CollUtil.isEmpty(sonDataTreeVOS)) return;
        //可能需要根据数据类型查询数据进行删除，可以发送事件进行监听后进行业务处理
        this.removeBatchByIds(sonDataTreeVOS.stream().map(DataTreeVO::getId).collect(Collectors.toList()));
    }

    void setSonDataTree(List<DataTreeVO> dataTreeVOS, List<DataTreeVO> ret) {
        if (CollUtil.isEmpty(dataTreeVOS) || ret == null) return;
        List<DataTreeVO> sonDataTreeVOS = this.queryList(DataTreeQuery.builder().parentIds(dataTreeVOS.stream().map(DataTreeVO::getId).collect(Collectors.toList())).build());
        if (CollUtil.isNotEmpty(sonDataTreeVOS)) {
            ret.addAll(sonDataTreeVOS);
            setSonDataTree(sonDataTreeVOS, ret);
        }
    }

    public static String getCode() {
        // 获取当前时间的时间戳（毫秒）
        Instant instant = Instant.ofEpochMilli(System.currentTimeMillis());
        // 将 Instant 对象转换为上海时区的 ZonedDateTime 对象
        ZonedDateTime zonedDateTime = instant.atZone(ZoneId.of("Asia/Shanghai"));

        // 定义日期时间格式
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        // 将 ZonedDateTime 对象按照指定格式进行格式化
        String formattedDateTime = zonedDateTime.format(formatter);
        return "C" + formattedDateTime + RandomUtil.randomNum(5);
    }


    @Override
    public Long addDataTree(DataTreeAddDTO dto, Long id) {
        if (dto == null) {
            throw new BizException(ResultCode.BAD_REQUEST);
        }
        if (id == null) {
            id = SnowflakeIdFactory.SNOW.nextId();
        }
        DataTreeDTO dataTreeDTO = BeanUtil.copyBeanProp(dto, DataTreeDTO.class);
        dataTreeDTO.setCode(getCode());
        DataTreeVO parent = null;
        if (dataTreeDTO.getParentId() != null) {
            parent = this.getDataTreeVoById(dataTreeDTO.getParentId());
        }
        DataTree dataTree = dataTreeMapper.selectOne(Wrappers.<DataTree>lambdaQuery().eq(DataTree::getParentId, dataTreeDTO.getParentId()).orderByDesc(DataTree::getTreeSort).last("limit 1"));
        if (parent == null) {
            dataTreeDTO.setLevel(1);
            dataTreeDTO.setPath(id + "");
            dataTreeDTO.setPathName(dataTreeDTO.getName());
        } else {
            dataTreeDTO.setLevel(parent.getLevel() + 1);
            dataTreeDTO.setPath(parent.getPath() + "/" + id);
            dataTreeDTO.setPathName(parent.getPathName() + "/" + dataTreeDTO.getName());
        }
        dataTreeDTO.setTreeSort(dataTree == null ? 0 : dataTree.getTreeSort() + 1);
        dataTreeDTO.setType(dto.getDataTreeType());
        dataTreeDTO.setDataType(dto.getDataType());
        dataTreeDTO.setId(id);
        dataTreeDTO.setUpdateTime(System.currentTimeMillis());
        this.add(dataTreeDTO);
        return id;
    }

    @Override
    public Long addDataTreeByUser(DataTreeAddUserDTO dto) {
        return addDataTree(BeanUtil.copyBeanProp(dto, DataTreeAddDTO.class), dto.getId());
    }

    @Override
    public Boolean treeDrag(Long currentNodeId, Long previousNodeId) {
        if (currentNodeId == null) {
            throw new BizException(ResultCode.BAD_REQUEST);
        }
        DataTreeVO byId = this.getDataTreeVoById(currentNodeId);
        if (byId == null) {
            log.warn("当前节点不存在");
        }
        if (byId != null) {
            DataTreeVO previousNodeDataTreeVO = null;
            if (previousNodeId != null) {
                previousNodeDataTreeVO = this.getDataTreeVoById(previousNodeId);
                if (previousNodeDataTreeVO == null) {
                    log.warn("previousNodeId不为空上一个节点不存在");
                }
                if (previousNodeDataTreeVO != null) {
                    byId.setTreeSort(previousNodeDataTreeVO.getTreeSort() - 1);
                    List<DataTree> dataTrees = dataTreeMapper.selectList(Wrappers.<DataTree>lambdaQuery().eq(DataTree::getParentId, byId.getParentId())
                            .lt(DataTree::getTreeSort, previousNodeDataTreeVO.getTreeSort()));
                    if (CollUtil.isNotEmpty(dataTrees)) {
                        List<DataTree> collect = dataTrees.stream().filter(e -> {
                            return !byId.getId().equals(e.getId());
                        }).collect(Collectors.toList());
                        if (CollUtil.isNotEmpty(collect)) {
                            for (DataTree dataTree : collect) {
                                dataTree.setTreeSort(dataTree.getTreeSort() - 1);
                            }
                            this.updateBatchById(collect);
                        }
                    }
                    this.updateById(BeanUtil.copyBeanProp(byId, DataTree.class));
                    return true;
                }
            }
            if (previousNodeId == null) {
                DataTree dataTree = dataTreeMapper.selectOne(Wrappers.<DataTree>lambdaQuery().eq(DataTree::getParentId, byId.getParentId()).orderByDesc(DataTree::getTreeSort).last("limit 1"));
                if (dataTree != null) {
                    byId.setTreeSort(dataTree.getTreeSort() + 1);
                    this.updateById(BeanUtil.copyBeanProp(byId, DataTree.class));
                    return true;
                } else {
                    log.warn("previousNodeId为空上一个节点不存在");
                }
            }

        }
        return false;
    }

    private LambdaQueryWrapper<DataTree> getWrapper(DataTreeQuery query) {
        LambdaQueryWrapper<DataTree> lqw = new LambdaQueryWrapper<>();
        lqw.eq(DataTree::getDeleted, 0);
        if (query != null) {
            if (query.getId() != null) {
                lqw.eq(DataTree::getId, query.getId());
            }
            if (StrUtil.isNotEmpty(query.getName())) {
                lqw.eq(DataTree::getName, query.getName());
            }
            if (StrUtil.isNotEmpty(query.getCode())) {
                lqw.eq(DataTree::getCode, query.getCode());
            }
            if (StrUtil.isNotEmpty(query.getNote())) {
                lqw.eq(DataTree::getNote, query.getNote());
            }
            if (query.getCreateTime() != null) {
                lqw.eq(DataTree::getCreateTime, query.getCreateTime());
            }
            if (query.getUpdateTime() != null) {
                lqw.eq(DataTree::getUpdateTime, query.getUpdateTime());
            }
            if (query.getCreateUserId() != null) {
                lqw.eq(DataTree::getCreateUserId, query.getCreateUserId());
            }
            if (query.getUpdateUserId() != null) {
                lqw.eq(DataTree::getUpdateUserId, query.getUpdateUserId());
            }
            if (StrUtil.isNotEmpty(query.getUid())) {
                lqw.eq(DataTree::getUid, query.getUid());
            }
            if (query.getParentId() != null) {
                lqw.eq(DataTree::getParentId, query.getParentId());
            }
            if (StrUtil.isNotEmpty(query.getType())) {
                lqw.eq(DataTree::getType, query.getType());
            }
            if (StrUtil.isNotEmpty(query.getDataType())) {
                lqw.eq(DataTree::getDataType, query.getDataType());
            }
            if (query.getLevel() != null) {
                lqw.eq(DataTree::getLevel, query.getLevel());
            }
            if (StrUtil.isNotBlank(query.getPath())) {
                lqw.eq(DataTree::getPath, query.getPath());
            }
            if (StrUtil.isNotBlank(query.getPathName())) {
                lqw.eq(DataTree::getPathName, query.getPathName());
            }
            if (CollUtil.isNotEmpty(query.getParentIds())) {
                lqw.in(DataTree::getParentId, query.getParentIds());
            }
        }
        lqw.orderByDesc(DataTree::getId);
        return lqw;
    }
}
