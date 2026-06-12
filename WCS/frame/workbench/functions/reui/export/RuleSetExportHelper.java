package workbench.functions.reui.export;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.ResourceBundle;

import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFCellStyle;
import org.apache.poi.hssf.usermodel.HSSFRichTextString;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.hssf.util.HSSFColor;
import org.springframework.context.i18n.LocaleContextHolder;

import workbench.functions.reui.ISortAble;
import workbench.functions.reui.RuleSetHandler;
import workbench.functions.reui.bean.ConditionDef;
import workbench.functions.reui.bean.ConditionViewCell;
import workbench.functions.reui.bean.ResultDef;
import workbench.functions.reui.bean.ResultViewCell;
import workbench.functions.reui.bean.Row4View;
import workbench.functions.reui.bean.RuleSet;
import workbench.functions.reui.bean.Table;

public class RuleSetExportHelper {

	HSSFCellStyle titleStyle = null;
	HSSFCellStyle conditionStyle = null;
	HSSFCellStyle resultStyle = null;
	
	
	
	public ByteArrayOutputStream export(RuleSet set) throws IOException{
		
		HSSFWorkbook book = new HSSFWorkbook();
		
		titleStyle = book.createCellStyle();
		titleStyle.setAlignment(HSSFCellStyle.ALIGN_CENTER);
		titleStyle.setFillForegroundColor(HSSFColor.YELLOW.index);
		
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		int i = 0;
		for (Iterator iter = set.getTableMap().values().iterator(); iter.hasNext();) {
			Table table = (Table) iter.next();
			HSSFSheet sheet = book.createSheet();
			generateSheet(sheet, set, table);
			book.setSheetName(i++, table.getName());
		}
		book.write(out);
		out.flush();
		return out;
	}
	
	private void generateSheet(HSSFSheet sheet, RuleSet ruleSet, Table table){
		HashMap conditionMap = table.getConditionDefMap();
		HashMap resultMap = table.getRule().getResultDefMap();
		List conditionList = new ArrayList(conditionMap.values());
		List resultList = new ArrayList(resultMap.values());
		RuleComparator comparator = new RuleComparator();
		Collections.sort(conditionList, comparator);
		Collections.sort(resultList, comparator);
		
		List rowList = RuleSetHandler.getInstance().getRows(ruleSet, table.getKey(), conditionList, resultList);
		
		Collections.sort(rowList, new Comparator(){
			public int compare(Object o1, Object o2) {
				return (new Integer(((Row4View) o1).getRow().getSeq())).compareTo(new Integer(((Row4View) o2).getRow().getSeq()));
			}
		});
		
		ResourceBundle bundle = ResourceBundle.getBundle("workbench_strings", LocaleContextHolder.getLocale());


		HSSFRow hssfRow = sheet.createRow((short) 0);
		int conditionSize = conditionList.size();
		for(int i = 0;i < conditionList.size();i++){
			ConditionDef def = (ConditionDef) conditionList.get(i);
			HSSFCell cell = hssfRow.createCell((short) i);
			cell.setCellStyle(titleStyle);
			cell.setCellType(HSSFCell.CELL_TYPE_STRING);
//			cell.setEncoding(HSSFWorkbook.ENCODING_UTF_16);
			cell.setCellValue(new HSSFRichTextString(bundle.getString(def.getAttribute().getNote())));
		}
		
		for(int i = 0;i < resultList.size();i++){
			ResultDef def = (ResultDef) resultList.get(i);
			HSSFCell cell = hssfRow.createCell((short) (conditionSize + i));
			cell.setCellStyle(titleStyle);
			cell.setCellType(HSSFCell.CELL_TYPE_STRING);
//			cell.setEncoding(HSSFWorkbook.ENCODING_UTF_16);
			cell.setCellValue(new HSSFRichTextString(bundle.getString(def.getNote())));
		}
		

		
		for (int i = 0;i < rowList.size();i++) {
			Row4View row = (Row4View) rowList.get(i);
			hssfRow = sheet.createRow((short) (i + 1));
			generateRow(hssfRow, row, row.getConditionList(), row.getResultList());
			
			
		}
		
	}
	
	private void generateRow(HSSFRow hssfRow, Row4View row, List conditionList, List resultList){
		
		int seq = 0;
		
		for (Iterator iter = conditionList.iterator(); iter.hasNext();) {
			ConditionViewCell cCell = (ConditionViewCell) iter.next();
			HSSFCell cell = hssfRow.createCell((short) seq++);
			cell.setCellType(HSSFCell.CELL_TYPE_STRING);
//			cell.setEncoding(HSSFWorkbook.ENCODING_UTF_16);
			cell.setCellValue(new HSSFRichTextString(replace(cCell.getValue())));
		}
		for (Iterator iter = resultList.iterator(); iter.hasNext();) {
			ResultViewCell rCell = (ResultViewCell) iter.next();
			HSSFCell cell = hssfRow.createCell((short) seq++);
			cell.setCellType(HSSFCell.CELL_TYPE_STRING);
//			cell.setEncoding(HSSFWorkbook.ENCODING_UTF_16);
			cell.setCellValue(new HSSFRichTextString(replace(rCell.getValue())));
		}
	}
	
	private String replace(String value){
		if(value == null) return "";
		if(value.startsWith("&lt;")) return value.replaceAll("&lt;", "<");
		else if(value.startsWith("&gt;")) return value.replaceAll("&gt;", ">");
		return value;
	}
	
	private static class RuleComparator implements Comparator{
		public int compare(Object o1, Object o2) {
			return(new Integer(((ISortAble)o1).getSeq())).compareTo(new Integer(((ISortAble) o2).getSeq()));
		}
	}
	
}
