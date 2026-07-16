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
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;


@Data
@TableName(value = "sys_data_classifi")
@Schema(name = "左侧导航栏表，树结构")
public class SysDataClassifi extends Model<SysDataClassifi> {
	@JsonSerialize(using = ToStringSerializer.class)
	@TableId(type = IdType.ASSIGN_ID)
	private Long id;

	@Schema(title = "排序", name = "sort")
	private Integer sort;
	/**
	 * 显示名称
	 */
	@NotBlank(message = "显示名称不允许为空")
	@Schema(title = "显示名称", name = "label")
	private String label;

	/**
	 * value
	 */
	@Schema(title = "value", name = "itemValue")
	@NotBlank(message = "value不允许为空")
	private String itemValue;

	/**
	 * 父Id
	 */
	@Schema(title = "父Id", name = "parentId")
	@NotNull(message = "parentId不允许为空")
	private Long parentId;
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
	/**
	 * 删除标识（0-正常,1-删除）
	 */
	@TableLogic
	private String delFlag;

	private static final long serialVersionUID = 1L;
}
