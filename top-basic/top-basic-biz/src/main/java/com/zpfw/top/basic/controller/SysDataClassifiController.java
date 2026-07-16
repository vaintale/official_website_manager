package com.zpfw.top.basic.controller;

import com.zpfw.top.basic.api.entity.SysDataClassifi;
import com.zpfw.top.basic.api.vo.SysDataClassifiTreeVO;
import com.zpfw.top.basic.service.SysDataClassifiService;
import com.zpfw.top.common.core.util.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author vaintale
 * @date 2025/5/13
 */
@RestController
@RequestMapping("/dataClassifi")
@RequiredArgsConstructor
@Tag(name = "导航栏数据")
@SecurityRequirement(name = HttpHeaders.AUTHORIZATION)
public class SysDataClassifiController {
	@Resource
	private SysDataClassifiService dataClassifiService;

	@PostMapping("/add")
	@Operation(summary = "新增")
	@Deprecated
	public R addObject(@RequestBody @Valid SysDataClassifi obj) {
		dataClassifiService.save(obj);
		return R.ok();
	}


	/**
	 * @param parentId
	 * @return {@link R }<{@link List }<{@link SysDataClassifiTreeVO }>>
	 */
	@GetMapping("/getTreeVO")
	private R<List<SysDataClassifiTreeVO>> getTreeVO(String parentId) {

		List<SysDataClassifiTreeVO> data = dataClassifiService.getTreeVO(parentId);
		return R.ok(data);
	}
}
