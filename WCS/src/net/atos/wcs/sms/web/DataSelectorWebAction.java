package net.atos.wcs.sms.web;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import net.atos.wcs.entity.dataselector.DataSelectorColumn;
import net.atos.wcs.entity.dataselector.DataSelectorRow;
import net.atos.wcs.entity.dataselector.DataSelectorTable;
import net.atos.wcs.sms.help.DataSelectorHelper;
import net.atos.wcs.sms.help.DataSelectorRoleHelper;
import net.atos.wcs.sms.help.Helper;
import net.atos.wcs.sms.help.SelectorCondition;

import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.TransactionCallback;
import org.springframework.transaction.support.TransactionTemplate;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.model.view.IPageViewer;
import workbench.core.model.view.Pager;
import workbench.core.services.BeanLoader;
import workbench.core.web.DaoWebAction;
import workbench.entities.constants.ContentConstants;
import workbench.exceptions.global.exceptions.Exceptions;

public class DataSelectorWebAction extends DaoWebAction{
	public Object actQuery(){
		List tableList = DataSelectorRoleHelper.getInstance().getTableList();
		DataSelectorTable sysTable = null;
		
		for(Iterator it=tableList.iterator();it.hasNext();){
			DataSelectorTable table = (DataSelectorTable)it.next();
			if(table.getTableType().equals("S")){
				sysTable = table;
				tableList.remove(table);
				break;
			}
		}
		this.setTransientVar("sysTable", sysTable);
		this.setTransientVar("custTable", tableList);
		return success();
	}
	public Object actPreAdd(){
		String token = Helper.genToken(this.getUserId(), "AddObDataSelector");
		setTransientVar("token", token);
		return success();
	}
	public Object actAdd(){
		String pageToken = request("token").stringValue();
		if(!Helper.isTokenOk(pageToken, this.getUserId() + "AddObDataSelector"))
			throw Exceptions.code("PageTokenError");
		String tableName = request("tableName").stringValue();
		
		Calendar cal = Calendar.getInstance();
		
		DataSelectorTable selectorTable = new DataSelectorTable();
		selectorTable.setTableName(tableName);
		selectorTable.setTableType("C");
		selectorTable.setModifyTime(new java.sql.Timestamp(cal.getTime().getTime()));
		
		HibernateTemplateEx.getInstance().save(selectorTable);
		HibernateTemplateEx.getInstance().flush();
		
		return actQuery();
	}
	
	//更新前方法进入
	public Object actPreUpdate(){
		String token = Helper.genToken(this.getUserId(), "AddObDataSelector");
		setTransientVar("token", token);
		String tableId = request("tableId").stringValue();
		DataSelectorTable selTable = (DataSelectorTable)HibernateTemplateEx.getInstance().get(DataSelectorTable.class, tableId);
		
		this.setTransientVar("table", selTable);
		return success();
	}
	public Object actUpdate(){
		String pageToken = request("token").stringValue();
		if(!Helper.isTokenOk(pageToken, this.getUserId() + "AddObDataSelector"))
			throw Exceptions.code("PageTokenError");
		String tableId = request("tableId").stringValue();
		String tableName = request("tableName").stringValue();
		
		Calendar cal = Calendar.getInstance();
		
		DataSelectorTable selTable = (DataSelectorTable)HibernateTemplateEx.getInstance().get(DataSelectorTable.class, tableId);
		
		selTable.setTableName(tableName);
		selTable.setModifyTime(new java.sql.Timestamp(cal.getTime().getTime()));
		
		HibernateTemplateEx.getInstance().update(selTable);
		HibernateTemplateEx.getInstance().flush();
		
		return actQuery();
	}
	public Object actRemove(){
		final String tableId = request("tableId").stringValue();
		
		PlatformTransactionManager transactionManager = (PlatformTransactionManager) BeanLoader.getBean("transactionManager");
		TransactionTemplate transactionTemplate = new TransactionTemplate(transactionManager);
		transactionTemplate.execute(new TransactionCallback(){
			public Object doInTransaction(TransactionStatus status) {
				List params = new ArrayList();
				params.add(tableId);
				SQL sql = new SQL("delete from OB_DATA_SELECTOR_COLUMN where TABLE_ID=?",params);
				JdbcTemplateEx.getInstance().update(sql);
				sql = new SQL("delete from OB_DATA_SELECTOR_ROW where TABLE_ID=?",params);
				JdbcTemplateEx.getInstance().update(sql);
				sql = new SQL("delete from OB_DATA_SELECTOR_TABLE where TABLE_ID=?",params);
				JdbcTemplateEx.getInstance().update(sql);
				return null;
			}
		});
			
		return actQuery();
	}
	
