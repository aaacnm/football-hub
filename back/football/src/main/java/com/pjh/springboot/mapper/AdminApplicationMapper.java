package com.pjh.springboot.mapper;

import com.pjh.springboot.entity.AdminApplication;
import com.pjh.springboot.vo.AdminApplicationDetailVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface AdminApplicationMapper {

    int insert(AdminApplication application);

    AdminApplicationDetailVO findDetailById(@Param("id") Long id);

    AdminApplicationDetailVO findLatestDetailByUserId(@Param("userId") Long userId);

    List<AdminApplicationDetailVO> findAdminList(@Param("status") Integer status,
                                                 @Param("username") String username,
                                                 @Param("startTime") String startTime,
                                                 @Param("endTime") String endTime);

    int updateStatus(@Param("id") Long id,
                     @Param("status") Integer status,
                     @Param("auditorId") Long auditorId,
                     @Param("remark") String remark);

    int countPendingByUserId(@Param("userId") Long userId);

    int countApprovedByUserId(@Param("userId") Long userId);
}
