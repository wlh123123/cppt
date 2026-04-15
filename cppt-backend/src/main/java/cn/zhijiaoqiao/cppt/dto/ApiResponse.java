package cn.zhijiaoqiao.cppt.dto;

public class ApiResponse<T> {
  private int code;
  private String message;
  private T data;
  private String traceId;

  public static <T> ApiResponse<T> ok(T data) {
    ApiResponse<T> r = new ApiResponse<>();
    r.code = 0;
    r.message = "ok";
    r.data = data;
    r.traceId = "";
    return r;
  }

  public static <T> ApiResponse<T> error(int code, String message) {
    ApiResponse<T> r = new ApiResponse<>();
    r.code = code;
    r.message = message;
    r.data = null;
    r.traceId = "";
    return r;
  }

  public int getCode() {
    return code;
  }

  public void setCode(int code) {
    this.code = code;
  }

  public String getMessage() {
    return message;
  }

  public void setMessage(String message) {
    this.message = message;
  }

  public T getData() {
    return data;
  }

  public void setData(T data) {
    this.data = data;
  }

  public String getTraceId() {
    return traceId;
  }

  public void setTraceId(String traceId) {
    this.traceId = traceId;
  }
}

