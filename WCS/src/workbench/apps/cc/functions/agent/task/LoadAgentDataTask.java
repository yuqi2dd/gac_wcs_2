package workbench.apps.cc.functions.agent.task;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.ParseException;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.quartz.JobExecutionContext;

import workbench.app.cc.entities.generated.AgentDataNew;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.java.util.WorkbenchConfig;
import workbench.functions.quartznew.JobTask;
import workbench.utils.DateUtils;

public class LoadAgentDataTask extends JobTask {

	public static final String AGENT_DATA = "AGENT_DATA";
	private FileOutputStream out = null;
	private String path;
	int  goodCnt =0;
	private Integer maxBatchRows = new Integer(100);
	private LinkedList cacheList= new LinkedList();
	private HashMap  dataMap = new HashMap();

	private HashMap  agentMap = new HashMap();
	private int  rowNum;
	private boolean ok = true;
	public void run(JobExecutionContext context) throws Exception {
	 	//if(true)
	 	//return;
		clearAgentData();
		
		agentMap.clear();
	    agentMap = getAgentMap();
		
		dataMap.clear();
		cacheList.clear();
		   
		try {
			path = WorkbenchConfig.getWorkbenchPath(AGENT_DATA);
			out = new FileOutputStream(path + "/" + System.currentTimeMillis() + "_convert.log", false);
			File file = new File(path);
			File[] array = file.listFiles();
			for (int i = 0; i < array.length; i++) {
				if(!array[i].getName().toLowerCase().endsWith(".xls")) continue;
				System.out.println(array[i].getName());
				import2DB(array[i]);
			}
		} catch (Exception e) {
			throw e;
		} finally {
			if(out != null) out.close();
		}
	}

	private  void clearAgentData(){
		addMessage("Clearing  Agent Data Record");
			SQL delCuSql =  SQL.begin().sql("delete from pm_agent_data_new").end();
		addMessage("Cleared: "+JdbcTemplateEx.getInstance().update(delCuSql));
	}
	
	private HashMap getAgentMap(){
		HashMap map = new HashMap(0);
		
		SQL hql = new SQL("select agentCode, agentId from Agent");
		List list = HibernateTemplateEx.getInstance().findByHQL(hql);
		
		Object[] array = null;
		String agentCode = null;
		String agentId = null;
		for (Iterator iter = list.iterator(); iter.hasNext();) {
			 array  = (Object[]) iter.next();
			 agentCode =(String) array[0];
			 agentId = (String)array[1];
			if(agentCode.length() == 10){
				System.out.println(agentCode.substring(7)+"|" + agentCode);
				map.put(agentCode.substring(7), agentId);
			}
		}
		return map;
	 
	}
	
	private void import2DB(File file) throws FileNotFoundException, IOException, NumberFormatException, ParseException {
	
		FileInputStream  input = new FileInputStream(file);
		HSSFWorkbook book = new HSSFWorkbook(input);

	
		String tableName = book.getSheetName(0);
		HSSFSheet sheet = book.getSheet(tableName);
		int rowCount = sheet.getPhysicalNumberOfRows();
		
      
		AgentDataNew data = null;
		addMessage("loading " + file.getName());
		out.write(("导入文件：" + file.getName()+ "  开始\n").getBytes());
		goodCnt =0;
		for (int i = 0; i < rowCount; i++) {
			try {
				
				HSSFRow row = sheet.getRow(i);
				
			    if(getRowNumber(row.getCell(Short.parseShort("0"))) == 0){
			    	break;
			    }

				data = new AgentDataNew();
			    ok = true;
			    rowNum = i + 1; 
			    
                //委外日期
				data.setOperDate(getDate(row.getCell(Short.parseShort("3"))));//委外日期
				//委外序号
				data.setUniqSeqNum2(getString(row.getCell(Short.parseShort("4")), 30,"委外序号"));
				//手别信息
				data.setUniqSeqNum(getUniqSeqNum(getString(row.getCell(Short.parseShort("5")), 30,"手别字段")));
				data.setCardNum(getString(row.getCell(Short.parseShort("8")), 19,"卡号"));
				data.setAcctNbr(getString(row.getCell(Short.parseShort("10")), 19, "帐号"));
				data.setCurrency(getCurrency(row.getCell(Short.parseShort("13"))));
                
				//委外原始金额（即美元的显示美元，人民币显示的是人民币）
				data.setTaskAmt1(getTaskAmt1(getBigDecimal(row.getCell(Short.parseShort("14")))));
				//委外金额（转换为人民币）
				data.setTaskAmt3(getTaskAmt3(data.getCurrency(),
						   data.getTaskAmt1(),getBigDecimal(row.getCell(Short.parseShort("16")))));
                //T列为委外机构号， 系统的委外机构代码为后三位
				data.setAgentNo(getAgentNo(getString(row.getCell(Short.parseShort("19")), 3, "委外机构号")));
				

				if(ok){
					save(data);
				}else{
				    setError(data);
				}
			} catch (Exception e) {
				out.write(("行:" + (i + 1) + " 出错原因：" + e.getMessage() + "\n").getBytes());
				out.write(("\n").getBytes());
				e.printStackTrace();
			}
		}
	
		if(input != null)
			input.close();
		
		
		//save to dtabase
		flush();
		
		out.write(("Total Lines:" + rowNum + "  Error Lines:" + (rowNum -goodCnt) +"\n").getBytes());
		out.write(("Import File: " + file.getName()+ "  结束\n").getBytes());
		out.flush();
		
		addMessage("Total Lines:" + rowNum + "  Error Lines:" +(rowNum -goodCnt));
		addMessage("loaded " + file.getName());
		
	}
	
