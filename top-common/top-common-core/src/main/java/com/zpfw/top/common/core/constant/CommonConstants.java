/*
 * Copyright (c) 2020 top4cloud Authors. All Rights Reserved.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.zpfw.top.common.core.constant;

import java.util.List;

/**
 * @author lengleng
 * @date 2019/2/1
 */
public interface CommonConstants {

    /**
     * 删除
     */
    String STATUS_DEL = "1";
    /**
     * 定时任务删除
     */
    String STATUS_DEL_TASK = "17";

    /**
     * 正常
     */
    String STATUS_NORMAL = "0";

    /**
     * 锁定
     */
    String STATUS_LOCK = "9";

    /**
     * 菜单树根节点
     */
    Long MENU_TREE_ROOT_ID = -1L;

    /**
     * 管理员id
     */
    Long ROLE_ID_ADMIN = 1L;

    /**
     * 菜单
     */
    String MENU = "0";

    /**
     * 编码
     */
    String UTF8 = "UTF-8";

    /**
     * JSON 资源
     */
    String CONTENT_TYPE = "application/json; charset=utf-8";

    /**
     * 前端工程名
     */
    String FRONT_END_PROJECT = "top-ui";

    /**
     * 后端工程名
     */
    String BACK_END_PROJECT = "top";

    /**
     * 成功标记
     */
    Integer SUCCESS = 0;

    /**
     * 失败标记
     */
    Integer FAIL = 1;

    /**
     * 当前页
     */
    String CURRENT = "current";

    /**
     * size
     */
    String SIZE = "size";

    /**
     * 请求开始时间
     */
    String REQUEST_START_TIME = "REQUEST-START-TIME";

    /**
     * FILE RENAME
     */
    String FILE_RENAME = "1";
    /**
     * FILE NO RENAME
     */
    String FILE_NO_RENAME = "0";

    /**
     * 建立Es索引失败
     */
    String ES_STATUS_FAIL = "2";
    /**
     * 建立Es索引成功
     */
    String ES_STATUS_SUCCESS = "1";
    /**
     * 建立ES索引 等待
     */
    String ES_STATUS_WAIT = "0";
    /**
     * 不支持建立缩略图索引
     */
    String THUMBANIL_STATUS_FAIL = "2";
    /**
     * 建立缩略图索引成功
     */
    String THUMBANIL_STATUS_SUCCESS = "1";
    /**
     * 建立缩略图索引 等待
     */
    String THUMBANIL_STATUS_WAIT = "0";

    /**
     * 文本类型
     */
    List<String> TEXT = List.of("txt", "doc", "docx", "pdf", "rtf", "odt", "html", "htm", "csv", "xml", "json");
    /**
     * 图片
     */
    List<String> PIC = List.of("jpg", "jpeg", "png", "gif", "bmp", "tiff", "tif", "svg", "webp", "ico");
    /**
     * 视频
     */
    List<String> VIDEO = List.of("mp4", "avi", "mkv", "mov", "wmv", "flv", "webm", "mpeg", "mpg");
    /**
     * 信号
     */
    List<String> SIGNAL = List.of("wav", "mp3", "flac", "aiff", "mid", "midi", "sgn", "mat", "csv");

    /**
     * 资料种类
     */
    List<String> FILE_TYPE_NAME = List.of("软件源代码", "设计文档", "硬件原理图", "固件", "系统镜像", "软件安装包");

    /**
     * 不支持的图片
     */
    String NOT_SUP = "/master/static/NOT_SUP.png";
    /**
     * 正在生成
     */
    String GENING = "/master/static/gening.png";
    /**
     * 预览
     */
    String VIEW = "/master/static/VIEW.svg";

    /**
     * 回收站数据来源-设备
     */
    String RECYCLED_0 = "0";
    /**
     * 回收站数据来源-信号
     */
    String RECYCLED_1 = "1";


    /**
     * file_redis_key
     */
    String FILE_REDIS_KEY = "file_redis_md5";
}
