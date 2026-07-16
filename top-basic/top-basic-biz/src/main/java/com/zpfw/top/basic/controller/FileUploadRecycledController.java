package com.zpfw.top.basic.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zpfw.top.basic.api.dto.FileUploadRecycledDTO;
import com.zpfw.top.basic.api.entity.FileUploadRecycled;
import com.zpfw.top.basic.service.FileUploadRecycledService;
import com.zpfw.top.basic.service.SysFileUploadService;
import com.zpfw.top.common.core.util.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author vaintale
 * @date 2025/3/11
 */
@RequestMapping("/fileUploadRecycled")
@RequiredArgsConstructor
@SecurityRequirement(name = HttpHeaders.AUTHORIZATION)
@Slf4j
@Tag(name = "回收站")
@RestController
public class FileUploadRecycledController {

	@Resource
	private FileUploadRecycledService fileUploadRecycledService;
	@Resource
	private SysFileUploadService fileUploadService;

	@Operation(summary = "分页查询", description = "分页查询")
	@PostMapping("/page")
	public R getfileUploadRecycledPage(@RequestBody Page page) {
		LambdaQueryWrapper<FileUploadRecycled> wrapper = new LambdaQueryWrapper<>();
	//	wrapper.eq(FileUploadRecycled::getType, CommonConstants.RECYCLED_1);
		return R.ok(fileUploadRecycledService.page(page, null));
	}

	@Operation(summary = "清空回收站", description = "清空回收站,ids传fileUplaodId")
	@PostMapping("/deleteAll")
	public R deleteAll(@RequestBody FileUploadRecycledDTO dto) {
		fileUploadService.deleteFileInfoAndEsInfo(dto.getType(), dto.getIds());
		return R.ok();
	}

	@Operation(summary = "恢复数据", description = "恢复数据,ids传fileUplaodId")
	@PostMapping("/restore")
	public R restore(@RequestBody List<Long> ids) {
		fileUploadService.restore(ids);
		return R.ok();
	}
}
