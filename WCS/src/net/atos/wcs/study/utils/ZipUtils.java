package net.atos.wcs.study.utils;

import net.lingala.zip4j.core.ZipFile;
import net.lingala.zip4j.exception.ZipException;
import net.lingala.zip4j.model.ZipParameters;
import net.lingala.zip4j.util.Zip4jConstants;

import java.io.File;
import java.io.IOException;
import java.nio.charset.Charset;

/**
 * 压缩工具类
 * 支持将目录下的所有文件压缩为zip文件，并支持添加注释信息
 */
public class ZipUtils {

    /**
     * 压缩指定目录下的所有文件到zip文件
     *
     * @param sourceDir 源目录路径
     * @param zipFilePath 目标zip文件路径
     * @param comment 压缩注释信息
     * @throws IOException IO异常
     */
    public static void zipDirectory(String sourceDir, String zipFilePath, String comment) throws IOException {
        try {
            // 创建ZipFile对象
            ZipFile zipFile = new ZipFile(zipFilePath);

            // 设置参数
            ZipParameters parameters = new ZipParameters();
            parameters.setCompressionMethod(Zip4jConstants.COMP_DEFLATE);
            parameters.setCompressionLevel(Zip4jConstants.DEFLATE_LEVEL_NORMAL);
            // 设置编码为GBK以支持中文
            zipFile.setFileNameCharset("GBK");

            File srcDir = new File(sourceDir);
            if (!srcDir.exists()) {
                throw new IOException("源目录不存在: " + sourceDir);
            }

            File[] files = srcDir.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (file.isFile()) {
                        // 添加文件到Zip
                        zipFile.addFile(file, parameters);
                    }
                }
            }

            // 设置注释（必须在文件创建后设置）
            if (comment != null && !comment.isEmpty()) {
                zipFile.setComment(new String(comment.getBytes(Charset.forName("GBK")),
                        "ISO8859-1"));
            }
        } catch (ZipException e) {
            throw new IOException("压缩文件时发生错误", e);
        }
    }

    /**
     * 压缩指定目录下的所有文件到zip文件无注释
     *
     * @param sourceDir 源目录路径
     * @param zipFilePath 目标zip文件路径
     * @throws IOException IO异常
     */
    public static void zipDirectory(String sourceDir, String zipFilePath) throws IOException {
        zipDirectory(sourceDir, zipFilePath, null);
    }
}