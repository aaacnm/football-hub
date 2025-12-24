package com.pjh.springboot.service;

import com.pjh.springboot.dto.AdminApplicationRequest;
import com.pjh.springboot.vo.AdminApplicationDetailVO;

import java.util.List;

public interface AdminApplicationService {

    void submitApplication(Long userId, AdminApplicationRequest request);

    AdminApplicationDetailVO getMyLatestApplication(Long userId);

    List<AdminApplicationDetailVO> getAdminApplications(Integer status,
                                                        String username,
                                                        String startTime,
                                                        String endTime);

    boolean auditApplication(Long id, Integer status, Long auditorId, String remark);
}
