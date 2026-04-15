package cn.zhijiaoqiao.cppt.exception;

import cn.zhijiaoqiao.cppt.dto.ApiResponse;
import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.exception.NotRoleException;
import cn.dev33.satoken.exception.NotPermissionException;
import javax.validation.ConstraintViolationException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
  /**
   * 业务异常：用于把“可预期的业务错误”映射为前端可识别的 code/message。
   */
  @ExceptionHandler(BusinessException.class)
  public ApiResponse<Void> handleBusiness(BusinessException e) {
    return ApiResponse.error(e.getCode(), e.getMessage());
  }

  @ExceptionHandler(NotLoginException.class)
  public ApiResponse<Void> handleNotLogin(NotLoginException e) {
    return ApiResponse.error(40100, "未登录");
  }

  @ExceptionHandler({NotRoleException.class, NotPermissionException.class})
  public ApiResponse<Void> handleNoPerm(Exception e) {
    return ApiResponse.error(40300, "无权限");
  }

  @ExceptionHandler({
      MethodArgumentNotValidException.class,
      BindException.class,
      ConstraintViolationException.class
  })
  public ApiResponse<Void> handleValidation(Exception e) {
    return ApiResponse.error(40001, e.getMessage());
  }

  @ExceptionHandler(HttpMessageNotReadableException.class)
  public ApiResponse<Void> handleBadBody(HttpMessageNotReadableException e) {
    return ApiResponse.error(40002, e.getMessage());
  }

  @ExceptionHandler(MethodArgumentTypeMismatchException.class)
  public ApiResponse<Void> handleTypeMismatch(MethodArgumentTypeMismatchException e) {
    return ApiResponse.error(40003, e.getMessage());
  }

  @ExceptionHandler(Exception.class)
  public ApiResponse<Void> handleAny(Exception e) {
    return ApiResponse.error(50000, e.getMessage());
  }
}
