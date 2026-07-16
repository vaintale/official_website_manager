package com.zpfw.top.basic.service;

import com.zpfw.top.admin.api.entity.SysDictItem;
import com.zpfw.top.admin.service.SysDictItemService;
import com.zpfw.top.common.core.constant.CacheConstants;
import jakarta.annotation.Resource;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DictCacheService {

	@Resource
	private SysDictItemService sysDictItemService;

	@Cacheable(value = CacheConstants.DICT_DETAILS_BASIC, key = "#dictType",
			unless = "#result == null || #result.isEmpty()")
	public Map<String, String> getDictByType(String dictType) {
		List<SysDictItem> sysDictItems = sysDictItemService.selectData(dictType);
		// 过滤 itemValue 为 null 的
		// key: itemValue
		// value: label
		// 如果有重复key，保留后面的值
		return sysDictItems.stream()
				.filter(item -> item.getItemValue() != null)  // 过滤 itemValue 为 null 的
				.collect(Collectors.toMap(
						SysDictItem::getItemValue,      // key: itemValue
						SysDictItem::getLabel,          // value: label
						(v1, v2) -> v2                  // 如果有重复key，保留后面的值
				));
	}
}