	//查询规则列表方法
	@SuppressWarnings("rawtypes")
	public Object actQueryTable(){
		String tableId = request("tableId").stringValue();
		
		DataSelectorTable selTable = (DataSelectorTable)HibernateTemplateEx.getInstance().get(DataSelectorTable.class, tableId);
		
		Map rows = DataSelectorRoleHelper.getInstance().getConditionsByTable(selTable);
		
		List conditionDef = DataSelectorRoleHelper.getSelectorConditions();
		
		this.setTransientVar("table", selTable);
		this.setTransientVar("conDef", conditionDef);
		this.setTransientVar("rows", rows);
		return success();
	}
	
	//添加前方法进入
	public Object actPreAddCon(){
		String token = Helper.genToken(this.getUserId(), "AddObDataSelector");
		setTransientVar("token", token);
				
		String tableId = request("tableId").stringValue();
		DataSelectorTable selTable = (DataSelectorTable)HibernateTemplateEx.getInstance().get(DataSelectorTable.class, tableId);
		List conditionDef = DataSelectorRoleHelper.getSelectorConditions();
		List resultList = actQueryModel(selTable.getTableType());
		this.setTransientVar("resultList", resultList);
		this.setTransientVar("table", selTable);
		this.setTransientVar("conDef", conditionDef);
		
		return success();
	}
	
	//查询模板内容
	public List actQueryModel(String tableType){
		String hql = "";
		if(ContentConstants.CONTENT_TYPE_SMS.equals(tableType)){//短信
			hql = "from ContentTemplate c WHERE c.contentType.contentTypeId='"+ ContentConstants.CONTENT_TYPE_SMS +"'";
		}else if(ContentConstants.CONTENT_TYPE_LETTER.equals(tableType)){//信函
			hql = "from FormatTemplate WHERE templateType = '"+ ContentConstants.CONTENT_TYPE_LETTER +"'";
		}
		SQL sql = new SQL(hql);
		List resultList = HibernateTemplateEx.getInstance().findByHQL(sql);
		return resultList;
	}
	
	
	public Object actAddCon() throws Exception{
		String pageToken = request("token").stringValue();
		if(!Helper.isTokenOk(pageToken, this.getUserId() + "AddObDataSelector"))
			throw Exceptions.code("PageTokenError");
		String tableId = request("tableId").stringValue();
		String obType = request("obType").stringValue();
		String rowResult = request("txt_Result").stringValue().trim();
		String r[] = rowResult.split(",");
		if(r==null || (r!=null&&r.length==0)) { 
			throw Exceptions.code("ob.RowResultLengthError");
		}
//		if(Helper.isNullOrEmpty(rowResult) || rowResult.getBytes("GBK").length>10){
//			throw Exceptions.code("ob.RowResultLengthError");
//		}
		
		//判断筛选结果是否已在该映射表中配置
//		List params = new ArrayList();
//		params.add(rowResult);
//		params.add(tableId);
//		SQL sql = new SQL("select 1 from DataSelectorRow r where r.rowResult=? and r.selectorTable.tableId=?",params);
//		List existsJob = HibernateTemplateEx.getInstance().findByHQL(sql);
//		if(existsJob.size() >0){
//			throw Exceptions.code("ob.RowResultExists");
//		}
		// 判断筛选结果代码是否与差错代码等相同
//		String cc = WfConstantsImpl.getInstance().value("OB_NOMATCHED_CODE");
//		String st = WfConstantsImpl.getInstance().value("SPE_LIST_CODE");
//		String ck = WfConstantsImpl.getInstance().value("COMP_LIST_CODE");
//		String rh = WfConstantsImpl.getInstance().value("RED_LIST_CODE");
//		if(cc.equals(rowResult)||st.equals(rowResult)||ck.equals(rowResult)||rh.equals(rowResult))
//			throw Exceptions.code("ob.RowResultMatchSysCode");
		
		Date date = new Date();
		DataSelectorRow row = new DataSelectorRow();
		row.setObType(obType);
		row.setRowResult(r[0]);
		row.setRowResultName(r[1]);
		row.setCreateTime(date);
		row.setModifyTime(date);
		
		List conditionColumnList = this.getRequestCondition(tableId);
		DataSelectorRoleHelper.getInstance().addSelectotCondition(conditionColumnList, tableId,row);
		
		return actQueryTable();
	}
	
