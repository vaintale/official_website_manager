package com.zpfw.top.basic.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zpfw.top.basic.api.entity.SysDataClassifi;
import com.zpfw.top.basic.api.vo.SysDataClassifiTreeVO;
import com.zpfw.top.basic.mapper.SysDataClassifiMapper;
import com.zpfw.top.basic.service.SysDataClassifiService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author vaintale
 * @date 2025/5/13
 */
@Service
public class SysDataClassifiServiceImpl extends ServiceImpl<SysDataClassifiMapper, SysDataClassifi> implements SysDataClassifiService {
	@Override
	public List<SysDataClassifiTreeVO> getTreeVO(String parentId) {
		if (StringUtils.isBlank(parentId)) {
			LambdaQueryWrapper<SysDataClassifi> wrapper = new LambdaQueryWrapper<>();
			wrapper.orderByAsc(SysDataClassifi::getSort);
			List<SysDataClassifi> data = this.list();
			List<SysDataClassifiTreeVO> dictItems = data.stream().map(item -> {
				SysDataClassifiTreeVO treeVO = new SysDataClassifiTreeVO();
				BeanUtils.copyProperties(item, treeVO);
				return treeVO;
			}).collect(Collectors.toList());
			return dictItems.stream().filter(item -> Objects.equals(0L, item.getParentId())).peek(
					tmp -> tmp.setChildrens(getChildrens(tmp, dictItems))
			).collect(Collectors.toList());
		}
		LambdaQueryWrapper<SysDataClassifi> wrapper = new LambdaQueryWrapper<>();
		wrapper.eq(SysDataClassifi::getParentId, parentId);
		wrapper.orderByAsc(SysDataClassifi::getSort);
		List<SysDataClassifi> list = this.list(wrapper);


		return list.stream().map(item -> {
			SysDataClassifiTreeVO treeVO = new SysDataClassifiTreeVO();
			BeanUtils.copyProperties(item, treeVO);
			return treeVO;
		}).collect(Collectors.toList());
	}

	private static List<SysDataClassifiTreeVO> getChildrens(SysDataClassifiTreeVO vo, List<SysDataClassifiTreeVO> data) {
		return data.stream().filter(item -> item.getParentId().equals(vo.getId())).peek(tmp -> tmp.setChildrens(getChildrens(tmp, data))).collect(Collectors.toList());
	}
}
