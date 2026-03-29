package com.yunxince.intelligentsoul.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yunxince.intelligentsoul.common.PageDTO;
import com.yunxince.intelligentsoul.dto.AssessmentFileDTO;
import com.yunxince.intelligentsoul.dto.UploadAvatarDTO;
import com.yunxince.intelligentsoul.entity.AssessmentFile;
import com.yunxince.intelligentsoul.query.AssessmentFilePageQuery;
import com.yunxince.intelligentsoul.query.AssessmentFileQuery;
import com.yunxince.intelligentsoul.vo.AssessmentFileVO;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * <p>
 * 附件 服务类
 * </p>
 *
 * @author yangyi
 * @since 2025-01-26
 */
public interface AssessmentFileService extends IService<AssessmentFile> {

    PageDTO<AssessmentFileVO> queryPage(PageDTO<AssessmentFileQuery> pageDTO);

    PageDTO<AssessmentFileVO> queryFilePage(PageDTO<AssessmentFilePageQuery> pageDTO);

    List<AssessmentFileVO> queryList(AssessmentFileQuery query);

    AssessmentFileVO getById(Long id);

    Boolean add(AssessmentFileDTO dto);

    Boolean updateById(AssessmentFileDTO dto);

    Boolean removeById(Long id);

    Boolean removeByDataTree(Long businessId);

    String upload(MultipartFile file,Long assessmentUserId,String type);

    String uploadAvatar(UploadAvatarDTO uploadAvatarDTO);

}
