package com.qfxl.cm.mapper;

import com.qfxl.cm.domain.LoginUser;
import com.qfxl.cm.domain.SysUser;
import com.qfxl.cm.domain.vo.SysUserVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
/**
 * 用户相关 持久层
 */
@Mapper
public interface SysUserMapper {

    List<SysUser> findAllUsers(SysUser sysUser);

    SysUser findUserById(Long id);

    SysUser findUserByName(String userName);

    int addUser(SysUser sysUser);

    int updateUser(SysUser sysUser);

    int deleteUser(Long id);

    LoginUser findLoginUser(SysUserVo sysUserVo);

    List<Long> checkUserNameUnique(String userName);

    int updateLastCheckInTime(Map<String, Object> paramMap);

    int updateWalletBalance(Long userId, BigDecimal balance);

    int updateMemberPoints(Long userId, BigDecimal member_points);

}
