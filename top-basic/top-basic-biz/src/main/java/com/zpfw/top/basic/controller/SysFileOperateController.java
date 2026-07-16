package com.zpfw.top.basic.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zpfw.top.basic.service.SysFileOperateService;
import com.zpfw.top.common.core.util.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author vaintale
 * @date 2025/3/13
 */
@Slf4j
@RestController
@RequestMapping(value = "/fileOperate")
@RequiredArgsConstructor
@Schema(title = "操作记录")
@SecurityRequirement(name = HttpHeaders.AUTHORIZATION)
public class SysFileOperateController {
	@Resource
	private SysFileOperateService service;

	@Operation(summary = "分页查询", description = "分页查询")
	@PostMapping("/page")
	public R page(@ParameterObject Page page) {
		return R.ok(service.page(page));
	}
}
