package com.worldline.wcs.web.casemanager.collectiontasks.support;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableCell;
import org.apache.poi.xwpf.usermodel.XWPFTableRow;
import org.springframework.stereotype.Component;

/**
 * Word(.docx) 占位符替换。
 * 对齐旧 Word2007Utils.replaceTemplatePlaceHolders：将 key 包成 &lt;key&gt; 后替换。
 * 实现上先拼整段文本再写回，以覆盖占位符被拆到多个 run 的情况。
 */
@Component
public class WordPlaceholderReplacer {

    /**
     * 用 placeHolderMap 替换模板中的 &lt;key&gt;，写出到 destFile。
     */
    public void replace(Path templateFile, Map<String, Object> placeHolderMap, Path destFile)
            throws IOException {
        try (InputStream in = Files.newInputStream(templateFile)) {
            replace(in, placeHolderMap, destFile);
        }
    }

    /**
     * 从输入流读取模板（可用于 classpath 资源），替换后写出。
     */
    public void replace(InputStream templateStream, Map<String, Object> placeHolderMap, Path destFile)
            throws IOException {
        Map<String, String> wrapped = new HashMap<>();
        if (placeHolderMap != null) {
            for (Map.Entry<String, Object> entry : placeHolderMap.entrySet()) {
                String key = entry.getKey();
                if (key == null) {
                    continue;
                }
                wrapped.put("<" + key + ">", entry.getValue() == null ? "" : String.valueOf(entry.getValue()));
            }
        }
        Files.createDirectories(destFile.getParent());
        try (XWPFDocument document = new XWPFDocument(templateStream);
                OutputStream out = Files.newOutputStream(destFile)) {
            handleTables(wrapped, document.getTables());
            handleParagraphs(wrapped, document.getParagraphs());
            document.write(out);
        }
    }

    private void handleTables(Map<String, String> placeHolderMap, List<XWPFTable> tables) {
        for (XWPFTable table : tables) {
            for (XWPFTableRow row : table.getRows()) {
                for (XWPFTableCell cell : row.getTableCells()) {
                    handleParagraphs(placeHolderMap, cell.getParagraphs());
                }
            }
        }
    }

    private void handleParagraphs(Map<String, String> placeHolderMap, List<XWPFParagraph> paragraphs) {
        for (XWPFParagraph paragraph : paragraphs) {
            String text = paragraph.getText();
            if (text == null || text.isEmpty()) {
                continue;
            }
            String replaced = text;
            boolean changed = false;
            for (Map.Entry<String, String> entry : placeHolderMap.entrySet()) {
                if (replaced.contains(entry.getKey())) {
                    replaced = replaced.replace(entry.getKey(), entry.getValue());
                    changed = true;
                }
            }
            if (!changed) {
                continue;
            }
            // 清空原 run，保留首 run 样式后写入整段替换结果
            List<XWPFRun> runs = paragraph.getRuns();
            if (runs == null || runs.isEmpty()) {
                paragraph.createRun().setText(replaced, 0);
                continue;
            }
            for (int i = runs.size() - 1; i > 0; i--) {
                paragraph.removeRun(i);
            }
            XWPFRun first = paragraph.getRuns().get(0);
            first.setText(replaced, 0);
        }
    }
}
