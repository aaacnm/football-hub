package com.pjh.springboot.mapper;

import com.pjh.springboot.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 鐢ㄦ埛Mapper鎺ュ�? * @author football
 */
@Mapper
public interface SysUserMapper {

    /**
     * 鏍规嵁鐢ㄦ埛鍚嶆煡璇㈢敤�?     */
    SysUser findByUsername(@Param("username") String username);

    /**
     * 鏍规嵁鐢ㄦ埛鍚嶆煡璇㈢敤鎴锋暟閲?     */
    int countByUsername(@Param("username") String username);

    /**
     * 鏍规嵁鎵嬫満鍙锋煡璇㈢敤鎴锋暟閲?     */
    int countByMobile(@Param("mobile") String mobile);

    /**
     * 鎻掑叆鐢ㄦ埛
     */
    int insertUser(SysUser user);

    /**
     * 鏍规嵁ID鏌ヨ鐢ㄦ埛
     */
    SysUser findById(@Param("id") Long id);

    /**
     * 鏇存柊鐢ㄦ埛瀵嗙�?     */
    int updatePassword(@Param("username") String username, @Param("password") String password);
    int updateRole(@Param("id") Long id, @Param("role") Integer role);
    int updatePasswordById(@Param("id") Long id, @Param("password") String password);
    int updateProfile(SysUser user);
}
