package com.worldline.wcs.base.enums;

import java.util.Arrays;
import java.util.List;

public enum DefaultContactPerson {

    UN("UN", "借款人"),
    CUST("CUST", "共同借款人"),
    CUSTREF("CUSTREF", "担保人"),
    CUSTGLO("CUSTGLO", "实际还款人");

    private final String code;
    private final String label;

    DefaultContactPerson(String code, String label) {
        this.code = code;
        this.label = label;
    }

    public String getCode() {
        return code;
    }

    public String getLabel() {
        return label;
    }

    public static DefaultContactPerson fromCode(String code) {
        if (code == null) {
            return null;
        }
        return Arrays.stream(values())
                .filter(item -> item.code.equalsIgnoreCase(code.trim()))
                .findFirst()
                .orElse(null);
    }

    public static String resolveLabel(String code) {
        DefaultContactPerson value = fromCode(code);
        return value == null ? code : value.label;
    }

    public static List<Option> toOptions() {
        return Arrays.stream(values())
                .map(item -> new Option(item.code, item.label))
                .toList();
    }

    public record Option(String value, String label) {
    }
}
