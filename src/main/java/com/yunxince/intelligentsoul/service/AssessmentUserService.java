package com.yunxince.intelligentsoul.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yunxince.intelligentsoul.common.PageDTO;
import com.yunxince.intelligentsoul.dto.AssessmentUserDTO;
import com.yunxince.intelligentsoul.entity.dto.AddAssessmentUserDTO;
import com.yunxince.intelligentsoul.entity.dto.SyncAssessmentUserDataDTO;
import com.yunxince.intelligentsoul.entity.dto.UpdateAssessmentUserDTO;
import com.yunxince.intelligentsoul.entity.po.AssessmentUserPO;
import com.yunxince.intelligentsoul.query.AssessmentUserQuery;
import com.yunxince.intelligentsoul.vo.AssessmentUserDataVO;
import com.yunxince.intelligentsoul.vo.AssessmentUserRetVO;
import com.yunxince.intelligentsoul.vo.AssessmentUserVO;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

/**
 * <p>
 * 服务类
 * </p>
 *
 * @author yangyi
 * @since 2025-01-26
 */
public interface AssessmentUserService extends IService<AssessmentUserPO> {

    PageDTO<AssessmentUserVO> queryPage(PageDTO<AssessmentUserQuery> pageDTO);

    List<AssessmentUserVO> queryList(AssessmentUserQuery query);

    AssessmentUserVO getById(Long id);

    AssessmentUserRetVO getByDataTreeId(Long id);

    Boolean removeByDataTreeId(Long id);

    Boolean add(AssessmentUserDTO dto);

    Long addUser(AddAssessmentUserDTO dto);

    Boolean updateUser(UpdateAssessmentUserDTO dto);

    Boolean updateUserName(Long dataTreeId, String name,String note);

    Boolean updateById(AssessmentUserDTO dto);

    Boolean removeById(Long id);

    AssessmentUserDataVO getAssessmentUserDataVOByUserId(Long id);


    /**
     * 更新/新增 用户数据
     *
     * @param syncAssessmentUserData 用户数据行(包含和用户相关所有数据)
     */
    void updateSyncAssessmentUserData(SyncAssessmentUserDataDTO syncAssessmentUserData);

    /**
     * 将所有用户数据封装成实体类
     *
     * @param assessmentUserPO 用户数据行(包含和用户相关所有数据)
     * @return {@link SyncAssessmentUserDataDTO}
     */
    SyncAssessmentUserDataDTO getSyncAssessmentUserData(AssessmentUserPO assessmentUserPO);


    /**
     * 更新用户更新时间
     *
     * @param assessmentUserId 测评用户Id
     */
    void updateAssessmentUserUpdateTime(long assessmentUserId);


    Long generateAssessmentUserId();

    void copy(Long assessmentUserId, MultipartFile file) throws IOException;
}
