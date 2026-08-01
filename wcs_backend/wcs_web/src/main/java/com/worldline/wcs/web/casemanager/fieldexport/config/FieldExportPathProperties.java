package com.worldline.wcs.web.casemanager.fieldexport.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 实地文书导出输出目录配置。
 * 对齐旧 Interface.properties 中 FieldExport 对应落盘目录语义。
 */
@ConfigurationProperties(prefix = "wcs.field-export")
public class FieldExportPathProperties {

    /** 生成实地文书 docx 根目录。 */
    private String outputPath = "./data/wcs_field_export";

    public String getOutputPath() {
        return outputPath;
    }

    public void setOutputPath(String outputPath) {
        this.outputPath = outputPath;
    }
}
