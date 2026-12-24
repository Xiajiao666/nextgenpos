package com.nextgenpos.posflow.web;

import com.nextgenpos.posflow.service.BizException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    /** 静态资源/路径不存在（如 /favicon.ico）返回 404，不走 500 兜底 */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<Dto.ApiError> handleNoResource(NoResourceFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new Dto.ApiError("NOT_FOUND", "资源不存在: " + ex.getResourcePath()));
    }

    @ExceptionHandler(BizException.class)
    public ResponseEntity<Dto.ApiError> handleBiz(BizException ex) {
        return ResponseEntity.badRequest()
                .body(new Dto.ApiError(ex.getCode(), ex.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Dto.ApiError> handleValid(MethodArgumentNotValidException ex) {
        String msg = ex.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(e -> e.getDefaultMessage())
                .orElse("参数校验失败");
        return ResponseEntity.badRequest().body(new Dto.ApiError("VALIDATION_ERROR", msg));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Dto.ApiError> handleOther(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new Dto.ApiError("INTERNAL_ERROR", ex.getMessage()));
    }
}
