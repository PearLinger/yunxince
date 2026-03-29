package com.yunxince.intelligentsoul.common.util;

import cn.hutool.extra.spring.SpringUtil;
import com.yunxince.intelligentsoul.service.AssessmentUserService;

public class AssessmentUserUtil {

    /**
     * 更新用户
     *
     * @param assessmentUserId 用户id
     */
    public static void updateAssessmentUser(long assessmentUserId) {
        AssessmentUserService assessmentUserService = SpringUtil.getBean(AssessmentUserService.class);
        if (assessmentUserService != null) {
            assessmentUserService.updateAssessmentUserUpdateTime(assessmentUserId);
        }
    }

}
