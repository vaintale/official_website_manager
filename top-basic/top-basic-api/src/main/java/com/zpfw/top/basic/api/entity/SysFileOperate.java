package com.zpfw.top.basic.api.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.time.LocalDateTime;

/**
 * @author vaintale
 * @date 2025/3/13
 */
@Data
@Schema(description = "文件操作表")
@TableName(value = "sys_file_operate")
@EqualsAndHashCode(callSuper = true)
public class SysFileOperate extends Model<SysFileOperate> {
	@Serial
	private static final long serialVersionUID = -2895798791660512622L;

	@JsonSerialize(using = ToStringSerializer.class)
	@TableId(type = IdType.ASSIGN_ID)
	private Long id;
	@JsonSerialize(using = ToStringSerializer.class)
	private Long fileId;
	@JsonDeserialize(using = LocalDateTimeDeserializer.class)
	@JsonSerialize(using = LocalDateTimeSerializer.class)
	@TableField(fill = FieldFill.INSERT)
	@JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime createTime;

	/**
	 * 创建人
	 */
	@TableField(fill = FieldFill.INSERT)
	private String createBy;

	/**
	 * 0：上传，1：下载，2：编辑元数据，3：编辑内容
	 */

	private String operateType;
	/**
	 * 0：上传，1：下载，2：编辑元数据，3：编辑内容
	 */

	private String operateTypeName;


	/**
	 * 编辑的内容
	 */
	private String content;
	/**
	 * 删除标识（0-正常,1-删除）
	 */
	@TableLogic
	private String delFlag;

}
