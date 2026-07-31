package com.worldline.wcs.web.casemanager.collectiontasks.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 信函输出目录配置。
 * 对齐旧 Interface.properties：LETTER_PATH。
 * 模板文件对齐旧 Web DocTemplateEntry 资源路径 /docTemplate/（classpath），无额外配置目录。
 */
@ConfigurationProperties(prefix = "wcs.letter")
public class LetterPathProperties {

    /** 生成信函 docx 根目录，等价 LETTER_PATH */
    private String outputPath = "./data/wcs_letter";

    public String getOutputPath() {
        return outputPath;
    }

    public void setOutputPath(String outputPath) {
        this.outputPath = outputPath;
    }
}
