package com.example.server.handle;

import com.example.common.exception.*;
import com.example.common.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import javax.security.auth.login.AccountNotFoundException;

/**
 * 全局异常处理器
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /**
     * 处理修改密码与原密码不符异常
     */
    @ExceptionHandler(PasswordEditErrorException.class)
    public Result<String> handlePasswordEditErrorException(PasswordEditErrorException e){
        log.info("密码与原密码不符:{}",e.getMessage());
        return Result.error(e.getMessage());
    }
    /**
     * 处理账号不存在异常
     */
    @ExceptionHandler(AccountNotFoundException.class)
    public Result<String> handleAccountNotFoundException(AccountNotFoundException e) {
        log.error("账号不存在：{}", e.getMessage());
        return Result.error(e.getMessage()); // 返回"账号不存在"
    }

    /**
     * 处理密码错误异常
     */
    @ExceptionHandler(PasswordErrorException.class)
    public Result<String> handlePasswordErrorException(PasswordErrorException e) {
        log.error("密码错误：{}", e.getMessage());
        return Result.error(e.getMessage()); // 返回"密码错误"
    }

    /**
     * 处理账号禁用异常
     */
    @ExceptionHandler(AccountLockedException.class)
    public Result<String> handleAccountLockedException(AccountLockedException e) {
        log.error("账号被禁用：{}", e.getMessage());
        return Result.error(e.getMessage()); // 返回"账号被禁用"
    }

    /**
     * 处理业务异常
     */
    @ExceptionHandler(BusinessException.class)
    public Result<String> handleBusinessException(BusinessException e) {
        log.error("业务异常：{}", e.getMessage());
        return Result.error(e.getMessage());
    }

    /**
     * 处理积分不足异常
     */
    @ExceptionHandler(InsufficientPointsException.class)
    public Result<String> handleInsufficientPointsException(InsufficientPointsException e) {
        log.error("积分不足：{}", e.getMessage());
        return Result.error("积分不足，无法兑换");
    }

    /**
     * 处理库存不足异常
     */
    @ExceptionHandler(StockInsufficientException.class)
    public Result<String> handleStockInsufficientException(StockInsufficientException e) {
        log.error("库存不足：{}", e.getMessage());
        return Result.error("商品库存不足");
    }

    /**
     * 处理其他异常
     */
    @ExceptionHandler(Exception.class)
    public Result<String> handleException(Exception e) {
        log.error("系统异常：", e);
        return Result.error("系统繁忙，请稍后重试");
    }
}