package net.atos.wcs.kcss.utils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 日期解析工具类
 * 支持多种常见的时间格式字符串转换为Date对象
 *
 * @author lingma
 * @date 2025/9/6
 */
public class KcssDateParserUtil {

    // 支持的日期格式数组，按常见程度排序
    private static final String[] SUPPORTED_FORMATS = {
            "yyyy-MM-dd HH:mm:ss",
            "yyyy/MM/dd HH:mm:ss",
            "yyyy-MM-dd HH:mm",
            "yyyy/MM/dd HH:mm",
            "yyyy-MM-dd",
            "yyyy/MM/dd",
            "yyyy/M/d",
            "EEE MMM dd HH:mm:ss zzz yyyy",
            "yyyyMMdd",
            "yyyy年MM月dd日",
            "yyyy年MM月dd日 HH时mm分ss秒",
            "yyyy年MM月dd日 HH:mm:ss",
            "MM/dd/yyyy",
            "MM-dd-yyyy",
            "dd/MM/yyyy",
            "dd-MM-yyyy",
            "yyyy-MM-dd'T'HH:mm:ss",
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            "HH:mm:ss",
            "HH:mm",
            "MM/dd/yyyy HH:mm:ss",
            "MM-dd-yyyy HH:mm:ss",
            // Excel中常见的日期格式
            "M/d/yyyy",
            "M/d/yy",
            "MM/dd/yy",
            "MMM-dd-yyyy",
            "MMMM dd, yyyy",
            "MMM dd, yyyy",
            "dd-MMM-yyyy",
            "dd/MM/yyyy HH:mm",
            "M/d/yyyy HH:mm",
            "MM/dd/yyyy HH:mm",
            "d/M/yyyy",
            "dd-MM-yy",
            "dd/MM/yy",
            "yyyy.M.d",
            "yyyy.M.d H:mm",
            "yyyy.M.d H:mm:ss",
            "M.d.yyyy",
            "M.d.yyyy H:mm",
            "M.d.yyyy H:mm:ss",
            "H:mm",
            "H:mm:ss"
    };

    /**
     * 将时间字符串转换为Date对象
     *
     * @param dateStr 时间字符串
     * @return Date对象，如果无法解析则返回null
     */
    public static Date parseDate(String dateStr) {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            return null;
        }

        dateStr = dateStr.trim();

        // 遍历所有支持的格式进行尝试解析
        for (String format : SUPPORTED_FORMATS) {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat(format);
                sdf.setLenient(false); // 严格解析
                return sdf.parse(dateStr);
            } catch (ParseException e) {
                // 解析失败，继续尝试下一个格式
                continue;
            }
        }

        // 所有格式都无法解析
        return null;
    }

    /**
     * 将时间字符串转换为Date对象，支持自定义格式
     *
     * @param dateStr 时间字符串
     * @param format 指定的日期格式
     * @return Date对象
     * @throws ParseException 当无法解析时抛出异常
     */
    public static Date parseDate(String dateStr, String format) throws ParseException {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            throw new ParseException("日期字符串为空", 0);
        }

        SimpleDateFormat sdf = new SimpleDateFormat(format);
        sdf.setLenient(false);
        return sdf.parse(dateStr.trim());
    }

    /**
     * 将时间字符串转换为Date对象，支持多个自定义格式
     *
     * @param dateStr 时间字符串
     * @param formats 指定的日期格式数组
     * @return Date对象，如果无法解析则返回null
     */
    public static Date parseDate(String dateStr, String[] formats) {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            return null;
        }

        dateStr = dateStr.trim();

        for (String format : formats) {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat(format);
                sdf.setLenient(false);
                return sdf.parse(dateStr);
            } catch (ParseException e) {
                continue;
            }
        }

        return null;
    }
}