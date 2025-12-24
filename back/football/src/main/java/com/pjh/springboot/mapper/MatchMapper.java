package com.pjh.springboot.mapper;

import com.pjh.springboot.entity.Match;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 姣旇禌鏁版嵁璁块棶灞? * @author football
 */
@Mapper
public interface MatchMapper {

    /**
     * 鏂板姣旇禌
     */
    int insert(Match match);

    /**
     * 鏍规嵁ID鏌ヨ姣旇禌
     */
    Match findById(@Param("id") Long id);

    /**
     * 鏇存柊姣旇禌
     */
    int update(Match match);

    /**
     * 鍒犻櫎姣旇禌
     */
    int deleteById(@Param("id") Long id);

    /**
     * 鏍规嵁鐘舵€佹煡璇㈡瘮璧涘垪琛?     */
    List<Match> findByStatus(@Param("status") Integer status);

    /**
     * 鏌ヨ鎵€鏈夋瘮璧?     */
    List<Match> findAll();

    /**
     * 鏍规嵁缁勭粐鑰匢D鏌ヨ姣旇禌
     */
    List<Match> findByOrganizerId(@Param("organizerId") Long organizerId);

    int incrementCurrentTeamsIfAvailable(@Param("matchId") Long matchId);

    int decrementCurrentTeams(@Param("matchId") Long matchId);
}

