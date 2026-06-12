package net.atos.wcs.collectioncode.web;

import java.util.List;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Date;
import java.util.Map;

import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.apache.commons.lang.StringUtils;

import net.atos.wcs.collectioncode.handler.CollectionHandler;
import net.atos.wcs.entity.collectioncode.CollectionCode;
import net.atos.wcs.entity.collectioncode.CustCollection;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.web.WebContext;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.utils.DateUtils;

public class CustCollectionWebAction extends WebContext{
	
	public Object actSave(){
		final String caseId = request("caseId").stringValue();
		final String taskId = request("taskId").stringValue();
		String contractNo = request("contractNo").stringValue();
		String collectionCodeId = request("collectionCode").stringValue();
		String notifyDStr = request("notifyDate").stringValue();
		String contractId = request("contractId").stringValue();
		int rownum = request("rownum").intValue();//初始任务序号
		//final String currCategory = request("taskCategoryId").stringValue();
		
		Timestamp notifyDate = null;
		if(!notifyDStr.equals("")){
			try {
				Date d = DateUtils.parse(notifyDStr, DateUtils.DEFAULT_PATTERN_S);
				notifyDate = new Timestamp(d.getTime());
			} catch (ParseException e) {
				throw Exceptions.code("NOTIFY_DATE_ERROR");
			}
		}
		
		if(collectionCodeId == null || collectionCodeId.equals(""))
			throw Exceptions.code("COLLECTION_CODE_EMPTY");
		final String[] colCode = collectionCodeId.split(";");
		
		final CustCollection custCollection = new CustCollection();
		custCollection.setCaseId(caseId);
		CollectionCode collectionCode = (CollectionCode)HibernateTemplateEx.getInstance().get(CollectionCode.class, colCode[0]);
		custCollection.setCollectionCodeId(collectionCode.getCollectionCodeId());
		custCollection.setCollectionCodeName(collectionCode.getCollectionCodeName());
		custCollection.setCollectionCodeComment(collectionCode.getCollectionCodeComment());
		custCollection.setPtpFlag(colCode[1]);
		if(custCollection.getPtpFlag().equals("Y")){//ptp行动代码
			String ptpAmountStr = StringUtils.trim(request("ptpAmount").stringValue());
			String ptpDateStr = request("ptpDate").stringValue();
			Date ptpDate = null;
			try {
				ptpDate = DateUtils.parse(ptpDateStr, DateUtils.DEFAULT_PATTERN_S);
			} catch (ParseException e) {
				throw Exceptions.code("PTP_DATE_ERROR");
			}
			BigDecimal ptpAmount = null;
			try{
				ptpAmount = new BigDecimal(ptpAmountStr);
			}catch (Exception e) {
				throw Exceptions.code("PTP_AMOUNT_ERROR");
			}
			custCollection.setCommitAmount(ptpAmount);
			custCollection.setCommitDate(ptpDate);
			custCollection.setIsfinished("N");
			
		}
		
		else{
			
			custCollection.setIsfinished("Y");
			custCollection.setCloseDatetime(DateUtils.getBusinessTimestamp("0001"));
			
		}
		custCollection.setCollectionComment(request("memo").stringValue());
		custCollection.setCollectionUser(this.getUserId());
		custCollection.setContactPerson(request("linkMan").stringValue());
		custCollection.setContactType(request("linkMethod").stringValue());
		custCollection.setContractNo(contractNo);
		custCollection.setNotifyTime(notifyDate);
		custCollection.setPositionId(this.getPositionId());
		custCollection.setTaskId(taskId);
		custCollection.setCreateDatetime(DateUtils.getSysTimestamp());//改为下行动代码操作系统当前时间 2017-08-17
		custCollection.setContractId(new Long(contractId));
		final String positionId = this.getPositionId();
		final String currentUserId = this.getUserId();
		final List<Boolean> isCloseReview = new ArrayList<Boolean>();
		isCloseReview.add(false);
		
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
			
			public Object doInHibernate(Session session) throws HibernateException {
				CollectionHandler.getInstance().custom(custCollection);
				
				CollectionHandler.getInstance().update(custCollection, caseId, taskId, positionId, currentUserId, isCloseReview);
				return null;
			}
		});
		if (isCloseReview.get(0)) {
			this.setTransientVar("redirect", "/base/task/tasklist.jsp?objectName=TaskManager&objectEvent=QueryTaskList");
		} else {
			this.setTransientVar("redirect", this.request("REDIRECT_URL").stringValue());
			String type = request("type").stringValue();
			if(type!=null && type.equals("getNextTask")){
				this.setTransientVar("result", "getNextTask");
				this.setTransientVar("taskCategoryId", request("taskCategoryId").stringValue());
				//获取催收阶段
				SQL caseTypesql=SQL.begin().sql("select case_type_id from th_task_category where task_category_id=?",request("taskCategoryId").stringValue()).end();
				Map caseTypeMap=JdbcTemplateEx.getInstance().findFirst(caseTypesql);
				String caseType=(String) caseTypeMap.get("case_type_id");
				this.setTransientVar("caseType", caseType);
				
				this.setTransientVar("taskId", taskId);
				this.setTransientVar("rownum", rownum);
				this.setTransientVar("taskQueue", request("taskQueue").stringValue());
			}
			
		}
		
		return finish();
	}
	
	public Object actSkip(){
		final String caseId = request("caseId").stringValue();
		final String taskId = request("taskId").stringValue();
		String contractNo = request("contractNo").stringValue();
		String collectionCodeId = request("collectionCode").stringValue();
		String notifyDStr = request("notifyDate").stringValue();
		String contractId = request("contractId").stringValue();
		int rownum = request("rownum").intValue();//初始任务序号
		
			
		this.setTransientVar("redirect", this.request("REDIRECT_URL").stringValue());
		String type = request("type").stringValue();
		if(type!=null && type.equals("getNextTask")){
			this.setTransientVar("result", "getNextTask");
			this.setTransientVar("taskCategoryId", request("taskCategoryId").stringValue());
			//获取催收阶段
			SQL caseTypesql=SQL.begin().sql("select case_type_id from th_task_category where task_category_id=?",request("taskCategoryId").stringValue()).end();
			Map caseTypeMap=JdbcTemplateEx.getInstance().findFirst(caseTypesql);
			String caseType=(String) caseTypeMap.get("case_type_id");
			this.setTransientVar("caseType", caseType);
			
			this.setTransientVar("taskId", taskId);
			this.setTransientVar("rownum", rownum);
			this.setTransientVar("taskQueue", request("taskQueue").stringValue());
		}
		return finish();
	}
	
}
