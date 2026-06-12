package net.atos.wcs.study.utils;

import com.lowagie.text.Document;
import com.lowagie.text.Image;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfWriter;
import org.apache.poi.hslf.HSLFSlideShow;
import org.apache.poi.hslf.model.Slide;
import org.apache.poi.hslf.usermodel.SlideShow;
import org.apache.poi.xslf.usermodel.XMLSlideShow;
import org.apache.poi.xslf.usermodel.XSLFSlide;

import java.awt.*;
import java.io.*;

/**
 * PPT转PDF工具类
 * 支持PPT和PPTX格式转换为PDF
 */
public class PPTToPDFConverter {

    /**
     * 将PPT文件转换为PDF文件
     *
     * @param pptFilePath PPT文件路径
     * @param pdfFilePath PDF输出路径
     * @throws Exception 转换异常
     */
    public static void convert(String pptFilePath, String pdfFilePath) throws Exception {
        FileInputStream fis = null;
        FileOutputStream fos = null;

        try {
            fis = new FileInputStream(pptFilePath);
            fos = new FileOutputStream(pdfFilePath);

            convertPPTToPDF(fis, fos);
        } finally {
            if (fis != null) {
                try {
                    fis.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }

            if (fos != null) {
                try {
                    fos.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    /**
     * PPT文件转换为PDF文件
     *
     * @param pptFile PPT文件
     * @param pdfFile PDF文件
     * @throws Exception 转换异常
     */
    public static void convert(File pptFile, File pdfFile) throws Exception {
        FileInputStream fis = null;
        FileOutputStream fos = null;

        try {
            fis = new FileInputStream(pptFile);
            fos = new FileOutputStream(pdfFile);

            convertPPTToPDF(fis, fos);
        } finally {
            if (fis != null) {
                try {
                    fis.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }

            if (fos != null) {
                try {
                    fos.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    /**
     * 将PPT输入流转换为PDF输出流
     *
     * @param pptInputStream PPT输入流
     * @param pdfOutputStream PDF输出流
     * @throws Exception 转换异常
     */
    public static void convertPPTToPDF(InputStream pptInputStream, OutputStream pdfOutputStream) throws Exception {
        // 读取PPT文件并转换为PDF
        SlideShow slideShow = null;
        XMLSlideShow xmlSlideShow = null;
        Document pdfDocument = null;
        PdfWriter pdfWriter = null;

        try {
            // 读取数据并判断是PPT还是PPTX格式
            byte[] pptData = inputStreamToByteArray(pptInputStream);
            ByteArrayInputStream bais = new ByteArrayInputStream(pptData);

            if (isPPTX(pptData)) {
                // 处理PPTX文件
                xmlSlideShow = new XMLSlideShow(bais);
            } else {
                // 处理PPT文件
                // POI 3.8兼容的方式
                slideShow = new SlideShow(new HSLFSlideShow(bais));
            }

            // 获取幻灯片尺寸
            Dimension pageSize;
            if (xmlSlideShow != null) {
                pageSize = xmlSlideShow.getPageSize();
            } else {
                pageSize = slideShow.getPageSize();
            }

            // 创建PDF文档
            pdfDocument = new Document(new Rectangle(pageSize.width, pageSize.height));
            pdfWriter = PdfWriter.getInstance(pdfDocument, pdfOutputStream);
            pdfDocument.open();

            // 获取所有幻灯片
            // POI 3.8兼容的方式
            Slide[] slides = null;
            XSLFSlide[] xslfSlides = null;
            int slideCount = 0;

            if (xmlSlideShow != null) {
                xslfSlides = xmlSlideShow.getSlides();
                slideCount = xslfSlides == null ? 0 : xslfSlides.length;
            } else {
                slides = slideShow.getSlides();
                slideCount = slides.length;
            }

            // 遍历每张幻灯片，转换为图片并添加到PDF中
            for (int i = 0; i < slideCount; i++) {
                // 创建BufferedImage用于绘制幻灯片
                java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(
                        pageSize.width, pageSize.height, java.awt.image.BufferedImage.TYPE_INT_RGB);
                Graphics2D graphics = img.createGraphics();

                // 设置渲染提示
                graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                graphics.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);

                // 设置背景色
                graphics.setPaint(Color.WHITE);
                graphics.fill(new java.awt.Rectangle(0, 0, pageSize.width, pageSize.height));

                // 绘制幻灯片内容
                if (xmlSlideShow != null) {
                    XSLFSlide slide = xslfSlides[i];
                    slide.draw(graphics);
                } else {
                    Slide slide = slides[i];
                    slide.draw(graphics);
                }

                // 将图片转换为PDF
                ByteArrayOutputStream imgBytes = new ByteArrayOutputStream();
                try {
                    javax.imageio.ImageIO.write(img, "png", imgBytes);
                } catch (IOException e) {
                    e.printStackTrace();
                }
                Image image = Image.getInstance(imgBytes.toByteArray());
                image.scaleToFit(pageSize.width, pageSize.height);
                image.setAbsolutePosition(0, 0);

                // 添加到PDF
                if (i > 0) {
                    pdfDocument.newPage();
                }
                pdfDocument.add(image);

                graphics.dispose();
            }
        } catch (Exception e) {
            throw e;
        } finally {
            if (pdfDocument != null && pdfDocument.isOpen()) {
                pdfDocument.close();
            }
        }
    }

    /**
     * 将PPT文件转换为PDF文件(兼容旧版本PPT格式)
     *
     * @param pptFilePath PPT文件路径
     * @param pdfFilePath PDF输出路径
     * @throws Exception 转换异常
     */
    public static void convertPPTToPDF(String pptFilePath, String pdfFilePath) throws Exception {
        FileInputStream fis = null;
        FileOutputStream fos = null;

        try {
            fis = new FileInputStream(pptFilePath);
            fos = new FileOutputStream(pdfFilePath);

            convertPPTToPDF(fis, fos);
        } finally {
            if (fis != null) {
                try {
                    fis.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }

            if (fos != null) {
                try {
                    fos.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    /**
     * 判断是否为PPTX文件
     *
     * @param data 文件数据
     * @return true表示是PPTX文件，false表示是PPT文件
     */
    private static boolean isPPTX(byte[] data) {
        return data.length > 4 &&
                data[0] == 0x50 &&
                data[1] == 0x4B &&
                data[2] == 0x03 &&
                data[3] == 0x04;
    }

    /**
     * 将输入流转换为字节数组
     *
     * @param inputStream 输入流
     * @return 字节数组
     * @throws IOException IO异常
     */
    private static byte[] inputStreamToByteArray(InputStream inputStream) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        int nRead;
        byte[] data = new byte[1024];
        while ((nRead = inputStream.read(data, 0, data.length)) != -1) {
            buffer.write(data, 0, nRead);
        }
        return buffer.toByteArray();
    }

  /*  public static void main(String[] args) throws Exception {
        try {
            PPTToPDFConverter.convert("E:\\360MoveData\\Users\\linjl\\Desktop\\hehe.pptx","E:\\360MoveData\\Users\\linjl\\Desktop\\hehe.pdf");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }*/
}