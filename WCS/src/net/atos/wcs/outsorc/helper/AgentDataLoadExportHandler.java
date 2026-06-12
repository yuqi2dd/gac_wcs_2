package net.atos.wcs.outsorc.helper;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;

import net.atos.wcs.entity.collectioncode.CollectionCode;
import net.atos.wcs.entity.collectioncode.CustCollection;

import org.apache.commons.collections.map.ListOrderedMap;
import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFCellStyle;
import org.apache.poi.hssf.usermodel.HSSFRichTextString;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.hssf.util.CellRangeAddress;
import org.apache.poi.hssf.util.HSSFColor;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.context.i18n.LocaleContextHolder;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.EntityDao;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.model.ds.EnumLoader;
import workbench.core.services.EntityManager;
import workbench.functions.reui.ISortAble;
import workbench.utils.DateUtils;
@SuppressWarnings({"rawtypes","unchecked"})
public class AgentDataLoadExportHandler extends EntityDao {
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private static AgentDataLoadExportHandler _inst;
	private static Object _obj = new Object();
	private static final int version2003 = 2003;
    private static final int version2007 = 2007;
    private static int version = version2003;
	
	public static AgentDataLoadExportHandler getInstance(){
		if(_inst == null){
			synchronized (_obj) {
				if(_inst == null)
					_inst = new AgentDataLoadExportHandler();
			}
		}
		return _inst;
	}
	
	public String importCollection(File file) throws Exception {
		String errorStr = "";
		List<HashMap> rsList = parseFile(file);
		if(rsList.get(0).containsKey("errorStr")){
			return rsList.get(0).get("errorStr").toString();
		}else{
			List meta1 = EnumLoader.getInstance().loadByName("DefaultContactPerson").getData();
			List meta2 = EnumLoader.getInstance().loadByName("DefaultContactType").getData();
			CustCollection custCollection = null;
			CollectionCode cCode = null;
			ListOrderedMap orderedMap = null;
			Map<String,CollectionCode> coollectionMap = this.getCollection();
			for (Iterator iterator = rsList.iterator(); iterator.hasNext();) {
				HashMap rsMap = (HashMap) iterator.next();
				cCode = coollectionMap.get(rsMap.get("cCode").toString());
				orderedMap = getCaseInfo(rsMap.get("contractNo").toString());
				if(cCode!= null && orderedMap != null){
					try{
						custCollection = new CustCollection();
						custCollection.setCollectionCodeId(cCode.getCollectionCodeId());
						custCollection.setCollectionCodeName(cCode.getCollectionCodeName());
						custCollection.setCollectionCodeComment(cCode.getCollectionCodeComment());
						custCollection.setIsfinished("Y");
						Date notifyTime = rsMap.get("dt") == null ? null : (Date)rsMap.get("dt");
						//custCollection.setCloseDatetime(new Timestamp(closeD.getTime()));
						if(rsMap.get("actDt") == null || rsMap.get("opUser") == null){
							errorStr = errorStr+rsMap.get("contractNo").toString()+",";
							continue;
						}
						Date createD = (Date)rsMap.get("actDt");
						Date promiseDt = rsMap.get("promiseDt") == null ? null : (Date)rsMap.get("promiseDt");
						custCollection.setCreateDatetime(createD == null ? null : new Timestamp(createD.getTime()));
						custCollection.setCommitAmount(rsMap.get("amt") == null ? new BigDecimal("0") : new BigDecimal(rsMap.get("amt").toString()));
						custCollection.setCollectionComment(rsMap.get("commnet")==null ? null :rsMap.get("commnet").toString() );
						custCollection.setCaseId(orderedMap.get("CASE_ID").toString());
						custCollection.setContractNo(orderedMap.get("CONTRACT_NO").toString());
						custCollection.setCollectionUser(rsMap.get("opUser").toString());
						custCollection.setCommitDate(promiseDt);
						custCollection.setNotifyTime(notifyTime == null ? null : new Timestamp(notifyTime.getTime()));
						custCollection.setPositionId("");
						custCollection.setContactPerson(getEnumId(meta1, rsMap.get("connectUser").toString()));
						custCollection.setContactType(getEnumId(meta2, rsMap.get("connectType").toString()));
						EntityManager.getInstance().save(custCollection);
					}catch (Exception e) {
						errorStr = errorStr+rsMap.get("contractNo").toString()+",";
					}
				}else{
					errorStr = errorStr+rsMap.get("contractNo").toString()+",";
				}
			}
			coollectionMap.clear();
			return errorStr;
		}
	}
	
