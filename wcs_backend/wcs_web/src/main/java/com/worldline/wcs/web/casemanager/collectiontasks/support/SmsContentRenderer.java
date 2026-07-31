package com.worldline.wcs.web.casemanager.collectiontasks.support;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.beans.BeanWrapper;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * 短信模板正文渲染器。
 * 精简移植旧 ContentManager.generateMultil：支持 [[field]] / [[field,start,end]] 与日期宏。
 * ((R)) 重复段本期不移植（现网人工短信模板未依赖）。
 */
@Component
public class SmsContentRenderer {

    private static final Pattern PLACEHOLDER_PATTERN = Pattern.compile("\\[{2}(.[^\\]{2}]*)\\]{2}");
    private static final Pattern LENGTH_PATTERN = Pattern.compile(",[0-9]{1,3},[0-9]{1,3}");

    private static final String MACRO_TODAY = "#today#";
    private static final String MACRO_YEAR = "#Year#";
    private static final String MACRO_MONTH = "#Month#";
    private static final String MACRO_DAY = "#Date#";
    private static final String MACRO_CH_TODAY = "#chToday#";

    /**
     * 渲染短信正文：先替换 [[...]]，再替换日期宏。
     *
     * @param template 模板原文
     * @param entity   通常为 CaseSumSms（或同名字段 Bean）
     * @param extras   额外占位，key 需含双方括号，如 [[bussinessDate]]
     */
    public String render(String template, Object entity, Map<String, String> extras) {
        if (!StringUtils.hasText(template)) {
            return "";
        }
        Map<String, String> data = extras == null ? Map.of() : extras;
        String withPlaceholders = replacePlaceholders(template, entity, data);
        return replaceDateMacros(withPlaceholders, LocalDate.now());
    }

    /**
     * 供业务日注入的 extras 工厂：对齐旧 [[bussinessDate]]（DATE_PATTERN_S ≈ yyyy年MM月dd日）。
     */
    public Map<String, String> businessDateExtras(String businessDateText) {
        Map<String, String> extras = new HashMap<>();
        extras.put("[[bussinessDate]]", businessDateText == null ? "" : businessDateText);
        return extras;
    }

    private String replacePlaceholders(String content, Object entity, Map<String, String> data) {
        Matcher matcher = PLACEHOLDER_PATTERN.matcher(content);
        StringBuffer buffer = new StringBuffer();
        BeanWrapper wrapper = entity == null ? null : new BeanWrapperImpl(entity);
        while (matcher.find()) {
            String replacementKey = matcher.group();
            String replacementValue;
            if (data.containsKey(replacementKey)) {
                replacementValue = formatStringValue(replacementKey, data.get(replacementKey));
            } else {
                String key = replacementKey.substring(2, replacementKey.length() - 2);
                String property = formatStringPrefix(key);
                Object raw = readProperty(wrapper, property);
                replacementValue = formatStringValue(replacementKey, raw);
            }
            matcher.appendReplacement(
                    buffer, Matcher.quoteReplacement(replacementValue == null ? " " : replacementValue));
        }
        matcher.appendTail(buffer);
        return buffer.toString();
    }

    private String replaceDateMacros(String content, LocalDate today) {
        if (content == null || content.indexOf('#') < 0) {
            return content;
        }
        String result = content;
        result = result.replace(MACRO_CH_TODAY, today.format(DateTimeFormatter.ofPattern("yyyy年MM月dd日")));
        result = result.replace(MACRO_TODAY, today.format(DateTimeFormatter.ISO_LOCAL_DATE));
        result = result.replace(MACRO_YEAR, today.format(DateTimeFormatter.ofPattern("yyyy")));
        result = result.replace(MACRO_MONTH, today.format(DateTimeFormatter.ofPattern("MM")));
        result = result.replace(MACRO_DAY, today.format(DateTimeFormatter.ofPattern("dd")));
        return result;
    }

    private Object readProperty(BeanWrapper wrapper, String property) {
        if (wrapper == null || !StringUtils.hasText(property) || !wrapper.isReadableProperty(property)) {
            return null;
        }
        try {
            return wrapper.getPropertyValue(property);
        } catch (Exception ignored) {
            return null;
        }
    }

    /** 对齐 ContentManager.formatStringValue：支持 [[field,start,end]] 截取（1-based）。 */
    private String formatStringValue(String key, Object objValue) {
        String objValueStr = objValue == null ? "" : String.valueOf(objValue);
        Matcher matcher = LENGTH_PATTERN.matcher(key);
        if (!matcher.find()) {
            return objValueStr;
        }
        String[] parts = matcher.group().split(",");
        if (parts.length < 3) {
            return objValueStr;
        }
        int startInt = Integer.parseInt(parts[1]);
        int endInt = Integer.parseInt(parts[2]);
        int len = objValueStr.length();
        if (startInt > endInt || startInt > len) {
            return "";
        }
        if (endInt > len) {
            endInt = len - 1;
        }
        if (startInt < 1) {
            startInt = 1;
        }
        if (startInt > endInt) {
            return "";
        }
        return objValueStr.substring(startInt - 1, endInt);
    }

    /** 去掉截取后缀，得到 Bean 属性名。 */
    private String formatStringPrefix(String key) {
        int endIndex = key.indexOf(',');
        if (endIndex == -1) {
            return key;
        }
        return key.substring(0, endIndex);
    }
}
