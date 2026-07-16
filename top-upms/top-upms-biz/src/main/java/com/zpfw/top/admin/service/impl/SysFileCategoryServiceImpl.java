package com.zpfw.top.admin.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zpfw.top.admin.api.entity.SysFileCategory;
import com.zpfw.top.admin.mapper.SysFileCategoryMapper;
import com.zpfw.top.admin.service.SysFileCategoryService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author vaintale
 * @date 2025/2/11
 */
@Slf4j
@Service
@AllArgsConstructor
public class SysFileCategoryServiceImpl extends ServiceImpl<SysFileCategoryMapper, SysFileCategory> implements SysFileCategoryService {
}