	private void flush(){
		

		for (Iterator iter = dataMap.values().iterator(); iter.hasNext();){
			SaveObject so =   (SaveObject)iter.next();
			if(so.isGood()){
				List tmpList = so.getDataList();
				goodCnt = goodCnt +  tmpList.size(); 
				cacheList.addAll(tmpList);
			}	

			if(cacheList.size()>= maxBatchRows.intValue()){
				batchSave(cacheList);
				cacheList.clear();
			}
		}
		
		batchSave(cacheList);
		cacheList.clear();
		dataMap.clear();
}
	
	private void batchSave(final List cacheList){
		HibernateTemplateEx hx = HibernateTemplateEx.getInstance();
		hx.runInTransaction(new HibernateRunnable(){
			public Object doInHibernate(Session session) throws HibernateException {
				AgentDataNew data = null;
				for (Iterator iter = cacheList.iterator(); iter.hasNext();) {
					data = (AgentDataNew) iter.next();
					HibernateTemplateEx.getInstance().save(data);
					}	
				return null;
			}
		});
		
		hx.flush();
		hx.clear();
	}
	
	private void save(AgentDataNew data){
		
		String key = data.getAcctNbr().trim()+"|"+data.getCardNum().trim();
		
		SaveObject tmpSo = (SaveObject)dataMap.get(key);
		if(tmpSo == null){
			SaveObject  so = new SaveObject();
			so.setGood(true);
			so.addList(data);
			dataMap.put(key, so);
		}else{
			if(tmpSo.isGood())
				tmpSo.addList(data);
		}
	}
	
	
   private void setError(AgentDataNew data){
	   String key = data.getAcctNbr().trim()+"|"+data.getCardNum().trim();
	   
	   SaveObject tmpSo = (SaveObject)dataMap.get(key);
	   
	   if(tmpSo == null){
			SaveObject  so = new SaveObject();
			so.setGood(false);
			so.addList(data);
			dataMap.put(key, so);
	   }else
		   tmpSo.setGood(false);
   }
 
