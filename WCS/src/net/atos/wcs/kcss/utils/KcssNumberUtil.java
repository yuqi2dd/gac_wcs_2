package net.atos.wcs.kcss.utils;

import java.math.BigDecimal;

/**
 *
 * 功能：数字工具类
 * @author linjl
 * @date 2025/9/10
 */
public class KcssNumberUtil {

        private static final String[] CHINESE_NUMBERS = {
                "零", "一", "二", "三", "四", "五", "六", "七", "八", "九"
        };

        private static final String[] CHINESE_UNITS = {
                "", "十", "百", "千"
        };

        private static final String[] CHINESE_BIG_UNITS = {
                "", "万", "亿"
        };

        /**
         * 将阿拉伯数字转换为中文数字
         * @param number 要转换的数字
         * @return 中文数字字符串
         */
        public static String convertToChinese(int number) {
            if (number == 0) {
                return "零";
            }

            if (number < 0) {
                return "负" + convertToChinese(-number);
            }

            return convertPositiveNumber(number);
        }

        private static String convertPositiveNumber(int number) {
            if (number < 10) {
                return CHINESE_NUMBERS[number];
            }

            if (number < 20) {
                return "十" + (number % 10 == 0 ? "" : CHINESE_NUMBERS[number % 10]);
            }

            StringBuilder result = new StringBuilder();
            String numStr = String.valueOf(number);
            int len = numStr.length();

            for (int i = 0; i < len; i++) {
                int digit = numStr.charAt(i) - '0';
                int unitPos = (len - i - 1) % 4;
                int bigUnitPos = (len - i - 1) / 4;

                if (digit != 0) {
                    result.append(CHINESE_NUMBERS[digit]);
                    if (unitPos != 0) {
                        result.append(CHINESE_UNITS[unitPos]);
                    }
                } else if (result.length() > 0 &&
                        result.charAt(result.length() - 1) != '零' &&
                        i < len - 1) {
                    result.append("零");
                }

                // 添加万、亿等大单位
                if (unitPos == 0 && bigUnitPos > 0) {
                    // 避免重复添加零
                    if (result.length() > 0 &&
                            result.charAt(result.length() - 1) != '零') {
                        result.append(CHINESE_BIG_UNITS[bigUnitPos]);
                    } else if (result.length() > 1) {
                        result.setLength(result.length() - 1); // 移除多余的零
                        result.append(CHINESE_BIG_UNITS[bigUnitPos]);
                    }
                }
            }

            // 处理特殊情况，如10, 20等
            String resultStr = result.toString();
            if (resultStr.startsWith("一十")) {
                resultStr = resultStr.substring(1);
            }

            return resultStr;
        }


    /**
     * 根据字符串返回BigDecimal，忽略报错
     * @param str
     * @return
     */
    public static BigDecimal getBigDecimal(String str) {
            try {
                return new BigDecimal(str);
            }catch(Exception e) {}
            return new BigDecimal(0);
        }

    /**
     * 根据字符串返回BigDecimal，忽略报错
     * @param d
     * @return
     */
    public static BigDecimal getBigDecimal(Double d) {
        try {
            return new BigDecimal(d);
        }catch(Exception e) {}
        return new BigDecimal(0);
    }
}
