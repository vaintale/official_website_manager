package com.zpfw.top.basic.util;


import com.zpfw.top.common.core.constant.CommonConstants;
import com.zpfw.top.common.core.constant.enums.FileSuffiixEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.parser.AutoDetectParser;
import org.apache.tika.parser.ParseContext;
import org.apache.tika.parser.Parser;
import org.apache.tika.sax.BodyContentHandler;
import org.springframework.stereotype.Component;

import java.net.URL;
import java.util.List;

/**
 * tika处理文本内容
 *
 * @author vaintale
 * @date 2025/3/6
 */
@Component
@Slf4j
public class TikaUtil {

	/**
	 * 获取文件里的内容，不判断文件类型，使用自动检测解析器
	 *
	 * @param url
	 * @return {@link String }
	 */
	public String getFileContent(String url) {
		Parser parser = new AutoDetectParser();
		//捕获文档提取的文本内容，参数-1表示无限缓冲区
		BodyContentHandler handler = new BodyContentHandler(-1);
		//元数据对象，可以获取文档属性
		Metadata metadata = new Metadata();
		//带有上下文相关信息的ParseContest实例，用于自定义解析过程
		ParseContext parseContext = new ParseContext();

		try {
			URL urlNet = new URL(url);
			parser.parse(urlNet.openStream(), handler, metadata, parseContext);
		} catch (Exception e) {
			throw new RuntimeException(e);
		}


		return handler.toString();
	}

	/**
	 * @param type
	 * @return {@link FileSuffiixEnum }
	 */
	public FileSuffiixEnum confirmFile(String type) {
		if (containsIgnoreCase(CommonConstants.TEXT, type)) {
			return FileSuffiixEnum.TEXT;
		}
		if (containsIgnoreCase(CommonConstants.PIC, type)) {
			return FileSuffiixEnum.PIC;
		}
		if (containsIgnoreCase(CommonConstants.VIDEO, type)) {
			return FileSuffiixEnum.VIDEO;
		}
		if (containsIgnoreCase(CommonConstants.SIGNAL, type)) {
			return FileSuffiixEnum.SIGNAL;
		}
		return FileSuffiixEnum.OTHER;
	}

	public boolean containsIgnoreCase(List<String> list, String target) {
		return list.stream().anyMatch(var -> var.equalsIgnoreCase(target));
	}
}
