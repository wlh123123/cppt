package cn.zhijiaoqiao.cppt.exception;

/**
 * 业务异常：
 * - 用于将“可预期的业务校验失败”以统一的 code/message 返回给前端
 * - 例如：作答次数超限、测评未开始/已结束等
 */
public class BusinessException extends RuntimeException {
  private final int code;

  public BusinessException(int code, String message) {
    super(message);
    this.code = code;
  }

  public int getCode() {
    return code;
  }
}

