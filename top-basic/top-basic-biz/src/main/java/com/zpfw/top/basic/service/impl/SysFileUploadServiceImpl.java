package com.zpfw.top.basic.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.core.util.ZipUtil;
import com.amazonaws.services.s3.model.S3Object;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.base.Preconditions;
import com.zpfw.top.basic.api.bo.FileUploadInfo;
import com.zpfw.top.basic.api.constant.FileHttpCodeEnum;
import com.zpfw.top.basic.api.dto.SysFileUploadQueryDTO;
import com.zpfw.top.basic.api.dto.SysFileUploadUpdateDTO;
import com.zpfw.top.basic.api.dto.SysUpdateFileTypeInfoDTO;
import com.zpfw.top.basic.api.entity.*;
import com.zpfw.top.basic.api.vo.BaseFileVo;
import com.zpfw.top.basic.api.vo.FileUploadInfoVO;
import com.zpfw.top.basic.api.vo.HradDriveInfo;
import com.zpfw.top.basic.api.vo.UploadUrlsVO;
import com.zpfw.top.basic.mapper.SysFileUploadMapper;
import com.zpfw.top.basic.service.*;
import com.zpfw.top.basic.util.AmazonS3Util;
import com.zpfw.top.basic.util.MinioUtil;
import com.zpfw.top.basic.util.TikaUtil;
import com.zpfw.top.common.core.constant.CommonConstants;
import com.zpfw.top.common.core.constant.enums.FileOperateEnum;
import com.zpfw.top.common.core.constant.enums.FileSuffiixEnum;
import com.zpfw.top.common.core.util.R;
import com.zpfw.top.common.core.util.RedisUtils;
import com.zpfw.top.common.file.core.FileProperties;
import com.zpfw.top.common.file.core.FileTemplate;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.*;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * @author VainTale
 * @date 2025/03/06
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class SysFileUploadServiceImpl extends ServiceImpl<SysFileUploadMapper, SysFileUpload> implements SysFileUploadService {
	// 64KB
	private static final Integer BUFFER_SIZE = 1024 * 64;
	@Resource
	private TikaUtil tikaUtil;
	@Resource
	private final MinioUtil minioUtil;


	private final RedisUtils redisUtils;

	private final FileTemplate fileTemplate;

	private final AmazonS3Util amazonS3Util;
	@Resource
	private FileUploadRecycledService fileUploadRecycledService;
	@Resource
	private SysFileOperateService fileOperateService;


	@Value("${file.oss.endpoint}")
	private String baseileUrl;

	@Resource
	private SysFileThumbnailService thumbnailService;

	private final FileProperties properties;


	@Resource
	private SysFileEditHistoryService editHistoryService;

	@Override
	public R<BaseFileVo<FileUploadInfo>> checkFileByMd5(String md5) {
//		log.info("查询md5: <{}> 在redis是否存在", md5);
//		FileUploadInfo fileUploadInfo = (FileUploadInfo) RedisUtils.get(md5);
//
//		if (fileUploadInfo != null) {
//			if (fileUploadInfo.getChunkCount() == 1) {
//				return R.ok(BaseFileVo.builder(FileHttpCodeEnum.NOT_UPLOADED, null));
//			} else {
//				List<Integer> listParts = minioUtil.getListParts(fileUploadInfo.getObject(), fileUploadInfo.getUploadId());
//				fileUploadInfo.setListParts(listParts);
//				return R.ok(BaseFileVo.builder(FileHttpCodeEnum.UPLOADING, fileUploadInfo));
//			}
//		}
//		log.info("redis中不存在md5: <{}> 查询mysql是否存在", md5);
//		SysFileUpload file = baseMapper.selectOne(new LambdaQueryWrapper<SysFileUpload>().eq(SysFileUpload::getMd5, md5));
//		if (file != null) {
//			log.info("mysql中存在md5: <{}> 的文件 该文件已上传至minio 秒传直接过", md5);
//			FileUploadInfo dbFileInfo = BeanUtil.toBean(file, FileUploadInfo.class);
//			return R.ok(BaseFileVo.builder(FileHttpCodeEnum.UPLOAD_SUCCESS, dbFileInfo));
//		}
		return R.ok(BaseFileVo.builder(FileHttpCodeEnum.NOT_UPLOADED, null));
	}

	@Override
	public R<BaseFileVo<UploadUrlsVO>> initMultipartUpload(FileUploadInfo fileUploadInfo) {
		log.info("查询md5: <{}> 在redis是否存在", fileUploadInfo.getMd5());
		FileUploadInfo redisFileUploadInfo = (FileUploadInfo) redisUtils.get(fileUploadInfo.getMd5());
		// 若 redis 中有该 md5 的记录，以 redis 中为主
		String object;
		if (redisFileUploadInfo != null) {
			fileUploadInfo = redisFileUploadInfo;
			object = redisFileUploadInfo.getObject();
		} else {
			String originFileName = fileUploadInfo.getOriginFileName();
			String suffix = FileUtil.extName(originFileName);
			// 对文件重命名，并以年月日文件夹格式存储
			String nestFile = DateUtil.format(LocalDateTime.now(), "yyyy/MM/dd");
			object = nestFile + "/" + IdUtil.simpleUUID() + "." + suffix;

			fileUploadInfo.setObject(object).setType(suffix);
		}
		UploadUrlsVO urlsVO;
		// 单文件上传
		if (fileUploadInfo.getChunkCount() == 1) {
			log.info("当前分片数量 <{}> 单文件上传", fileUploadInfo.getChunkCount());
			urlsVO = amazonS3Util.getUploadObjectUrl(fileUploadInfo.getContentType(), object);
		} else {
			// 分片上传
			log.info("当前分片数量 <{}> 分片上传", fileUploadInfo.getChunkCount());
			urlsVO = amazonS3Util.initMultiPartUpload(fileUploadInfo, object);
		}
		fileUploadInfo.setUploadId(urlsVO.getUploadId());
		// 存入 redis （单片存 redis 唯一用处就是可以让单片也入库，因为单片只有一个请求，基本不会出现问题）
		redisUtils.set(fileUploadInfo.getMd5(), fileUploadInfo, properties.getOss().getBreakpointTime(), TimeUnit.DAYS);
		return R.ok(BaseFileVo.builder(FileHttpCodeEnum.SUCCESS, urlsVO));
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public synchronized R<BaseFileVo<String>> mergeMultipartUpload(String md5) {
		String fileRedis = CommonConstants.FILE_REDIS_KEY + md5;
		FileUploadInfo redisFileUploadInfo = (FileUploadInfo) redisUtils.get(md5);
		if (Objects.isNull(redisFileUploadInfo)) {
			String dataId = redisUtils.get(fileRedis);
			return R.ok(BaseFileVo.builder(FileHttpCodeEnum.SUCCESS, dataId));
		}
		//查询库中是否有同名文件
		LambdaQueryWrapper<SysFileUpload> queryWrapper = new LambdaQueryWrapper<>();
		queryWrapper.eq(SysFileUpload::getOriginFileName, redisFileUploadInfo.getOriginFileName());
		SysFileUpload sysFileUpload = baseMapper.selectOne(queryWrapper);
		//成员变量
		String rename = redisFileUploadInfo.getRename();
		SysFileUpload files = BeanUtil.toBean(redisFileUploadInfo, SysFileUpload.class);

		files
				.setBucket(properties.getBucketName())
				.setCreateTime(LocalDateTime.now());
		Integer chunkCount = redisFileUploadInfo.getChunkCount();
		// 分片为 1 ，不需要合并，否则合并后看返回的是 true 还是 false
		boolean isSuccess = chunkCount == 1 || minioUtil.mergeMultipartUpload(redisFileUploadInfo.getObject(), redisFileUploadInfo.getUploadId());
		//is null ，save
		if (Objects.isNull(sysFileUpload) && isSuccess) {
			files.setThumbanilStatus(CommonConstants.THUMBANIL_STATUS_WAIT);
			files.setThumbanilUrl(baseileUrl + CommonConstants.GENING);
			files.setFileTypeId("other");

			FileSuffiixEnum fileSuffiixEnum = tikaUtil.confirmFile(files.getType());
			files.setTypeCategory(fileSuffiixEnum.getType());
			files.setTypeCategoryName(fileSuffiixEnum.getDescription());
			baseMapper.insert(files);
			redisUtils.del(md5);
			SysFileOperate fileOperate = new SysFileOperate();
			fileOperate.setOperateType(FileOperateEnum.UPLOAD.getType());
			fileOperate.setOperateTypeName(FileOperateEnum.UPLOAD.getDescription());
			fileOperate.setFileId(files.getId());
			fileOperateService.save(fileOperate);
			redisUtils.set(fileRedis, String.valueOf(files.getId()), 2, TimeUnit.MINUTES);
			return R.ok(BaseFileVo.builder(FileHttpCodeEnum.SUCCESS, String.valueOf(files.getId())));
		} else {
			//保留且重命名
			if (CommonConstants.FILE_RENAME.equals(rename) && isSuccess) {
				//now time
				ZonedDateTime currentTime = ZonedDateTime.now();
				// 格式化输出
				DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd-HHmmss");
				String formattedTime = currentTime.format(formatter);
				String originFileName = files.getOriginFileName();
				int lastDotIndex = originFileName.lastIndexOf('.');
				String finaName = null;
				if (lastDotIndex > 0) { // 排除隐藏文件（如.gitignore）
					String mainName = originFileName.substring(0, lastDotIndex);
					String extension = originFileName.substring(lastDotIndex + 1);

					finaName = mainName + "-" + formattedTime + "." + extension;
				} else {
					finaName = originFileName + "-" + formattedTime;
				}
				files.setFileTypeId("other");

				files.setOriginFileName(finaName);
				files.setThumbanilStatus(CommonConstants.THUMBANIL_STATUS_WAIT);
				files.setThumbanilUrl(baseileUrl + CommonConstants.GENING);
				FileSuffiixEnum fileSuffiixEnum = tikaUtil.confirmFile(files.getType());
				files.setTypeCategory(fileSuffiixEnum.getType());
				files.setTypeCategoryName(fileSuffiixEnum.getDescription());
				baseMapper.insert(files);
				SysFileOperate fileOperate = new SysFileOperate();
				fileOperate.setOperateType(FileOperateEnum.UPLOAD.getType());
				fileOperate.setOperateTypeName(FileOperateEnum.UPLOAD.getDescription());
				fileOperate.setFileId(files.getId());
				fileOperateService.save(fileOperate);

				redisUtils.del(md5);

				redisUtils.set(fileRedis, String.valueOf(files.getId()), 2, TimeUnit.MINUTES);
				return R.ok(BaseFileVo.builder(FileHttpCodeEnum.SUCCESS, String.valueOf(files.getId())));
			} else if (CommonConstants.FILE_NO_RENAME.equals(rename) && isSuccess)
			//覆盖
			{
				Long id = sysFileUpload.getId();


				BeanUtils.copyProperties(files, sysFileUpload);
				sysFileUpload.setId(id);
				files.setThumbanilStatus(CommonConstants.THUMBANIL_STATUS_WAIT);
				files.setThumbanilUrl(baseileUrl + CommonConstants.GENING);
				files.setThumbanilUrl(StrUtil.EMPTY);
				baseMapper.updateById(sysFileUpload);
				SysFileOperate fileOperate = new SysFileOperate();
				fileOperate.setOperateType(FileOperateEnum.COVER_FILE_UPLOAD.getType());
				fileOperate.setOperateTypeName(FileOperateEnum.COVER_FILE_UPLOAD.getDescription());
				fileOperate.setFileId(id);
				fileOperateService.save(fileOperate);
				redisUtils.del(md5);

				redisUtils.set(fileRedis, String.valueOf(files.getId()), 2, TimeUnit.MINUTES);
				return R.ok(BaseFileVo.builder(FileHttpCodeEnum.SUCCESS, String.valueOf(sysFileUpload.getId())));

			} else {
				redisUtils.del(md5);
				return R.ok(BaseFileVo.builder(FileHttpCodeEnum.UPLOAD_FILE_FAILED, "无效参数"));
			}

		}


	}

	@Override
	public void getFile(String path, HttpServletResponse response) {
		try (S3Object s3Object = fileTemplate.getObject(properties.getBucketName(), path)) {
			LambdaQueryWrapper<SysFileUpload> queryWrapper = new LambdaQueryWrapper<>();
			queryWrapper.eq(StringUtils.isNotBlank(path), SysFileUpload::getObject, path);
			SysFileUpload fileUpload = this.getOne(queryWrapper);
			SysFileOperate fileOperate = new SysFileOperate();
			fileOperate.setOperateType(FileOperateEnum.DOWNLOAD.getType());
			fileOperate.setOperateTypeName(FileOperateEnum.DOWNLOAD.getDescription());
			fileOperate.setFileId(fileUpload.getId());
			fileOperateService.save(fileOperate);
			response.setContentType("application/octet-stream; charset=UTF-8");
			IoUtil.copy(s3Object.getObjectContent(), response.getOutputStream());
		} catch (Exception e) {
			log.error("文件读取异常: {}", e.getLocalizedMessage());
		}
	}

	/**
	 * 删除文件,移入回收站
	 * todo 回收站7天后自动删除，同时删除文件
	 *
	 * @param ids 参数
	 */
	@Override
	@Transactional
	public void deleteFile(Long[] ids) {
		if (Objects.nonNull(ids) && ids.length > 0) {
			List<Long> asList = Arrays.asList(ids);
			LambdaQueryWrapper<SysFileUpload> wrapper = new LambdaQueryWrapper<>();
			wrapper.in(SysFileUpload::getId, asList);
			List<SysFileUpload> uploadList = this.list(wrapper);
			Date date = new Date();
			DateTime dateTime = DateUtil.offsetDay(date, 7);
			List<FileUploadRecycled> var2 = uploadList.stream().map(
					var -> {
						FileUploadRecycled var1 = new FileUploadRecycled();
						var1.setFileUplaodId(var.getId());
						var1.setUrl(var.getObject());
						var1.setOriginFileName(var.getOriginFileName());
						if (CommonConstants.THUMBANIL_STATUS_SUCCESS.equals(var.getThumbanilStatus())) {
							var1.setThumbanilUrl(var.getThumbanilUrl());
						}
						var1.setExTime(dateTime.toLocalDateTime());
						var1.setType(CommonConstants.RECYCLED_0);
						return var1;
					}
			).toList();
			//save
			fileUploadRecycledService.saveBatch(var2);
			this.removeBatchByIds(asList);
		}


	}

	/**
	 * 设备回收站数据删除逻辑
	 *
	 * @param type
	 * @param ids
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	public void deleteFileInfoAndEsInfo(String type, List<Long> ids) {
		if (!ids.isEmpty()) {
			LambdaQueryWrapper<FileUploadRecycled> wrapper = new LambdaQueryWrapper<>();
			wrapper.in(FileUploadRecycled::getFileUplaodId, ids);
			wrapper.ne(FileUploadRecycled::getType, CommonConstants.RECYCLED_1);
			List<FileUploadRecycled> list = fileUploadRecycledService.list(wrapper);
			deleteFileAllInfo(list);
		} else
			//清空回收站
			if (CommonConstants.STATUS_DEL.equals(type)) {
				LambdaQueryWrapper<FileUploadRecycled> wrapper = new LambdaQueryWrapper<>();

				wrapper.ne(FileUploadRecycled::getType, CommonConstants.RECYCLED_1);
				List<FileUploadRecycled> list = fileUploadRecycledService.list(wrapper);

				deleteFileAllInfo(list);
			} else if (CommonConstants.STATUS_DEL_TASK.equals(type)) {
				//近7天数据
				LocalDateTime now = LocalDateTime.now();
				LambdaQueryWrapper<FileUploadRecycled> queryWrapper = new LambdaQueryWrapper<>();
				//小于当前时间
				queryWrapper.le(FileUploadRecycled::getExTime, now);
				queryWrapper.ne(FileUploadRecycled::getType, CommonConstants.RECYCLED_1);
				List<FileUploadRecycled> list = fileUploadRecycledService.list(queryWrapper);
				deleteFileAllInfo(list);

			}
	}

	/**
	 * 实际删除文件所有相关内容的方法
	 *
	 * @param list
	 */
	@Transactional
	public void deleteFileAllInfo(List<FileUploadRecycled> list) {

		ArrayList<Long> fileIds = new ArrayList<>(list.size());
		ArrayList<String> esIndexIds = new ArrayList<>(list.size());
		ArrayList<String> urls = new ArrayList<>(list.size());
		list.forEach(var -> {
			fileIds.add(var.getFileUplaodId());
			urls.add(var.getUrl());
			String esIndexId = var.getEsIndexId();
			if (StringUtils.isNotBlank(esIndexId)) {
				esIndexIds.add(esIndexId);
			}
		});
		//删除所有历史文件
		LambdaQueryWrapper<SysFileEditHistory> wrapper = new LambdaQueryWrapper<>();

		wrapper.in(SysFileEditHistory::getFileId, fileIds);
		List<SysFileEditHistory> historyList = editHistoryService.list(wrapper);
		if (!historyList.isEmpty()) {
			List<String> collect = historyList.stream().map(SysFileEditHistory::getObject).toList();

			CompletableFuture.runAsync(() -> deleteMinioObjects(collect));
		}

		//循环删除minio文件
		urls.forEach(amazonS3Util::deleteObject);
		//物理删除数据
		this.removeFinalByIds(fileIds);
		//delete 回收站表
		fileUploadRecycledService.removeBatchByIds(list);
	}

	/**
	 * 循环删除minio文件
	 *
	 * @param data
	 * @return
	 */
	public void deleteMinioObjects(List<String> data) {
		log.info("------清空minio历史----");
		data.forEach(var -> {
					try {
						fileTemplate.removeObject(properties.getBucketName(), var);
					} catch (Exception e) {
						throw new RuntimeException(e);
					}
				}
		);

	}

	/**
	 * @param id
	 * @return {@link FileUploadInfoVO }
	 */
	@Override
	public FileUploadInfoVO getFileDetilsById(Long id) {
		SysFileUpload byId = this.getById(id);
		if (Objects.isNull(byId)) {
			return null;
		}
		FileUploadInfoVO infoVO = new FileUploadInfoVO();
		BeanUtils.copyProperties(byId, infoVO);
		String url = StrUtil.format("{}/{}/{}", properties.getOss().getEndpoint(), properties.getBucketName(), byId.getObject());
		infoVO.setUrl(url);


		//add 文件操作记录
		LambdaQueryWrapper<SysFileOperate> queryWrapper = new LambdaQueryWrapper<>();
		queryWrapper.eq(SysFileOperate::getFileId, id);
		queryWrapper.orderByDesc(SysFileOperate::getCreateTime);
		infoVO.setOperateList(fileOperateService.list(queryWrapper));

		StringBuilder str = new StringBuilder();
		str.append("文件大小：")
				.append(String.format("%.2f", (double) byId.getSize() / (1024 * 1024)))
				.append("MB  ").append("文件类型：").append(byId.getType()).append("  ")
				.append("资料类型：").append(byId.getTypeCategoryName()).append("  ");

		infoVO.setInfoView(String.valueOf(str));

		return infoVO;

	}

	/**
	 * @param dto
	 */
	@Override
	@Transactional
	public void updateDetilsById(SysFileUploadUpdateDTO dto) {
		SysFileUpload sysFileUpload = new SysFileUpload();
		BeanUtils.copyProperties(dto, sysFileUpload);
		this.updateById(sysFileUpload);
		SysFileOperate fileOperate = new SysFileOperate();
		fileOperate.setFileId(sysFileUpload.getId());
		fileOperate.setOperateType(FileOperateEnum.EDIT_ATT.getType());
		fileOperate.setOperateTypeName(FileOperateEnum.EDIT_ATT.getDescription());
		fileOperateService.save(fileOperate);

	}

	@Override
	public HradDriveInfo getHradDriveInfo() {
		DecimalFormat df = new DecimalFormat("#0.00");
		File[] disks = File.listRoots();
		//计算
		long totalSpace = 0L;
		long usableSpace = 0L;
		for (File file : disks) {
//获取盘符
			//System.out.println(file.getCanonicalPath());
			//all
			totalSpace = totalSpace + file.getTotalSpace();
			//remainder
			usableSpace = usableSpace + file.getUsableSpace();
		}
		long freeSpace = totalSpace - usableSpace;
		float useRate = (float) ((freeSpace * 1.0 / totalSpace) * 100);
		HradDriveInfo hradDriveInfo = new HradDriveInfo();
		hradDriveInfo.setTotalSpace(transForMation(totalSpace));
		hradDriveInfo.setUsage(Double.parseDouble(df.format(useRate)));
		hradDriveInfo.setFreeSpace(transForMation(freeSpace));
		hradDriveInfo.setUsableSpace(transForMation(usableSpace));
		return hradDriveInfo;
	}


	@Override
	@Transactional(rollbackFor = Exception.class)
	public void updateFileTypeInfo(List<SysUpdateFileTypeInfoDTO> dto) {
		List<SysFileUpload> list = new ArrayList<>(dto.size());
		dto.forEach(item -> {
			SysFileUpload sysFileUpload = new SysFileUpload();

			BeanUtils.copyProperties(item, sysFileUpload);
			if (Objects.isNull(sysFileUpload.getFileTypeId())) {
				sysFileUpload.setFileTypeId("other");
			}

			list.add(sysFileUpload);
		});
		this.updateBatchById(list);
	}

	@Override
	public HashMap<String, Object> countData(String fileCategory) {
		HashMap<String, Object> map = new HashMap<>(2);
		QueryWrapper<SysFileUpload> var1 = new QueryWrapper<>();
		//var1.select("count(file_type_id) AS countNum,file_type_name AS fileTypeName");
		var1.select("ANY_VALUE(count(file_type_id)) AS countNum,ANY_VALUE(file_type_name) AS fileTypeName");

		var1.eq(org.apache.commons.lang3.StringUtils.isNotBlank(fileCategory), "category_name", fileCategory);
		var1.groupBy("file_type_id");

		if (StringUtils.isBlank(fileCategory)) {
			List<Map<String, Object>> var2 = baseMapper.selectLimit7();
			map.put("var2", var2);
		} else {
			LambdaQueryWrapper<SysFileThumbnail> wrapper = new LambdaQueryWrapper<>();
			wrapper.eq(SysFileThumbnail::getType, fileCategory);
			List<SysFileThumbnail> list = thumbnailService.list(wrapper);
			map.put("var3", list);
		}
		List<Map<String, Object>> mapList = this.listMaps(var1);
		ConcurrentHashMap<String, String> maps = new ConcurrentHashMap<>(7);
		mapList.forEach(x -> {
			maps.put(String.valueOf(x.get("fileTypeName")), String.valueOf(x.get("countNum")));
		});
		ConcurrentHashMap<String, Object> finalMap = new ConcurrentHashMap<>(7);


		CommonConstants.FILE_TYPE_NAME.forEach(item -> {

			finalMap.put(item, Objects.isNull(maps.get(item)) ? 0 : maps.get(item));
		});

		map.put("var1", finalMap);

		return map;

	}


	@Override
	public void downloadFilesNew(Long[] ids, HttpServletResponse response) {
		Preconditions.checkArgument(Objects.nonNull(ids) && ids.length > 0, "参数不合法");

		LambdaQueryWrapper<SysFileUpload> queryWrapper = new LambdaQueryWrapper<>();
		queryWrapper.in(SysFileUpload::getId, Arrays.asList(ids));
		List<SysFileUpload> uploadList = this.list(queryWrapper);

		//要压缩的文件流
		int listSize = uploadList.size();
		InputStream[] streams = new InputStream[listSize];
		String[] fileNames = new String[listSize];
		for (int i = 0; i < listSize; i++) {
			SysFileUpload sysFileUpload = uploadList.get(i);
			String url = sysFileUpload.getObject();
			String originFileName = sysFileUpload.getOriginFileName();
			InputStream ins = fileTemplate.getObject(properties.getBucketName(), url).getObjectContent();
			if (Objects.isNull(ins)) {
				continue;
			}
			streams[i] = ins;
			fileNames[i] = originFileName;
		}
		response.setCharacterEncoding("UTF-8");
		String fileName = System.currentTimeMillis() + ".zip";
		//	response.setContentType("application/octet-stream");
		response.addHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(fileName, StandardCharsets.UTF_8));
		response.setHeader("filename", fileName);
		try {
			ZipUtil.zip(response.getOutputStream(), fileNames, streams);
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
	}

	@Override
	public void removeFinalByIds(List<Long> ids) {
		if (!ids.isEmpty()) {
			baseMapper.removeFinalByIds(ids);
		}

	}

	/**
	 * 还原数据
	 *
	 * @param ids
	 */
	@Override
	@Transactional
	public void restore(List<Long> ids) {
		if (!ids.isEmpty()) {
			//还原数据
			baseMapper.restore(ids);

			//从回收站删除数据
			LambdaQueryWrapper<FileUploadRecycled> wrapper = new LambdaQueryWrapper<>();
			wrapper.in(FileUploadRecycled::getFileUplaodId, ids);
			wrapper.ne(FileUploadRecycled::getType, CommonConstants.RECYCLED_1);
			fileUploadRecycledService.remove(wrapper);
		}
	}

	@Override
	public Page listPage(SysFileUploadQueryDTO sysFile) {

		String categoryName = sysFile.getCategoryName();


		List<String> fileTypeName = null;


		if (Objects.nonNull(sysFile.getFileTypeName())) {
			fileTypeName = sysFile.getFileTypeName();
		}

		LambdaQueryWrapper<SysFileUpload> wrapper = Wrappers.<SysFileUpload>lambdaQuery()
				.like(StrUtil.isNotBlank(sysFile.getOriginFileName()), SysFileUpload::getOriginFileName, sysFile.getOriginFileName());
		if (Objects.nonNull(sysFile.getTimeList())) {
			List<String> timeList = sysFile.getTimeList();
			if (timeList.size() == 2) {
				wrapper.between(SysFileUpload::getCreateTime, timeList.get(0), timeList.get(1));
			}
		}
		List<String> typeCategory = sysFile.getTypeCategory();
		if (Objects.nonNull(typeCategory)) {
			wrapper.in(!typeCategory.isEmpty(), SysFileUpload::getTypeCategory, typeCategory);
		}
//        List<String> asc = sysFile.getAsc();
//        if (Objects.nonNull(asc)){
//           wrapper.orderBy(true,true, (SFunction<SysFileUpload, ?>) asc);
//        }
		//	.
		return this.page(new Page<>(sysFile.getCurrent(), sysFile.getSize()), wrapper);
	}

	@Override
	public R<BaseFileVo<String>> mergeMultipartUploadList(List<String> md5List) {
		if (!md5List.isEmpty()) {
			md5List.forEach(this::mergeMultipartUpload);
		}

		return null;
	}




	/**
	 * @param inputStream
	 * @return {@link FileInputStream }
	 */
	@Deprecated
	public FileInputStream coventInputStreamToFileInputStream(InputStream inputStream) {
		File tempFile = null;

		try {
			tempFile = File.createTempFile("temp", ".tmp");

			FileOutputStream outputStream = new FileOutputStream(tempFile);
			byte[] buffer = new byte[4096];
			int bytesRead;
			while ((bytesRead = inputStream.read(buffer)) != -1) {
				outputStream.write(buffer, 0, bytesRead);
			}
			outputStream.close();
			return new FileInputStream(tempFile);
		} catch (Exception e) {
			throw new RuntimeException(e);
		} finally {
			if (Objects.nonNull(tempFile)) {
				tempFile.delete();
			}


		}

	}

	/**
	 * 字节转为GB
	 *
	 * @param size
	 * @return {@link String }
	 */
	protected static String transForMation(long size) {
		return size / 1024 / 1024 / 1024 + "GB" + " ";
	}
}
