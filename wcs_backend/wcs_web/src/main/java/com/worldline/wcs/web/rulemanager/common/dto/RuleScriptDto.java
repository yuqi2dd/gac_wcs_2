package com.worldline.wcs.web.rulemanager.common.dto;

/** 规则脚本预览与校验结果。 */
public class RuleScriptDto {

    private String content;
    private String htmlContent;
    private String checkResult;

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getHtmlContent() {
        return htmlContent;
    }

    public void setHtmlContent(String htmlContent) {
        this.htmlContent = htmlContent;
    }

    public String getCheckResult() {
        return checkResult;
    }

    public void setCheckResult(String checkResult) {
        this.checkResult = checkResult;
    }
}
