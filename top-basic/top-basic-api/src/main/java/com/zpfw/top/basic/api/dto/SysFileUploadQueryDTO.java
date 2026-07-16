package com.zpfw.top.basic.api.dto;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @author vaintale
 * @date 2025/3/3
 */
@Data
@Schema(name = "分页查询参数类")
public class SysFileUploadQueryDTO extends Page implements Serializable {
	@Serial
	private static final long serialVersionUID = 801733999562723398L;

	/**
	 * 原始文件名
	 */
	@Schema(description = "检索关键字")
	private String originFileName;
	@Schema(description = "文件类型")
	private String categoryName;
	@Schema(description = "资料类型")
	private List<String> fileTypeName;
	/**
	 * 模块key
	 */
	@Schema(description = "模块key")
	private String moduleKey;
	/**
	 * 文件类型
	 */
	@Schema(description = "文件类型")
	private List<String> typeCategory;

	@Schema(description = "查询时间集合", format = "yyyy-MM-dd HH:mm:ss")
	private List<String> timeList;


}
