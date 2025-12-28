package com.pocketj.interaction.exception;

import com.pocketj.interaction.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ArgumentException.class)
    public Result<String> handleArgumentException(ArgumentException ex) {
        log.info(ex.getMessage());
        return Result.error(ex.getMessage());
    }
    @ExceptionHandler(ContentNotFoundException.class)
    public Result<String> handleContentNotFoundException(ContentNotFoundException ex){
        log.info(ex.getMessage());
        return Result.error(ex.getMessage());
    }
    @ExceptionHandler(UserAlreadyExistsException.class)
    public Result<String> handleUserAlreadyExistsException(UserAlreadyExistsException ex) {
        log.info(ex.getMessage());
        return Result.error(ex.getMessage());
    }

    @ExceptionHandler(AccountNotFoundException.class)
    public Result<String> handleAccountNotFoundException(AccountNotFoundException ex) {
        log.info(ex.getMessage());
        return Result.error(ex.getMessage());
    }

    @ExceptionHandler(PasswordErrorException.class)
    public Result<String> handlePasswordErrorException(PasswordErrorException ex) {
        log.info(ex.getMessage());
        return Result.error(ex.getMessage());
    }

    @ExceptionHandler(AccountLockedException.class)
    public Result<String> handleAccountLockedException(AccountLockedException ex) {
        log.info(ex.getMessage());
        return Result.error(ex.getMessage());
    }

    @ExceptionHandler(RuntimeException.class)
    public Result<String> handleGenericException(Exception ex) {
        log.info("An unexpected error occurred: " + ex.getMessage());
        return Result.error("An unexpected error occurred: " + ex.getMessage());
    }
}
