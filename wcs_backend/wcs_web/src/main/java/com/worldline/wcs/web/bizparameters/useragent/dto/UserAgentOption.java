package com.worldline.wcs.web.bizparameters.useragent.dto;

/**
 * 下拉选项，value 为业务编码，label* 用于中英文展示。
 */
public record UserAgentOption(String value, String labelCn, String labelEn, String labelI18N) {
}
