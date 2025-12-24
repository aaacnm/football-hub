package com.pjh.springboot.service.impl;

import com.pjh.springboot.dto.AdminApplicationRequest;
import com.pjh.springboot.entity.AdminApplication;
import com.pjh.springboot.mapper.AdminApplicationMapper;
import com.pjh.springboot.mapper.SysUserMapper;
import com.pjh.springboot.service.AdminApplicationService;
import com.pjh.springboot.vo.AdminApplicationDetailVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminApplicationServiceImpl implements AdminApplicationService {

    private final AdminApplicationMapper adminApplicationMapper;
    private final SysUserMapper sysUserMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitApplication(Long userId, AdminApplicationRequest request) {
        if (userId == null || request == null) {
            throw new IllegalArgumentException("Invalid request.");
        }

        int pending = adminApplicationMapper.countPendingByUserId(userId);
        if (pending > 0) {
            throw new IllegalStateException("Pending application already exists.");
        }

        int approved = adminApplicationMapper.countApprovedByUserId(userId);
        if (approved > 0) {
            throw new IllegalStateException("User is already an admin.");
        }

        AdminApplication application = new AdminApplication();
        application.setUserId(userId);
        application.setReason(request.getReason());
        application.setDescription(request.getDescription());
        application.setExperience(request.getExperience());
        application.setContactInfo(request.getContactInfo());
        if (request.getExpectedPermissions() != null && !request.getExpectedPermissions().isEmpty()) {
            application.setExpectedPermissions(String.join(",", request.getExpectedPermissions()));
        }
        application.setStatus(0);
        application.setApplyTime(LocalDateTime.now());

        adminApplicationMapper.insert(application);
    }

    @Override
    public AdminApplicationDetailVO getMyLatestApplication(Long userId) {
        if (userId == null) {
            return null;
        }
        return adminApplicationMapper.findLatestDetailByUserId(userId);
    }

    @Override
    public List<AdminApplicationDetailVO> getAdminApplications(Integer status,
                                                               String username,
                                                               String startTime,
                                                               String endTime) {
        return adminApplicationMapper.findAdminList(status, username, startTime, endTime);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean auditApplication(Long id, Integer status, Long auditorId, String remark) {
        if (id == null || status == null || auditorId == null) {
            return false;
        }
        if (status != 1 && status != 2) {
            return false;
        }

        AdminApplicationDetailVO application = adminApplicationMapper.findDetailById(id);
        if (application == null) {
            return false;
        }

        int updated = adminApplicationMapper.updateStatus(id, status, auditorId, remark);
        if (updated <= 0) {
            return false;
        }

        if (status == 1) {
            sysUserMapper.updateRole(application.getUserId(), 1);
        }

        return true;
    }
}