	public String importRepair(File file) throws Exception {
		String errorStr = "";
		List<HashMap> rsList = parseFile(file);
		if(rsList.get(0).containsKey("errorStr")){
			return rsList.get(0).get("errorStr").toString();
		}else{
			List meta1 = EnumLoader.getInstance().loadByName("DefaultContactPerson").getData();
			List meta2 = EnumLoader.getInstance().loadByName("DefaultContactType").getData();
			CustCollection custCollection = null;
			CollectionCode cCode = null;
			ListOrderedMap orderedMap = null;
			Map<String,CollectionCode> coollectionMap = this.getCollection();
			
			for (Iterator iterator = rsList.iterator(); iterator.hasNext();) {
				HashMap rsMap = (HashMap) iterator.next();
				cCode = coollectionMap.get(rsMap.get("cCode").toString());
				orderedMap = getCaseInfo(rsMap.get("contractNo").toString());
				if(cCode!= null && orderedMap != null){
					try{
						custCollection = new CustCollection();
						custCollection.setCollectionCodeId(cCode.getCollectionCodeId());
						custCollection.setCollectionCodeName(cCode.getCollectionCodeName());
						custCollection.setCollectionCodeComment(cCode.getCollectionCodeComment());
						custCollection.setIsfinished("Y");
						Date notifyTime = rsMap.get("dt") == null ? null : (Date)rsMap.get("dt");
						//custCollection.setCloseDatetime(new Timestamp(closeD.getTime()));
						if(rsMap.get("actDt") == null || rsMap.get("opUser") == null){
							errorStr = errorStr+rsMap.get("contractNo").toString()+",";
							continue;
						}
						Date createD = (Date)rsMap.get("actDt");
						Date promiseDt = rsMap.get("promiseDt") == null ? null : (Date)rsMap.get("promiseDt");
						custCollection.setCreateDatetime(createD == null ? null : new Timestamp(createD.getTime()));
						custCollection.setCommitAmount(rsMap.get("amt") == null ? new BigDecimal("0") : new BigDecimal(rsMap.get("amt").toString()));
						custCollection.setCollectionComment(rsMap.get("commnet")==null ? null :rsMap.get("commnet").toString() );
						custCollection.setCaseId(orderedMap.get("CASE_ID").toString());
						custCollection.setContractNo(orderedMap.get("CONTRACT_NO").toString());
						custCollection.setCollectionUser(rsMap.get("opUser").toString());
						custCollection.setCommitDate(promiseDt);
						custCollection.setNotifyTime(notifyTime == null ? null : new Timestamp(notifyTime.getTime()));
						custCollection.setPositionId("");
						custCollection.setContactPerson(getEnumId(meta1, rsMap.get("connectUser").toString()));
						custCollection.setContactType(getEnumId(meta2, rsMap.get("connectType").toString()));
						EntityManager.getInstance().save(custCollection);
					}catch (Exception e) {
						errorStr = errorStr+rsMap.get("contractNo").toString()+",";
					}
				}else{
					errorStr = errorStr+rsMap.get("contractNo").toString()+",";
				}
			}
			coollectionMap.clear();
			return errorStr;
		}
	}
	
//	public CollectionCode getCollection(String cCode){
//		SQL sql = SQL
//		.begin()
//		.sql(" from CollectionCode cc where cc.collectionCodeName = ?",cCode).end();
//		return (CollectionCode) HibernateTemplateEx.getInstance().findOneByHql(sql);
//	}
	public Map<String,CollectionCode> getCollection(){
		SQL sql = SQL.begin() .sql(" from CollectionCode cc  ").end();
		List l =HibernateTemplateEx.getInstance().findByHQL(sql);
		Map m = new HashMap();
		if(l!=null&&!l.isEmpty()){
			for (Object object : l) {
				CollectionCode cc = (CollectionCode) object;
				m.put(cc.getCollectionCodeName(), cc);
			}
		}
		return m;
	}
	public ListOrderedMap getCaseInfo(String contractNo){
		SQL sqlStr = SQL.begin().sql(" SELECT CASE_ID,CONTRACT_NO FROM CM_CONTRACT_SUM WHERE CONTRACT_NO =?",contractNo).end();
		List sqlResultList = JdbcTemplateEx.getInstance().find(sqlStr);
		ListOrderedMap map = null;
		for(Iterator it = sqlResultList.iterator();it.hasNext();){
			map = (ListOrderedMap) it.next();
		}
		return map;
	}
	
	private List<HashMap> parseFile(File file) throws Exception {
		String filePath = file.getPath();
		 if (filePath.toLowerCase().endsWith(".xls"))
			 version = version2003;
		 else if (filePath.toLowerCase().endsWith(".xlsx"))
			 version = version2007;
		 List<HashMap> rsList = new ArrayList<HashMap>();
		 Workbook  book = null;
		 InputStream stream=null;
		 try{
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
				    dataMap = new HashMap<String, Object>();
				    dataMap.put("contractNo", getString(row.getCell(0), 20,"合同号"));
				    dataMap.put("cCode", getString(row.getCell(1), 15,"行动代码"));
				    dataMap.put("ccomment", getString(row.getCell(2), 60,"行动备注"));
				    dataMap.put("amt", getBigDecimal(row.getCell(3)));
				    dataMap.put("promiseDt", getDate(row.getCell(4)));
				    dataMap.put("actDt", getDate(row.getCell(5)));
				    dataMap.put("connectUser", getString(row.getCell(6), 20,"联系人"));
				    dataMap.put("connectType", getString(row.getCell(7), 20,"联系方式"));
				    dataMap.put("dt", getDate(row.getCell(8)));
				    dataMap.put("opUser", getString(row.getCell(9), 20,"催收员"));
				    dataMap.put("commnet", getString(row.getCell(10), 800,"备注"));
				    rsList.add(dataMap);
				} catch (Exception e) {
//					System.out.println(("行:" + (i + 1) + " 出错原因：" + e.getMessage() + "\n").getBytes());
//					System.out.println(("\n").getBytes());
//					e.printStackTrace();
					logger.error("行:" + (i + 1) + " 出错原因：" + e.getMessage() ,e);
					List<HashMap> errorList = new ArrayList<HashMap>();
					HashMap<String, Object> errorMap =  new HashMap<String, Object>();
					String errorStr="第"+i+"条催收行动记录数据有误，请修正后再次上传导入！";
					errorMap.put("errorStr",errorStr);
					errorList.add(errorMap);
					return errorList;
				}
			}
		 }catch(Exception e){
			 logger.error("读取文件异常："+e.getMessage(),e);
			 throw e;
		 }finally{
			 if(stream!=null){
				 stream.close();
			 }
		 }
	
		//save to dtabase
		//flush();
