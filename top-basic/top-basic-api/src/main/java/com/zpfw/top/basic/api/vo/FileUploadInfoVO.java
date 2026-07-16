package com.zpfw.top.basic.api.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.zpfw.top.basic.api.entity.SysFileOperate;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * @author vaintale
 * @date 2025/3/3
 */
@Data
@Accessors(chain = true)
@Schema(description = "文件详情展示")
public class FileUploadInfoVO implements Serializable {
	@Serial
	private static final long serialVersionUID = -5905552081702624777L;

	@JsonSerialize(using = ToStringSerializer.class)
	private Long id;

	/**
	 * 备注
	 */
	@Schema(description = "备注")
	private String remark;
	@Schema(description = "md5")
	private String md5;
	/**
	 * 模块key
	 */
	@Schema(description = "模块key")
	private String moduleKey;
	/**
	 * 前端渲染逻辑的差异化处理
	 */
	@Schema(description = "前端渲染逻辑的差异化处理")
	private String moduleType;
	/**
	 * 文件访问地址
	 */
	@Schema(description = "文件访问地址")
	private String url;
	/**
	 * 缩略图Url
	 */
	@Schema(description = "缩略图Url")
	private String thumbanilUrl;
	@Schema(description = "uploadId")
	private String uploadId;

	@Schema(description = "文件名原始名")
	private String originFileName;


	// 后端使用
	@Schema(description = "文件在minio的地址")
	private String object;
	@Schema(description = "文件的后缀名")
	private String type;
	@Schema(description = "文件大小")
	private Long size;

	@Schema(description = "种类Id")
	private String fileTypeId;
	@Schema(description = "种类名称")
	private String fileTypeName;

	@Schema(description = "文件属性")
	private String infoView;



	@Schema(description = "文件操作记录")
	private List<SysFileOperate> operateList;
	@TableField(typeHandler = JacksonTypeHandler.class)
	private Map<String, Object> dataContent;  // 灵活的数据内容

}
