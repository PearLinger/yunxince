package com.yunxince.intelligentsoul.service;

import com.yunxince.intelligentsoul.dto.UpperComputerRegisterAgreeDTO;
import com.yunxince.intelligentsoul.dto.UpperComputerRegisterReqDTO;
import com.yunxince.intelligentsoul.dto.UpperComputerRegisterRequestDTO;
import com.yunxince.intelligentsoul.entity.UpperComputerRegister;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yunxince.intelligentsoul.dto.UpperComputerRegisterDTO;
import com.yunxince.intelligentsoul.vo.UpperComputerRegisterVO;
import com.yunxince.intelligentsoul.query.UpperComputerRegisterQuery;
import com.yunxince.intelligentsoul.common.PageDTO;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author yangyi
 * @since 2025-01-11
 */
public interface UpperComputerRegisterService extends IService<UpperComputerRegister> {

    PageDTO<UpperComputerRegisterVO> queryPage(PageDTO<UpperComputerRegisterQuery> pageDTO);

    List<UpperComputerRegisterVO> queryList(UpperComputerRegisterQuery query);

    UpperComputerRegisterVO getById(Long id);

    Boolean add(UpperComputerRegisterDTO dto);

    Boolean request(UpperComputerRegisterRequestDTO dto,HttpServletRequest request);

    Boolean updateAgree(UpperComputerRegisterAgreeDTO dto);

    Boolean updateById(UpperComputerRegisterDTO dto);

    Boolean removeById(Long id);

    Boolean tokenExpired(String uid);

    void initLocal(String uid);

    void scheduleRegister(String url);

    void scheduleLocalRegister();

    void register(String uid,HttpServletRequest request);

    Boolean updateName(UpperComputerRegisterReqDTO dto);
}
