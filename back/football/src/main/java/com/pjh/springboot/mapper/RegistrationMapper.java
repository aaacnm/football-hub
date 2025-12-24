package com.pjh.springboot.mapper;

import com.pjh.springboot.entity.Registration;
import com.pjh.springboot.vo.RegistrationDetailVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 鎶ュ悕鏁版嵁璁块棶灞? * @author football
 */
@Mapper
public interface RegistrationMapper {

    /**
     * 鏂板鎶ュ悕
     */
    int insert(Registration registration);

    /**
     * 鏍规嵁ID鏌ヨ鎶ュ悕
     */
    Registration findById(@Param("id") Long id);

    /**
     * 鏇存柊鎶ュ悕
     */
    int update(Registration registration);

    /**
     * 鏍规嵁姣旇禌ID鏌ヨ鎶ュ悕鍒楄〃
     */
    List<Registration> findByMatchId(@Param("matchId") Long matchId);

    /**
     * 鏍规嵁鐞冮槦ID鏌ヨ鎶ュ悕鍒楄〃
     */
    List<Registration> findByTeamId(@Param("teamId") Long teamId);

    /**
     * 鏍规嵁姣旇禌ID鍜岀悆闃烮D鏌ヨ鎶ュ悕
     */
    Registration findByMatchIdAndTeamId(@Param("matchId") Long matchId, @Param("teamId") Long teamId);

    Registration findByMatchIdAndTeamIdAll(@Param("matchId") Long matchId, @Param("teamId") Long teamId);

    int reopenCanceledRegistration(@Param("id") Long id,
                                   @Param("applyTime") LocalDateTime applyTime,
                                   @Param("updateTime") LocalDateTime updateTime);

    /**
     * 鏍规嵁鐘舵€佹煡璇㈡姤鍚嶅垪琛?     */
    List<Registration> findByStatus(@Param("status") Integer status);

    int updateStatusByTeamId(@Param("teamId") Long teamId,
                             @Param("status") Integer status,
                             @Param("remarkSuffix") String remarkSuffix);

    List<RegistrationDetailVO> findAdminDetails(@Param("status") Integer status,
                                                @Param("matchTitle") String matchTitle,
                                                @Param("teamName") String teamName,
                                                @Param("startTime") String startTime,
                                                @Param("endTime") String endTime);

    List<RegistrationDetailVO> findMyDetails(@Param("userId") Long userId,
                                             @Param("status") Integer status,
                                             @Param("matchTitle") String matchTitle,
                                             @Param("startTime") String startTime,
                                             @Param("endTime") String endTime);
    int updateStatusByMatchId(@Param("matchId") Long matchId,
                              @Param("status") Integer status,
                              @Param("remarkSuffix") String remarkSuffix);
}


