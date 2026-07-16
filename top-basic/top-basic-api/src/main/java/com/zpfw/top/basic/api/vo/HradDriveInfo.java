package com.zpfw.top.basic.api.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author vaintale
 * @date 2025/3/3
 */
@Data
@Schema(description = "磁盘占用情况")
public class HradDriveInfo implements Serializable {
	@Serial
	private static final long serialVersionUID = 6459997741642509032L;
	@Schema(description = "总容量")
	private String totalSpace;
	@Schema(description = "剩余容量")
	private String usableSpace;
	@Schema(description = "已用容量")
	private String freeSpace;
	@Schema(description = "使用率")
	private Double usage;
}
