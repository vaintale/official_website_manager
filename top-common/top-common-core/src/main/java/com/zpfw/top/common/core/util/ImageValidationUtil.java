package com.zpfw.top.common.core.util;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

@Service
public class ImageValidationUtil {

	private static final Set<String> ALLOWED_EXTENSIONS = new HashSet<>(Arrays.asList(
			"jpg", "jpeg", "png", "gif", "bmp", "webp"
	));

	private static final Set<String> ALLOWED_MIME_TYPES = new HashSet<>(Arrays.asList(
			"image/jpeg", "image/png", "image/gif", "image/bmp", "image/webp"
	));

	/**
	 * 综合校验：扩展名 + MIME类型 + 图片内容
	 */
	public void isValidImage(MultipartFile file) {
		// 1. 基础检查
		if (file == null || file.isEmpty()) {
			throw new IllegalArgumentException("文件不能为空");
		}

		// 2. 检查文件大小（可选）
//		if (file.getSize() > 10 * 1024 * 1024) { // 10MB
//			throw new IllegalArgumentException("文件大小不能超过10MB");
//		}

		// 3. 校验扩展名
		if (!isValidExtension(file)) {
			throw new IllegalArgumentException("不支持的文件格式，请上传图片文件");
		}

		// 4. 校验MIME类型
//		if (!isValidMimeType(file)) {
//			throw new IllegalArgumentException("文件类型不匹配");
//		}

		// 5. 校验图片内容（最可靠）
		if (!isValidImageContent(file)) {
			throw new IllegalArgumentException("文件不是有效的图片");
		}

	}

	/**
	 * 校验扩展名
	 */
	private boolean isValidExtension(MultipartFile file) {
		String originalFilename = file.getOriginalFilename();
		if (originalFilename == null || !originalFilename.contains(".")) {
			return false;
		}
		String extension = originalFilename.substring(originalFilename.lastIndexOf(".") + 1).toLowerCase();
		return ALLOWED_EXTENSIONS.contains(extension);
	}

	/**
	 * 校验MIME类型
	 */
	private boolean isValidMimeType(MultipartFile file) {
		String contentType = file.getContentType();
		if (contentType == null) {
			return false;
		}
		return ALLOWED_MIME_TYPES.contains(contentType.toLowerCase());
	}

	/**
	 * 校验图片内容（使用ImageIO）
	 */
	private boolean isValidImageContent(MultipartFile file) {
		try (InputStream is = file.getInputStream()) {
			BufferedImage image = ImageIO.read(is);
			return image != null;
		} catch (Exception e) {
			return false;
		}
	}
}
