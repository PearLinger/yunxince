package com.yunxince.intelligentsoul.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yunxince.intelligentsoul.common.BizException;
import com.yunxince.intelligentsoul.common.ResultCode;
import com.yunxince.intelligentsoul.entity.Metadata;
import com.yunxince.intelligentsoul.mapper.MetadataMapper;
import com.yunxince.intelligentsoul.service.MetadataService;
import com.yunxince.intelligentsoul.dto.MetadataDTO;
import com.yunxince.intelligentsoul.vo.MetadataVO;
import com.yunxince.intelligentsoul.query.MetadataQuery;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yunxince.intelligentsoul.common.PageDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import com.yunxince.intelligentsoul.utils.PageUtil;
import com.yunxince.intelligentsoul.utils.BeanUtil;
import cn.hutool.core.util.StrUtil;

import javax.annotation.Resource;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.Enumeration;
import java.util.List;


/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author yangyi
 * @since 2025-01-12
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MetadataServiceImpl extends ServiceImpl<MetadataMapper, Metadata> implements MetadataService {
    @Value("${server.port}")
    private int serverPort;

	@Override
    public PageDTO<MetadataVO> queryPage(PageDTO<MetadataQuery> pageDTO) {
        Page<Metadata> page = PageUtil.query(pageDTO);
        LambdaQueryWrapper<Metadata> lqw = getWrapper(pageDTO.getSearch());
        page = this.page(page,lqw);
        return PageUtil.build(page, MetadataVO.class,(source,target) -> setOther(target));
    }

    @Override
    public List<MetadataVO> queryList(MetadataQuery query) {
        LambdaQueryWrapper<Metadata> lqw = getWrapper(query);
        List<Metadata> list = this.list(lqw);
        return BeanUtil.copyListAndOperator(list,MetadataVO.class,(source, target) -> setOther(target));
    }

    @Override
    public String getUid() {
        MetadataQuery query = new MetadataQuery();
        query.setType("uid");
        query.setDataSource("server");
        List<MetadataVO> list = queryList(query);
        if (CollUtil.isNotEmpty(list)) {
            return list.get(0).getData();
        }
        throw new BizException("uid not found","uid not found");
    }

    private void setOther(MetadataVO target) {
    }

    @Override
    public MetadataVO getById(Long id){
        if (ObjectUtil.isNull(id)){
            throw new BizException(ResultCode.BAD_REQUEST);
        }
        MetadataVO result = null;
        Metadata record = super.getById(id);
        if(record != null){
            result = new MetadataVO();
            BeanUtil.copyProperties(record,result);
        }
        return result;
    }

    @Override
    public Boolean add(MetadataDTO dto){
        valParams(dto);
        Metadata record = new Metadata();
        BeanUtil.copyProperties(dto,record);
        return this.save(record);
    }

    @Override
    public Boolean updateById(MetadataDTO dto){
        if(ObjectUtil.isNull(dto.getId())){
            throw new BizException(ResultCode.BAD_REQUEST);
        }
        valParams(dto);
        Metadata record = new Metadata();
        BeanUtil.copyProperties(dto,record);
        return this.updateById(record);
    }

    private void valParams(MetadataDTO dto){
    }

    @Override
    public Boolean removeById(Long id){
        if (ObjectUtil.isNull(id)){
            throw new BizException(ResultCode.BAD_REQUEST);
        }
        return super.removeById(id);
    }


    @Override
    public Integer getServerPort() {
        return serverPort;
    }

    private LambdaQueryWrapper<Metadata> getWrapper(MetadataQuery query) {
        LambdaQueryWrapper<Metadata> lqw = new LambdaQueryWrapper<>();
        if (query != null) {
            if(query.getId() != null){
                lqw.eq(Metadata::getId, query.getId());
            }
            if(StrUtil.isNotEmpty(query.getUid())){
                lqw.eq(Metadata::getUid, query.getUid());
            }
            if(StrUtil.isNotEmpty(query.getType())){
                lqw.eq(Metadata::getType, query.getType());
            }
            if(StrUtil.isNotEmpty(query.getData())){
                lqw.eq(Metadata::getData, query.getData());
            }
            if(StrUtil.isNotEmpty(query.getDataSource())){
                lqw.eq(Metadata::getDataSource, query.getDataSource());
            }
            if(query.getCreateTime() != null){
                lqw.eq(Metadata::getCreateTime, query.getCreateTime());
            }
        }
        lqw.orderByDesc(Metadata::getId);
        return lqw;
    }
}
