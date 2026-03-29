package com.yunxince.intelligentsoul.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yunxince.intelligentsoul.common.R;
import com.yunxince.intelligentsoul.dto.DataTreeAddDTO;
import com.yunxince.intelligentsoul.dto.DataTreeAddUserDTO;
import com.yunxince.intelligentsoul.dto.DataTreeUpdateDTO;
import com.yunxince.intelligentsoul.entity.DataTree;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yunxince.intelligentsoul.dto.DataTreeDTO;
import com.yunxince.intelligentsoul.vo.DataTreeListVO;
import com.yunxince.intelligentsoul.vo.DataTreeVO;
import com.yunxince.intelligentsoul.query.DataTreeQuery;
import com.yunxince.intelligentsoul.common.PageDTO;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author yangyi
 * @since 2025-02-12
 */
public interface DataTreeService extends IService<DataTree> {

    PageDTO<DataTreeVO> queryPage(PageDTO<DataTreeQuery> pageDTO);

    List<DataTreeVO> queryList(DataTreeQuery query);

    List<DataTreeListVO> queryListDataTreeByTree();

    DataTreeVO getDataTreeVoById(Long id);

    Boolean add(DataTreeDTO dto);

    Boolean updateById(DataTreeUpdateDTO dto);

    Boolean updateNameAndNoteById(Long id,String name,String note);


    Boolean removeById(Long id);

    Long addDataTree(DataTreeAddDTO dto,Long id);

    Long addDataTreeByUser(DataTreeAddUserDTO dto);

    Boolean treeDrag(Long currentNodeId,Long previousNodeId);
}