//		System.out.println(("Import File: " + file.getName()+ "  结束\n").getBytes());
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
	
	public Date getDate(Cell cell) throws Exception{
		Date date =null;
		if(cell == null) return null;
		String value = getString(cell);
		if(value == null || value.trim().length() == 0) {
		}
		
		try {
			return DateUtils.parse(value, "yyyy-MM-dd");
		} catch (ParseException e) {
			
			try {
				  date = cell.getDateCellValue();
			} catch (RuntimeException e1) {
				// TODO Auto-generated catch block
				e1.printStackTrace();
			}
				return date;
		}
	}

	public String getString(Cell cell, int maxLength, String fieldName) throws Exception, IOException {
		 String rs = null;
		 
		 if(cell == null ){
			//out.write(("行:" + rowNum + fieldName +" 值为空\n").getBytes());
			return  rs;
		 }
	
			 try {
				 rs = getString(cell).trim();
			 } catch (Exception e) {
				 e.printStackTrace();
			 }
			 
		if(rs == null ||"".equals(rs)){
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
	
	private int calclDb2Len(String  content){
		
		if(content ==null) return 0;
		 int len1 = (content.getBytes()).length ;
		  int len2 = content.length();
		  return (2*len1-len2);
	}
	
	public String getUniqSeqNum(String value) throws Exception{
		
		if(value.indexOf("Y") == -1 && 
		   value.indexOf("E") == -1 &&
		   value.indexOf("S") == -1){
		}
		if(value.indexOf("Y")!=-1){
			return "1";
		}
		if(value.indexOf("E")!=-1){
			return "2";
		}
		if(value.indexOf("S")!=-1){
			return "3";
		}
		return value;
		
	}
	
	public BigDecimal getBigDecimal(Cell cell) throws IOException{
		
		 String value = null;
		try {
			if(cell == null) return null;
			if(cell.getCellType() == HSSFCell.CELL_TYPE_NUMERIC){
				return (new BigDecimal(cell.getNumericCellValue())).setScale(2, BigDecimal.ROUND_HALF_UP);
			}
			else {
				  value = cell.getStringCellValue();
				if(value == null ||value.trim().length() == 0) 
				 return null;
			
				return new BigDecimal(value.trim()).setScale(2, BigDecimal.ROUND_HALF_UP);
			}
		} catch (RuntimeException e) {
			//out.write(("行:" + rowNum +" 金额格式不对:" +value + "\n").getBytes());
			e.printStackTrace();
			return null;
		}
		 
	}
	
	private String getCurrency(Cell cell) throws Exception{
		String value = getString(cell);
		if(value == null){
			//out.write(("行:" + rowNum +" 币别值为空\n").getBytes());
			return null;
	}
		if(value.trim().toUpperCase().indexOf("RMB") != -1) return "156";
		if(value.trim().toUpperCase().indexOf("HKD") != -1) return "110";
		if(value.trim().toUpperCase().indexOf("US") != -1) return "840";
	
			//out.write(("行:" + rowNum +" 币别值非法:" + value.trim() +"\n").getBytes());
			return value;
	}
	
	public String getEnumId(List enumData,String userInfo){
		if(enumData == null || enumData.isEmpty())
			return null;
		int i,n=enumData.size();
		for(i=0;i<n;i++){
			Map item = (Map)enumData.get(i);
			Object itemValue = item.get("value");
			if(itemValue.equals(userInfo))
				{
				     Object id=item.get("id");
				     if(id!=null)
				    	 return id.toString();
				     else
				        return null;
				}
		}
		return null;
	}
	
	CellStyle titleStyle = null;
	CellStyle conditionStyle = null;
	CellStyle resultStyle = null;
	
	public HSSFWorkbook export(String[] caseIds,boolean smeFlag) throws IOException{
		
		HSSFWorkbook book = new HSSFWorkbook();
		
		titleStyle = book.createCellStyle();
		titleStyle.setAlignment(HSSFCellStyle.ALIGN_CENTER);
		titleStyle.setFillForegroundColor(HSSFColor.YELLOW.index);
		
		//ByteArrayOutputStream out = new ByteArrayOutputStream();
		int i = 0;
		List rsList = getContratList(caseIds);
		HSSFSheet sheet = book.createSheet("合同信息");
		generateContractSheet(sheet, rsList,smeFlag);
		
		List connectList = getConnectInfoList(caseIds,smeFlag);
		HSSFSheet sheet2 = book.createSheet("联系人信息");
		generateConnectSheet(sheet2, connectList,smeFlag);
		
		//book.write(out);
		//out.flush();
		return book;
	}
	
	private void generateContractSheet(HSSFSheet sheet,List rsList,boolean smeFlag){
		ResourceBundle bundle = ResourceBundle.getBundle("workbench_strings", LocaleContextHolder.getLocale());
		int seq = 0;
		//创建表头
		HSSFRow hssfRow = sheet.createRow((short) 0);
//		if(smeFlag){
			HSSFCell cell = hssfRow.createCell((short) seq++);
			cell.setCellType(HSSFCell.CELL_TYPE_STRING);
			cell.setCellValue(new HSSFRichTextString("客户"));
			
//		}
		HSSFCell cell0 = hssfRow.createCell((short) seq++);
		cell0.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell0.setCellValue(new HSSFRichTextString("合同号"));
		
		HSSFCell cell1 = hssfRow.createCell((short) seq++);
		cell1.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell1.setCellValue(new HSSFRichTextString("逾期天数"));
		
		HSSFCell cell2 = hssfRow.createCell((short) seq++);
		cell2.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell2.setCellValue(new HSSFRichTextString("贷款金额"));
		
		HSSFCell cell3 = hssfRow.createCell((short) seq++);
		cell3.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell3.setCellValue(new HSSFRichTextString("首付款"));
		
		HSSFCell cell4 = hssfRow.createCell((short) seq++);
		cell4.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell4.setCellValue(new HSSFRichTextString("当期期数"));
		
		HSSFCell cell5 = hssfRow.createCell((short) seq++);
		cell5.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell5.setCellValue(new HSSFRichTextString("贷款发放日"));
		
		HSSFCell cell6 = hssfRow.createCell((short) seq++);
		cell6.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell6.setCellValue(new HSSFRichTextString("贷款期限"));
		
		HSSFCell cell7 = hssfRow.createCell((short) seq++);
		cell7.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell7.setCellValue(new HSSFRichTextString("未到期本金"));
		
		HSSFCell cell8 = hssfRow.createCell((short) seq++);
		cell8.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell8.setCellValue(new HSSFRichTextString("逾期利息"));
		
		HSSFCell cell9 = hssfRow.createCell((short) seq++);
		cell9.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell9.setCellValue(new HSSFRichTextString("罚息"));
		
		HSSFCell cell10 = hssfRow.createCell((short) seq++);
		cell10.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell10.setCellValue(new HSSFRichTextString("其他费用"));
		
		HSSFCell cell11 = hssfRow.createCell((short) seq++);
		cell11.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell11.setCellValue(new HSSFRichTextString("逾期应收款项(RMB)"));
		
		HSSFCell cell12 = hssfRow.createCell((short) seq++);
		cell12.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell12.setCellValue(new HSSFRichTextString("全部应收款项(RMB)"));
		
		HSSFCell cell13 = hssfRow.createCell((short) seq++);
		cell13.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell13.setCellValue(new HSSFRichTextString("省"));
		
		HSSFCell cell14 = hssfRow.createCell((short) seq++);
		cell14.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell14.setCellValue(new HSSFRichTextString("城市"));
		
		HSSFCell cell15 = hssfRow.createCell((short) seq++);
		cell15.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell15.setCellValue(new HSSFRichTextString("车牌号"));
		
		HSSFCell cell16 = hssfRow.createCell((short) seq++);
		cell16.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell16.setCellValue(new HSSFRichTextString("车型"));
		
		HSSFCell cell17 = hssfRow.createCell((short) seq++);
		cell17.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell17.setCellValue(new HSSFRichTextString("车架号"));
		
		HSSFCell cell18 = hssfRow.createCell((short) seq++);
		cell18.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell18.setCellValue(new HSSFRichTextString("经销商名称"));
		
		int rowIndex = 1;
		String tempCust ="";
		int s=1;
		int end = 1;
		for (int i =0;i<rsList.size();i++) {
			ListOrderedMap cCell = (ListOrderedMap) rsList.get(i);
			hssfRow = sheet.createRow((short) rowIndex++);
			generateContractRow(hssfRow, cCell,smeFlag);
			String busId = object2String(cCell.get("BUSINESS_PARTNER_ID"));
			if(i==0){
				tempCust =busId;
			}
			if((!tempCust.equals(busId))){
				tempCust =busId;
				end=i;
				if(s!=end){
					CellRangeAddress region1 = new CellRangeAddress(s, end, (short) 0, (short) 0); //参数1：起始行 参数2：终止行 参数3：起始列 参数4：终止列   
					sheet.addMergedRegion(region1);
				}
				s =i+1;
			}
			if(i==rsList.size()-1&&i!=s+1){
				end=i+1;
				if(s!=end){
					CellRangeAddress region1 = new CellRangeAddress(s, end, (short) 0, (short) 0); //参数1：起始行 参数2：终止行 参数3：起始列 参数4：终止列   
					sheet.addMergedRegion(region1);
				}
			}
		}
		
	}
	
	private void generateContractRow(HSSFRow hssfRow,ListOrderedMap rsMap,boolean smeFlag){
		
			int seq = 0;

			HSSFCell cell = hssfRow.createCell((short) seq++);
			cell.setCellType(HSSFCell.CELL_TYPE_STRING);
//			cell.setEncoding(HSSFWorkbook.ENCODING_UTF_16);
			cell.setCellValue(new HSSFRichTextString(object2String(rsMap.get("BUSINESS_PARTNER_NME"))));
			
			HSSFCell cell0 = hssfRow.createCell((short) seq++);
			cell0.setCellType(HSSFCell.CELL_TYPE_STRING);
//			cell.setEncoding(HSSFWorkbook.ENCODING_UTF_16);
			cell0.setCellValue(new HSSFRichTextString(object2String(rsMap.get("CONTRACT_NO"))));
			
			HSSFCell cell1 = hssfRow.createCell((short) seq++);
			cell1.setCellType(HSSFCell.CELL_TYPE_STRING);
//			cell.setEncoding(HSSFWorkbook.ENCODING_UTF_16);
			cell1.setCellValue(new HSSFRichTextString(object2String(rsMap.get("OVERDUE_DD"))));
			
			HSSFCell cell2 = hssfRow.createCell((short) seq++);
			cell2.setCellType(HSSFCell.CELL_TYPE_STRING);
//			cell.setEncoding(HSSFWorkbook.ENCODING_UTF_16);
			cell2.setCellValue(new HSSFRichTextString(object2String(rsMap.get("FINANCED_AMT"))));
			
			HSSFCell cell3 = hssfRow.createCell((short) seq++);
			cell3.setCellType(HSSFCell.CELL_TYPE_STRING);
//			cell.setEncoding(HSSFWorkbook.ENCODING_UTF_16);
			cell3.setCellValue(new HSSFRichTextString(getCashDeposit(rsMap.get("FINANCED_AMT"),rsMap.get("CASH_DEPOSIT_PCT"))));
			
			HSSFCell cell4 = hssfRow.createCell((short) seq++);
			cell4.setCellType(HSSFCell.CELL_TYPE_STRING);
//			cell.setEncoding(HSSFWorkbook.ENCODING_UTF_16);
			cell4.setCellValue(new HSSFRichTextString(object2String(rsMap.get("CURR_RENTAL_ID"))));
			
			HSSFCell cell5 = hssfRow.createCell((short) seq++);
			cell5.setCellType(HSSFCell.CELL_TYPE_STRING);
//			cell.setEncoding(HSSFWorkbook.ENCODING_UTF_16);
			cell5.setCellValue(new HSSFRichTextString(object2String(rsMap.get("CONTRACT_START_DATE"))));
			
			HSSFCell cell6 = hssfRow.createCell((short) seq++);
			cell6.setCellType(HSSFCell.CELL_TYPE_STRING);
//			cell.setEncoding(HSSFWorkbook.ENCODING_UTF_16);
			cell6.setCellValue(new HSSFRichTextString(object2String(rsMap.get("CONTRACT_END_DATE"))));
			
			HSSFCell cell7 = hssfRow.createCell((short) seq++);
			cell7.setCellType(HSSFCell.CELL_TYPE_STRING);
//			cell.setEncoding(HSSFWorkbook.ENCODING_UTF_16);
			cell7.setCellValue(new HSSFRichTextString(object2String(rsMap.get("UNDUE_PRINCIPAL_AMT"))));
			
			HSSFCell cell8 = hssfRow.createCell((short) seq++);
			cell8.setCellType(HSSFCell.CELL_TYPE_STRING);
//			cell.setEncoding(HSSFWorkbook.ENCODING_UTF_16);
			cell8.setCellValue(new HSSFRichTextString(object2String(rsMap.get("OD_INTEREST_AMT"))));
			
			HSSFCell cell9 = hssfRow.createCell((short) seq++);
			cell9.setCellType(HSSFCell.CELL_TYPE_STRING);
//			cell.setEncoding(HSSFWorkbook.ENCODING_UTF_16);
			cell9.setCellValue(new HSSFRichTextString(object2String(rsMap.get("OD_PENALTY_AMT"))));
			
			HSSFCell cell10 = hssfRow.createCell((short) seq++);
			cell10.setCellType(HSSFCell.CELL_TYPE_STRING);
//			cell.setEncoding(HSSFWorkbook.ENCODING_UTF_16);
			cell10.setCellValue(new HSSFRichTextString(object2String(rsMap.get("OD_CHARGE_AMT"))));
			
			HSSFCell cell11 = hssfRow.createCell((short) seq++);
			cell11.setCellType(HSSFCell.CELL_TYPE_STRING);
//			cell.setEncoding(HSSFWorkbook.ENCODING_UTF_16);
			cell11.setCellValue(new HSSFRichTextString(object2String(rsMap.get("TOTAL_OD_AMT"))));
			
			HSSFCell cell12 = hssfRow.createCell((short) seq++);
			cell12.setCellType(HSSFCell.CELL_TYPE_STRING);
//			cell.setEncoding(HSSFWorkbook.ENCODING_UTF_16);
			cell12.setCellValue(new HSSFRichTextString(object2String(rsMap.get("RESIDUAL_TOTAL_AMT"))));
			
			HSSFCell cell13 = hssfRow.createCell((short) seq++);
			cell13.setCellType(HSSFCell.CELL_TYPE_STRING);
//			cell.setEncoding(HSSFWorkbook.ENCODING_UTF_16);
			cell13.setCellValue(new HSSFRichTextString(object2String(rsMap.get("STATE_NME"))));
			
			HSSFCell cell14 = hssfRow.createCell((short) seq++);
			cell14.setCellType(HSSFCell.CELL_TYPE_STRING);
//			cell.setEncoding(HSSFWorkbook.ENCODING_UTF_16);
			cell14.setCellValue(new HSSFRichTextString(object2String(rsMap.get("CITY_NME"))));
			
			HSSFCell cell15 = hssfRow.createCell((short) seq++);
			cell15.setCellType(HSSFCell.CELL_TYPE_STRING);
//			cell.setEncoding(HSSFWorkbook.ENCODING_UTF_16);
			cell15.setCellValue(new HSSFRichTextString(object2String(rsMap.get("VEHICLE_REG_NBR"))));
			
			HSSFCell cell16 = hssfRow.createCell((short) seq++);
			cell16.setCellType(HSSFCell.CELL_TYPE_STRING);
//			cell.setEncoding(HSSFWorkbook.ENCODING_UTF_16);
			cell16.setCellValue(new HSSFRichTextString(object2String(rsMap.get("ASSET_MODEL_DSC"))));
			
			HSSFCell cell17 = hssfRow.createCell((short) seq++);
			cell17.setCellType(HSSFCell.CELL_TYPE_STRING);
//			cell.setEncoding(HSSFWorkbook.ENCODING_UTF_16);
			cell17.setCellValue(new HSSFRichTextString(object2String(rsMap.get("VIN_NBR"))));
			
			HSSFCell cell18 = hssfRow.createCell((short) seq++);
			cell18.setCellType(HSSFCell.CELL_TYPE_STRING);
//			cell.setEncoding(HSSFWorkbook.ENCODING_UTF_16);
			cell18.setCellValue(new HSSFRichTextString(object2String(rsMap.get("DEALER_NME"))));
	}
	
	
	private void generateConnectSheet(HSSFSheet sheet,List rsList,boolean smeFlag){
		ResourceBundle bundle = ResourceBundle.getBundle("workbench_strings", LocaleContextHolder.getLocale());
		int seq = 0;
		HSSFRow hssfRow = sheet.createRow((short) 0);
		if(smeFlag){
			HSSFCell cell = hssfRow.createCell((short) seq++);
			cell.setCellType(HSSFCell.CELL_TYPE_STRING);
			cell.setCellValue(new HSSFRichTextString("客户"));
			
		}else{
			//创建表头
			HSSFCell cell0 = hssfRow.createCell((short) seq++);
			cell0.setCellType(HSSFCell.CELL_TYPE_STRING);
			cell0.setCellValue(new HSSFRichTextString("合同号"));
		}
		HSSFCell cell1 = hssfRow.createCell((short) seq++);
		cell1.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell1.setCellValue(new HSSFRichTextString("联系人类型"));
		
		HSSFCell cell2 = hssfRow.createCell((short) seq++);
		cell2.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell2.setCellValue(new HSSFRichTextString("姓名"));
		
		HSSFCell cell3 = hssfRow.createCell((short) seq++);
		cell3.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell3.setCellValue(new HSSFRichTextString("身份证号"));
		
		HSSFCell cell4 = hssfRow.createCell((short) seq++);
		cell4.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell4.setCellValue(new HSSFRichTextString("手机号码"));
		
		HSSFCell cell5 = hssfRow.createCell((short) seq++);
		cell5.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell5.setCellValue(new HSSFRichTextString("办公电话"));
		
		HSSFCell cell6 = hssfRow.createCell((short) seq++);
		cell6.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell6.setCellValue(new HSSFRichTextString("家庭电话"));
		
		HSSFCell cell7 = hssfRow.createCell((short) seq++);
		cell7.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell7.setCellValue(new HSSFRichTextString("催收电话"));
		
		HSSFCell cell8 = hssfRow.createCell((short) seq++);
		cell8.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell8.setCellValue(new HSSFRichTextString("其他电话"));
		
		HSSFCell cell9 = hssfRow.createCell((short) seq++);
		cell9.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell9.setCellValue(new HSSFRichTextString("家庭地址"));
		
		HSSFCell cell10 = hssfRow.createCell((short) seq++);
		cell10.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell10.setCellValue(new HSSFRichTextString("Mailing地址"));
		
		HSSFCell cell11 = hssfRow.createCell((short) seq++);
		cell11.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell11.setCellValue(new HSSFRichTextString("办公地址"));
		
		HSSFCell cell12 = hssfRow.createCell((short) seq++);
		cell12.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell12.setCellValue(new HSSFRichTextString("户口地址"));
		
		HSSFCell cell13 = hssfRow.createCell((short) seq++);
		cell13.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell13.setCellValue(new HSSFRichTextString("其他地址"));
		
		int rowIndex = 1;
		
		String tempCust ="";
		int s=1;
		int end = 1;
		
		for (int i =0;i<rsList.size();i++) {
			ListOrderedMap cCell = (ListOrderedMap) rsList.get(i);
			hssfRow = sheet.createRow((short) rowIndex++);
			generateConnectRow(hssfRow, cCell,smeFlag);
			String busId = object2String(cCell.get("CUSTID"));
			if(i==0){
				tempCust =busId;
			}
			if((!tempCust.equals(busId))){
				tempCust =busId;
				end=i;
				if(s!=end){
					CellRangeAddress region1 = new CellRangeAddress(s, end, (short) 0, (short) 0); //参数1：起始行 参数2：终止行 参数3：起始列 参数4：终止列   
					sheet.addMergedRegion(region1);
				}
				s =i+1;
			}
			if(i==rsList.size()-1&&i!=s+1){
				end=i+1;
				if(s!=end){
					CellRangeAddress region1 = new CellRangeAddress(s, end, (short) 0, (short) 0); //参数1：起始行 参数2：终止行 参数3：起始列 参数4：终止列   
					sheet.addMergedRegion(region1);
				}
			}
		}
		 
	}
	
	private void generateConnectRow(HSSFRow hssfRow,ListOrderedMap rsMap,boolean smeFlag){
		
		int seq = 0;
		if(smeFlag){
			HSSFCell cell = hssfRow.createCell((short) seq++);
			cell.setCellType(HSSFCell.CELL_TYPE_STRING);
//			cell.setEncoding(HSSFWorkbook.ENCODING_UTF_16);
			cell.setCellValue(new HSSFRichTextString(object2String(rsMap.get("CUSTNAME"))));
			
		}else{
			HSSFCell cell0 = hssfRow.createCell((short) seq++);
			cell0.setCellType(HSSFCell.CELL_TYPE_STRING);
//			cell.setEncoding(HSSFWorkbook.ENCODING_UTF_16);
			cell0.setCellValue(new HSSFRichTextString(object2String(rsMap.get("CONTRACT_NO"))));
		}
		HSSFCell cell1 = hssfRow.createCell((short) seq++);
		cell1.setCellType(HSSFCell.CELL_TYPE_STRING);
//		cell.setEncoding(HSSFWorkbook.ENCODING_UTF_16);
		cell1.setCellValue(new HSSFRichTextString(convertRoleType(rsMap.get("ROLE_CDE"))));
		
		HSSFCell cell2 = hssfRow.createCell((short) seq++);
		cell2.setCellType(HSSFCell.CELL_TYPE_STRING);
//		cell.setEncoding(HSSFWorkbook.ENCODING_UTF_16);
		cell2.setCellValue(new HSSFRichTextString(object2String(rsMap.get("BUSINESS_PARTNER_NME"))));
		
		HSSFCell cell3 = hssfRow.createCell((short) seq++);
		cell3.setCellType(HSSFCell.CELL_TYPE_STRING);
//		cell.setEncoding(HSSFWorkbook.ENCODING_UTF_16);
		cell3.setCellValue(new HSSFRichTextString(object2String(rsMap.get("BUSINESS_PARTNER_NBR"))));
		
		HSSFCell cell4 = hssfRow.createCell((short) seq++);
		cell4.setCellType(HSSFCell.CELL_TYPE_STRING);
//		cell.setEncoding(HSSFWorkbook.ENCODING_UTF_16);
		cell4.setCellValue(new HSSFRichTextString(object2String(rsMap.get("P_SHOUJI"))));
		
		HSSFCell cell5 = hssfRow.createCell((short) seq++);
		cell5.setCellType(HSSFCell.CELL_TYPE_STRING);
//		cell.setEncoding(HSSFWorkbook.ENCODING_UTF_16);
		cell5.setCellValue(new HSSFRichTextString(object2String(rsMap.get("P_BANGONG"))));
		
		HSSFCell cell6 = hssfRow.createCell((short) seq++);
		cell6.setCellType(HSSFCell.CELL_TYPE_STRING);
//		cell.setEncoding(HSSFWorkbook.ENCODING_UTF_16);
		cell6.setCellValue(new HSSFRichTextString(object2String(rsMap.get("P_JIATING"))));
		
		HSSFCell cell7 = hssfRow.createCell((short) seq++);
		cell7.setCellType(HSSFCell.CELL_TYPE_STRING);
//		cell.setEncoding(HSSFWorkbook.ENCODING_UTF_16);
		cell7.setCellValue(new HSSFRichTextString(object2String(rsMap.get("P_CUISHOU"))));
		
		HSSFCell cell8 = hssfRow.createCell((short) seq++);
		cell8.setCellType(HSSFCell.CELL_TYPE_STRING);
//		cell.setEncoding(HSSFWorkbook.ENCODING_UTF_16);
		cell8.setCellValue(new HSSFRichTextString(object2String(rsMap.get("P_QITA"))));
		
		HSSFCell cell9 = hssfRow.createCell((short) seq++);
		cell9.setCellType(HSSFCell.CELL_TYPE_STRING);
//		cell.setEncoding(HSSFWorkbook.ENCODING_UTF_16);
		cell9.setCellValue(new HSSFRichTextString(object2String(rsMap.get("A_JIATING"))));
		
		HSSFCell cell10 = hssfRow.createCell((short) seq++);
		cell10.setCellType(HSSFCell.CELL_TYPE_STRING);
//		cell.setEncoding(HSSFWorkbook.ENCODING_UTF_16);
		cell10.setCellValue(new HSSFRichTextString(object2String(rsMap.get("A_MAIL"))));
		
		HSSFCell cell11 = hssfRow.createCell((short) seq++);
		cell11.setCellType(HSSFCell.CELL_TYPE_STRING);
//		cell.setEncoding(HSSFWorkbook.ENCODING_UTF_16);
		cell11.setCellValue(new HSSFRichTextString(object2String(rsMap.get("A_BANGONG"))));
		
		HSSFCell cell12 = hssfRow.createCell((short) seq++);
		cell12.setCellType(HSSFCell.CELL_TYPE_STRING);
//		cell.setEncoding(HSSFWorkbook.ENCODING_UTF_16);
		cell12.setCellValue(new HSSFRichTextString(object2String(rsMap.get("A_HUKOU"))));
		
		HSSFCell cell13 = hssfRow.createCell((short) seq++);
		cell13.setCellType(HSSFCell.CELL_TYPE_STRING);
//		cell.setEncoding(HSSFWorkbook.ENCODING_UTF_16);
		cell13.setCellValue(new HSSFRichTextString(object2String(rsMap.get("A_QITA"))));
		
}
	
	private String replace(String value){
		if(value == null) return "";
		if(value.startsWith("&lt;")) return value.replaceAll("&lt;", "<");
		else if(value.startsWith("&gt;")) return value.replaceAll("&gt;", ">");
		return value;
	}
	
	private String object2String(Object o){
		return o != null ? o.toString() : null;
	}
	
	private String convertRoleType(Object o){
		String roleCode = object2String(o).trim();
		if("00003".equals(roleCode)){
			return "贷款人";
		}else if("00004".equals(roleCode)){
			return "共同借款人";
		}else if("00005".equals(roleCode)){
			return "担保人";
		}
		return null;
	}
	
	private static class RuleComparator implements Comparator{
		public int compare(Object o1, Object o2) {
			return(new Integer(((ISortAble)o1).getSeq())).compareTo(new Integer(((ISortAble) o2).getSeq()));
		}
	}
	
	public String getCashDeposit(Object all,Object percent){
		Double allAmt = all != null ? new Double(all.toString()) : 0;
		Double pcent = percent != null ? new Double(percent.toString()) : 0;
		return new Double(allAmt * pcent * 0.01).toString();
	}
	
	
	public List getContratList(String[] caseIds){
		SQL sqlStr = SQL.begin().sql("SELECT BUSINESS_PARTNER_NME,BUSINESS_PARTNER_ID ,CONTRACT_NO,OVERDUE_DD,FINANCED_AMT,CASH_DEPOSIT_PCT,CURR_RENTAL_ID,CONTRACT_START_DATE,")
		.sql(" CONTRACT_END_DATE,UNDUE_PRINCIPAL_AMT,OD_INTEREST_AMT,OD_PENALTY_AMT,OD_CHARGE_AMT,TOTAL_OD_AMT,RESIDUAL_TOTAL_AMT,")
		.sql(" STATE_NME,CITY_NME,VEHICLE_REG_NBR,ASSET_MODEL_DSC,VIN_NBR,DEALER_NME ")
		.sql(" FROM CM_CONTRACT_SUM WHERE CASE_ID ").in(caseIds)
		.sql(" order by BUSINESS_PARTNER_ID ").end();
		List sqlResultList = JdbcTemplateEx.getInstance().find(sqlStr);
		return sqlResultList;
	}
	
	public List getConnectInfoListSME(String[] caseIds){
		SQL sqlStr = SQL.begin().sql("SELECT A1.BUSINESS_PARTNER_NME,A1.BUSINESS_PARTNER_NBR,A1.BUSINESS_PARTNER_ID,A1.ROLE_CDE,A1.CONTRACT_NO,A2.P_SHOUJI,")
		.sql(" A2.P_BANGONG,A2.P_JIATING,A2.P_CUISHOU,A2.P_QITA,A3.A_JIATING,A3.A_MAIL,A3.A_BANGONG,A3.A_HUKOU,A3.A_QITA,A1.CUSTID FROM (")
		.sql(" SELECT BM.BUSINESS_PARTNER_NME,BM.BUSINESS_PARTNER_NBR,CC.* FROM BP_MAIN BM, (")
		.sql(" SELECT CCS.BUSINESS_PARTNER_ID as CUSTID,CB.BUSINESS_PARTNER_ID,CB.ROLE_CDE,CCS.CONTRACT_NO FROM CONTRACT_BP CB,CM_CONTRACT_SUM CCS ")
		.sql(" WHERE CB.CONTRACT_ID = CCS.CONTRACT_ID AND CB.ROLE_CDE IN('00003','00004','00005') AND CCS.CASE_ID ").in(caseIds)
		.sql(" ) CC WHERE BM.BUSINESS_PARTNER_ID = CC.BUSINESS_PARTNER_ID ) A1,")
		.sql(" (select business_partner_id,")
		.sql(" max(decode(phone_type_cde,'00003',phone_nbr,null)) as P_SHOUJI,")
		.sql(" max(decode(phone_type_cde,'00001',phone_nbr,null)) as P_BANGONG,")
		.sql(" max(decode(phone_type_cde,'00002',phone_nbr,null)) as P_JIATING,")
		.sql(" max(decode(phone_type_cde,'00008',phone_nbr,null)) as P_CUISHOU,")
		.sql(" max(decode(phone_type_cde,'00009',phone_nbr,null)) as P_QITA")
		.sql(" from BP_PHONE where phone_type_cde in ('00003','00001','00002','00008','00009') and business_partner_id IN ")
		.sql(" (SELECT CB.BUSINESS_PARTNER_ID FROM CONTRACT_BP CB,CM_CONTRACT_SUM CCS ")
		.sql(" WHERE CB.CONTRACT_ID = CCS.CONTRACT_ID AND CB.ROLE_CDE IN('00003','00004','00005') AND CCS.CASE_ID ").in(caseIds)
		.sql(" ) group by business_partner_id) A2,(select business_partner_id,")
		.sql(" max(decode(address_type_cde,'00002',building_nme,null)) as A_JIATING,")
		.sql(" max(decode(address_type_cde,'00001',building_nme,null)) as A_MAIL,")
		.sql(" max(decode(address_type_cde,'00003',building_nme,null)) as A_BANGONG,")
		.sql(" max(decode(address_type_cde,'00006',building_nme,null)) as A_HUKOU,")
		.sql(" max(decode(address_type_cde,'00007',building_nme,null)) as A_QITA")
		.sql(" from BP_ADDRESS where address_type_cde in ('00002','00001','00003','00006','00007') and ")
		.sql("  business_partner_id IN (SELECT CB.BUSINESS_PARTNER_ID FROM CONTRACT_BP CB,CM_CONTRACT_SUM CCS ")
		.sql(" WHERE CB.CONTRACT_ID = CCS.CONTRACT_ID AND CB.ROLE_CDE IN('00003','00004','00005') AND CCS.CASE_ID ").in(caseIds)
		.sql(" ) group by business_partner_id) A3 WHERE A1.BUSINESS_PARTNER_ID = A2.BUSINESS_PARTNER_ID AND ")
		.sql(" A2.BUSINESS_PARTNER_ID = A3.BUSINESS_PARTNER_ID").end();
		List sqlResultList = JdbcTemplateEx.getInstance().find(sqlStr);
		return sqlResultList;
	}
	public List getConnectInfoList(String[] caseIds,boolean smeFalg){
		if(!smeFalg){
			SQL sqlStr = SQL.begin().sql("SELECT A1.BUSINESS_PARTNER_NME,A1.BUSINESS_PARTNER_NBR,A1.BUSINESS_PARTNER_ID,A1.ROLE_CDE,A1.CONTRACT_NO,A2.P_SHOUJI,")
					.sql(" A2.P_BANGONG,A2.P_JIATING,A2.P_CUISHOU,A2.P_QITA,A3.A_JIATING,A3.A_MAIL,A3.A_BANGONG,A3.A_HUKOU,A3.A_QITA,A1.CUSTID FROM (")
					.sql(" SELECT BM.BUSINESS_PARTNER_NME,BM.BUSINESS_PARTNER_NBR,CC.* FROM BP_MAIN BM, (")
					.sql(" SELECT CCS.BUSINESS_PARTNER_ID as CUSTID,CB.BUSINESS_PARTNER_ID,CB.ROLE_CDE,CCS.CONTRACT_NO FROM CONTRACT_BP CB,CM_CONTRACT_SUM CCS ")
					.sql(" WHERE CB.CONTRACT_ID = CCS.CONTRACT_ID AND CB.ROLE_CDE IN('00003','00004','00005') AND CCS.CASE_ID ").in(caseIds)
					.sql(" ) CC WHERE BM.BUSINESS_PARTNER_ID = CC.BUSINESS_PARTNER_ID ) A1,")
					.sql(" (select business_partner_id,")
					.sql(" max(decode(phone_type_cde,'00003',phone_nbr,null)) as P_SHOUJI,")
					.sql(" max(decode(phone_type_cde,'00001',phone_nbr,null)) as P_BANGONG,")
					.sql(" max(decode(phone_type_cde,'00002',phone_nbr,null)) as P_JIATING,")
					.sql(" max(decode(phone_type_cde,'00008',phone_nbr,null)) as P_CUISHOU,")
					.sql(" max(decode(phone_type_cde,'00009',phone_nbr,null)) as P_QITA")
					.sql(" from BP_PHONE where phone_type_cde in ('00003','00001','00002','00008','00009') and business_partner_id IN ")
					.sql(" (SELECT CB.BUSINESS_PARTNER_ID FROM CONTRACT_BP CB,CM_CONTRACT_SUM CCS ")
					.sql(" WHERE CB.CONTRACT_ID = CCS.CONTRACT_ID AND CB.ROLE_CDE IN('00003','00004','00005') AND CCS.CASE_ID ").in(caseIds)
					.sql(" ) group by business_partner_id) A2,(select business_partner_id,")
					.sql(" max(decode(address_type_cde,'00002',building_nme,null)) as A_JIATING,")
					.sql(" max(decode(address_type_cde,'00001',building_nme,null)) as A_MAIL,")
					.sql(" max(decode(address_type_cde,'00003',building_nme,null)) as A_BANGONG,")
					.sql(" max(decode(address_type_cde,'00006',building_nme,null)) as A_HUKOU,")
					.sql(" max(decode(address_type_cde,'00007',building_nme,null)) as A_QITA")
					.sql(" from BP_ADDRESS where address_type_cde in ('00002','00001','00003','00006','00007') and ")
					.sql("  business_partner_id IN (SELECT CB.BUSINESS_PARTNER_ID FROM CONTRACT_BP CB,CM_CONTRACT_SUM CCS ")
					.sql(" WHERE CB.CONTRACT_ID = CCS.CONTRACT_ID AND CB.ROLE_CDE IN('00003','00004','00005') AND CCS.CASE_ID ").in(caseIds)
					.sql(" ) group by business_partner_id) A3 WHERE A1.BUSINESS_PARTNER_ID = A2.BUSINESS_PARTNER_ID AND ")
					.sql(" A2.BUSINESS_PARTNER_ID = A3.BUSINESS_PARTNER_ID").end();
					List sqlResultList = JdbcTemplateEx.getInstance().find(sqlStr);
					return sqlResultList;
		}else{
			SQL sqlStr = SQL.begin().sql("SELECT A1.CUSTID,A1.CUSTNAME,A1.BUSINESS_PARTNER_NME,A1.BUSINESS_PARTNER_NBR,A1.BUSINESS_PARTNER_ID,A1.ROLE_CDE,A2.P_SHOUJI,")
					.sql(" A2.P_BANGONG,A2.P_JIATING,A2.P_CUISHOU,A2.P_QITA,A3.A_JIATING,A3.A_MAIL,A3.A_BANGONG,A3.A_HUKOU,A3.A_QITA FROM (")
					.sql(" SELECT BM.BUSINESS_PARTNER_NME,BM.BUSINESS_PARTNER_NBR,CC.* FROM BP_MAIN BM, (")
					.sql(" SELECT distinct CCS.BUSINESS_PARTNER_ID as CUSTID,CCS.BUSINESS_PARTNER_NME as CUSTNAME,CB.BUSINESS_PARTNER_ID,CB.ROLE_CDE FROM CONTRACT_BP CB,CM_CONTRACT_SUM CCS ")
					.sql(" WHERE CB.CONTRACT_ID = CCS.CONTRACT_ID AND CB.ROLE_CDE IN('00003','00004','00005') AND CCS.CASE_ID ").in(caseIds)
					.sql(" ) CC WHERE BM.BUSINESS_PARTNER_ID = CC.BUSINESS_PARTNER_ID ) A1,")
					.sql(" (select business_partner_id,")
					.sql(" max(decode(phone_type_cde,'00003',phone_nbr,null)) as P_SHOUJI,")
					.sql(" max(decode(phone_type_cde,'00001',phone_nbr,null)) as P_BANGONG,")
					.sql(" max(decode(phone_type_cde,'00002',phone_nbr,null)) as P_JIATING,")
					.sql(" max(decode(phone_type_cde,'00008',phone_nbr,null)) as P_CUISHOU,")
					.sql(" max(decode(phone_type_cde,'00009',phone_nbr,null)) as P_QITA")
					.sql(" from BP_PHONE where phone_type_cde in ('00003','00001','00002','00008','00009') and business_partner_id IN ")
					.sql(" (SELECT CB.BUSINESS_PARTNER_ID FROM CONTRACT_BP CB,CM_CONTRACT_SUM CCS ")
					.sql(" WHERE CB.CONTRACT_ID = CCS.CONTRACT_ID AND CB.ROLE_CDE IN('00003','00004','00005') AND CCS.CASE_ID ").in(caseIds)
					.sql(" ) group by business_partner_id) A2,(select business_partner_id,")
					.sql(" max(decode(address_type_cde,'00002',building_nme,null)) as A_JIATING,")
					.sql(" max(decode(address_type_cde,'00001',building_nme,null)) as A_MAIL,")
					.sql(" max(decode(address_type_cde,'00003',building_nme,null)) as A_BANGONG,")
					.sql(" max(decode(address_type_cde,'00006',building_nme,null)) as A_HUKOU,")
					.sql(" max(decode(address_type_cde,'00007',building_nme,null)) as A_QITA")
					.sql(" from BP_ADDRESS where address_type_cde in ('00002','00001','00003','00006','00007') and ")
					.sql("  business_partner_id IN (SELECT CB.BUSINESS_PARTNER_ID FROM CONTRACT_BP CB,CM_CONTRACT_SUM CCS ")
					.sql(" WHERE CB.CONTRACT_ID = CCS.CONTRACT_ID AND CB.ROLE_CDE IN('00003','00004','00005') AND CCS.CASE_ID ").in(caseIds)
					.sql(" ) group by business_partner_id) A3 WHERE A1.BUSINESS_PARTNER_ID = A2.BUSINESS_PARTNER_ID AND ")
					.sql(" A2.BUSINESS_PARTNER_ID = A3.BUSINESS_PARTNER_ID order by A1.CUSTID ").end();
					List sqlResultList = JdbcTemplateEx.getInstance().find(sqlStr);
					return sqlResultList;
		}
	}
}