   public BigDecimal getTaskAmt1(BigDecimal amt) throws IOException{
	   if(amt == null){
		   ok = false;
			out.write(("行:" + rowNum +"  ATM1金额值为空 \n").getBytes()); 
	   }
	   return amt;
   }
   public BigDecimal getTaskAmt3(String curreny, BigDecimal amt1, BigDecimal amt3) throws IOException{
	   
	   if( amt3!= null)
		   return amt3;
	   
	   if(amt1 != null && "156".equals(curreny)){
		  return amt1;
	   }
	   else{
		   ok = false;
   		   out.write(("行:" + rowNum +" 不是RMB并且ATM3金额值为空 \n").getBytes()); 
   		   return null;
	   }
   }
   
   
	public Date getDate(HSSFCell cell) throws Exception{
		Date date =null;
		if(cell == null) return null;
		String value = getString(cell);
		if(value == null || value.trim().length() == 0) {
			ok = false;
			out.write(("行:" + rowNum +"日期值为空\n").getBytes());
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
		 		out.write(("行:" + rowNum +"  日期值格式不对:" + value +"\n").getBytes());
			}
				return date;
		}
	}
	
	private int  getRowNumber(HSSFCell cell) throws Exception {
		String value = getString(cell);
		if(value == null ||"".equals(value) ){
			return  0;
		}
		return 1;
	}
	
	
	public String getUniqSeqNum(String value) throws Exception{
		
		if(value.indexOf("Y") == -1 && 
		   value.indexOf("E") == -1 &&
		   value.indexOf("S") == -1){
			ok = false;
			out.write(("行:" + rowNum +" 手别值不正确:" + value+ " 必须包含Y,E,S其中一个\n").getBytes());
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
	public String getString(HSSFCell cell, int maxLength, String fieldName) throws Exception, IOException {
		 String rs = null;
		 
		 if(cell == null ){
			ok = false;
			out.write(("行:" + rowNum + fieldName +" 值为空\n").getBytes());
			return  rs;
		 }
	
			 try {
				 rs = getString(cell).trim();
			 } catch (Exception e) {
				 // TODO Auto-generated catch block
				 
				 e.printStackTrace();
			 }
			 
		if(rs == null ||"".equals(rs)){
				ok = false;
				out.write(("行:" + rowNum + fieldName +" 值为空\n").getBytes());
				return  rs;	
		}
		//计算在数据库的可以使用的长度	 
		
		 if(calclDb2Len(rs) > maxLength) {
			 return rs.substring(0,maxLength);
			// ok = false;
			//out.write(("行:" + rowNum +  fieldName +" 字段"+ "值:|" + rs+"|" +"超长！最长为：" +maxLength + "\n").getBytes());
		}
		return rs;
	}
	
	public String getString(HSSFCell cell) {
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
	
 	private String getAgentNo(String value) throws Exception {
 		//if(value.endsWith(".0")) value = value.substring(0, value.length() - 2);
 		
 		if(value == null) return null; 
 		
 		String  agentNo = null; 
 		agentNo = (String)agentMap.get(value);
 		if(agentNo == null){
 			ok = false;
 			out.write(("行:" + rowNum +" 在委外机构表Agent找不到该机构" + value + "\n").getBytes());
 		}
 		
 		return agentNo;
 	}
	
	
	private String getCurrency(HSSFCell cell) throws Exception{
		String value = getString(cell);
		if(value == null){
			ok = false;
			out.write(("行:" + rowNum +" 币别值为空\n").getBytes());
			return null;
	}
		if(value.trim().toUpperCase().indexOf("RMB") != -1) return "156";
		if(value.trim().toUpperCase().indexOf("HKD") != -1) return "110";
		if(value.trim().toUpperCase().indexOf("US") != -1) return "840";
	
			ok = false;
			out.write(("行:" + rowNum +" 币别值非法:" + value.trim() +"\n").getBytes());
			return value;
	}

	public BigDecimal getBigDecimal(HSSFCell cell) throws IOException{
		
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
			// TODO Auto-generated catch block
			ok = false;
			out.write(("行:" + rowNum +" 金额格式不对:" +value + "\n").getBytes());
			e.printStackTrace();
			return null;
		}
		 
	}
	

	private int calclDb2Len(String  content){
		
		if(content ==null) return 0;
		 int len1 = (content.getBytes()).length ;
		  int len2 = content.length();
		  return (2*len1-len2);
	}
	
	public void rollBack(JobExecutionContext context) throws Exception {
		// TODO Auto-generated method stub
		cacheList.clear();
		dataMap.clear();
	}

	public class SaveObject{
		
		private  boolean good;
		
		private LinkedList dataList= new LinkedList();
		
		private void addList(AgentDataNew data){
				dataList.add(data);
		}

		public boolean isGood() {
			return good;
		}

		public void setGood(boolean good) {
			this.good = good;
		}

		public LinkedList getDataList() {
			return dataList;
		}

		public void setDataList(LinkedList dataList) {
			this.dataList = dataList;
		}
		
	}
	
}
