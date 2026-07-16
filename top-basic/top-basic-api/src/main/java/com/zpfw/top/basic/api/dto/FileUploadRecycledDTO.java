package com.zpfw.top.basic.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @author vaintale
 * @date 2025/4/2
 */
@Data
@Schema(description = "回收站删除DTO")
public class FileUploadRecycledDTO implements Serializable {
    @Serial
    private static final long serialVersionUID = 421490970175628325L;

    @Schema(description = "删除类型，1：清空回收站，删除指定数据时可不传")
    private String type;
    @Schema(description = "传uploadFileIds")
    private List<Long> ids;

    @Schema(description = "数据来源，传1为信号文件，其余默认为设备")
    private String dataType;
}
