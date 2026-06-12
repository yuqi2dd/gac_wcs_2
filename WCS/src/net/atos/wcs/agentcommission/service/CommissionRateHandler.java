package net.atos.wcs.agentcommission.service;


import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFRichTextString;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.hibernate.HibernateException;
import org.hibernate.Session;

import net.atos.wcs.entity.agentcommission.CommissionRate;
import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.EntityDao;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.model.ds.EnumLoader;
import workbench.utils.DateUtils;
import workbench.utils.StringUtils;


public class CommissionRateHandler extends EntityDao {
	
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private static CommissionRateHandler _inst = null;
	private static Object _obj = new Object();
	private static Map placeType;
	public static CommissionRateHandler getInstance(){
		if(_inst == null){
			synchronized (_obj) {
				if(_inst == null)
					_inst = new CommissionRateHandler();
			}
		}
		return _inst;
	}

	public SQL getCommissionRateList(String agentId, String placType){
		SqlBuilder sql=SQL.begin().sql("select r.*,i.agent_name from PM_COMMISSION_RATE r left join BD_AGENT_INFOMATION i on r.agent_id=i.agent_id where 1=1");
		if(!StringUtils.isNullOrEmpty(agentId)){
			sql.sql("and r.agent_id=?", agentId);
		}
		if(!StringUtils.isNullOrEmpty(placType)){
			sql.sql("and r.plac_type=?", placType);
		}

		SQL querySql = sql.sql(" order by r.plac_Type,r.overdue_Min,r.reposs_Min ").end();
		return querySql;
	}
	

	public void addCommissionRate(CommissionRate c){
		 getHibernateTemplateEx().save(c);
		 HibernateTemplateEx.getInstance().flush();
		 HibernateTemplateEx.getInstance().clear();
	}
	public void updateCommissionRate(CommissionRate c){
		 getHibernateTemplateEx().update(c);
		 HibernateTemplateEx.getInstance().flush();
		 HibernateTemplateEx.getInstance().clear();
	}

	public CommissionRate getCommissionRateById(String id) {
		CommissionRate c =(CommissionRate) HibernateTemplateEx.getInstance().get(CommissionRate.class, id);
		return c;
	}

	public void delCommissionRateById(String id) {
		CommissionRate c =this.getCommissionRateById(id);
		if(c!=null){
			HibernateTemplateEx.getInstance().delete(c);
			HibernateTemplateEx.getInstance().flush();
			HibernateTemplateEx.getInstance().clear();
		}
	}

	public HSSFWorkbook getAllRateExcel() {
		SQL sql = getCommissionRateList(null, null);
		List l = JdbcTemplateEx.getInstance().find(sql);
		HSSFWorkbook book = new HSSFWorkbook();
		if(l!=null&&!l.isEmpty()){
			HSSFSheet sheet = book.createSheet("服务费计算基数");
			generateSheet(sheet, l);
		}
		return book;
	}

