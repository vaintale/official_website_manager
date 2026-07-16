package com.zpfw.top.basic.api.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Map;

/**
 * @author vaintale
 * @date 2025/3/6
 */
@Data
@Schema(name = "文件种类关系类")
public class SysUpdateFileTypeInfoDTO implements Serializable {
    @Serial
    private static final long serialVersionUID = -55929021833969465L;

	@NotNull(message = "文件Id必需")
	@Min(value = 1)
	@Schema(description = "当前文件Id")
	private Long id;
    @Schema(description = "类型value")
    private String fileTypeId;
    @Schema(description = "类型名称")
    private String fileTypeName;

	/*=========== 实验数据关联 ===========*/
	@TableField(typeHandler = JacksonTypeHandler.class)
	private Map<String, Object> dataContent;  // 灵活的数据内容
	/*============end=============*/
}
