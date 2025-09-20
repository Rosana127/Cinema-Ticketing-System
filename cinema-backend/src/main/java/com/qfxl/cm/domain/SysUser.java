package com.qfxl.cm.domain;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.Objects;

/**
 * 用户

 */
@Data
public class SysUser implements Serializable {

    private final static Long serialVersionUID = 1L;

    //用户id
    private Long userId;
    //用户名
    @NotBlank(message = "用户名不能为空")
    private String userName;
    //密码
    @NotBlank(message = "密码不能为空")
    private String password;
    //盐
    private String salt;
    //邮箱
    @Email(message = "邮箱格式有误")
    private String email;
    //电话号码
    @Pattern(regexp = "^1[3|4|5|7|8]\\d{9}$", message = "电话号码格式有错")
    private String phoneNumber;
    //性别
    private Boolean sex;
    //用户头像
    private String userPicture;
    //用户对应的角色id，为简化操作，采用1对1
    private Long roleId;

    private String birthday;

    private String autograph;

    //用户的角色
    private SysRole sysRole;

    @Getter
    @Setter
   public  BigDecimal balance;

    @Getter
    @Setter
    public BigDecimal member_points;

    @Getter
    @Setter
    public Timestamp last_check_in_time;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        SysUser sysUser = (SysUser) o;
        return Objects.equals(userId, sysUser.userId) && Objects.equals(userName, sysUser.userName) && Objects.equals(password, sysUser.password) && Objects.equals(salt, sysUser.salt) && Objects.equals(email, sysUser.email) && Objects.equals(phoneNumber, sysUser.phoneNumber) && Objects.equals(sex, sysUser.sex) && Objects.equals(userPicture, sysUser.userPicture) && Objects.equals(roleId, sysUser.roleId) && Objects.equals(birthday, sysUser.birthday) && Objects.equals(autograph, sysUser.autograph) && Objects.equals(sysRole, sysUser.sysRole);
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId, userName, password, salt, email, phoneNumber, sex, userPicture, roleId, birthday, autograph, sysRole);
    }



}
