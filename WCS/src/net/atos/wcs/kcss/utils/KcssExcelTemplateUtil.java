package net.atos.wcs.kcss.utils;

import net.sf.jxls.transformer.XLSTransformer;
import org.apache.poi.ss.usermodel.Workbook;

import java.io.*;
import java.util.List;
import java.util.Map;

/**
 * Excel模板工具类
 * 基于JDK1.6开发，支持GBK编码
 * 使用jxls框架实现
 * 
 * @author linjl
 * @date 2025/9/6
 */
public class KcssExcelTemplateUtil {
    
    /**
     * 根据模板文件生成Excel文件
     * 
     * @param templateFilePath 模板文件路径
     * @param dataMap 数据映射
     * @param outputFilePath 输出文件路径
     * @throws Exception
     */
    public static void generateExcel(String templateFilePath, Map<String, Object> dataMap, String outputFilePath) 
            throws Exception {
        XLSTransformer transformer = new XLSTransformer();
        // 修改为使用InputStream方式，兼容jxls1.0.3
        InputStream templateInputStream = KcssExcelTemplateUtil.class.getClassLoader().getResourceAsStream(templateFilePath);
        Workbook workbook = transformer.transformXLS(templateInputStream, dataMap);
        
        FileOutputStream fos = null;
        try {
            fos = new FileOutputStream(outputFilePath);
            workbook.write(fos);
        } finally {
            if (fos != null) {
                try {
                    fos.close();
                } catch (IOException e) {
                    // 忽略关闭异常
                }
            }
            // 关闭输入流
            if (templateInputStream != null) {
                try {
                    templateInputStream.close();
                } catch (IOException e) {
                    // 忽略关闭异常
                }
            }
        }
    }
    
    /**
     * 根据模板输入流生成Excel文件
     * 
     * @param templateInputStream 模板输入流
     * @param dataMap 数据映射
     * @param outputStream 输出流
     * @throws Exception
     */
    public static void generateExcel(InputStream templateInputStream, Map<String, Object> dataMap,
            OutputStream outputStream) throws Exception {
        XLSTransformer transformer = new XLSTransformer();
        Workbook workbook = transformer.transformXLS(templateInputStream, dataMap);
        workbook.write(outputStream);
    }
    
    /**
     * 根据模板文件和列表数据生成Excel文件
     * 
     * @param templateFilePath 模板文件路径
     * @param beanName 列表数据在模板中的变量名称
     * @param beanList 列表数据
     * @param dataMap 其他数据映射
     * @param outputFilePath 输出文件路径
     * @throws Exception
     */
    public static void generateExcelWithList(String templateFilePath, String beanName, List<?> beanList, 
            Map<String, Object> dataMap, String outputFilePath) throws Exception {
        XLSTransformer transformer = new XLSTransformer();
        
        // 将列表数据放入数据映射中
        dataMap.put(beanName, beanList);
        
        // 修改为使用InputStream方式，兼容jxls1.0.3
        InputStream templateInputStream = new FileInputStream(new File(templateFilePath));
        Workbook workbook = transformer.transformXLS(templateInputStream, dataMap);
        
        FileOutputStream fos = null;
        try {
            fos = new FileOutputStream(outputFilePath);
            workbook.write(fos);
        } finally {
            if (fos != null) {
                try {
                    fos.close();
                } catch (IOException e) {
                    // 忽略关闭异常
                }
            }
            // 关闭输入流
            if (templateInputStream != null) {
                try {
                    templateInputStream.close();
                } catch (IOException e) {
                    // 忽略关闭异常
                }
            }
        }
    }
    
    /**
     * 生成包含多个sheet的Excel文件
     * 
     * @param templateFilePath 模板文件路径
     * @param sheetNames sheet名称列表
     * @param dataMaps 每个sheet对应的数据映射列表
     * @param outputFilePath 输出文件路径
     * @throws Exception
     */
    
    /**
     * 根据类路径中的模板文件生成Excel文件
     * 
     * @param templateClasspath 模板文件类路径
     * @param dataMap 数据映射
     * @param outputFilePath 输出文件路径
     * @throws Exception
     */
    public static void generateExcelFromClasspath(String templateClasspath, Map<String, Object> dataMap,
            String outputFilePath) throws Exception {
        InputStream templateInputStream = KcssExcelTemplateUtil.class.getClassLoader().getResourceAsStream(templateClasspath);
        if (templateInputStream == null) {
            throw new FileNotFoundException("模板文件未找到: " + templateClasspath);
        }
        
        FileOutputStream fos = null;
        try {
            fos = new FileOutputStream(outputFilePath);
            generateExcel(templateInputStream, dataMap, fos);
        } finally {
            if (fos != null) {
                try {
                    fos.close();
                } catch (IOException e) {
                    // 忽略关闭异常
                }
            }
            if (templateInputStream != null) {
                try {
                    templateInputStream.close();
                } catch (IOException e) {
                    // 忽略关闭异常
                }
            }
        }
    }
    
    /**
     * 根据类路径中的模板文件和列表数据生成Excel文件
     * 
     * @param templateClasspath 模板文件类路径
     * @param beanName 列表数据在模板中的变量名称
     * @param beanList 列表数据
     * @param dataMap 其他数据映射
     * @param outputFilePath 输出文件路径
     * @throws Exception
     */
    public static void generateExcelWithListFromClasspath(String templateClasspath, String beanName, List<?> beanList,
            Map<String, Object> dataMap, String outputFilePath) throws Exception {
        // 将列表数据放入数据映射中
        dataMap.put(beanName, beanList);
        
        InputStream templateInputStream = KcssExcelTemplateUtil.class.getClassLoader().getResourceAsStream(templateClasspath);
        if (templateInputStream == null) {
            throw new FileNotFoundException("模板文件未找到: " + templateClasspath);
        }
        
        FileOutputStream fos = null;
        try {
            fos = new FileOutputStream(outputFilePath);
            generateExcel(templateInputStream, dataMap, fos);
        } finally {
            if (fos != null) {
                try {
                    fos.close();
                } catch (IOException e) {
                    // 忽略关闭异常
                }
            }
            if (templateInputStream != null) {
                try {
                    templateInputStream.close();
                } catch (IOException e) {
                    // 忽略关闭异常
                }
            }
        }
    }
}
