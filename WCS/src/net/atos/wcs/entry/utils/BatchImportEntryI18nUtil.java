package net.atos.wcs.entry.utils;

import workbench.utils.ResourceBundleUtil;

/**
 * 批量入账功能国际化工具类
 * @author System
 * @date 2025-01-18
 */
public class BatchImportEntryI18nUtil {

    /**
     * 获取国际化文本
     * @param key 国际化键
     * @return 国际化文本
     */
    public static String getString(String key) {
        return ResourceBundleUtil.getString(key);
    }

    /**
     * 获取字段名称
     * @param fieldName 字段名
     * @return 国际化字段名称
     */
    public static String getFieldName(String fieldName) {
        return getString("batchImportEntry.field." + fieldName);
    }

    /**
     * 获取状态值
     * @param statusType 状态类型 (writeoff/submit/entry)
     * @param statusValue 状态值 (Y/N/E)
     * @return 国际化状态值
     */
    public static String getStatusValue(String statusType, String statusValue) {
        return getString("batchImportEntry.status." + statusType + "." + statusValue);
    }

    /**
     * 获取错误信息
     * @param errorType 错误类型
     * @return 国际化错误信息
     */
    public static String getErrorMessage(String errorType) {
        return getString("batchImportEntry.error." + errorType);
    }

    /**
     * 获取成功信息
     * @param successType 成功类型
     * @return 国际化成功信息
     */
    public static String getSuccessMessage(String successType) {
        return getString("batchImportEntry.success." + successType);
    }

    /**
     * 获取统计信息
     * @param summaryType 统计类型
     * @return 国际化统计信息
     */
    public static String getSummaryMessage(String summaryType) {
        return getString("batchImportEntry.summary." + summaryType);
    }

    /**
     * 获取操作按钮文本
     * @param actionType 操作类型
     * @return 国际化操作按钮文本
     */
    public static String getActionText(String actionType) {
        return getString("batchImportEntry.action." + actionType);
    }

    /**
     * 获取提示信息
     * @param tipType 提示类型
     * @return 国际化提示信息
     */
    public static String getTipMessage(String tipType) {
        return getString("batchImportEntry.tip." + tipType);
    }

    /**
     * 获取页面标题
     * @param pageType 页面类型
     * @return 国际化页面标题
     */
    public static String getPageTitle(String pageType) {
        return getString("batchImportEntry.page." + pageType);
    }

    /**
     * 获取查询条件文本
     * @param queryType 查询类型
     * @return 国际化查询条件文本
     */
    public static String getQueryText(String queryType) {
        return getString("batchImportEntry.query." + queryType);
    }

    public static void main(String[] args) {
        String errorMsg = BatchImportEntryI18nUtil.getErrorMessage("contractNoEmpty");
        System.out.println(errorMsg);
    }
}