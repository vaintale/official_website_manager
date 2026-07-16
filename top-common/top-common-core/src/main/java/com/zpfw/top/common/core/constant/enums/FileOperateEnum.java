package com.zpfw.top.common.core.constant.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * @author vaintale
 * @date 2025/3/13
 */
@Getter
@RequiredArgsConstructor
public enum FileOperateEnum {
	UPLOAD("0", "上传"),
	DOWNLOAD("1", "下载"),
	EDIT_ATT("2", "编辑元数据"),

	/**
	 * PIC
	 */
	EDIT_FILE_DATA("3", "编辑文件内容"),
	COVER_FILE_UPLOAD("4", "覆盖上传");

	private final String type;

	/**
	 * 描述
	 */
	private final String description;
}