	//更新前方法
	public Object actPreUpdateCon(){
		String token = Helper.genToken(this.getUserId(), "AddObDataSelector");
		setTransientVar("token", token);
				
		String tableId = request("tableId").stringValue();
		String rowId = request("rowId").stringValue();
		DataSelectorTable selTable = (DataSelectorTable)HibernateTemplateEx.getInstance().get(DataSelectorTable.class, tableId);
		List conditionDef = DataSelectorRoleHelper.getSelectorConditions();
		DataSelectorRow selRow = (DataSelectorRow)HibernateTemplateEx.getInstance().get(DataSelectorRow.class, rowId);
		
		Map colsMap = DataSelectorRoleHelper.getInstance().getConditionsByRow(rowId);
		List resultList = actQueryModel(selTable.getTableType());
		
		this.setTransientVar("resultList", resultList);
		this.setTransientVar("table", selTable);
		this.setTransientVar("row", selRow);
		this.setTransientVar("cols", colsMap);
		this.setTransientVar("conDef", conditionDef);
		
		return success();
	}
	public Object actUpdateCon(){
		String pageToken = request("token").stringValue();
		if(!Helper.isTokenOk(pageToken, this.getUserId() + "AddObDataSelector"))
			throw Exceptions.code("PageTokenError");
		String obType = request("obType").stringValue();
		String tableId = request("tableId").stringValue();
		String rowId = request("rowId").stringValue();
		String rowResult = request("txt_Result").stringValue().trim();
		String r[] = rowResult.split(",");
		if(r==null || (r!=null&&r.length==0)) { 
			throw Exceptions.code("ob.RowResultLengthError");
		}
//		String r[] = rowResult.split(",");
//		if(r==null || (r!=null&&r.length==0)) { 
//			throw Exceptions.code("ob.RowResultLengthError");
//		}
		
		//判断筛选结果是否已在该映射表中配置
//		List params = new ArrayList();
//		params.add(rowResult);
//		params.add(tableId);
//		params.add(rowId);
//		SQL sql = new SQL("select 1 from DataSelectorRow r where r.rowResult=? and r.selectorTable.tableId=? and r.rowId!=?",params);
//		List existsJob = HibernateTemplateEx.getInstance().findByHQL(sql);
//		if(existsJob.size() >0){
//			throw Exceptions.code("ob.RowResultExists");
//		}
//		// 判断筛选结果代码是否与差错代码等相同
//		String cc = WfConstantsImpl.getInstance().value("OB_NOMATCHED_CODE");
//		String st = WfConstantsImpl.getInstance().value("SPE_LIST_CODE");
//		String ck = WfConstantsImpl.getInstance().value("COMP_LIST_CODE");
//		String rh = WfConstantsImpl.getInstance().value("RED_LIST_CODE");
//		if(cc.equals(rowResult)||st.equals(rowResult)||ck.equals(rowResult)||rh.equals(rowResult))
//			throw Exceptions.code("ob.RowResultMatchSysCode");
		
		DataSelectorRow row = (DataSelectorRow)HibernateTemplateEx.getInstance().get(DataSelectorRow.class, rowId);
		
		row.setObType(obType);
		row.setRowResult(r[0]);
		row.setRowResultName(r[1]);
		
		List conditionColumnList = this.getRequestCondition(tableId);
		DataSelectorRoleHelper.getInstance().updateSelectotCondition(conditionColumnList,tableId, row);
		
		return actQueryTable();
	}
	
