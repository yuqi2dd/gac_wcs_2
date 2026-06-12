package net.atos.wcs.study.utils;

import com.documents4j.api.DocumentType;
import com.documents4j.api.IConverter;
import com.documents4j.job.LocalConverter;
import org.apache.commons.io.FileUtils;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * 功能：把study模块 支持的文件类型转成pdf
 * @author linjl
 * @date 2025/8/10
 */
public class FileTransferToPdfUtil {


    public static void pptToPdf(File sourceFile,File destFile) throws Exception  {
      /*  FileInputStream fis = new FileInputStream(sourceFile);
        XMLSlideShow ppt = new XMLSlideShow(fis);
        fis.close();

        Document document = new Document();
        PdfWriter writer = PdfWriter.getInstance(document, new FileOutputStream(destFile));
        document.open();

        for (XSLFSlide slide : ppt.getSlides()) {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            slide.draw(baos);
            Image image = Image.getInstance(baos.toByteArray());
            image.setAbsolutePosition(0, 0); // Adjust position as needed
            document.add(image);
            document.newPage(); // Add a new page for each slide
        }

        document.close();
        writer.close();*/
    }


    /**
     * 在转换前设置Excel自适应列宽
     * @param excelFilePath Excel文件路径
     */
    private static void setAutoColumnWidth(String excelFilePath) throws Exception {
        FileInputStream fis = null;
        FileOutputStream fos = null;
        Workbook workbook = null;
        try {
            fis = new FileInputStream(excelFilePath);
            workbook = new XSSFWorkbook(fis); // 对于.xlsx文件
            // 如果是.xls文件，使用: workbook = new HSSFWorkbook(fis);

            // 遍历所有工作表
            for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
                Sheet sheet = workbook.getSheetAt(i);

                // 获取有数据的最大列数
                int lastRowNum = sheet.getLastRowNum();
                if (lastRowNum > 0) {
                    Row firstRow = sheet.getRow(0);
                    if (firstRow != null) {
                        int lastCellNum = firstRow.getLastCellNum();

                        // 自动调整列宽
                        for (int j = 0; j < lastCellNum; j++) {
                            sheet.autoSizeColumn(j);
                        }
                    }
                }
            }

            // 保存修改后的文件
            fos = new FileOutputStream(excelFilePath);
            workbook.write(fos);

        } finally {
            if (fis != null) {
                try {
                    fis.close();
                } catch (Exception e) {
                    // 忽略
                }
            }
            if (fos != null) {
                try {
                    fos.close();
                } catch (Exception e) {
                    // 忽略
                }
            }
        }
    }

    public static void toPdf(String fileType,File sourceFile,File destFile) throws Exception  {
        DocumentType sourceType = null;
        if(fileType.equals("docx")) {
            sourceType = DocumentType.DOCX;
        }else if(fileType.equals("doc")) {
            sourceType = DocumentType.DOC;
        }else if(fileType.equals("txt")) {
            sourceType = DocumentType.TEXT;
        }else if(fileType.equals("xls") || fileType.equals("xlsx")) {
            sourceType = DocumentType.MS_EXCEL;
           /* // 创建转换器实例
            ExcelToPDFConverter converter = new ExcelToPDFConverter();
            // 执行转换
            converter.convert(sourceFile.getAbsolutePath(), destFile.getAbsolutePath());
            return;*/
           /* File autowidth = new File(sourceFile.getPath() + ".autowidth");
            FileUtils.copyFile(sourceFile,autowidth);
            sourceFile = autowidth;
            setAutoColumnWidth(sourceFile.getPath());*/
        }else if(fileType.equals("ppt") || fileType.equals("pptx") ) {
            PPTToPDFConverter.convert(sourceFile,destFile);
            return;
        }else if(fileType.equals("pdf") ) {
            FileUtils.copyFile(sourceFile,destFile);
            return;
        }else {
            throw new Exception("不支持的预览类型");
        }

        if(!destFile.exists()) {
            FileUtils.touch(destFile);
        }

        IConverter converter = LocalConverter.builder().baseFolder(null).workerPool(20, 25, 2, TimeUnit.SECONDS).processTimeout(5, TimeUnit.SECONDS).build();
        Future<Boolean> conversion = converter.convert(sourceFile).as(sourceType).to(destFile)
                .as(DocumentType.PDF).prioritizeWith(1000)
                //.prioritizeWith(1000) // optional
                .schedule();
        boolean isFalse = true;
        try {
            if (conversion.get() != false) {
                isFalse = false;
            }
        }catch(Exception e) {
            e.printStackTrace();
        }
        if (isFalse) {
            try {
                if(fileType.equals("xlsx")) {
                    Future<Boolean>  conversion1 = converter.convert(sourceFile).as(DocumentType.XLS).to(destFile)
                            .as(DocumentType.PDF).schedule();
                    if (conversion1.get() != false) {
                        isFalse = false;
                    }
                }else if(fileType.equals("xls")) {
                    Future<Boolean>  conversion1 = converter.convert(sourceFile).as(DocumentType.XLSX).to(destFile)
                            .as(DocumentType.PDF).schedule();
                    if (conversion1.get() != false) {
                        isFalse = false;
                    }
                }
            }catch(Exception e) {
                Future<Boolean>  conversion1 = converter.convert(sourceFile).as(DocumentType.MS_EXCEL).to(destFile)
                        .as(DocumentType.PDF).schedule();
                if (conversion1.get() != false) {
                    isFalse = false;
                }
            }

            if(isFalse) {
                throw new Exception("Office2PDF conversion failed");
            }


        }
        System.out.println("finished");
    }

    public static void main(String[] args) {
        try {
            File sourceFile = new File("E:\\test.xls");
            File destFile = new File("E:\\test.pdf");
            FileTransferToPdfUtil.toPdf("xlsx",sourceFile,destFile);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
