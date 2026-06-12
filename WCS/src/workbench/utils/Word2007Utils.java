package workbench.utils;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.apache.poi.xwpf.usermodel.Document;
import org.apache.poi.xwpf.usermodel.PositionInParagraph;
import org.apache.poi.xwpf.usermodel.TextSegement;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableCell;
import org.apache.poi.xwpf.usermodel.XWPFTableRow;
import org.apache.xmlbeans.XmlCursor;
import org.apache.xmlbeans.XmlObject;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTProofErr;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTR;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTRPr;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTText;

import workbench.exceptions.global.exceptions.Exceptions;

/**
 * Document ME!!!
 * @author WangTao 
 * @date 2011-12-30
 */
public abstract class Word2007Utils {

	public static void replaceTemplatePlaceHolders(File templateFile,
			Map<String, Object> placeHolderMap,File destFile) {
		FileInputStream inputStream =null;
		FileOutputStream outputStream= null;
		try {
			Map<String, Object> placeHolderMapNew = new HashMap<String, Object>();
			for(Iterator<String> it=placeHolderMap.keySet().iterator();it.hasNext();){
				String key = it.next();
				placeHolderMapNew.put("<" + key + ">", placeHolderMap.get(key));
			}
			
			inputStream = new FileInputStream(
					templateFile);
			XWPFDocument document = new XWPFDocument(inputStream);
			handleTables(placeHolderMapNew, document.getTables());
			handleParagraphs(placeHolderMapNew, document.getParagraphs());
			outputStream = new FileOutputStream(
					destFile);

			document.write(outputStream);
		} catch (Exception e) {
			System.out.println("searchAndReplace:" + e.getMessage());
			throw Exceptions.source(e);
		}finally{
			closeStream(inputStream,outputStream);
		}
	}
	private static void closeStream(InputStream inputStream,OutputStream outputStream){
		if(inputStream!=null){
			try {
				inputStream.close();
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
		if(outputStream!=null){
			try {
				outputStream.close();
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
	}
	//added by jayce 20120509
	public static void replaceTemplatePlaceHoldersWithPic(File templateFile,
			Map<String, Object> placeHolderMap,String barCodePlaceHolder,InputStream pictureData,File destFile) {
		FileInputStream inputStream = null;
		FileOutputStream outputStream =null;
		try {
			Map<String, Object> placeHolderMapNew = new HashMap<String, Object>();
			for(Iterator<String> it=placeHolderMap.keySet().iterator();it.hasNext();){
				String key = it.next();
				if(!key.equals(barCodePlaceHolder))
					placeHolderMapNew.put("<" + key + ">", placeHolderMap.get(key));
				else
					barCodePlaceHolder="<"+barCodePlaceHolder+">";
				
			}
			
			inputStream = new FileInputStream(
					templateFile);
			//XWPFDocument document = new XWPFDocument(inputStream);
			XWPFDocumentEX document = new XWPFDocumentEX(inputStream); 
			handleTables(placeHolderMapNew, document.getTables());
			handleParagraphs(placeHolderMapNew, document.getParagraphs());
			handleTableBarCodePicture(barCodePlaceHolder, document,  pictureData); 
			outputStream = new FileOutputStream(
					destFile);

			document.write(outputStream);
		} catch (Exception e) {
			System.out.println("searchAndReplace:" + e.getMessage());
			throw Exceptions.source(e);
		}finally{
			closeStream(inputStream,outputStream);
		}
	}
	public static void replaceTemplatePlaceHoldersPictures(File templateFile,
			String barCodePlaceHolder,InputStream pictureData,File destFile) {
		FileInputStream inputStream =null;
		FileOutputStream outputStream  = null;
		try {
			inputStream = new FileInputStream(
					templateFile);
			XWPFDocumentEX document = new XWPFDocumentEX(inputStream);
			handleTableBarCodePicture(barCodePlaceHolder,  document, pictureData);
			outputStream = new FileOutputStream(
					destFile);
			document.write(outputStream);
		} catch (Exception e) {
			System.out.println("searchAndReplace:" + e.getMessage());
			throw Exceptions.source(e);
		}finally{
			closeStream(inputStream,outputStream);
		}
	}

	private static void handleTables(Map<String, Object> placeHolderMap,
			List<XWPFTable> documentTables) {
		Iterator<XWPFTable> tables = documentTables.iterator();
		while (tables.hasNext()) {
			XWPFTable table = (XWPFTable) tables.next();
			for (Iterator iterator = table.getRows().iterator(); iterator.hasNext();) {
				XWPFTableRow row = (XWPFTableRow) iterator.next();
				for (Iterator iterator2 = row.getTableCells().iterator(); iterator2
						.hasNext();) {
					XWPFTableCell cell = (XWPFTableCell) iterator2.next();
					cell.getParagraphs();
					handleParagraphs(placeHolderMap, cell.getParagraphs());
					
				}
			}
		}
	}
	private static void handleTableBarCodePicture(String barCodePlaceHolder,
			XWPFDocumentEX document, InputStream pictureData) {
		Iterator<XWPFTable> tables = document.getTables().iterator();
		while (tables.hasNext()) {
			XWPFTable table = (XWPFTable) tables.next();
			for (Iterator iterator = table.getRows().iterator(); iterator.hasNext();) {
				XWPFTableRow row = (XWPFTableRow) iterator.next();
				for (Iterator iterator2 = row.getTableCells().iterator(); iterator2
				.hasNext();) {
					XWPFTableCell cell = (XWPFTableCell) iterator2.next();
					cell.getParagraphs();
					handleParagraphsPicture(barCodePlaceHolder,document, cell.getParagraphs(), pictureData);
				}
			}
		}
	}
	
	private static void handleParagraphsPicture(String barCodePlaceHolder,XWPFDocumentEX document,
			List<XWPFParagraph> list, InputStream pictureData) {
		Iterator paragraphs = list.iterator();
		while (paragraphs.hasNext()) {
			XWPFParagraph paragraph = (XWPFParagraph) paragraphs.next();
			Map<String, Object> placeHolderMap= new HashMap<String, Object>();
			placeHolderMap.put(barCodePlaceHolder, null);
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
//					text = paragraph.getText(textSegement).replace(key.getKey(), value);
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
//					paragraphRun.setText(text);
					try {
						/*XWPFRun pictureRun = paragraph.createRun();
						pictureRun.setText("barcode");
						pictureRun.addBreak(BreakType.TEXT_WRAPPING);
						XWPFPicture picture= document.addPicture(pictureData, Document.PICTURE_TYPE_JPEG, "e:/test/out.jpg", 354, 105);
*/						document.addPictureData(pictureData, Document.PICTURE_TYPE_JPEG);
						document.createPicture(document.getAllPictures().size()-1, 280, 35, paragraph);
					} catch (Exception e) {
						Exceptions.source(e);
					}
				}
				// paragraph.createRun().setText("测试结束；");
			}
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
	
	
	private static void handleCreateTables(Map<String, Object> placeHolderMap,
			List<XWPFTable> documentTables) {
		Iterator<XWPFTable> tables = documentTables.iterator();
		while (tables.hasNext()) {
			XWPFTable table = (XWPFTable) tables.next();
			for (Iterator iterator = table.getRows().iterator(); iterator.hasNext();) {
				XWPFTableRow row = (XWPFTableRow) iterator.next();
				for (Iterator iterator2 = row.getTableCells().iterator(); iterator2
						.hasNext();) {
					XWPFTableCell cell = (XWPFTableCell) iterator2.next();
					cell.getParagraphs();
					handleParagraphs(placeHolderMap, cell.getParagraphs());
					
				}
			}
		}
	}
	
	
	/**
	 * 设置单元格格式
	 * @param p1
	 * @param vlue
	 */
	public static void setParagraph(XWPFTableCell cell, XWPFParagraph tmpP,String value){
		
		if(cell.getParagraphs()!=null&&cell.getParagraphs().size()>0){
			
			XWPFParagraph cellP = cell.getParagraphs().get(0);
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
		    XWPFRun cellR =null;
		    if(cellP.getRuns() !=null && cellP.getRuns().size()>0){
		    	cellR = cellP.getRuns().get(0);
		    }else{
		    	cellR = cellP.createRun();
		    }
		     
		   //2、复制字体信息
		    XWPFRun tmpR =null;
			if(tmpP.getRuns()!=null&&tmpP.getRuns().size()>0){
				tmpR=tmpP.getRuns().get(0);
			}
			
			if(tmpR!=null){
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
			}
			
			cellR.setText(value);
		}else{
			cell.setText(value);
		}
		

//		//设置居中格式
//	    p1.setAlignment(ParagraphAlignment.CENTER);
//	    p1.setVerticalAlignment(TextAlignment.CENTER);
//	    // 第一页要使用p1所定义的属性
//	    XWPFRun r1 = p1.createRun();
//	    r1.setFontSize(9);
//	    // 设置使用何种字体
//	    r1.setFontFamily("Courier");
//	    // 设置上下两行之间的间距
////	    r1.setTextPosition(10);
//	    r1.setText(vlue.toString());
	}
	
	/**
	 *  word模板包含动态扩展表行
	 * @param templateFile
	 * @param placeHolderMap  类似于"<key>"
	 * @param destFile
	 * @param tableContentList  只有表头， 行需要根据查询结果扩展，  key值是第几个table，0，1,2.。。
	 */
	public static void replaceOrAutoExtendTable(File templateFile,
			Map<String, Object> placeHolderMap,File destFile, Map<Integer, List<Map<String,Object>>> tableContentList)
	{
		FileInputStream inputStream  = null;
		FileOutputStream outputStream =null;
		try {
			Map<String, Object> placeHolderMapNew = new HashMap<String, Object>();
			for(Iterator<String> it=placeHolderMap.keySet().iterator();it.hasNext();){
				String key = it.next();
				placeHolderMapNew.put("<" + key + ">", placeHolderMap.get(key));
			}
			
			inputStream = new FileInputStream(
					templateFile);
			XWPFDocument document = new XWPFDocument(inputStream);
			handleTables(placeHolderMapNew, document.getTables());
			handleParagraphs(placeHolderMapNew, document.getParagraphs());
			outputStream = new FileOutputStream(
					destFile);
			
//			List<XWPFTable> removeTable = new ArrayList<XWPFTable>();  //填充值为空时需要整个移除的table
			//自动填充table
			if(tableContentList !=null &&tableContentList.size()>0){
				for(Iterator<Integer> it=tableContentList.keySet().iterator();it.hasNext();){
					Integer key = it.next();
					XWPFTable table = document.getTables().get(key);
					List<Map<String,Object>> rowlist = tableContentList.get(key);
					if(rowlist!=null){
						CreateTable(table, rowlist);
					}
					
				}
			}
			
//			for(XWPFTable retable :removeTable){
//				RemoveTable(retable);
//			}
			
			document.write(outputStream);
			
		} catch (Exception e) {
			System.out.println("searchAndReplace:" + e.getMessage());
			throw Exceptions.source(e);
		}finally{
			closeStream(inputStream, outputStream);
		}
		
	}
	
	/**
	 * 自动扩展表
	 * @param table
	 * @param contents
	 */
	public static void CreateTable(XWPFTable table, List<Map<String,Object>> rowlist)
	{
		XWPFTableRow paragphRow = table.getRow(1);    //格式行
		List<XWPFTableCell> paragpCells = paragphRow.getTableCells();
		for(Map<String,Object> cellMap : rowlist){
			XWPFTableRow row = table.createRow();   //新建一行
			List<XWPFTableCell> cells = row.getTableCells();
		    for (int k = 0, klen = cells.size(); k < klen; k++) {
		    	XWPFTableCell cell = cells.get(k);   //当前列
		    	XWPFParagraph paragraph = paragpCells.get(k).getParagraphs().get(0);   //列段落
		    	String text ="";
		    	for (Iterator iterator = cellMap.entrySet().iterator(); iterator.hasNext();) {
					Map.Entry<String, Object> key = (Map.Entry<String, Object>) iterator.next();
					String pkKey= "<" + key.getKey() + ">";
					if(paragraph.getParagraphText().contains(pkKey)){
						if(key.getValue()!=null)
						    text = key.getValue().toString();
					}
		    	}
		    
	            setParagraph(cell,paragraph,text); //设置列的段落
	         }

		}
		table.removeRow(1);
	}
	
	//删除table
	public static void RemoveTable(XWPFTable table)
	{
		List<XWPFTableRow> rowList = table.getRows();
		if(rowList!=null &&rowList.size()>0){
			while(rowList.size()>0){
				table.removeRow(rowList.size()-1);
			}
		}
	}
	

}
