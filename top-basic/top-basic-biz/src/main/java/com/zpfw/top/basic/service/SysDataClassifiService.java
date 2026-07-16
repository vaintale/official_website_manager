package com.zpfw.top.basic.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zpfw.top.basic.api.entity.SysDataClassifi;
import com.zpfw.top.basic.api.vo.SysDataClassifiTreeVO;

import java.util.List;

/**
 * @author vaintale
 * @date 2025/5/13
 */
public interface SysDataClassifiService extends IService<SysDataClassifi> {


	/**
	 * @param parentId
	 * @return {@link List }<{@link SysDataClassifiTreeVO }>
	 */
	List<SysDataClassifiTreeVO> getTreeVO(String parentId);
}
