package com.zpfw.top.basic.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zpfw.top.basic.api.bo.FileUploadInfo;
import com.zpfw.top.basic.api.dto.SysFileUploadQueryDTO;
import com.zpfw.top.basic.api.dto.SysFileUploadUpdateDTO;
import com.zpfw.top.basic.api.dto.SysUpdateFileTypeInfoDTO;
import com.zpfw.top.basic.api.entity.SysFileUpload;
import com.zpfw.top.basic.api.vo.BaseFileVo;
import com.zpfw.top.basic.api.vo.FileUploadInfoVO;
import com.zpfw.top.basic.api.vo.HradDriveInfo;
import com.zpfw.top.basic.api.vo.UploadUrlsVO;
import com.zpfw.top.common.core.util.R;
import jakarta.servlet.http.HttpServletResponse;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author vaintale
 * @date 2025/2/28
 */
public interface SysFileUploadService extends IService<SysFileUpload> {

    /**
     * 按 MD5 检查文件
     *
     * @param md5 md5
     * @return {@link R }<{@link BaseFileVo }<{@link FileUploadInfo }>>
     */
    R<BaseFileVo<FileUploadInfo>> checkFileByMd5(String md5);

    /**
     * 初始化分段上传
     *
     * @param fileUploadInfo 文件上传信息
     * @return {@link R }<{@link BaseFileVo }<{@link UploadUrlsVO }>>
     */
    R<BaseFileVo<UploadUrlsVO>> initMultipartUpload(FileUploadInfo fileUploadInfo);

    /**
     * 合并分段上传
     *
     * @param md5 md5
     * @return {@link R }<{@link BaseFileVo }<{@link String }>>
     */
    R<BaseFileVo<String>> mergeMultipartUpload(String md5);

    /**
     * 获取文件
     *
     * @param path     file-path
     * @param response 响应
     */
    void getFile(String path, HttpServletResponse response);

    /**
     * 删除文件
     *
     * @param ids id Coll
     */
    void deleteFile(Long[] ids);

    /**
     * 删除除回收站中的数据,type=1,立即删除全部，其他值删除除回收站中7天前的数据
     */
    void deleteFileInfoAndEsInfo(String type, List<Long> ids);

    /**
     * @param id
     * @return {@link FileUploadInfoVO }
     */
    FileUploadInfoVO getFileDetilsById(Long id);

    /**
     * @param dto
     */
    void updateDetilsById(SysFileUploadUpdateDTO dto);

    /**
     * @return {@link HradDriveInfo }
     */
    HradDriveInfo getHradDriveInfo();


    /**
     * 建立文件种类关系
     *
     * @param dto
     */
    void updateFileTypeInfo(List<SysUpdateFileTypeInfoDTO> dto);


    /**
     * @param fileCategory
     * @return {@link List }<{@link Map }<{@link String }, {@link Object }>>
     */
    HashMap<String, Object> countData(String fileCategory);


    void downloadFilesNew(Long[] ids, HttpServletResponse response);

    /**
     * 物理删除数据
     *
     * @param ids
     */
    void removeFinalByIds(List<Long> ids);

    /**
     * 恢复删除的数据
     *
     * @param ids
     */
    void restore(List<Long> ids);

    /**
     * 分页
     *
     * @param sysFile
     * @return {@link Page }
     */
    Page listPage(SysFileUploadQueryDTO sysFile);

    /**
     * 批量合并
     *
     * @param md5List
     * @return {@link R }<{@link BaseFileVo }<{@link String }>>
     */
    R<BaseFileVo<String>> mergeMultipartUploadList(List<String> md5List);

}
