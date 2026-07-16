package com.zpfw.top.basic.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zpfw.top.basic.api.bo.FileUploadInfo;
import com.zpfw.top.basic.api.dto.SysFileUploadQueryDTO;
import com.zpfw.top.basic.api.dto.SysFileUploadUpdateDTO;
import com.zpfw.top.basic.api.dto.SysUpdateFileTypeInfoDTO;
import com.zpfw.top.basic.api.vo.BaseFileVo;
import com.zpfw.top.basic.api.vo.FileUploadInfoVO;
import com.zpfw.top.basic.api.vo.HradDriveInfo;
import com.zpfw.top.basic.api.vo.UploadUrlsVO;
import com.zpfw.top.basic.service.SysFileUploadService;
import com.zpfw.top.common.core.util.R;
import com.zpfw.top.common.security.annotation.HasPermission;
import com.zpfw.top.common.security.annotation.Inner;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author liukangjie
 */
@Slf4j
@RestController
@RequestMapping(value = "/files")
@RequiredArgsConstructor
@Tag(description = "sys-file-new", name = "A目标库的文件管理接口")
@SecurityRequirement(name = HttpHeaders.AUTHORIZATION)
public class SysFileUploadController {
    @Resource
    private final SysFileUploadService fileUploadService;



    /**
     * 按 MD5 检查文件
     *
     * @param md5 md5
     * @return {@link R }<{@link BaseFileVo }<{@link FileUploadInfo }>>
     */
    @GetMapping("/multipart/check/{md5}")
    @Operation(summary = "判断文件是否已上传")
    public R<BaseFileVo<FileUploadInfo>> checkFileByMd5(@PathVariable String md5) {
        log.info("查询 <{}> 文件是否存在、是否进行断点续传", md5);
        return fileUploadService.checkFileByMd5(md5);
    }


    /**
     * 初始化文件分片地址及相关数据
     *
     * @param fileUploadInfo 文件上传信息
     * @return {@link R }<{@link BaseFileVo }<{@link UploadUrlsVO }>>
     */
    @Operation(summary = "初始化文件分片地址及相关数据")
    @PostMapping("/multipart/init")
    public R<BaseFileVo<UploadUrlsVO>> initMultiPartUpload(@RequestBody FileUploadInfo fileUploadInfo) {
        log.info("通过 <{}> 初始化上传任务", fileUploadInfo);
        return fileUploadService.initMultipartUpload(fileUploadInfo);
    }

    /**
     * 文件合并（单文件不会合并，仅信息入库）
     */
    @Operation(summary = "文件合并（单文件不会合并，仅信息入库）")
    @GetMapping("/multipart/merge/{md5}")
    public R<BaseFileVo<String>> mergeMultipartUpload(@PathVariable String md5) {
        log.info("通过 <{}> 合并上传任务", md5);
         return fileUploadService.mergeMultipartUpload(md5);

    }

    /**
     * 文件合并（单文件不会合并，仅信息入库）
     */
    @Operation(summary = "批量文件合并（单文件不会合并，仅信息入库）")
    @PostMapping("/multipart/merge")
    public R<BaseFileVo<String>> mergeMultipartUploadList(@RequestBody List<String> md5List) {
        log.info("合并上传任务");
        return fileUploadService.mergeMultipartUploadList(md5List);
    }

    /**
     * 获取文件
     *
     * @param year     年
     * @param month    月
     * @param day      日
     * @param fileName 文件空间/名称
     * @param response
     */
    @Inner(false)
    @GetMapping("/{year}/{month}/{day}/{fileName}")
    @Operation(summary = "获取文件下载流")
    @HasPermission("sys_file_upload_download")
    public void file(@PathVariable String year, @PathVariable String month, @PathVariable String day, @PathVariable String fileName, HttpServletResponse response) {
        fileUploadService.getFile(year + "/" + month + "/" + day + "/" + fileName, response);
    }

    /**
     * 按 ID 删除
     *
     * @param ids IDS
     * @return {@link R }
     */
    @Operation(summary = "批量删除数据")
    @PostMapping("/deleteFiles")
    @HasPermission("sys_file_upload_delete")
    public R removeById(@RequestBody Long[] ids) {

        fileUploadService.deleteFile(ids);

        return R.ok();
    }

    /**
     * 批量下载
     *
     * @param ids IDS
     * @return {@link R }
     */
    @Operation(summary = "批量下载")
    @PostMapping("/downloadFiles")
    @HasPermission("sys_file_upload_download")
    public void downloadFiles(@RequestBody Long[] ids, HttpServletResponse response) {

        fileUploadService.downloadFilesNew(ids, response);


    }

    /**
     * @param id
     * @return {@link R }
     */
    @Operation(summary = "根据ID获取数据详情")
    @GetMapping("/getFileDetilsById")
    public R getFileDetilsById(Long id) {
        FileUploadInfoVO infoVO = fileUploadService.getFileDetilsById(id);
        return R.ok(infoVO);
    }

    @Operation(summary = "分页查询", description = "分页查询")
    @PostMapping("/page")
    public R getSysFilePage(@RequestBody SysFileUploadQueryDTO sysFile) {

        Page data = fileUploadService.listPage(sysFile);
        return R.ok(data);
    }


    @Operation(summary = "编辑数据")
    @PostMapping("/updateById")
    @HasPermission("sys_file_upload_edit")
    public R updateById(@Validated @RequestBody SysFileUploadUpdateDTO dto) {

        fileUploadService.updateDetilsById(dto);

        return R.ok();
    }

    @Operation(summary = "建立文件种类关系")
    @PostMapping("/updateFileTypeInfo")
    public R updateFileTypeInfo(@Validated @RequestBody List<SysUpdateFileTypeInfoDTO> dto) {

        fileUploadService.updateFileTypeInfo(dto);

        return R.ok();
    }


    @Operation(summary = "统计图表")
    @GetMapping("/countData")//fileCategory
    public R countData(String fileCategory) {
        return R.ok(fileUploadService.countData(fileCategory));
    }

    @Operation(summary = "获取磁盘存储情况")
    @PostMapping("/getHradDriveInfo")
    public R getHradDriveInfo() {
        HradDriveInfo info = fileUploadService.getHradDriveInfo();

        return R.ok(info);
    }

}
