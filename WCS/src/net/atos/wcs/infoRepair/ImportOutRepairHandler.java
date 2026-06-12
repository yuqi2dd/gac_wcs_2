package net.atos.wcs.infoRepair;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.apache.commons.collections.map.ListOrderedMap;
import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.EntityDao;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.model.ds.EnumLoader;
import workbench.utils.DateUtils;
import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.collectioncode.CollectionCode;
import net.atos.wcs.entity.collectioncode.CustCollection;
import net.atos.wcs.entity.infoRepairData.InfoRepairFeedback;
import net.atos.wcs.entity.infoRepairData.InfoRepairOutsoc;
import net.atos.wcs.entity.infoRepairData.InfoRepairPhone;
import net.atos.wcs.entity.infoRepairData.InfoRepairStatus;

public class ImportOutRepairHandler extends EntityDao{
	private static ImportOutRepairHandler _inst;
	private static Object _obj = new Object();
	private static final int version2003 = 2003;
    private static final int version2007 = 2007;
    private static int version = version2003;
    
    private int  rowNum;
	private boolean ok = true;
    
	public static ImportOutRepairHandler getInstance(){
		if(_inst == null){
			synchronized (_obj) {
				if(_inst == null)
					_inst = new ImportOutRepairHandler();
			}
		}
		return _inst;
	}
	
    public String importRepair(File file,String outsocName,String currUserId) throws FileNotFoundException, IOException, NumberFormatException, ParseException {
		String errorStr = "";
		List<HashMap> rsList = parseFile(file);
		if(rsList.get(0).containsKey("errorStr"))
			return rsList.get(0).get("errorStr").toString();
		else{
			String contractNo;
			String remark;
			String isValid;
			Timestamp updateTime;
			for (Iterator iterator = rsList.iterator(); iterator.hasNext();) {
				HashMap rsMap = (HashMap) iterator.next();
				contractNo=(String) rsMap.get("contractNo");
				remark=(String) rsMap.get("remark");
				isValid=(String) rsMap.get("isValid");
				if(!(isValid.equals("OSTP-Y")||isValid.equals("OSTP-N")||isValid.equals("OSTP-F")
						||isValid.equals("OSTA-Y")||isValid.equals("OSTA-N")||isValid.equals("OSTA-F"))){
					errorStr=errorStr+rsMap.get("contractNo").toString()+"行动代码有误, ";
					continue;
				}
				DateFormat sdf2 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
				updateTime = Timestamp.valueOf(sdf2.format(rsMap.get("updateTime")));
				SQL caseSumSql = SQL.begin().sql(" from CaseSumNew where contractNo=?",contractNo).end();
				CaseSumNew caseSum=(CaseSumNew) HibernateTemplateEx.getInstance().findOneByHql(caseSumSql);
				if(caseSum!=null){
					InfoRepairOutsoc iro=new InfoRepairOutsoc();
					iro.setCaseId(caseSum.getCaseId());
					iro.setContractNo(caseSum.getContractNo());
					iro.setOutsocName(outsocName);
					iro.setIsValid(isValid);
					iro.setRemark(remark);
					iro.setUpdateTime(updateTime);
					iro.setUpdateUser(currUserId);
					HibernateTemplateEx.getInstance().save(iro);
					
					InfoRepairFeedback irf=new InfoRepairFeedback();
					irf.setCaseId(caseSum.getCaseId());
					irf.setContractNo(caseSum.getContractNo());
					irf.setFeedbackId(iro.getId());
					irf.setFeedbackType("O");
					irf.setIsValid(isValid);
					irf.setRemark(remark);
					irf.setUpdateTime(updateTime);
					irf.setUpdateUser(currUserId);
					HibernateTemplateEx.getInstance().save(irf);
					HibernateTemplateEx.getInstance().flush();
					HibernateTemplateEx.getInstance().clear();
				}
				else{
					errorStr=errorStr+rsMap.get("contractNo").toString()+"合同不存在, ";
					continue;
				}
				
			}
			return errorStr;
		}
	}
	
