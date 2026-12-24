package com.nextgenpos.posflow.service;

/**
 * 业务规则异常（库存不足、现金不足、超量退货等），由全局异常处理转为 400 JSON。
 */
public class BizException extends RuntimeException {

    private final String code;

    public BizException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