	@SuppressWarnings("unchecked")
	public Map getPlaceType(){
		if(placeType==null){
			placeType = new HashMap();
			placeType.put("A", "外包收全款");
			placeType.put("C", "外包收车");
			placeType.put("O", "外包收逾期款");
		}
		return placeType;
	}
	@SuppressWarnings("deprecation")
	private void generateHeard(HSSFSheet sheet){
		//创建表头
		int seq = 0;
		HSSFRow hssfRow = sheet.createRow((short) 0);

		HSSFCell cell0 = hssfRow.createCell((short) seq++);
		cell0.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell0.setCellValue(new HSSFRichTextString("外包公司名称"));

		HSSFCell cell1 = hssfRow.createCell((short) seq++);
		cell1.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell1.setCellValue(new HSSFRichTextString("外包公司代码"));
		
		HSSFCell cell2 = hssfRow.createCell((short) seq++);
		cell2.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell2.setCellValue(new HSSFRichTextString("外包类型"));
		
		HSSFCell cell3 = hssfRow.createCell((short) seq++);
		cell3.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell3.setCellValue(new HSSFRichTextString("外包类型编码"));
		
		HSSFCell cell4 = hssfRow.createCell((short) seq++);
		cell4.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell4.setCellValue(new HSSFRichTextString("委托当天的逾期天数(大于)"));
		
		HSSFCell cell5 = hssfRow.createCell((short) seq++);
		cell5.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell5.setCellValue(new HSSFRichTextString("委托当天的逾期天数(小于)"));
		
		HSSFCell cell6 = hssfRow.createCell((short) seq++);
		cell6.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell6.setCellValue(new HSSFRichTextString("收回款项/控制车辆的天数(大于)"));
		
		HSSFCell cell7 = hssfRow.createCell((short) seq++);
		cell7.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell7.setCellValue(new HSSFRichTextString("收回款项/控制车辆的天数(小于)"));
		
		HSSFCell cell8 = hssfRow.createCell((short) seq++);
		cell8.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell8.setCellValue(new HSSFRichTextString("外包费率"));
		
	}
	@SuppressWarnings("deprecation")
	private void generateSheet(HSSFSheet sheet, List l) {
		
		generateHeard(sheet);
		for (int i = 0; i < l.size(); i++) {
			Object o = l.get(i);
			if(o!= null){
				Map m = (Map)o;
				String agentId = m.get("AGENT_ID")==null?null:(String) m.get("AGENT_ID").toString();
				String placeType = m.get("PLAC_TYPE")==null?null:(String) m.get("PLAC_TYPE").toString();
				Map agentMap = EnumLoader.getInstance().loadByName("List", "agentList").getDataMap();
				if(!StringUtils.isNullOrEmpty(agentId) && !StringUtils.isNullOrEmpty(placeType)){
					String agentName = agentMap.get(agentId)==null?null:(String) agentMap.get(agentId);
					String palceName = getPlaceType().get(placeType)==null?null:(String) getPlaceType().get(placeType);
					
					BigDecimal overDueMin = m.get("OVERDUE_MIN")==null?null:(BigDecimal)m.get("OVERDUE_MIN");
					BigDecimal overDueMax = m.get("OVERDUE_MAX")==null?null:(BigDecimal)m.get("OVERDUE_MAX");
					BigDecimal repossMin = m.get("REPOSS_MIN")==null?null:(BigDecimal)m.get("REPOSS_MIN");
					BigDecimal repossMax = m.get("REPOSS_MAX")==null?null:(BigDecimal)m.get("REPOSS_MAX");
					BigDecimal rate = m.get("COMMISSION_RATE")==null?null:(BigDecimal)m.get("COMMISSION_RATE");
					
					HSSFRow hssfRow = sheet.createRow((short) i+1);
					int seq = 0;

					HSSFCell cell0 = hssfRow.createCell((short) seq++);
					cell0.setCellType(HSSFCell.CELL_TYPE_STRING);
					cell0.setCellValue(new HSSFRichTextString(agentName));

					HSSFCell cell1 = hssfRow.createCell((short) seq++);
					cell1.setCellType(HSSFCell.CELL_TYPE_STRING);
					cell1.setCellValue(new HSSFRichTextString(agentId));
					
					HSSFCell cell2 = hssfRow.createCell((short) seq++);
					cell2.setCellType(HSSFCell.CELL_TYPE_STRING);
					cell2.setCellValue(new HSSFRichTextString(palceName));
					
					HSSFCell cell3 = hssfRow.createCell((short) seq++);
					cell3.setCellType(HSSFCell.CELL_TYPE_STRING);
					cell3.setCellValue(new HSSFRichTextString(placeType));
					
					HSSFCell cell4 = hssfRow.createCell((short) seq++);
					cell4.setCellType(HSSFCell.CELL_TYPE_STRING);
					cell4.setCellValue(new HSSFRichTextString(overDueMin.toString()));
					
					HSSFCell cell5 = hssfRow.createCell((short) seq++);
					cell5.setCellType(HSSFCell.CELL_TYPE_STRING);
					cell5.setCellValue(new HSSFRichTextString(overDueMax.toString()));
					
					HSSFCell cell6 = hssfRow.createCell((short) seq++);
					cell6.setCellType(HSSFCell.CELL_TYPE_STRING);
					cell6.setCellValue(new HSSFRichTextString(repossMin.toString()));
					
					HSSFCell cell7 = hssfRow.createCell((short) seq++);
					cell7.setCellType(HSSFCell.CELL_TYPE_STRING);
					cell7.setCellValue(new HSSFRichTextString(repossMax.toString()));
					
					HSSFCell cell8 = hssfRow.createCell((short) seq++);
					cell8.setCellType(HSSFCell.CELL_TYPE_STRING);
					cell8.setCellValue(new HSSFRichTextString(rate.toString()));
				}
			}
		}
	}

