package com.yunxince.intelligentsoul.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yunxince.intelligentsoul.entity.Menu;
import com.yunxince.intelligentsoul.entity.po.QuestionPO;
import com.yunxince.intelligentsoul.mapper.MenuMapper;
import com.yunxince.intelligentsoul.mapper.QuestionMapper;
import com.yunxince.intelligentsoul.service.IQuestionService;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 问题表 服务实现类
 * </p>
 *
 * @author tsq
 * @since 2025-01-04
 */
@Service
public class QuestionServiceImpl extends ServiceImpl<QuestionMapper,QuestionPO> implements IQuestionService {

}
