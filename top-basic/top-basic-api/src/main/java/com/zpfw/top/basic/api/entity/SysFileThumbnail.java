package com.zpfw.top.basic.api.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * @author vaintale
 * @date 2025/3/13
 */
@Data
@Schema(description = "设备缩略图表")
@TableName(value = "sys_file_thumbnail")
@EqualsAndHashCode(callSuper = true)
public class SysFileThumbnail extends Model<SysFileThumbnail> {
    @Serial
    private static final long serialVersionUID = -2895798791660512622L;

    @JsonSerialize(using = ToStringSerializer.class)
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 0：上传，1：下载，2：编辑元数据，3：编辑内容
     */

    private String url;


    /**
     * 分类
     */
    private String type;
    /**
     * 删除标识（0-正常,1-删除）
     */
    @TableLogic
    private String delFlag;

}