	public List parseFile(File atmtFile, List errors) throws IOException {
		FileInputStream  input  =null;
		List a = new ArrayList();
		try{
			input = new FileInputStream(atmtFile);
			String filePath = atmtFile.getPath();
			int version =2003;
			if (filePath.endsWith(".xls"))
				version = 2003;
			else if (filePath.endsWith(".xlsx"))
				version = 2007;
			Workbook  book = null;
			InputStream stream=null;
			if (version == 2003) {
				stream = new FileInputStream(filePath);
				book = (Workbook) new HSSFWorkbook(stream);
			} else if (version == 2007) {
				book = (Workbook) new XSSFWorkbook(filePath);
			}
			Sheet sheet =  book.getSheetAt(0);
			int rowCount = sheet.getPhysicalNumberOfRows();
			HashMap<String, Object> dataMap = null;
			Date busDate = DateUtils.getSysDate();
			Map agentMap = EnumLoader.getInstance().loadByName("List", "agentList").getDataMap();
			for (int i = 1; i < rowCount; i++) {
				try {
					if(errors.size()>10){
						break;//
					}
					Row row = sheet.getRow(i);

					String agentName = row.getCell(Short.parseShort("0")).getStringCellValue();
					String agentId = row.getCell(Short.parseShort("1")).getStringCellValue();
					if(!agentName.equals(agentMap.get(agentId))){
						String errorStr="第"+i+"条记录数据外包公司代码和外包公司名称不一致，请修正后重试！";
						Map errorMap = new HashMap();
						errorMap.put("msg",errorStr);
						errors.add(errorMap);
						continue;
					}

				    String placName = row.getCell(Short.parseShort("2")).getStringCellValue();
				    String placType = row.getCell(Short.parseShort("3")).getStringCellValue();
				    if(!placName.equals(getPlaceType().get(placType))){
				    	String errorStr="第"+i+"条记录数据外包类型和外包类型不一致，请修正后重试！";
						Map errorMap = new HashMap();
						errorMap.put("msg",errorStr);
						errors.add(errorMap);
						continue;
				    }
				    Double overDueMin = getNumericCellValue(row.getCell(Short.parseShort("4")) );
				    Double overDueMax =  getNumericCellValue(row.getCell(Short.parseShort("5")) );
				    if(!compareDay(overDueMin.intValue(),overDueMax.intValue())){
				    	String errorStr="第"+i+"条记录数据逾期天数最小或者最大值小于0或者最大天数小于最小天数，请修正后重试！";
						Map errorMap = new HashMap();
						errorMap.put("msg",errorStr);
						errors.add(errorMap);
						continue;
				    }
				    Double repossMin =  getNumericCellValue(row.getCell(Short.parseShort("6")) );
				    Double repossMax =  getNumericCellValue(row.getCell(Short.parseShort("7")) );
				    if(!compareDay(overDueMin.intValue(),overDueMax.intValue())){
				    	String errorStr="第"+i+"条记录数据收回款项车辆天数最小值或者最大值小于0或者最大天数小于最小天数，请修正后重试！";
						Map errorMap = new HashMap();
						errorMap.put("msg",errorStr);
						errors.add(errorMap);
						continue;
				    }
				    Double rate =  getNumericCellValue(row.getCell(Short.parseShort("8")) );
					   
				    if(rate.compareTo(new Double(0.0))<0||rate.compareTo(new Double(100.0))>0){
				    	String errorStr="第"+i+"条记录数据佣金比率小于0或者大于100，请修正后重试！";
						Map errorMap = new HashMap();
						errorMap.put("msg",errorStr);
						errors.add(errorMap);
						continue;
				    }
				    CommissionRate c = new CommissionRate();
				    c.setAgentId(agentId);
					c.setPlacType(placType);
					c.setOverdueMin(overDueMin.intValue());
					c.setOverdueMax(overDueMax.intValue());
					c.setRepossMin(repossMin.intValue());
					c.setRepossMax(repossMax.intValue());
					c.setCommissionRate(rate);
					c.setInsertDt(busDate);
					a.add(c);
				} catch (Exception e) {
					logger.error("解析失败："+e.getMessage(), e);
					String errorStr="第"+i+"条记录数据有误："+e.getMessage()+"，请修正后重试！";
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
		return a;
	}
	
	private boolean compareDay(int min,int max){
		boolean result = true;
		if(min<0||max<0||max<min){
			result = false;
		}
		return result;
	}
	
	private Double getNumericCellValue(Cell hssfCell){ 
		if(hssfCell==null) 
			return 0.0;
		if(hssfCell.getCellType() == hssfCell.CELL_TYPE_NUMERIC){    
			return   hssfCell.getNumericCellValue();    
		}else if (hssfCell.getCellType() ==hssfCell.CELL_TYPE_STRING){  
			return Double.valueOf(hssfCell.getStringCellValue());  
		}else{    
			return Double.valueOf( hssfCell.getStringCellValue());    
		}    
	}
	public void batchSave(final List m) {
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
			public Object doInHibernate(Session session) throws HibernateException {
				String biz_id = DateUtils.getBusinessDate("yyyyMMddHHmmss", "0001");
				SQL sql  = SQL.begin().sql("insert into PM_COMMISSION_RATE_HIS(ID,PLAC_TYPE,COMMISSION_RATE,OVERDUE_MIN,OVERDUE_MAX,REPOSS_MIN,REPOSS_MAX,INSERT_DT,UPDATE_DT,biz_id) select ID,PLAC_TYPE,COMMISSION_RATE,OVERDUE_MIN,OVERDUE_MAX,REPOSS_MIN,REPOSS_MAX,INSERT_DT,UPDATE_DT,'"+biz_id+"'  from PM_COMMISSION_RATE ").end();
				JdbcTemplateEx.getInstance().update(sql);
				SQL hql = SQL.begin().sql("delete from CommissionRate ").end();
				HibernateTemplateEx.getInstance().executeUpdate(hql);
				
				;
				for (int i = 0; i < m.size(); i++) {
					HibernateTemplateEx.getInstance().save(m.get(i));
					if(i%100==0){
						HibernateTemplateEx.getInstance().flush();
						HibernateTemplateEx.getInstance().clear();
					}
				}
				HibernateTemplateEx.getInstance().flush();
				HibernateTemplateEx.getInstance().clear();
				return null;
			}
		});
	}
}
