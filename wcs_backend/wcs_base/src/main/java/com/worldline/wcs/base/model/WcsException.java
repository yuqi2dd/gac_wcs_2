package com.worldline.wcs.base.model;

public class WcsException extends RuntimeException {

    private final String code;

    public WcsException(String code, String message) {
        super(message);
        this.code = code;
    }

    public WcsException(String code, String message , Throwable cause) {
        super(message, cause);
        this.code = code;
    }


    public String getCode() {
        return code;
    }
}
