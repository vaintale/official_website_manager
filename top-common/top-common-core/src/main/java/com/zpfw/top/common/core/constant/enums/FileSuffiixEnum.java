package com.zpfw.top.common.core.constant.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 文件类型
 *
 * @author vaintale
 * @date 2025/3/12
 */
@Getter
@RequiredArgsConstructor
public enum FileSuffiixEnum {


	/**
	 * 文本
	 */
	TEXT("TEXT", "文本"),
	VIDEO("VIDEO", "视频"),
	SIGNAL("SIGNAL", "信号"),
	OTHER("OTHER", "其他"),

	/**
	 * PIC
	 */
	PIC("PIC", "图片");
	/**
	 * 类型
	 */
	private final String type;

	/**
	 * 描述
	 */
	private final String description;
}
