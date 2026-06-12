package net.atos.wcs.sms.help;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

import net.atos.wcs.entity.dataselector.DataSelectorColumn;
import net.atos.wcs.entity.dataselector.DataSelectorRow;
import net.atos.wcs.entity.dataselector.DataSelectorTable;

import org.dom4j.Element;
import org.hibernate.HibernateException;
import org.hibernate.Session;

import com.opensymphony.util.DataUtil;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.xml.dom4j.Dom4jUtils;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.utils.DateUtils;

public class DataSelectorRoleHelper {
	private static DataSelectorRoleHelper _instance = null;
	private static Object obj = new Object();
	private static List CONDITION_LIST = null;
	private final static String PATH = "/DataSelector.xml";
	
	public static DataSelectorRoleHelper getInstance(){
		if(_instance == null){
			synchronized (obj) {
				if(_instance == null)
					_instance = new DataSelectorRoleHelper();
			}
		}
		return _instance;
	}

	public List getTableList(){
		SQL sql = new SQL("from ObDataSelectorTable");
		return HibernateTemplateEx.getInstance().findByHQL(sql);
	}
	
	public void addSelectotCondition(final List conditions, String tableId,final DataSelectorRow row){
		this.generateSelectorRow(conditions, tableId, row);
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable(){
			public Object doInHibernate(final Session session) throws HibernateException {
				HibernateTemplateEx.getInstance().save(row);
				for(Iterator it=conditions.iterator();it.hasNext();){
					DataSelectorColumn column = (DataSelectorColumn)it.next();
					column.setRowId(row.getRowId());
					HibernateTemplateEx.getInstance().save(column);
				}
				return null;
			}
		});
	}
	public void updateSelectotCondition(final List conditions, String tableId,final DataSelectorRow row){
		this.generateSelectorRow(conditions, tableId, row);
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable(){
			public Object doInHibernate(final Session session) throws HibernateException {
				List params = new ArrayList();
				params.add(row.getRowId());
				SQL sql = new SQL("delete from DataSelectorColumn where rowId=?",params);
				HibernateTemplateEx.getInstance().executeUpdate(sql);
				HibernateTemplateEx.getInstance().update(row);
				for(Iterator it=conditions.iterator();it.hasNext();){
					DataSelectorColumn column = (DataSelectorColumn)it.next();
					column.setRowId(row.getRowId());
					HibernateTemplateEx.getInstance().save(column);
				}
				return null;
			}
		});
	}
	public DataSelectorRow generateSelectorRow(List conditions, String tableId,DataSelectorRow row){
		Calendar cal = Calendar.getInstance();
		DataSelectorTable selectorTable = new DataSelectorTable();
		selectorTable.setTableId(tableId);
		
		row.setDataSelectorTable(selectorTable);
		
		StringBuffer sb = new StringBuffer();
		Pattern pattern = Pattern.compile("[0-9]*");
		for(Iterator it=conditions.iterator();it.hasNext();){
			DataSelectorColumn column = (DataSelectorColumn)it.next();
			String columnName = column.getColumnName();
			char lastChar = columnName.charAt(columnName.length()-1);
			boolean flag = pattern.matcher(lastChar+"").matches();
			if(flag){
				columnName = columnName.substring(0,columnName.length()-1);
			}
			String query = this.generateWhere(column.getColumnType(),column.getColumnValue(),
					columnName,column.getColumnOperator());
			sb.append(" and " + query);
		}
		String where = sb.toString().substring(4);
		// 测试where条件是否合法，不合法将抛出异常
		this.testWhereSQL(where);
		row.setWhereSql(where);
		return row;
	}
	
	public String generateWhere(String type,String value,String column,String ope){
		try{
			String rtv = "";
			value = value.trim();
			String[] vals = value.split(",");
			java.text.SimpleDateFormat dateSDF = new java.text.SimpleDateFormat("yyyy-MM-dd");
			java.text.SimpleDateFormat timeSDF = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			
			if("Integer".equals(type) || "Long".equals(type)){
				if("between".equals(ope)){
					String v1 = vals[0].trim();
					String v2 = vals[1].trim();
					if("".equals(v1) || "".equals(v2))
						throw Exceptions.code("ob.TypeError").param(column);
					rtv = column + " between " + Integer.parseInt(v1) + " and "+ Integer.parseInt(v2);
				}else{
					if(vals.length > 1)
						throw Exceptions.code("ob.TypeError").param(column);
					rtv = column + " " + ope + " " +  Integer.parseInt(value);
				}
			}else if("Date".equals(type)){
				if("between".equals(ope)){
					Date date1 = dateSDF.parse(vals[0].trim());
					Date date2 = dateSDF.parse(vals[1].trim());
					rtv = column + " between '" + dateSDF.format(date1) + "' and '"+ dateSDF.format(date2) +"' ";
				}else{
					if(vals.length > 1)
						throw Exceptions.code("ob.TypeError").param(column);
					Date date = dateSDF.parse(value);
					rtv = column + " " + ope + " '" + dateSDF.format(date) +"' ";
				}
			}else if("BigDecimal".equals(type)){
				if("between".equals(ope)){
					BigDecimal dec1 = new BigDecimal(vals[0].trim());
					BigDecimal dec2 = new BigDecimal(vals[1].trim());
					
					rtv = column + " between " + dec1.toString() + " and "+ dec2.toString() +" ";
				}else{
					if(vals.length > 1)
						throw Exceptions.code("ob.TypeError").param(column);
					BigDecimal dec = new BigDecimal(value);
					rtv = column + " " + ope + " " + dec.toString();
				}
			}else if("Timestamp".equals(type)){
				if("between".equals(ope)){
					String v1 = vals[0].trim();
					String v2 = vals[1].trim();
					if(v1.length() <10)
						v1 = v1 + " 00:00:00";
					if(v2.length() <10)
						v2 = v2 + " 00:00:00";
					Date date1 = timeSDF.parse(v1);
					Date date2 = timeSDF.parse(v2);
					rtv = column + " between '" + timeSDF.format(date1) + "' and '"+ timeSDF.format(date2) +"' ";
				}else{
					if(vals.length > 1)
						throw Exceptions.code("ob.TypeError").param(column);
					Date date = timeSDF.parse(value);
					rtv = column + " " + ope + " " + "'" + timeSDF.format(date) +"' ";
				}
			}else{	//String // Edited by Derek @2011-08-12
				if(column.equals("TASK_STATUS_ID")){
					String v = "";
					for(int i=0;i<vals.length;i++){
						String s = vals[i].trim();
						if(!"".equals(s)){
							if(s.equals("0300")){
								v+= " or (TASK_STATUS_ID='0300' or (date(TASK_NOTIFY_DATE)=':bizDate' and TASK_STATUS_ID='0410'))";
							}else
								v+= " or TASK_STATUS_ID='" + s +"'";
						}
					}
					v = v.substring(4);
					rtv = "(" + v + ")";
				}else{
					if("in".equals(ope)||"not in".equals(ope)){
						String v = "";
						for(int i=0;i<vals.length;i++){
							String s = vals[i].trim();
							if(!"".equals(s))
								v += ",'" + s + "'";
						}
						v = v.substring(1);
						rtv = column + " " + ope + " (" + v + ")";
					}else{
						if(vals.length > 1)
							throw Exceptions.code("ob.TypeError").param(column);
						rtv = column + " " + ope + " '" + value +"'";
					}
				}
			}
			return rtv;
		}catch(Exception ex){
			System.out.println(ex.getMessage());
			ex.printStackTrace(System.out);
			throw Exceptions.code("ob.SelectorError");
		}
	}
	/**
	 * 验证where条件
	 * @param whereSQL
	 */
	private void testWhereSQL(String whereSQL){
		try{
			whereSQL = "select 1 from CM_CASE_SUM where " + whereSQL +" and rownum<2";
			// Edited by Derek @2011-08-12
			String bizDate = DateUtils.getBusinessDate("yyyy-MM-dd", "0001");
			whereSQL = whereSQL.replaceAll(":bizDate", bizDate);
			// end
			SQL sql = new SQL(whereSQL,null);
			JdbcTemplateEx.getInstance().find(sql);
		}catch(Exception ex){
			System.out.println(ex.getMessage());
			ex.printStackTrace(System.out);
			throw Exceptions.code("ob.SelectorError");
		}
	}
	public Map getConditionsByTable(DataSelectorTable table){
		Map conditionMap = new LinkedHashMap();
		Set rows = table.getRowList();
		List params = new ArrayList();
		params.add(table.getTableId());
		SQL sql = new SQL("from DataSelectorColumn where tableId=?",params);
		List columns = HibernateTemplateEx.getInstance().findByHQL(sql);
		for(Iterator it=rows.iterator();it.hasNext();){
			DataSelectorRow row = (DataSelectorRow)it.next();
			Map colMap = new HashMap();
			for(Iterator itCol=columns.iterator();itCol.hasNext();){
				DataSelectorColumn col = (DataSelectorColumn)itCol.next();
				if(col.getRowId().equals(row.getRowId())){
					colMap.put(col.getColumnName(), col);
					//columns.remove(col);
				}
			}
			conditionMap.put(row, colMap);
		}
		return conditionMap;
	}
	
	public Map getConditionsByRow(String rowId){
		List params = new ArrayList();
		params.add(rowId);
		SQL sql = new SQL("from DataSelectorColumn where rowId=?",params);
		List cols = HibernateTemplateEx.getInstance().findByHQL(sql);
		Map colsMap = new HashMap();
		for(Iterator it=cols.iterator();it.hasNext();){
			DataSelectorColumn c = (DataSelectorColumn)it.next();
			colsMap.put(c.getColumnName(), c);
		}
		return colsMap;
	}
	
	public synchronized  static List getSelectorConditions(){
		if(CONDITION_LIST == null){
			CONDITION_LIST = new ArrayList();
			Element node = Dom4jUtils.loadFromClassPath(PATH);

			List children = node.elements();
			for (Iterator it=children.iterator();it.hasNext();) {
				Element column = (Element) it.next();

				String name = column.attributeValue("name");
				String columnName = column.attributeValue("column");
				String des = column.attributeValue("des");
				String type = column.attributeValue("type");
				String need = column.attributeValue("need");
				//one row below Edited by derek @2011-03-09
				String singleLength = column.attributeValue("singleLength");
				if(singleLength == null)
					singleLength = "";
				
				List opeElements = column.elements();
				String[] operators = new String[opeElements.size()];
				int i=0;
				for(Iterator itOpe=opeElements.iterator();itOpe.hasNext();){
					operators[i++] = ((Element)itOpe.next()).getTextTrim();
				}
				SelectorCondition condition = new SelectorCondition();
				condition.setName(name);
				condition.setColumnName(columnName);
				condition.setDes(des);
				condition.setType(type);
				condition.setOperators(operators);
				//one row below Edited by derek @2011-03-09
				condition.setSingleLength(singleLength);
				if(need !=null&& "Y".equals(need))
					condition.setNeed(true);
				CONDITION_LIST.add(condition);
			}
		}
		return CONDITION_LIST;
	}
}
