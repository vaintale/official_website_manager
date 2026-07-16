package com.zpfw.top.basic.api.entity;


import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.time.LocalDateTime;

/**
 * @author vaintale
 * @date 2025/3/11
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName(value = "sys_file_upload_recycled")
public class FileUploadRecycled extends Model<FileUploadRecycled> {
    @Serial
    private static final long serialVersionUID = -3860728138872339114L;
    @JsonSerialize(using = ToStringSerializer.class)
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 文件id
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long fileUplaodId;
    /**
     * 文件url
     */
    private String url;

    /**
     * 数据来源
     */
    private String type;
    /**
     * es中的id
     */
    private String esIndexId;

    /**
     * 缩略图地址
     */
    private String thumbanilUrl;

    /**
     * 设备分类id
     */
    private String categoryId;
    /**
     * 原始文件名
     */
    private String originFileName;
    /**
     * 设备分类
     */
    private String categoryName;
    /**
     * 创建时间
     */
    @JsonDeserialize(using = LocalDateTimeDeserializer.class)
    @JsonSerialize(using = LocalDateTimeSerializer.class)
    @TableField(fill = FieldFill.INSERT)
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime exTime;

    /**
     * 创建人
     */
    @TableField(fill = FieldFill.INSERT)
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private String createBy;
}
