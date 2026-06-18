package com.campus.delivery.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 系统用户
 */
@Data
@TableName("sys_user")
public class User implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String username;

    private String password;

    private String phone;

    /** 角色: STUDENT 学生 / ADMIN 管理员 / CANTEEN 食堂 */
    private String role;

    private String avatarUrl;

    /** 宿舍地址，如 "5号楼302" */
    private String dormitory;

    /** 经度 */
    private Double longitude;

    /** 纬度 */
    private Double latitude;

    /** 状态: 0 禁用 1 启用 */
    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
