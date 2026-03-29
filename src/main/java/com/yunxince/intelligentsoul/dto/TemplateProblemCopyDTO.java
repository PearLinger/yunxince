package com.yunxince.intelligentsoul.dto;

import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.util.ArrayUtil;
import com.yunxince.intelligentsoul.common.util.JsonUtils;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 题集模板复制
 */
@Data
public class TemplateProblemCopyDTO {
    /**
     * 题集id
     */
    @NotNull
    private Long assessmentQuestionId;

    /**
     * 被复制人员id
     */
    @NotNull
    private Long copyAssessmentUserId;

    /**
     * 人员信息
     */
    @NotNull
    private List<PeopleDTO> peopleDTOs;

    @Data
    public static class PeopleDTO {
        /**
         * 人员id
         */
        private Long assessmentUserId;
    }


}
