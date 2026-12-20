package com.property_management.common.exception;

import com.property_management.common.result.ResultCode;
import lombok.Getter;

import java.io.Serial;

/**
 * 业务异常
 *
 * <p>V6.7 唯一性校验：{@code field} 指向冲突的表单字段（联合唯一取首列），
 * 由全局异常处理器透传到错误体 {@code data.field}，前端据此做字段级红字提示。
 *
 * <p>V9.17：唯一性冲突统一走 {@link #unique(String, String)} 工厂，
 * 400 取自 {@code ResultCode.PARAM_ERROR}，避免每个调用点各写各的魔法数字。
 */
@Getter
public class BusinessException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    private final int code;

    /**
     * 冲突字段名（可空）。仅唯一性校验等需要字段级定位的场景设置。
     */
    private final String field;

    public BusinessException(ResultCode resultCode) {
        super(resultCode.getMsg());
        this.code = resultCode.getCode();
        this.field = null;
    }

    public BusinessException(String message) {
        super(message);
        this.code = ResultCode.FAIL.getCode();
        this.field = null;
    }

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
        this.field = null;
    }

    /**
     * 带冲突字段的业务异常：唯一性查重专用，错误体会带上 {@code data.field}。
     */
    public BusinessException(int code, String message, String field) {
        super(message);
        this.code = code;
        this.field = field;
    }

    /**
     * V9.17 唯一性冲突专用工厂：固定 HTTP 400 / code=400，并携带冲突字段名。
     * 生成物 Controller 的前置查重与 DB 唯一键兜底都走这里，保证两条路径同一错误体。
     */
    public static BusinessException unique(String message, String field) {
        return new BusinessException(ResultCode.PARAM_ERROR.getCode(), message, field);
    }
}
