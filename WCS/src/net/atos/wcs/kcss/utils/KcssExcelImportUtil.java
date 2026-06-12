package net.atos.wcs.kcss.utils;

import org.apache.poi.ss.usermodel.*;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Excel读取工具类
 * 支持JDK1.6，支持POI3.8，支持文件采用GBK编码
 * 提供读取Excel第一个工作表数据矩阵的接口
 * 
 * @author linjl
 * @date 2025/9/6
 */
public class KcssExcelImportUtil {
    
    /**
     * 读取Excel文件第一个工作表的数据矩阵
     * 
     * @param filePath Excel文件路径
     * @return 数据矩阵，List<List<String>>格式
     * @throws Exception
     */
    public static List<List<String>> readExcelFirstSheet(String filePath) throws Exception {
        InputStream inputStream = null;
        Workbook workbook = null;
        isExcel(filePath);
        try {
            inputStream = new FileInputStream(filePath);
            workbook = WorkbookFactory.create(inputStream);
            Sheet sheet = workbook.getSheetAt(0);
            return readSheetData(sheet);
        } finally {
            /*if (workbook != null) {
                try {
                  //  workbook.close();
                } catch (IOException e) {
                    // 忽略关闭异常
                }
            }*/
            if (inputStream != null) {
                try {
                    inputStream.close();
                } catch (IOException e) {
                    // 忽略关闭异常
                }
            }
        }
    }
    
    /**
     * 读取Excel文件第一个工作表的数据矩阵
     * 
     * @param inputStream Excel文件输入流
     * @return 数据矩阵，List<List<String>>格式
     * @throws Exception
     */
    public static List<List<String>> readExcelFirstSheet(InputStream inputStream) throws Exception {
        Workbook workbook = null;
        isExcel(inputStream);
        try {
            workbook = WorkbookFactory.create(inputStream);
            Sheet sheet = workbook.getSheetAt(0);
            return readSheetData(sheet);
        } finally {
            if (workbook != null) {
               /* try {
                    workbook.close();
                } catch (IOException e) {
                    // 忽略关闭异常
                }*/
            }
        }
    }
    
    /**
     * 读取工作表数据
     * 
     * @param sheet 工作表
     * @return 数据矩阵
     */
    private static List<List<String>> readSheetData(Sheet sheet) {
        List<List<String>> dataList = new ArrayList<List<String>>();
        
        int rowCount = sheet.getLastRowNum() + 1;
        for (int i = 0; i < rowCount; i++) {
            Row row = sheet.getRow(i);
            List<String> rowData = new ArrayList<String>();
            
            if (row != null) {
                // 获取当前行的最大列数
                int cellCount = row.getLastCellNum();
                if (cellCount < 0) {
                    cellCount = 0;
                }
                
                for (int j = 0; j < cellCount; j++) {
                    Cell cell = row.getCell(j);
                    String cellValue = getCellValue(cell);
                    if(cellValue != null) {
                        cellValue = cellValue.trim();
                    }
                    rowData.add(cellValue);
                }
            }
            
            dataList.add(rowData);
        }
        
        return dataList;
    }
    
    /**
     * 获取单元格的值
     * 
     * @param cell 单元格
     * @return 单元格值字符串
     */
    private static String getCellValue(Cell cell) {
        if (cell == null) {
            return "";
        }
        
        switch (cell.getCellType()) {
            case Cell.CELL_TYPE_STRING:
                return cell.getStringCellValue();
            case Cell.CELL_TYPE_NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    // 处理日期格式
                    Date date = cell.getDateCellValue();
                    if(date != null) {
                        DateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                        return df.format(date);
                    }
                    return "";
                } else {
                    // 处理数字格式
                    double numericValue = cell.getNumericCellValue();
                    // 判断是否为整数
                    if (numericValue == Math.floor(numericValue)) {
                        return String.valueOf((long) numericValue);
                    } else {
                        return String.valueOf(numericValue);
                    }
                }
            case Cell.CELL_TYPE_BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case Cell.CELL_TYPE_FORMULA:
                try {
                    return cell.getStringCellValue();
                } catch (Exception e) {
                    try {
                        return String.valueOf(cell.getNumericCellValue());
                    } catch (Exception ex) {
                        return cell.toString();
                    }
                }
            default:
                return "";
        }
    }

    //检查文件是否是xls或者xlsx，不通过后缀判断
    public static void isExcel(String filePath) throws Exception {
        try (InputStream inputStream = new FileInputStream(filePath)){
            WorkbookFactory.create(inputStream);
        } catch (Exception e) {
            throw new Exception("文件不是Excel文件", e);
        }
    }

    public static void isExcel(File file) throws Exception {
        try (InputStream inputStream = new FileInputStream(file)){
            WorkbookFactory.create(inputStream);
        } catch (Exception e) {
            throw new Exception("文件类型必须是xls或xlsx", e);
        }
    }

    public static void isExcel(InputStream is) throws Exception {
        try {
            WorkbookFactory.create(is);
        } catch (Exception e) {
            throw new Exception("文件类型必须是xls或xlsx", e);
        }
    }
}