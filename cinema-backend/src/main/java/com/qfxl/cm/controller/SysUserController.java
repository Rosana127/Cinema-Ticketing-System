package com.qfxl.cm.controller;

import com.qfxl.cm.common.response.R;
import com.qfxl.cm.domain.SysUser;
import com.qfxl.cm.domain.vo.SysUserVo;
import com.qfxl.cm.domain.vo.UserRechargeVo;
import com.qfxl.cm.service.SysUserService;
import lombok.Getter;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.List;

import static org.apache.tomcat.util.http.FastHttpDateFormat.getCurrentDate;

@RestController
public class SysUserController extends BaseController {

    @Resource
    private SysUserService sysUserService;

    /**
     * 查询用户 带查询条件
     *
     * @param sysUser 用户信息
     * @return 用户列表
     */
    @GetMapping("/sysUser")
    public R findAllUsers(SysUser sysUser) {
        startPage();
        List<SysUser> data = sysUserService.findAllUsers(sysUser);
        return getResult(data);
    }

    /**
     * 通过id查询用户
     *
     * @param id 用户id
     * @return 用户
     */
    @GetMapping("/sysUser/{id}")
    public R findUserById(@PathVariable Long id) {
        return getResult(sysUserService.findUserById(id));
    }

    /**
     * 添加用户请求，注册也在这里
     *
     * @param sysUser 用户信息
     * @return 结果
     */
    @PostMapping("/sysUser")
    public R addUser(@Validated @RequestBody SysUser sysUser) {
        return getResult(sysUserService.addUser(sysUser));
    }

    /**
     * 更新用户
     *
     * @param sysUser 用户信息
     * @return 结果
     */
    @PutMapping("/sysUser")
    public R updateUser(@Validated @RequestBody SysUser sysUser) {
        return getResult(sysUserService.updateUser(sysUser));
    }

    /**
     * 删除用户
     *
     * @param ids 用户id
     * @return 结果
     */
    @DeleteMapping("/sysUser/{ids}")
    public R deleteUser(@PathVariable Long[] ids) {
        return getResult(sysUserService.deleteUser(ids));
    }

    /**
     * 用户登录请求
     *
     * @param sysUserVo 登录信息
     * @return 登录结果
     */
    @RequestMapping("/sysUser/login")
    public R login(@RequestBody SysUserVo sysUserVo) {
        return getResult(sysUserService.login(sysUserVo));
    }

    /**
     * 用户注册请求
     *
     * @param sysUser 用户信息
     * @return 结果
     */
    @PostMapping("/sysUser/register")
    public R register(@Validated @RequestBody SysUser sysUser) {
        // 注册只接收部分参数值，重新建立一个实例对象只接受注册接受的参数
        SysUser registerUserInfo = new SysUser();
        registerUserInfo.setUserName(sysUser.getUserName());
        registerUserInfo.setPassword(sysUser.getPassword());
        registerUserInfo.setSex(sysUser.getSex());
        registerUserInfo.setPhoneNumber(sysUser.getPhoneNumber());
        registerUserInfo.setBalance(new BigDecimal("0"));
        registerUserInfo.setMember_points(new BigDecimal("0"));
        return getResult(sysUserService.addUser(registerUserInfo));
    }

    /**
     * 获取用户钱包余额
     *
     * @param id 用户ID
     * @return 包含余额信息的响应
     */
    @GetMapping("/sysUser/balance/{id}")
    public R getBalance(@PathVariable Long id) {
        BigDecimal balance = sysUserService.getBalance(id);
        return R.success("获取余额成功", balance);
    }


    @PostMapping("/sysUser/recharge/{id}")
    public R recharge(@PathVariable Long id, @RequestBody UserRechargeVo param) {
        boolean result = sysUserService.recharge(id, param.getAmount());
        if (result) {
            return R.success("充值成功");
        } else {
            return R.error("充值失败");
        }
    }
    @PostMapping("/sysUser/pay/{id}")
    public R pay(@PathVariable Long id, @RequestBody UserRechargeVo param){
        boolean result = sysUserService.pay(id, param.getAmount());
        if (result) {
            return R.success("支付成功");
        }else{
            return R.error("支付失败，请检查余额");
        }
    }

    @GetMapping("/sysUser/getpoints/{id}")
    public R getPoints(@PathVariable Long id) {
        BigDecimal member_points = sysUserService.getPoints(id);
        return R.success("获取积分成功", member_points);

    }

   @PostMapping("/sysUser/addPoints/{id}")
    public R addPoints(@PathVariable Long id, @RequestBody UserRechargeVo param){
        boolean result = sysUserService.addPoints(id, param.getAmount());
        if (result) {
            return R.success("积分获取成功");
        }else{
            return R.error("积分获取失败");
        }
    }

    @PostMapping("/sysUser/recordCheckInTime/{id}")
    public R RecordCheckInTime(@PathVariable Long id) {
        boolean result=sysUserService.recordCheckIn(id);
        if (result) {
            return R.success("打卡记录成功");
        }else{
            return R.error("打卡记录失败");
        }
    }

    // 获取最后一次打卡时间的方法
    @GetMapping("/sysUser/getLastCheckInTime/{id}")
    public R getLastCheckInTime(@PathVariable Long id) {
        Timestamp lastCheckInTime = sysUserService.getCheckInTime(id);

        return R.success("获取打卡时间成功", lastCheckInTime);
    }
}
