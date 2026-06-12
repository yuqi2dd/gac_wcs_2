package net.atos.wcs.kcss.utils;

import org.apache.poi.xwpf.usermodel.*;
import org.apache.xmlbeans.XmlCursor;
import org.apache.xmlbeans.XmlObject;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTProofErr;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTR;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTRPr;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTText;

import java.io.*;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * Word模板工具类
 * 基于JDK1.6开发，支持GBK编码
 * 使用poi3.8框架实现
 * 
 * @author linjl
 * @date 2025/9/6
 */
public class KcssWordTemplateUtil {
    
    /**
     * 根据模板文件生成Word文件
     * 
     * @param templateFilePath 模板文件路径
     * @param dataMap 数据映射
     * @param outputFilePath 输出文件路径
     * @throws Exception
     */
    public static void generateWord(String templateFilePath, Map<String, Object> dataMap, String outputFilePath) 
            throws Exception {
        InputStream fis = null;
        FileOutputStream fos = null;
        try {
            fis =  KcssWordTemplateUtil.class.getClassLoader().getResourceAsStream(templateFilePath);
            XWPFDocument document = new XWPFDocument(fis);
            // 替换文档中的占位符
            generateRepeatedParagraphs(document,dataMap);
            replaceInParagraphs(document.getParagraphs(), dataMap);
            replaceInTables(document.getTables(), dataMap);
            
            fos = new FileOutputStream(outputFilePath);
            document.write(fos);
        } finally {
            if (fis != null) {
                try {
                    fis.close();
                } catch (IOException e) {
                    // 忽略关闭异常
                }
            }
            if (fos != null) {
                try {
                    fos.close();
                } catch (IOException e) {
                    // 忽略关闭异常
                }
            }
        }
    }
    
    /**
     * 替换段落中的占位符
     * 
     * @param paragraphs 段落列表
     * @param dataMap 数据映射
     */
    private static void replaceInParagraphs(List<XWPFParagraph> paragraphs, Map<String, Object> dataMap) {
        for (XWPFParagraph paragraph : paragraphs) {
            replaceInParagraph(paragraph, dataMap);
        }
    }

    /**
     * 替换段落中的占位符
     * 
     * @param paragraph 段落
     * @param dataMap 数据映射
     */
    private static void replaceInParagraph(XWPFParagraph paragraph, Map<String, Object> dataMap) {

        List<XWPFRun> runs = paragraph.getRuns();
        for (int i = 0; i < runs.size(); i++) {
            XWPFRun run = runs.get(i);
            String processedText = replaceTemplateVariables(run.getText(0), dataMap);
            run.setText(processedText,0); // 复制文本
        }

    }
    
    /**
     * 替换表格中的占位符
     * 
     * @param tables 表格列表
     * @param dataMap 数据映射
     */
    private static void replaceInTables(List<XWPFTable> tables, Map<String, Object> dataMap) {
        for (XWPFTable table : tables) {
            for (XWPFTableRow row : table.getRows()) {
                for (XWPFTableCell cell : row.getTableCells()) {
                    replaceInParagraphs(cell.getParagraphs(), dataMap);
                }
            }
        }
    }
    
    /**
     * 处理列表数据（重复段落）
     * 
     * @param document 文档
     * @param beanName 列表数据在模板中的变量名称
     * @param beanList 列表数据
     */
    private static void processListData(XWPFDocument document, String beanName, List<Map<String, Object>> beanList) {
        // 简单实现：此处可以根据实际需求进行更复杂的处理
        // 例如查找包含特定标记的段落并重复生成
        // 这里仅作为示例，实际实现可能需要更复杂的逻辑
    }


    private static void generateRepeatedParagraphs(XWPFDocument document,Map<String, Object> dataMap) {
        for(Map.Entry<String,Object> me : dataMap.entrySet()) {
            if(me.getValue() instanceof  List) {
                generateRepeatedParagraphs(document, me.getKey(), (List<Map<String, Object>>)me.getValue());
            }
        }
    }


