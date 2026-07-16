package com.zpfw.top.basic.api.vo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @author vaintale
 * @date 2025/5/13
 */
@Data
@Schema(name = "树结构")
public class SysDataClassifiTreeVO implements Serializable {
	@Serial
	private static final long serialVersionUID = -8264060624107174370L;

	@JsonSerialize(using = ToStringSerializer.class)
	@TableId(type = IdType.ASSIGN_ID)
	private Long id;

	@Schema(name = "排序")
	private Integer sort;

	/**
	 * 显示名称
	 */
	@NotBlank(message = "显示名称不允许为空")
	@Schema(name = "显示名称")
	private String label;

	/**
	 * value
	 */
	@Schema(name = "value")
	@NotBlank(message = "value不允许为空")
	private String itemValue;

	/**
	 * 父Id
	 */
	@Schema(name = "父Id")
	@NotNull(message = "parentId不允许为空")
	private Long parentId;

	/**
	 * 子数据
	 */
	private List<SysDataClassifiTreeVO> childrens;
}
