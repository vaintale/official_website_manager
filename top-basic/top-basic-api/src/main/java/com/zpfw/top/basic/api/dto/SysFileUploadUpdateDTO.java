package com.zpfw.top.basic.api.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Map;

/**
 * @author vaintale
 * @date 2025/3/3
 */
@Data
@Schema(name = "数据编辑参数类")
public class SysFileUploadUpdateDTO implements Serializable {
	@Serial
	private static final long serialVersionUID = -5820435170429842089L;
	@NotNull(message = "id必需")
	@Min(value = 1)
	@Schema(description = "主键")
	private Long id;
	@Schema(description = "原始文件名")
	@NotBlank(message = "原始文件名不能为空")
	private String originFileName;
	@Schema(description = "数据内容")
	@TableField(typeHandler = JacksonTypeHandler.class)
	private Map<String, Object> dataContent;  // 灵活的数据内容
	@Schema(description = "资料类型Id")
	private String fileTypeId;
	@Schema(description = "备注",maxLength = 300)
	private String remark;
}
