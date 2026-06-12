package net.atos.wcs.study.utils;


import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.regex.Pattern;

/**
 * 职责：文件漏洞扫描处理
 */
public class FileButFixUtil {

    /** JSP 片段检测：仅当 {@code <%} 与 {@code %>} 之间（不含两端）不超过该字符数时视为命中 */
    private static final int JSP_SCRIPTLET_MAX_INNER_CHARS = 350;

    private static final Pattern JSP_SCRIPTLET_PATTERN = Pattern.compile(
            "(?s)<%.{0," + JSP_SCRIPTLET_MAX_INNER_CHARS + "}%>"
    );

    /**
     * 检查文件内容是否包含危险关键字
     *
     * @param file           待检查的文件
     * @param file
     * @throws IOException
     */
    public static void checkFileSecurity(File file){
         checkFileSecurity(file, null);
    }


    /**
     * 检查文件后缀名和内容是否包含危险关键字
     *
     * @param file           待检查的文件
     * @param allowedSuffixes 支持的后缀名数组（如 ["jpg", "png", "pdf"]）
     * @throws IllegalArgumentException 文件不存在、无效或后缀名不在允许范围内
     * @throws IOException              读取文件内容失败
     */
    public static void checkFileSecurity(File file, String[] allowedSuffixes){
        if (file == null || !file.exists() || !file.isFile()) {
            throw new IllegalArgumentException("文件不存在或无效");
        }

        if (allowedSuffixes != null && allowedSuffixes.length > 0) {
            // 1. 检查后缀名是否合理
            String fileName = file.getName();
            String suffix =  (FilenameUtils.getExtension(fileName)).toLowerCase();
            boolean suffixValid = false;
            for (String allowed : allowedSuffixes) {
                if (allowed != null && allowed.equalsIgnoreCase(suffix.trim())) {
                    suffixValid = true;
                    break;
                }
            }

            if (!suffixValid) {
                throw new IllegalArgumentException("只支持"+ Arrays.toString(allowedSuffixes)+"格式文件");
            }
        }


        String content = null;
        try {
            content = FileUtils.readFileToString(file);
        } catch (IOException e) {
        }

        if(content != null) {
            // 通过正则判断内容是否包含 <?php ?>
            if (content.matches("(?s).*<\\?php.*\\?>.*")) {
                throw new IllegalArgumentException("文件内容包含PHP代码标记");
            }

            // JSP：仅在 <% 与 %> 相距不超过 JSP_SCRIPTLET_MAX_INNER_CHARS 个中间字符时判定为脚本片段，降低二进制/大文件误报
            if (JSP_SCRIPTLET_PATTERN.matcher(content).find()) {
                throw new IllegalArgumentException("文件内容包含JSP代码标记");
            }

            // 通过正则判断内容是否包含 eval(.*?\)
            if (content.matches("(?s).*eval\\(.*\\).*")) {
                throw new IllegalArgumentException("文件内容包含eval函数");
            }
        }


    }

}
