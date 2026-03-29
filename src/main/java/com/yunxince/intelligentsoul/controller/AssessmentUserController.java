package com.yunxince.intelligentsoul.controller;

import com.yunxince.intelligentsoul.common.R;
import com.yunxince.intelligentsoul.dto.SyncAssessmentUserDTO;
import com.yunxince.intelligentsoul.entity.dto.AddAssessmentUserDTO;
import com.yunxince.intelligentsoul.entity.dto.UpdateAssessmentUserDTO;
import com.yunxince.intelligentsoul.entity.po.AssessmentUserPO;
import com.yunxince.intelligentsoul.entity.po.SyncTableLogPO;
import com.yunxince.intelligentsoul.service.AssessmentUserService;
import com.yunxince.intelligentsoul.service.ISyncService;
import com.yunxince.intelligentsoul.vo.AssessmentUserDataVO;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.List;

import static com.yunxince.intelligentsoul.common.R.success;

/**
 * 评测人员控制器
 *
 * @author tsq
 * @since 2025 -01-04
 */
@RestController
@RequestMapping("/v1/intelligentsoul/assessment-user")
public class AssessmentUserController {

    @Resource
    private AssessmentUserService assessmentUserService;

    @Resource
    private ISyncService syncService;


    /**
     * 新增评估人员
     *
     * @param dto the assessment user dto
     * @return the r
     */
    @PostMapping("/add")
    public R<Long> add(@RequestBody @Validated AddAssessmentUserDTO dto) {
        return success(assessmentUserService.addUser(dto));
    }


    /**
     * 复制测评人员
     *
     * @param assessmentUserId
     * @param file
     * @return
     * @throws IOException
     */
    @PostMapping("/copy")
    public R<Integer> copy(@RequestParam Long assessmentUserId, @RequestParam("file") MultipartFile file) throws IOException {
        assessmentUserService.copy(assessmentUserId, file);
        return success(1);
    }


    /**
     * 更新测评人
     *
     * @return the r
     */
    @PostMapping("/update")
    public R<Boolean> update(@RequestBody @Validated UpdateAssessmentUserDTO dto) {
        return success(assessmentUserService.updateUser(dto));
    }

    /**
     * 删除测评人
     */
    @PostMapping(value = "/removeById")
    public R<Boolean> removeById(@RequestParam Long id) {
        return R.success(assessmentUserService.removeById(id));
    }


    /**
     * 查看项目下测评用户
     *
     * @param dataTreeId
     * @return the r
     */
    @GetMapping("/list")
    public R<List<AssessmentUserPO>> listAssessmentUser(@RequestParam("dataTreeId") Long dataTreeId) {
        return success();
    }


    /**
     * 测评用户下数据（问题，图谱，附件，视频）数量统计
     *
     * @param assessmentUserId
     * @return the r
     */
    @GetMapping("/data/count")
    public R<AssessmentUserDataVO> countUserData(@RequestParam("assessmentUserId") Long assessmentUserId) {
        return R.success(assessmentUserService.getAssessmentUserDataVOByUserId(assessmentUserId));
    }

    /**
     * 同步到远端服务器
     *
     * @param assessmentUserId
     * @return the r
     */
    @PostMapping("/sync")
    public R<SyncAssessmentUserDTO> sync(@RequestParam("assessmentUserId") Long assessmentUserId) {
        return R.success(syncService.sendSyncUserDataPackageToRemoteServer(assessmentUserId));
    }

    /**
     * 同步组织节点下的用户数据
     *
     * @param dataTreeId
     * @return the r
     */
    @PostMapping("/tree/sync")
    public R<List<SyncAssessmentUserDTO>> syncTreeUser(@RequestParam("assessmentUserId") Long dataTreeId) {
        return R.success(syncService.syncTreeUser(dataTreeId));
    }

    /**
     * 获取用户最近同步记录
     *
     * @param assessmentUserId
     * @return the r
     */
    @PostMapping("/sync/latest-log")
    public R<SyncTableLogPO> latestSyncLog(@RequestParam("assessmentUserId") Long assessmentUserId) {
        return R.success(syncService.latestSyncLog(assessmentUserId));
    }


    @PostMapping("/data/import")
    public R<Boolean> importData(@RequestParam("assessmentUserId") Long assessmentUserId) {
        return R.success();
    }

    /**
     * 获取评测用户生成的主键id
     *
     * @return
     */
    @GetMapping("/generateAssessmentUserId")
    public R<Long> generateAssessmentUserId() {
        return R.success(assessmentUserService.generateAssessmentUserId());
    }


}
