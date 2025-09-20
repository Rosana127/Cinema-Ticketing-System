package com.qfxl.cm.service.impl;

import com.qfxl.cm.common.utils.JwtUtil;
import com.qfxl.cm.common.utils.SaltUtils;
import com.qfxl.cm.domain.LoginUser;
import com.qfxl.cm.domain.SysUser;
import com.qfxl.cm.domain.vo.SysUserVo;
import com.qfxl.cm.mapper.SysUserMapper;
import com.qfxl.cm.service.SysUserService;
import org.apache.shiro.authc.AuthenticationException;
import org.apache.shiro.crypto.hash.Md5Hash;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;

import java.sql.Timestamp;
import java.util.Date;
import java.util.Map;

/**
 * 用户相关 服务层实现类
 */
@Service("sysUserService")
public class SysUserServiceImpl implements SysUserService {

    @Resource
    private SysUserMapper sysUserMapper;

    @Override
    public List<SysUser> findAllUsers(SysUser sysUser) {
        return sysUserMapper.findAllUsers(sysUser);
    }

    @Override
    public SysUser findUserById(Long id) {
        return sysUserMapper.findUserById(id);
    }

    @Override
    public SysUser findUserByName(String userName) {
        return sysUserMapper.findUserByName(userName);
    }

    /**
     * 处理注册逻辑
     *
     * @param sysUser
     * @return
     */
    @Override
    public int addUser(SysUser sysUser) {
        if (!isUserNameUnique(sysUser.getUserName(), -1L)) {
            throw new AuthenticationException("用户名重复");
        }
        //处理密码：md5 + salt + hash散列
        String salt = SaltUtils.getSalt(8);
        Md5Hash md5Hash = new Md5Hash(sysUser.getPassword(), salt, 1024);

        sysUser.setPassword(md5Hash.toHex());
        sysUser.setSalt(salt);
        return sysUserMapper.addUser(sysUser);
    }

    @Override
    public int updateUser(SysUser sysUser) {
        if (!isUserNameUnique(sysUser.getUserName(), sysUser.getUserId())) {
            throw new AuthenticationException("用户名重复");
        }
        SysUser originUser = sysUserMapper.findUserById(sysUser.getUserId());
        if (originUser == null) {
            throw new AuthenticationException("用户不存在");
        }

        if (!originUser.getPassword().equals(sysUser.getPassword())) {
            //修改了密码
            //重新处理密码存储
            String salt = SaltUtils.getSalt(8);
            Md5Hash md5Hash = new Md5Hash(sysUser.getPassword(), salt, 1024);

            sysUser.setPassword(md5Hash.toHex());
            sysUser.setSalt(salt);
        }
        return sysUserMapper.updateUser(sysUser);
    }

    @Override
    public int deleteUser(Long[] ids) {
        int rows = 0;
        for (Long id : ids) {
            rows += sysUserMapper.deleteUser(id);
        }
        return rows;
    }

    @Override
    public LoginUser login(SysUserVo sysUserVo) {
        //登录，先查询用户信息
        SysUser user = sysUserMapper.findUserByName(sysUserVo.getUserName());
        if (user == null) {
            throw new AuthenticationException("用户名不存在");
        }

        //验证密码
        Md5Hash md5Hash = new Md5Hash(sysUserVo.getPassword(), user.getSalt(), 1024);
        if (!user.getPassword().equals(md5Hash.toHex())) {
            throw new AuthenticationException("用户名或密码错误");
        }

        //设置登录用户对象
        LoginUser loginUser = findLoginUser(sysUserVo);

        //颁发token
        String token = JwtUtil.sign(user.getUserName(), user.getPassword());
        loginUser.setToken(token);
        return loginUser;
    }


    @Override
    public LoginUser findLoginUser(SysUserVo sysUserVo) {
        return sysUserMapper.findLoginUser(sysUserVo);
    }

    @Override
    public boolean isUserNameUnique(String userName, Long userId) {
        List<Long> userIds = sysUserMapper.checkUserNameUnique(userName);
        for (Long id : userIds) {
            if (id.equals(userId)) {
                return true;
            }
        }
        return userIds.isEmpty();
    }
    @Override
    public BigDecimal getBalance(Long userId) {
        SysUser user = sysUserMapper.findUserById(userId);
        return user.getBalance();
    }

    @Override
    public boolean recharge(Long userId, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return false; // 充值金额不合法
        }
        SysUser user = sysUserMapper.findUserById(userId);
        if (user.getBalance()== null) {
            // 如果余额是null，将其初始化为0，可根据实际业务需求调整初始化值
            user.setBalance(BigDecimal.ZERO);
        }
        BigDecimal newBalance = user.getBalance().add(amount);
        user.setBalance(newBalance);
        return sysUserMapper.updateWalletBalance(user.getUserId(), newBalance) > 0;
    }

    @Override
    public boolean pay(Long userId, BigDecimal amount) {
        if(amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }

        SysUser user = sysUserMapper.findUserById(userId);
        if(amount.compareTo(user.getBalance())>0){
            return false;
        }
        BigDecimal newBalance = user.getBalance().subtract(amount);
        user.setBalance(newBalance);
        return sysUserMapper.updateWalletBalance(user.getUserId(), newBalance) > 0;

    }

    @Override
    public BigDecimal getPoints(Long userId){
        SysUser user = sysUserMapper.findUserById(userId);
        return user.getMember_points();
    }
    @Override
    public boolean addPoints(Long id, BigDecimal points) {
        if(points == null ||points.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }
        SysUser user = sysUserMapper.findUserById(id);
        if(user.getMember_points()==null){
            user.member_points = BigDecimal.ZERO;
        }
        BigDecimal newPoints = user.getMember_points().add(points);
        user.setMember_points(newPoints);
        return sysUserMapper.updateMemberPoints(user.getUserId(), newPoints) > 0;
    }



    public boolean recordCheckIn(Long userId) {
        SysUser user = sysUserMapper.findUserById(userId);
        Timestamp now = new Timestamp(new Date().getTime());
        user.setLast_check_in_time(now);

        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("userId", user.getUserId());
        paramMap.put("lastCheckInTime", now);
       return  sysUserMapper.updateLastCheckInTime(paramMap)>0;
    }

   public Timestamp getCheckInTime(Long id){
        SysUser user = sysUserMapper.findUserById(id);
        return user.getLast_check_in_time();
   }
}
