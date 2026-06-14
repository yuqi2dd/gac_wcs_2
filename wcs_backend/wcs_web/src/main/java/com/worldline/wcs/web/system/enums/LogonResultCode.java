package com.worldline.wcs.web.system.enums;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public enum LogonResultCode {
    NORMAL_LOGOUT("10", "正常退出"),
    TIMEOUT_LOGOUT("20", "超时退出"),
    FORCED_LOGOUT("30", "被踢退出"),
    EMPTY_USERNAME_OR_PASSWORD("41", "用户名或密码为空"),
    INVALID_INPUT("42", "输入有误"),
    USER_NOT_FOUND("43", "不存在该用户名"),
    PASSWORD_LOCKED("44", "密码被锁定"),
    USER_DISABLED("45", "用户被停用"),
    LOGIN_OUTSIDE_WORK_TIME("46", "非工作时间限制登录"),
    PASSWORD_EXPIRED("47", "密码已过期"),
    PASSWORD_INCORRECT("48", "密码不正确"),
    UNKNOWN_ERROR("1001000", "未知错误，请联系系统管理员查询"),
    RETRY_LATER("1001001", "出错了，请稍后重试，如问题持续，请联系IT服务台"),
    DYNAMIC_TOKEN_INVALID("1001002", "您输入的动态令牌有误或已过期"),
    DYNAMIC_TOKEN_NOT_BOUND("1001003", "您的账号没有绑定动态令牌，请绑定后再重试"),
    DYNAMIC_TOKEN_REBIND("1001004", "校验失败，请重新绑定动态令牌"),
    ORIGIN_SECRET_MISSING("1001005", "OriginKey或OriginSecret不存在，请联系系统管理员配置"),
    ORIGIN_KEY_DISABLED("1001006", "OriginKey已被禁用，请联系系统管理员配置"),
    DYNAMIC_TOKEN_NOT_REQUIRED("1001007", "动态令牌无需发送令牌"),
    SMS_PROVIDER_NOT_FOUND("1001008", "没有找到指定的短信供应商或者供应商已被禁用"),
    SMS_SEND_FAILED("1001009", "短信发送失败"),
    SMS_CODE_INVALID("1001010", "短信验证码错误或已失效"),
    SMS_API_FAILED("1001011", "供应商短信接口调用出错"),
    SMS_API_NOT_FOUND("1001012", "没有找到指定的短信API接口"),
    SEND_VERIFY_CODE_FAILED("1001088", "发送验证码接口异常"),
    CHECK_VERIFY_CODE_FAILED("1001099", "验证验证码接口异常");

    private static final Map<String, LogonResultCode> CODE_INDEX = Arrays.stream(values())
            .collect(Collectors.toUnmodifiableMap(LogonResultCode::getCode, Function.identity()));

    private final String code;
    private final String label;

    LogonResultCode(String code, String label) {
        this.code = code;
        this.label = label;
    }

    public String getCode() {
        return code;
    }

    public String getLabel() {
        return label;
    }

    public static LogonResultCode fromCode(String code) {
        if (code == null || code.isBlank()) {
            return null;
        }
        return CODE_INDEX.get(code);
    }

    public static String resolveLabel(String code) {
        LogonResultCode resultCode = fromCode(code);
        return resultCode == null ? null : resultCode.getLabel();
    }
}
