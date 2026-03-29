package com.yunxince.intelligentsoul.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yunxince.intelligentsoul.dto.TemplateProblemCopyDTO;
import com.yunxince.intelligentsoul.entity.po.QuestionPO;
import com.yunxince.intelligentsoul.vo.QuestionTextTransferMp3VO;
import com.yunxince.intelligentsoul.dto.QuestionVoiceDTO;
import com.yunxince.intelligentsoul.entity.dto.QuestionAndArrangeDTO;
import com.yunxince.intelligentsoul.entity.dto.QuestionTemplateDTO;
import com.yunxince.intelligentsoul.entity.dto.QuestionTemplateDetailDTO;
import com.yunxince.intelligentsoul.entity.po.QuestionTemplatePO;
import com.yunxince.intelligentsoul.entity.po.QuestionTypePO;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.Map;

import static com.yunxince.intelligentsoul.common.R.success;

/**
 * <p>
 * 问题模板表 服务类
 * </p>
 *
 * @author tsq
 * @since 2025-01-04
 */
public interface IQuestionTemplateService  extends IService<QuestionTemplatePO> {


    QuestionTemplateDetailDTO getQuestionTemplateDetail(Long questionTemplateId);

    List<QuestionTemplatePO> listQuestionTemplate();

    Integer updateQuestionTemplate(QuestionTemplateDTO questionTemplate);

    /**
     * 删除题库模板
     *
     * @param questionTemplateId
     * @return {@link Integer}
     */
    Integer deleteQuestionTemplate(Long questionTemplateId);

    Integer updateQuestionTemplateContent(QuestionTemplateDetailDTO questionTemplateDetailDTO);

    Long copyTemplate(Long questionTemplateId, Integer type);

    QuestionTemplatePO getQuestionTemplate(Long questionTemplateId);

    List<QuestionTypePO> listQuestionType();

    List<List<QuestionAndArrangeDTO>> listQuestionTemplateDetail(Long questionTemplateId);

    QuestionTextTransferMp3VO getVoice(QuestionVoiceDTO dto);


}
