package com.yunxince.intelligentsoul.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yunxince.intelligentsoul.entity.Metadata;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yunxince.intelligentsoul.dto.MetadataDTO;
import com.yunxince.intelligentsoul.vo.MetadataVO;
import com.yunxince.intelligentsoul.query.MetadataQuery;
import com.yunxince.intelligentsoul.common.PageDTO;
import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author yangyi
 * @since 2025-01-12
 */
public interface MetadataService extends IService<Metadata> {

    PageDTO<MetadataVO> queryPage(PageDTO<MetadataQuery> pageDTO);

    List<MetadataVO> queryList(MetadataQuery query);

    MetadataVO getById(Long id);

    Boolean add(MetadataDTO dto);

    Boolean updateById(MetadataDTO dto);

    Boolean removeById(Long id);

    String getUid();


    Integer getServerPort();

}
