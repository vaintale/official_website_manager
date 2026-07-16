package com.zpfw.top.basic.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zpfw.top.basic.api.entity.SysDataClassifi;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * @author vaintale
 * @date 2025/5/13
 */
@Mapper
public interface SysDataClassifiMapper extends BaseMapper<SysDataClassifi> {
	@Select("SELECT IFNULL(MAX(sort), 0) FROM sys_data_classifi WHERE parent_id = #{parentId} AND del_flag = '0'")
	Integer selectMaxSortByParentId(@Param("parentId") Long parentId);
}