    private static void  generateRepeatedParagraphs(XWPFDocument document, String key, List<Map<String, Object>> data) {
        try {
            // 查找模板标记
            List<XWPFParagraph> paragraphs = document.getParagraphs();
            int startIndex = -1;
            int endIndex = -1;

            // 定位循环开始和结束标记
            for (int i = 0; i < paragraphs.size(); i++) {
                String text = paragraphs.get(i).getText();
                if (text != null) {
                    if (text.contains("<"+key+"开始>")) {
                        startIndex = i;
                    } else if (text.contains("<"+key+"结束>")) {
                        endIndex = i;
                        break;
                    }
                }
            }

            System.out.println("start" + startIndex);
            System.out.println("end" + endIndex);

            if (startIndex != -1 && endIndex != -1 && endIndex > startIndex) {
                // 提取模板段落
                List<XWPFParagraph> templateParagraphs = new ArrayList<XWPFParagraph>();
                for (int i = startIndex + 1; i < endIndex; i++) {
                    templateParagraphs.add(paragraphs.get(i));
                }

                // 根据数据循环插入段落
                int startIndexxx = endIndex + 1;
                for (Map<String, Object> item : data) {
                    System.err.println(data);
                    startIndexxx = insertTemplateParagraphs(document, templateParagraphs, item, startIndexxx);
                }

                // 删除原有的模板段落和标记
                for (int i = endIndex; i >= startIndex; i--) {
                    document.removeBodyElement(i);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static int insertTemplateParagraphs(XWPFDocument document,
                                          List<XWPFParagraph> templateParagraphs,
                                          Map<String, Object> data,
                                          int insertPosition) {
        for (XWPFParagraph templateParagraph : templateParagraphs) {

            XWPFParagraph newParagraph = document.insertNewParagraph(
                    document.getDocument().getBody().getPArray(insertPosition).newCursor());
            copyParagraphStyle(templateParagraph, newParagraph);
            insertPosition++;
            for (XWPFRun srcRun : templateParagraph.getRuns()) {
                XWPFRun newRun = newParagraph.createRun();
                copyRunStyle(srcRun,newRun);
                String processedText = replaceTemplateVariables(srcRun.getText(0), data);
                newRun.setText(processedText); // 复制文本
            }

           /* // 复制并替换段落内容
            String text = templateParagraph.getText();
            if (text != null) {
                // 替换占位符
                String processedText = replaceTemplateVariables(text, data);
                XWPFRun newRun = newParagraph.createRun();
                //copyRunStyle(templateRun, newRun);
               *//* if (!templateParagraph.getRuns().isEmpty()) {
                    copyRunStyle(templateParagraph.getRuns().get(0),newRun);
                }*//*
                newRun.setText(processedText);
            }
*/



            //System.err.println(data);
            // 复制段落样式
           //

            // 处理段落中的文本内容
            /*for (XWPFRun templateRun : templateParagraph.getRuns()) {
                XWPFRun newRun = newParagraph.createRun();
               // copyRunStyle(templateRun, newRun);

                String text = templateRun.getText(0);
                if (text != null) {
                    // 替换模板变量
                    String processedText = replaceTemplateVariables(text, data);
                    newRun.setText(processedText, 0);
                }
            }*/
        }
        return insertPosition;
    }

    private static  String replaceTemplateVariables(String text, Map<String, Object> data) {
        String result = text;
        for (Map.Entry<String, Object> entry : data.entrySet()) {
            result = result.replace("<" + entry.getKey() + ">", entry.getValue()==null ? "" : entry.getValue().toString());
        }
        return result;
    }

    private static void copyParagraphStyle(XWPFParagraph tmpP, XWPFParagraph cellP) {
        // 复制段落样式
        try {
           /* if (source.getCTP().getPPr() != null) {
                target.getCTP().setPPr((CTPPr) source.getCTP().getPPr().copy());
            }
            target.setAlignment(source.getAlignment());
            target.setIndentationFirstLine(source.getIndentationFirstLine());
            target.setIndentationLeft(source.getIndentationLeft());
            target.setIndentationRight(source.getIndentationRight());*/
            if(tmpP.getAlignment()!=null) cellP.setAlignment(tmpP.getAlignment());
            if(tmpP.getVerticalAlignment()!=null) cellP.setVerticalAlignment(tmpP.getVerticalAlignment());
            if(tmpP.getBorderBetween()!=null) cellP.setBorderBetween(tmpP.getBorderBetween());
            if(tmpP.getBorderBottom()!=null) cellP.setBorderBottom(tmpP.getBorderBottom());
            if(tmpP.getBorderLeft()!=null) cellP.setBorderLeft(tmpP.getBorderLeft());
            if(tmpP.getBorderRight()!=null) cellP.setBorderRight(tmpP.getBorderRight());
            if(tmpP.getBorderTop()!=null) cellP.setBorderTop(tmpP.getBorderTop());
            if(tmpP.getIndentationFirstLine()!=-1) cellP.setIndentationFirstLine(tmpP.getIndentationFirstLine());
            if(tmpP.getIndentationHanging() !=-1) cellP.setIndentationHanging(tmpP.getIndentationHanging());
            if(tmpP.getSpacingLineRule() !=null) cellP.setSpacingLineRule(tmpP.getSpacingLineRule());
            if(tmpP.isWordWrap()) cellP.setWordWrap(true);
            if(tmpP.isPageBreak()) cellP.setPageBreak(true);
        }catch(Exception e) {
            e.printStackTrace();
        }
    }

    private static void copyRunStyle(XWPFRun tmpR, XWPFRun cellR) {
        // 复制文本样式
        try {
           /* target.setFontFamily(source.getFontFamily());
            //target.setFontSize(source.getFontSize());
            target.setColor(source.getColor());
            target.setBold(source.isBold());
            target.setItalic(source.isItalic());
            target.setUnderline(source.getUnderline());*/


            if(tmpR.isBold()) cellR.setBold(true);
            if(tmpR.isItalic()) cellR.setItalic(true);
            if(tmpR.isStrike()) cellR.setStrike(true);
            if(tmpR.getUnderline()!=null)
                cellR.setUnderline(tmpR.getUnderline());
            if(tmpR.getColor()!=null){
                cellR.setColor(tmpR.getColor());
            }
            if(tmpR.getTextPosition()!=-1){
                cellR.setTextPosition(tmpR.getTextPosition());
            }
            if(tmpR.getFontSize()!=-1){
                cellR.setFontSize(tmpR.getFontSize());
            }
            if(tmpR.getFontFamily()!=null){
                cellR.setFontFamily(tmpR.getFontFamily());
            }
        }catch (Exception e) {
            e.printStackTrace();
        }

    }

    private static void handleParagraphs(Map<String, Object> placeHolderMap,
                                         List<XWPFParagraph> list) {
        Iterator paragraphs = list.iterator();
        while (paragraphs.hasNext()) {
            XWPFParagraph paragraph = (XWPFParagraph) paragraphs.next();
            for (Iterator iterator = placeHolderMap.entrySet().iterator(); iterator
                    .hasNext();) {
                Map.Entry<String, Object> key = (Map.Entry<String, Object>) iterator
                        .next();
                String text = "";
                while (paragraph.getParagraphText().indexOf(key.getKey()) != -1) {
                    PositionInParagraph positionInParagraph = new PositionInParagraph();
                    TextSegement textSegement = searchParagraphText(
                            paragraph, key.getKey(), positionInParagraph);
                    paragraph.getRuns();
                    String value="";
                    if(key.getValue()!=null) {
                        value=key.getValue().toString();
                    }
                    text = paragraph.getText(textSegement).replace(key.getKey(), value);
                    List<XWPFRun> paragraphRuns = paragraph.getRuns();
                    for (int i = textSegement.getEndRun(); i > textSegement
                            .getBeginRun(); i--) {
                        paragraph.removeRun(i);
                    }
                    XWPFRun paragraphRun = paragraphRuns.get(textSegement
                            .getBeginRun());
                    CTR ctr = paragraphRun.getCTR();
                    for (int i = ctr.sizeOfTArray() - 1; i >= 0; i--) {
                        ctr.removeT(i);
                    }
                    paragraphRun.setText(text);
                }
                // paragraph.createRun().setText("测试结束；");
            }
        }
    }

    private static TextSegement searchParagraphText(XWPFParagraph para,
                                                    String searched, PositionInParagraph startPos) {

        int startRun = startPos.getRun(), startText = startPos.getText(), startChar = startPos
                .getChar();
        int beginRunPos = 0, candCharPos = 0;
        boolean newList = false;
        for (int runPos = startRun; runPos < para.getCTP().getRArray().length; runPos++) {
            int beginTextPos = 0, beginCharPos = 0, textPos = 0, charPos = 0;
            CTR ctRun = para.getCTP().getRArray(runPos);
            XmlCursor c = ctRun.newCursor();
            c.selectPath("./*");
            while (c.toNextSelection()) {
                XmlObject o = c.getObject();
                if (o instanceof CTText) {
                    if (textPos >= startText) {
                        String candidate = ((CTText) o).getStringValue();
                        if (runPos == startRun)
                            charPos = startChar;
                        else
                            charPos = 0;
                        for (; charPos < candidate.length(); charPos++) {
                            if ((candidate.charAt(charPos) == searched
                                    .charAt(0)) && (candCharPos == 0)) {
                                beginTextPos = textPos;
                                beginCharPos = charPos;
                                beginRunPos = runPos;
                                newList = true;
                            }
                            if (candidate.charAt(charPos) == searched
                                    .charAt(candCharPos)) {
                                if (candCharPos + 1 < searched.length())
                                    candCharPos++;
                                else if (newList) {
                                    TextSegement segement = new TextSegement();
                                    segement.setBeginRun(beginRunPos);
                                    segement.setBeginText(beginTextPos);
                                    segement.setBeginChar(beginCharPos);
                                    segement.setEndRun(runPos);
                                    segement.setEndText(textPos);
                                    segement.setEndChar(charPos);
                                    return segement;
                                }
                            } else
                                candCharPos = 0;
                        }
                    }
                    textPos++;
                } else if (o instanceof CTProofErr) {
                    c.removeXml();
                } else if (o instanceof CTRPr)
                    ;
                    // do nothing
                else
                    candCharPos = 0;
            }
        }
        return null;

    }

}