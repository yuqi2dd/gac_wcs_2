package net.atos.wcs.docexport.writeoff.service;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.StringUtils;
import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import net.atos.wcs.docexport.BasicDocGenerator;
import net.atos.wcs.docexport.IDocumentGenerator;
import net.atos.wcs.entrustment.service.EntrustmentService;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.EntityDao;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.services.BeanLoader;

public class WriteoffExportHandler extends EntityDao {
	private static final int version2003 = 2003;
    private static final int version2007 = 2007;
    private static int version = version2003;
    private boolean ok = true;
    private int  rowNum;
	
	public static final String DOC_FILE_PATH = "WriteoffExport";
	static WriteoffExportHandler _instance = new WriteoffExportHandler();
	
	public static WriteoffExportHandler getInstance() {
		if (BeanLoader.containsBean(WriteoffExportHandler.class))
			return (WriteoffExportHandler) BeanLoader.getBean(WriteoffExportHandler.class);
		else {
    		_instance.setHibernateTemplate(HibernateTemplateEx.getInstance());
    		_instance.setJdbcTemplate((JdbcTemplateEx.getInstance()));
			return _instance;
		}
	}
	
	private static Map<String, String> DOC_TYPE_MAP = 
		new HashMap<String, String>();
	private static Map<String, IDocumentGenerator> DOC_GENERATOR_MAP = 
		new HashMap<String, IDocumentGenerator>();
	static {
		DOC_TYPE_MAP.put("WOA_0001", "核销申请资料");

		DOC_GENERATOR_MAP.put("WOA_0001", new BasicDocGenerator());
	}
	public static Map<String, String> getDocType(){
		return DOC_TYPE_MAP;
	}
	public static IDocumentGenerator getDocGenerator(String docType){
		return DOC_GENERATOR_MAP.get(docType);
	}
	/**
	 * 根据合同号查询 casid或contractId
	 * @param contractNos
	 * @param caseT
	 * @param type
	 * @return
	 */
	public List getByContractNo(String contractNos,Map caseT,String type,List contractNoList){
		List result = new ArrayList();
		String c = EntrustmentService.getInStr(contractNos);
		SQL sqlreceivable = SQL.begin().sql("select s.case_id, s.contract_id,s.contract_no, s.business_partner_nme  from cm_case_sum s where s.contract_no in "+c+" " ).end();
		List l = JdbcTemplateEx.getInstance().find(sqlreceivable);
		if(l!=null&&l.size()>0){
			for (int i = 0; i <l.size(); i++) {
				Map m = (Map) l.get(i);
				String caseId = (String) m.get("case_id");
				String contract_no =  m.get("contract_no")==null?"":(String) m.get("contract_no");
				String business_partner_nme =  m.get("business_partner_nme")==null?"":(String) m.get("business_partner_nme");
				BigDecimal contractId = (BigDecimal) m.get("contract_id");
				contractNoList.add(contract_no);
				if(StringUtils.isNotBlank(caseId) && (type.equals("exportyPreBill") || type.equals("writeOffDoc") || type.equals("collRec"))){
					result.add(caseId);
					caseT.put(caseId, contract_no+"_"+business_partner_nme);
				}
				if(contractId!=null&&!"".equals(contractId)&&type.equals("exportDdpayment")){
					result.add(contractId);
					caseT.put(contractId, contract_no+"_"+business_partner_nme);
				}
			}
		}
		return result;
	}
	/**
	 * 根据合同号查询 casid或contractId
	 * @param contractNos
	 * @param caseT
	 * @param type
	 * @return
	 */
	public List getSMEByContractNo(String contractNos,Map caseT,String type,List contractNoList){
		List result = new ArrayList();
		String c = EntrustmentService.getInStr(contractNos);
		SQL sqlreceivable = SQL.begin().sql("select s.case_id, s.contract_id,s.contract_no, s.business_partner_nme  from cm_contract_sum s where s.contract_no in "+c+" " ).end();
		List l = JdbcTemplateEx.getInstance().find(sqlreceivable);
		if(l!=null&&l.size()>0){
			for (int i = 0; i <l.size(); i++) {
				Map m = (Map) l.get(i);
				String caseId = (String) m.get("case_id");
				String contract_no =  m.get("contract_no")==null?"":(String) m.get("contract_no");
				String business_partner_nme =  m.get("business_partner_nme")==null?"":(String) m.get("business_partner_nme");
				BigDecimal contractId = (BigDecimal) m.get("contract_id");
				contractNoList.add(contract_no);
				if(caseId!=null&&!"".equals(caseId)&&!type.equals("exportDdpayment")){
					result.add(caseId);
					caseT.put(caseId, contract_no+"_"+business_partner_nme);
				}
				if(contractId!=null&&!"".equals(contractId)&&type.equals("exportDdpayment")){
					result.add(contractId);
					caseT.put(contractId, contract_no+"_"+business_partner_nme);
				}
			}
		}
		return result;
	}
	
	/**
	 * 解析上传文件  返回合同号list
	 * @param file
	 * @param errors
	 * @return
	 * @throws IOException
	 */
	public List  parseFile(File file,List errors) throws IOException  {
		List<HashMap> rsList = new ArrayList<HashMap>();
		List<HashMap> errorList = new ArrayList<HashMap>();
		FileInputStream  input  =null;
		try{
			input = new FileInputStream(file);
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
				   // dataMap.put("cCode", getString(row.getCell(1), 100,"客户名称"));
				    rsList.add(dataMap);
				} catch (Exception e) {
					e.printStackTrace();
					String errorStr="第"+i+"条合同记录数据有误："+e.getMessage()+"，请修正后重试！";
					Map errorMap = new HashMap();
					errorMap.put("msg",errorStr);
					errors.add(errorMap);
				}
			}
		}catch(Exception e){
			logger.error(e);
		}finally{
			if(input != null)
				input.close();
		}
		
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
	
}