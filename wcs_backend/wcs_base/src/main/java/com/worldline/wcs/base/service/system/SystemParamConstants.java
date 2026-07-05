package com.worldline.wcs.base.service.system;

/**
 * 系统参数读取相关常量，对应旧 {@code ParamConstants} 中的最小集合。
 */
public final class SystemParamConstants {

    public static final String ORG_ALL = "ALL";
    public static final String TASK_TYPE_ALL = "ALL";
    public static final String ISVALID_YES = "Y";
    public static final String CBIS_ROLE = "CBIS_ROLE";
    /** 登录短信验证码开关，旧系统要求实时读库，不走缓存。 */
    public static final String VILDCODE_FLAG = "VILDCODE_FLAG";

    private SystemParamConstants() {
    }
}
