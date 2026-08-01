package com.worldline.wcs.web.support;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import org.springframework.util.StringUtils;

/**
 * 构造可含非 ASCII 文件名的 Content-Disposition。
 * Tomcat 拒绝 Latin-1 范围外字符出现在普通 filename= 头中，须使用 RFC 5987 的 filename*。
 */
public final class HttpContentDispositions {

    private HttpContentDispositions() {
    }

    /**
     * @param fileName 下载文件名（可含中文）
     * @return 形如 attachment; filename*=UTF-8''%E4%B8%AD.docx
     */
    public static String attachment(String fileName) {
        String safe = StringUtils.hasText(fileName) ? fileName.trim() : "download";
        String encoded = URLEncoder.encode(safe, StandardCharsets.UTF_8).replace("+", "%20");
        return "attachment; filename*=UTF-8''" + encoded;
    }
}
