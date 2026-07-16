package com.zpfw.top.admin.controller;

import com.zpfw.top.admin.service.SysFileCategoryService;
import com.zpfw.top.common.core.util.R;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author vaintale
 * @date 2025/2/11
 */
@Tag(description = "文件分类", name = "文件分类管理模块")
@AllArgsConstructor
@SecurityRequirement(name = HttpHeaders.AUTHORIZATION)
@RestController
@RequestMapping("/sysFileCategory")
public class SysFileCategoryController {

	@Resource
	private SysFileCategoryService sysFileCategoryService;

	@GetMapping("/saveFileCategory")
	public R saveFileCategory(String name, Integer sortOrder) {

		return R.ok();
	}
}
