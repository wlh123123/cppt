package com.airp.model.external.org;

import lombok.Data;

@Data
public class Result<T> {
    private Integer code;
    private T data;
    private String message;
}

