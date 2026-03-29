package com.yunxince.intelligentsoul.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yunxince.intelligentsoul.common.BizException;
import com.yunxince.intelligentsoul.common.PageDTO;
import com.yunxince.intelligentsoul.common.ResultCode;
import com.yunxince.intelligentsoul.dto.AssessmentFileDTO;
import com.yunxince.intelligentsoul.dto.FileUploadDTO;
import com.yunxince.intelligentsoul.dto.UploadAvatarDTO;
import com.yunxince.intelligentsoul.entity.AssessmentFile;
import com.yunxince.intelligentsoul.enums.FileTypeEnum;
import com.yunxince.intelligentsoul.mapper.AssessmentFileMapper;
import com.yunxince.intelligentsoul.query.AssessmentFilePageQuery;
import com.yunxince.intelligentsoul.query.AssessmentFileQuery;
import com.yunxince.intelligentsoul.service.AssessmentFileService;
import com.yunxince.intelligentsoul.service.FileService;
import com.yunxince.intelligentsoul.utils.BeanUtil;
import com.yunxince.intelligentsoul.utils.PageUtil;
import com.yunxince.intelligentsoul.vo.AssessmentFileVO;
import com.yunxince.intelligentsoul.web.AuthorizationDataUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;


/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author yangyi
 * @since 2025-03-01
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AssessmentFileServiceImpl extends ServiceImpl<AssessmentFileMapper,AssessmentFile> implements AssessmentFileService {
    @Resource
    private FileService fileService;


    @Override
    public PageDTO<AssessmentFileVO> queryPage(PageDTO<AssessmentFileQuery> pageDTO) {
        Page<AssessmentFile> page = PageUtil.query(pageDTO);
        LambdaQueryWrapper<AssessmentFile> lqw = getWrapper(pageDTO.getSearch());

        page = this.page(page,lqw);
        return PageUtil.build(page,AssessmentFileVO.class,(source,target) -> setOther(target));
    }

    @Override
    public PageDTO<AssessmentFileVO> queryFilePage(PageDTO<AssessmentFilePageQuery> pageDTO) {
        PageDTO<AssessmentFileQuery> pageDTOQuery = new PageDTO<>();
        pageDTOQuery.setCurrent(pageDTO.getCurrent());
        pageDTOQuery.setSize(pageDTO.getSize());
        AssessmentFileQuery assessmentFileQuery = new AssessmentFileQuery();
        assessmentFileQuery.setBusinessId(pageDTO.getSearch().getDataTreeId());
        pageDTOQuery.setSearch(assessmentFileQuery);
        return queryPage(pageDTOQuery);
    }

    @Override
    public List<AssessmentFileVO> queryList(AssessmentFileQuery query) {
        LambdaQueryWrapper<AssessmentFile> lqw = getWrapper(query);
        List<AssessmentFile> list = this.list(lqw);
        return BeanUtil.copyListAndOperator(list,AssessmentFileVO.class,(source,target) -> setOther(target));
    }

    private void setOther(AssessmentFileVO target) {
    }

    @Override
    public AssessmentFileVO getById(Long id) {
        if (ObjectUtil.isNull(id)) {
            throw new BizException(ResultCode.BAD_REQUEST);
        }
        AssessmentFileVO result = null;
        AssessmentFile record = super.getById(id);
        if (record != null) {
            result = new AssessmentFileVO();
            BeanUtil.copyProperties(record,result);
        }
        return result;
    }

    @Override
    public Boolean add(AssessmentFileDTO dto) {
        valParams(dto);
        AssessmentFile record = new AssessmentFile();
        BeanUtil.copyProperties(dto,record);
        return this.save(record);
    }

    @Override
    public Boolean updateById(AssessmentFileDTO dto) {
        if (ObjectUtil.isNull(dto.getId())) {
            throw new BizException(ResultCode.BAD_REQUEST);
        }
        valParams(dto);
        AssessmentFile record = new AssessmentFile();
        BeanUtil.copyProperties(dto,record);
        return this.updateById(record);
    }

    private void valParams(AssessmentFileDTO dto) {
    }

    @Override
    public Boolean removeById(Long id) {
        if (ObjectUtil.isNull(id)) {
            throw new BizException(ResultCode.BAD_REQUEST);
        }
        AssessmentFileVO byId = this.getById(id);
        if (byId == null) {
            return false;
        }
        if (!isBase64(byId.getType())) {
            fileService.remove(byId.getFilePath());
        }

        return super.removeById(id);
    }

    @Override
    public Boolean removeByDataTree(Long businessId) {
        if (businessId == null) {
            return false;
        }
        List<AssessmentFile> list = this.list(new LambdaQueryWrapper<AssessmentFile>().eq(AssessmentFile::getBusinessId,businessId));
        if (CollUtil.isNotEmpty(list)) {
            this.removeBatchByIds(list.stream().map(AssessmentFile::getId).collect(Collectors.toList()));
            for (AssessmentFile assessmentFile : list) {
                if (!isBase64(assessmentFile.getType())) {
                    fileService.remove(assessmentFile.getFilePath());
                }
            }
            return true;
        }
        return false;
    }
    private Boolean isBase64(String type) {
        return FileTypeEnum.BASE64_AVATAR.getValue().equals(type);
    }

    @Override
    public String upload(MultipartFile file,Long assessmentUserId,String type) {
        FileUploadDTO fileUploadDTO = fileService.uploadFile(file,null,assessmentUserId+"",type);
        AssessmentFileDTO assessmentFileDTO = BeanUtil.copyBeanProp(fileUploadDTO,AssessmentFileDTO.class);
        assessmentFileDTO.setBusinessId(assessmentUserId);
        assessmentFileDTO.setType(type);
        assessmentFileDTO.setCreateUserId(AuthorizationDataUtil.getRequestData().getUserId());
        assessmentFileDTO.setUpdateUserId(AuthorizationDataUtil.getRequestData().getUserId());
        assessmentFileDTO.setCreateTime(System.currentTimeMillis());
        assessmentFileDTO.setUpdateTime(System.currentTimeMillis());
        this.add(assessmentFileDTO);
        return assessmentFileDTO.getFilePath();
    }

    @Override
    public String uploadAvatar(UploadAvatarDTO uploadAvatarDTO) {
        if (uploadAvatarDTO == null) {
            throw new BizException(ResultCode.BAD_REQUEST);
        }
        if (StrUtil.isEmpty(uploadAvatarDTO.getBaseText())) {
            throw new BizException(ResultCode.BAD_REQUEST);
        }
        if (uploadAvatarDTO.getAssessmentUserId() == null) {
            throw new BizException(ResultCode.BAD_REQUEST);
        }

        AssessmentFileDTO assessmentFileDTO = new AssessmentFileDTO();
        assessmentFileDTO.setBusinessId(uploadAvatarDTO.getAssessmentUserId());
        assessmentFileDTO.setType(FileTypeEnum.BASE64_AVATAR.getValue());
        assessmentFileDTO.setCreateUserId(AuthorizationDataUtil.getRequestData().getUserId());
        assessmentFileDTO.setUpdateUserId(AuthorizationDataUtil.getRequestData().getUserId());
        assessmentFileDTO.setCreateTime(System.currentTimeMillis());
        assessmentFileDTO.setUpdateTime(System.currentTimeMillis());
        assessmentFileDTO.setFilePath(uploadAvatarDTO.getBaseText());
        assessmentFileDTO.setSize(0 + "");
        assessmentFileDTO.setName(FileTypeEnum.BASE64_AVATAR.getValue()+uploadAvatarDTO.getAssessmentUserId());
        this.add(assessmentFileDTO);
        return assessmentFileDTO.getFilePath();
    }

    private LambdaQueryWrapper<AssessmentFile> getWrapper(AssessmentFileQuery query) {
        LambdaQueryWrapper<AssessmentFile> lqw = new LambdaQueryWrapper<>();
        if (query != null) {
            if (query.getId() != null) {
                lqw.eq(AssessmentFile::getId,query.getId());
            }
            if (StrUtil.isNotEmpty(query.getFilePath())) {
                lqw.eq(AssessmentFile::getFilePath,query.getFilePath());
            }
            if (StrUtil.isNotEmpty(query.getNote())) {
                lqw.eq(AssessmentFile::getNote,query.getNote());
            }
            if (query.getBusinessId() != null) {
                lqw.eq(AssessmentFile::getBusinessId,query.getBusinessId());
            }
            if (StrUtil.isNotEmpty(query.getName())) {
                lqw.eq(AssessmentFile::getName,query.getName());
            }
            if (query.getCreateTime() != null) {
                lqw.eq(AssessmentFile::getCreateTime,query.getCreateTime());
            }
            if (query.getUpdateTime() != null) {
                lqw.eq(AssessmentFile::getUpdateTime,query.getUpdateTime());
            }
            if (query.getCreateUserId() != null) {
                lqw.eq(AssessmentFile::getCreateUserId,query.getCreateUserId());
            }
            if (query.getUpdateUserId() != null) {
                lqw.eq(AssessmentFile::getUpdateUserId,query.getUpdateUserId());
            }
            if (StrUtil.isNotEmpty(query.getSize())) {
                lqw.eq(AssessmentFile::getSize,query.getSize());
            }
            if (StrUtil.isNotEmpty(query.getType())) {
                lqw.eq(AssessmentFile::getType,query.getType());
            }
        }
        lqw.orderByDesc(AssessmentFile::getId);
        return lqw;
    }
}
