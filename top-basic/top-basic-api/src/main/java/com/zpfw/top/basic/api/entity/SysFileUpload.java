package com.zpfw.top.basic.api.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serial;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * @author vaintale
 * @date 2025/2/28
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName(value = "sys_file_upload", autoResultMap = true)
public class SysFileUpload extends Model<SysFileUpload> {


	@Serial
	private static final long serialVersionUID = 2588335212164708055L;
	@JsonSerialize(using = ToStringSerializer.class)
	@TableId(type = IdType.ASSIGN_ID)
	private Long id;


	/**
	 * 文件上传id
	 */
	private String uploadId;
	/**
	 * 模块key
	 */
	private String moduleKey;
	/**
	 * 前端渲染逻辑的差异化处理
	 */
	private String moduleType;

	/**
	 * 文件计算md5
	 */
	private String md5;


	/**
	 * 缩略图Url
	 */
	private String thumbanilUrl;
	/**
	 * 缩略图Url生成状态
	 */
	private String thumbanilStatus;

	/**
	 * 存储桶
	 */
	private String bucket;

	/**
	 * minio中文件名
	 */
	private String object;

	/**
	 * 原始文件名
	 */
	private String originFileName;

	/**
	 * 文件大小
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	private Long size;

	/**
	 * 文件类型
	 */
	private String type;

	/**
	 * 文件类型key
	 */
	private String typeCategory;
	/**
	 * 文件类型name
	 */
	private String typeCategoryName;

	/**
	 * 分片大小
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	private Long chunkSize;

	/**
	 * 分片数量
	 */
	private Integer chunkCount;

	/**
	 * 备注
	 */
	private String remark;

	private String fileTypeId;

	/**
	 * 删除标识（0-正常,1-删除）
	 */
	@TableLogic
	private String delFlag;

	/**
	 * 创建时间
	 */
	@JsonDeserialize(using = LocalDateTimeDeserializer.class)
	@JsonSerialize(using = LocalDateTimeSerializer.class)
	@TableField(fill = FieldFill.INSERT)
	@JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime createTime;

	/**
	 * 更新人
	 */
	@TableField(fill = FieldFill.INSERT_UPDATE)
	private String updateBy;
	/**
	 * 创建人
	 */
	@TableField(fill = FieldFill.INSERT)
	private String createBy;

	/**
	 * 更新时间
	 */
	@JsonDeserialize(using = LocalDateTimeDeserializer.class)
	@JsonSerialize(using = LocalDateTimeSerializer.class)
	@TableField(fill = FieldFill.INSERT_UPDATE)
	@JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime updateTime;

	@TableField(typeHandler = JacksonTypeHandler.class)
	private Map<String, Object> dataContent;  // 灵活的数据内容
}