	//删除规则条件
	public Object actRemoveCon(){
		final String rowId = request("rowId").stringValue();
		
		PlatformTransactionManager transactionManager = (PlatformTransactionManager) BeanLoader.getBean("transactionManager");
		TransactionTemplate transactionTemplate = new TransactionTemplate(transactionManager);
		transactionTemplate.execute(new TransactionCallback(){
			public Object doInTransaction(TransactionStatus status) {
				List params = new ArrayList();
				params.add(rowId);
				SQL sql = new SQL("delete from CT_DATA_SELECTOR_COLUMN where ROW_ID=?",params);
				JdbcTemplateEx.getInstance().update(sql);
				sql = new SQL("delete from CT_DATA_SELECTOR_ROW where ROW_ID=?",params);
				JdbcTemplateEx.getInstance().update(sql);
				return null;
			}
		});
		return actQueryTable();
	}
	public List getRequestCondition(String tableId){
		List varList = new ArrayList();
		List conditionDef = DataSelectorRoleHelper.getSelectorConditions();
		for(Iterator it=conditionDef.iterator();it.hasNext();){
			SelectorCondition condition = (SelectorCondition)it.next();
			String val = request("txt_" + condition.getName()).stringValue();
			if(val== null || "".equals(val.trim()))
				continue;
			String ope = request("op_"+condition.getName()).stringValue();
			//修复bug：页面传参为“>=”或“<=”时转义保存至后台报异常
			if("&gt;=".equals(ope)){
				ope = ">=";
			}else if("&lt;=".equals(ope)){
				ope = "<=";
			}
			
			DataSelectorColumn selColumn = new DataSelectorColumn();
			selColumn.setColumnName(condition.getColumnName());
			selColumn.setColumnOperator(ope);
			selColumn.setColumnType(condition.getType());
			selColumn.setColumnValue(val.trim());
			selColumn.setTableId(tableId);
						
			varList.add(selColumn);
		}
		return varList;
	}
//	public Object actPreCustSelect(){
//		String token = ObHelper.genToken(this.getUserId(), "OBCustSelect");
//		setTransientVar("token", token);
//		actQuery();
//		int times = ObDataSelectorHelper.getCustSelectTimesLeft();
//		this.setTransientVar("selectTimes","您还可以进行" + times +"次二次数据筛选");
//		this.setTransientVar("selected", "N");
//		return success();
//	}
//	public Object actCustSelect(){
//		String pageToken = request("token").stringValue();
//		if(!ObHelper.isTokenOk(pageToken, this.getUserId() + "OBCustSelect"))
//			throw Exceptions.code("PageTokenError");
//		
//		int times = ObDataSelectorHelper.getCustSelectTimesLeft();
//		if(times <= 0)
//			throw Exceptions.code("ob.CustSelectOverTimes");
//		
//		String tableId = request("custSelectTable").stringValue();
//		if(tableId==null || tableId.equals(""))
//			throw Exceptions.code("ob.CustSelectError").param("No Selector Found");
//		DataSelectorTable selectorTable = (DataSelectorTable)HibernateTemplateEx
//			.getInstance().get(DataSelectorTable.class, tableId);
//		if(selectorTable == null)
//			throw Exceptions.code("ob..CustSelectError").param("No Selector Found");
//		try{
//			List resultList = ObDataSelectorHelper.doCustSelect(selectorTable,this.getUserId());
//			this.setTransientVar("resultList", resultList);
//			List tableList = new ArrayList();
//			tableList.add(selectorTable);
//			this.setTransientVar("custTable", tableList);
//			this.setTransientVar("selected", "Y");
//			
//			List posJobList = ObPositionJobHelper.getInstance().getTableList();
//			for(Iterator it=posJobList.iterator();it.hasNext();){
//				ObPositionJob job = (ObPositionJob)it.next();
//				if(job.getTableType().equals("S")){
//					posJobList.remove(job);
//					break;
//				}
//			}
//			this.setTransientVar("posJobList", posJobList);
//		}catch(Exception ex){
//			System.out.println(ex.getMessage());
//			ex.printStackTrace(System.out);
//			if(ex instanceof CommonException)
//				throw (CommonException)ex;
//			else
//				throw Exceptions.code("ob.CustSelectError").param(ex.getMessage());
//		}
//		return success();
//	}
//	public Object actGenerateData(){
//		try{
//			String tableId = request("obPositionJob").stringValue();
//			List list = ObDataSelectorHelper.generateCustData(this.getUserId());
//			ObPositionJobHelper.enableMap(tableId);
//			// send msg
//			Notice notice = new Notice();
//			notice.setTitle("外呼作业映射表已刷新");
//			notice.setBody("外呼作业映射表已刷新，请重新进入外呼案件处理模块");
//			notice.setCreateDatetime(DateUtils.getSysDate());
//			notice.setCreateUser(this.getUserId());
//			Calendar cal = Calendar.getInstance();
//			cal.add(Calendar.DAY_OF_MONTH, 1);
//			notice.setInvalidDate(cal.getTime());
//			EntityManager.getInstance().save(notice);
//			
//			this.setTransientVar("files", list);
//			return success();
//		}catch(Exception ex){
//			ex.printStackTrace(System.out);
//			throw Exceptions.code("ob.GenerateCustError").param(ex.getMessage());
//		}
//	}
	public Object actQueryUnmatch(){
		
		SQL cond = DataSelectorHelper.getInstance().getUnmatchCase();
		SQL appendCond = getAppendCond();
		if (appendCond != null) {
			if (cond == null) {
				cond = appendCond;
			} else {
				cond = cond.extend(appendCond);
			}
		}
		IPageViewer viewer = this.getEntityDao().list_usingDATASQL(cond);
		Pager pager = new Pager(viewer, 50);
		pager.setName(PAGER_NAME);
		thisObj.put(PAGER_NAME, pager);
		return success();
	}
}
