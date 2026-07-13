package com.eduhub.user.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 用户实体类，对应 user 表
 */
@Data
@TableName("user")
public class User {

    /** 主键ID，自增 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 用户名，唯一索引，用于登录 */
    private String username;

    /** BCrypt 加密密码，不可逆 */
    private String password;

    /** 用户昵称，展示用 */
    private String nickname;

    /** 手机号 */
    private String phone;

    /** 账户余额，DECIMAL 精确到分 */
    private BigDecimal balance;

    /** 角色：USER-普通用户, ADMIN-管理员 */
    private String role;

    /** 状态：1-正常, 0-禁用 */
    private Integer status;

    /** 创建时间，插入时自动填充 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 更新时间，插入和更新时自动填充 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
