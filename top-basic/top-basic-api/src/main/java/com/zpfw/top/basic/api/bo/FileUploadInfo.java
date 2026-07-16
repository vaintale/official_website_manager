package com.zpfw.top.basic.api.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 文件上传信息，查询 redis 后的返回信息
 *
 * @author VainTale
 * @date 2025/03/03
 */
@Data
@Accessors(chain = true)
@Schema(description = "文件上传请求参数")
public class FileUploadInfo implements Serializable {
	@Serial
	private static final long serialVersionUID = -7319130682156994562L;
	@NotBlank(message = "md5 不能为空")
	@Schema(title = "文件MD5值", name = "md5",
			description = "文件MD5值，用于文件校验和秒传",
			example = "e10adc3949ba59abbe56e057f20f883e")
	private String md5;

	@NotBlank(message = "uploadId 不能为空")
	@Schema(title = "上传ID", name = "uploadId",
			description = "分片上传的唯一标识，用于断点续传",
			example = "upload_20260623_001")
	private String uploadId;

	@NotBlank(message = "文件名不能为空")
	@Schema(title = "原始文件名", name = "originFileName",
			description = "上传文件的原始名称",
			example = "IQ_实验1_讯飞A3_2400MHz.dat")
	private String originFileName;

	@Schema(title = "对象存储路径", name = "object",
			description = "后端使用的对象存储路径或OSS key",
			example = "iq_data/2026/06/iq_001.dat")
	private String object;

	@Schema(title = "文件类型", name = "type",
			description = "文件MIME类型或自定义类型标识",
			example = "application/octet-stream")
	private String type;

	@NotNull(message = "文件大小不能为空")
	@Schema(title = "文件大小", name = "size",
			description = "文件总大小，单位为字节",
			example = "1048576")
	private Long size;

	@NotNull(message = "分片数量不能为空")
	@Schema(title = "分片数量", name = "chunkCount",
			description = "文件分片总数",
			example = "10",
			minimum = "1")
	private Integer chunkCount;

	@NotNull(message = "分片大小不能为空")
	@Schema(title = "分片大小", name = "chunkSize",
			description = "每个分片的大小，单位为字节",
			example = "1048576",
			minimum = "1")
	private Long chunkSize;

	@Schema(title = "内容类型", name = "contentType",
			description = "文件的Content-Type",
			example = "application/octet-stream")
	private String contentType;

	@NotNull(message = "是否修改文件名称")
	@Schema(title = "是否重命名")
	private String rename;

	@Schema(title = "已上传分片列表", name = "listParts",
			description = "已上传的分片索引列表（从1开始），用于断点续传",
			example = "[1, 2, 3, 4, 5]",
			type = "array")
	private List<Integer> listParts;

	@NotNull(message = "种类Id")
	private String fileTypeId;

}



