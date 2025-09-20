package com.qfxl.cm.service;

import com.qfxl.cm.domain.LoginUser;
import com.qfxl.cm.domain.SysUser;
import com.qfxl.cm.domain.vo.SysUserVo;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.List;

/**
 * 用户相关 服务层

 */
public interface SysUserService {

    List<SysUser> findAllUsers(SysUser sysUser);

    SysUser findUserById(Long id);

    SysUser findUserByName(String userName);

    int addUser(SysUser sysUser);

    int updateUser(SysUser sysUser);

    int deleteUser(Long[] ids);

    LoginUser login(SysUserVo sysUserVo);

    LoginUser findLoginUser(SysUserVo sysUserVo);

    boolean isUserNameUnique(String userName, Long userId);



    BigDecimal getBalance(Long userId);

    boolean recharge(Long userId, BigDecimal amount);

    boolean pay(Long userId, BigDecimal amount);

    boolean addPoints(Long userId, BigDecimal amount);

    BigDecimal  getPoints(Long userId);

    boolean recordCheckIn(Long userId);

    Timestamp getCheckInTime(Long id);
}