	private List<HashMap> parseFile(File file) throws FileNotFoundException, IOException, NumberFormatException, ParseException {
		FileInputStream  input = new FileInputStream(file);
		String filePath = file.getPath();
		 if (filePath.endsWith(".xls"))
	            version = version2003;
	        else if (filePath.endsWith(".xlsx"))
	            version = version2007;
		
		 Workbook  book = null;
		 InputStream stream=null;
	        if (version == version2003) {
	            stream = new FileInputStream(filePath);
	            book = (Workbook) new HSSFWorkbook(stream);
	         } else if (version == version2007) {
	        	 book = (Workbook) new XSSFWorkbook(filePath);
	         }
	        
	
		Sheet sheet =  book.getSheetAt(0);
		int rowCount = sheet.getPhysicalNumberOfRows();
		List<HashMap> rsList = new ArrayList<HashMap>();
		HashMap<String, Object> dataMap = null;
		for (int i = 1; i < rowCount; i++) {
			try {
				
				Row row = sheet.getRow(i);
				
			    if(getRowNumber(row.getCell(Short.parseShort("0"))) == 0){
			    	break;
			    }
			    
			    ok = true;
			    rowNum = i + 1; 
			    dataMap = new HashMap<String, Object>();
			    dataMap.put("contractNo", getString(row.getCell(0), 20,"合同号"));
			    dataMap.put("remark", getString(row.getCell(1), 800,"备注"));
			    dataMap.put("isValid", getString(row.getCell(2), 15,"行动代码"));
			    dataMap.put("updateTime", getDate(row.getCell(3)));
			    rsList.add(dataMap);
			} catch (Exception e) {
				System.out.println(("行:" + (i + 1) + " 出错原因：" + e.getMessage() + "\n").getBytes());
				System.out.println(("\n").getBytes());
				e.printStackTrace();
				List<HashMap> errorList = new ArrayList<HashMap>();
				HashMap<String, Object> errorMap =  new HashMap<String, Object>();
				String errorStr="第"+i+"条修复记录数据有误，请修正后再次上传导入！";
				errorMap.put("errorStr",errorStr);
				errorList.add(errorMap);
				return errorList;
			}
		}
	
		if(input != null)
			input.close();
		
		
		//save to dtabase
		//flush();
		System.out.println(("Import File: " + file.getName()+ "  结束\n").getBytes());
		return rsList;
	}
	
	private int  getRowNumber(Cell cell) throws Exception {
		String value = getString(cell);
		if(value == null ||"".equals(value) ){
			return  0;
		}
		return 1;
	}
	
	public String getString(Cell cell) {
		try {
			if(cell == null) return "";
			if(cell.getCellType() == HSSFCell.CELL_TYPE_NUMERIC) return String.valueOf(cell.getNumericCellValue());
			else return cell.getStringCellValue().trim();
		} catch (Exception e) {
			if(e.getMessage().startsWith("You cannot get a string value from an error cell")) return null;
			//else throw e;
		}
		return null;
	}
	
	public String getString(Cell cell, int maxLength, String fieldName) throws Exception, IOException {
		 String rs = null;
		 
		 if(cell == null ){
			ok = false;
			//out.write(("行:" + rowNum + fieldName +" 值为空\n").getBytes());
			return  rs;
		 }
	
			 try {
				 rs = getString(cell).trim();
			 } catch (Exception e) {
				 e.printStackTrace();
			 }
			 
		if(rs == null ||"".equals(rs)){
				ok = false;
				//out.write(("行:" + rowNum + fieldName +" 值为空\n").getBytes());
				return  rs;	
		}
		//计算在数据库的可以使用的长度	 
		
		 if(rs.length() > maxLength) {
			 return rs.substring(0,maxLength);
			// ok = false;
			//out.write(("行:" + rowNum +  fieldName +" 字段"+ "值:|" + rs+"|" +"超长！最长为：" +maxLength + "\n").getBytes());
		}
		return rs;
	}
	public Date getDate(Cell cell) throws Exception{
		Date date =null;
		if(cell == null) return null;
		String value = getString(cell);
		if(value == null || value.trim().length() == 0) {
			ok = false;
			//out.write(("行:" + rowNum +"日期值为空\n").getBytes());
		}
		
		try {
			return DateUtils.parse(value, "yyyy-MM-dd");
		} catch (ParseException e) {
			
			try {
				  date = cell.getDateCellValue();
			} catch (RuntimeException e1) {
				// TODO Auto-generated catch block
				e1.printStackTrace();
		 		ok = false;
		 		//out.write(("行:" + rowNum +"  日期值格式不对:" + value +"\n").getBytes());
			}
				return date;
		}
	}

}
