package com.zpfw.top.admin.api.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author vaintale
 * @date 2025/2/27
 */
@Schema(description = "文件上传返回")
@Data
@Accessors(chain = true)
public class UploadFileVO implements Serializable {
	@Serial
	private static final long serialVersionUID = 260486559825840180L;
	@Schema(description = "文件名称")
	private String fileName;
	@Schema(description = "bucket名称")
	private String bucketName;
	@Schema(description = "文件路径")
	private String url;
	@Schema(description = "文件上传状态,0:SUCCESS 1:FAIL")
	private Integer uploadSratus;
}
