/*
 *    Copyright (c) 2018-2025, lengleng All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * Redistributions of source code must retain the above copyright notice,
 * this list of conditions and the following disclaimer.
 * Redistributions in binary form must reproduce the above copyright
 * notice, this list of conditions and the following disclaimer in the
 * documentation and/or other materials provided with the distribution.
 * Neither the name of the top4cloud.com developer nor the names of its
 * contributors may be used to endorse or promote products derived from
 * this software without specific prior written permission.
 * Author: lengleng (wangiegie@gmail.com)
 */

package com.zpfw.top.admin.api.dto;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableLogic;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 文件管理
 *
 * @author Luckly
 * @date 2019-06-18 17:18:42
 */
@Data
@Schema(description = "文件检索类")
public class SysFileDTO implements Serializable {

	@Serial
	private static final long serialVersionUID = 1L;

	@Schema(description = "文件编号")
	private Long id;
	/**
	 * 原文件名
	 */
	@Schema(description = "原始文件名")
	private String original;

	/**
	 * 文件名
	 */
	@Schema(description = "描述")
	private String notes;
	/**
	 * 文件类型
	 */
	@Schema(description = "文件类型")
	private String type;


	/**
	 * 上传人
	 */
	@Schema(description = "创建者")
	private String createBy;

	@Schema(description = "开始时间",format = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime satrtTime;
	@Schema(description = "结束时间",format = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime endTime;

	/**
	 * 删除标识：1-删除，0-正常
	 */
	@TableLogic
	@TableField(fill = FieldFill.INSERT)
	@Schema(description = "删除标记,1:已删除,0:正常")
	private String delFlag;

}
