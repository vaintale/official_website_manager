package com.zpfw.top.basic.api.vo;


import com.zpfw.top.basic.api.constant.FileHttpCodeEnum;
import lombok.Data;

@Data
public class BaseFileVo<T> {

    private Integer uploadCode;

    private String UploadMsg;

    private T data;

    public static <T> BaseFileVo<T> builder(FileHttpCodeEnum codeEnum, T data) {
        BaseFileVo<T> vo = new BaseFileVo<>();
        vo.setUploadCode(codeEnum.getCode());
        vo.setUploadMsg(codeEnum.getMsg());
        vo.setData(data);
        return vo;
    }
}
