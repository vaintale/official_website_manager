package com.zpfw.top.basic.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zpfw.top.basic.api.entity.SysFileUpload;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 文件表 Mapper 接口
 */
@Mapper
public interface SysFileUploadMapper extends BaseMapper<SysFileUpload> {

	String getLable(@Param("item")String item);

	/**
	 * @param ids
	 */
	void removeFinalByIds(@Param("ids") List<Long> ids);

	/**
	 * @param ids
	 */
	void restore(@Param("ids")List<Long> ids);

	/**
	 * @return {@link List }<{@link Map }<{@link String }, {@link Object }>>
	 */
	List<Map<String, Object>> selectLimit7();

	/**
	 * 统计文件总大小（使用CAST转换）
	 */
	@Select("SELECT CAST(COALESCE(SUM(size), 0) AS SIGNED) FROM sys_file_upload WHERE del_flag = '0'")
	Long getTotalFileSize();

	/**
	 * 统计各文件类型的数量
	 */
	@Select("SELECT " +
			"   type AS fileType, " +
			"   CAST(COUNT(*) AS SIGNED) AS count, " +
			"   CAST(COALESCE(SUM(size), 0) AS SIGNED) AS totalSize " +
			"FROM sys_file_upload " +
			"WHERE del_flag = '0' " +
			"GROUP BY type " +
			"ORDER BY count DESC")
	List<Map<String, Object>> countByFileTypeAll();

	/**
	 * 按日期统计文件数量
	 */
	@Select("SELECT " +
			"   DATE_FORMAT(create_time, '%Y-%m-%d') AS dateKey, " +
			"   CAST(COUNT(*) AS SIGNED) AS count " +
			"FROM sys_file_upload " +
			"WHERE create_time >= #{startDate} " +
			"  AND del_flag = '0' " +
			"GROUP BY DATE_FORMAT(create_time, '%Y-%m-%d') " +
			"ORDER BY dateKey ASC")
	List<Map<String, Object>> countFilesByDate(@Param("startDate") LocalDateTime startDate);



	/**
	 * 按日期统计文件数量（带结束时间）
	 */
	@Select("SELECT " +
			"   DATE_FORMAT(create_time, '%Y-%m-%d') AS dateKey, " +
			"   CAST(COUNT(*) AS SIGNED) AS count " +
			"FROM sys_file_upload " +
			"WHERE create_time >= #{startDate} " +
			"  AND create_time <= #{endDate} " +
			"  AND del_flag = '0' " +
			"GROUP BY DATE_FORMAT(create_time, '%Y-%m-%d') " +
			"ORDER BY dateKey ASC")
	List<Map<String, Object>> countFilesByDateRange(@Param("startDate") LocalDateTime startDate,
													@Param("endDate") LocalDateTime endDate);
	/**
	 * 按月统计文件数量
	 */
	@Select("SELECT " +
			"   DATE_FORMAT(create_time, '%Y-%m') AS timeKey, " +
			"   CAST(COUNT(DISTINCT experiment_id) AS SIGNED) AS experimentCount, " +
			"   CAST(COUNT(*) AS SIGNED) AS fileCount, " +
			"   CAST(COALESCE(SUM(size), 0) AS SIGNED) AS fileSize " +
			"FROM sys_file_upload " +
			"WHERE create_time >= #{startDate} " +
			"  AND create_time <= #{endDate} " +
			"  AND del_flag = '0' " +
			"GROUP BY DATE_FORMAT(create_time, '%Y-%m') " +
			"ORDER BY timeKey ASC")
	List<Map<String, Object>> getMonthlyFileStats(@Param("startDate") LocalDateTime startDate,
												  @Param("endDate") LocalDateTime endDate);
}
