package net.atos.wcs.app.collectionCode.web;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.text.ParseException;
import java.util.Date;
import java.util.HashMap;

import org.apache.commons.lang.StringUtils;
import org.hibernate.HibernateException;
import org.hibernate.Session;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.utils.DateUtils;
import net.atos.wcs.app.common.utils.JsonPager;
import net.atos.wcs.app.common.web.AppWebAction;
import net.atos.wcs.collectioncode.handler.CollectionHandler;
import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.collectioncode.CollectionCode;
import net.atos.wcs.entity.collectioncode.CustCollection;
//import net.atos.wcs.entity.collectioncode.LoseCollectionRecord;

public class AppCustCollectionWebAction extends AppWebAction{
	/**
	 * 列出行动代码列表
	 * */
	public Object actQuery(){
		HashMap<String, Object> result = new HashMap<String, Object>();
		try{
			;
			SQL sql_P = SQL.begin().sql("select cc.collection_code_id," +
					"cc.collection_code_name||'  '||cc.collection_code_comment  as collection_code_name " +
					"from ct_collection_code cc " +
					"where cc.code_type ='P' " +
					"order by decode(cc.is_common,'Y',1,2)").end();
			SQL sql_F = SQL.begin().sql("select cc.collection_code_id," +
					"cc.collection_code_name||'  '||cc.collection_code_comment  as collection_code_name " +
					"from ct_collection_code cc " +
					"where cc.code_type ='F' " +
					"order by decode(cc.is_common,'Y',1,2)").end();
			JsonPager pager_P = pager(sql_P);
			JsonPager pager_F = pager(sql_F);
			result.put("pager_P", pager_P);//电话类型行动代码列表
			result.put("pager_F", pager_F);//实地类型行动代码列表
			result.put("state", "001");
		}
		catch(Exception e){
	    		result.put("state", "000");
	    		result.put("msg", "查询行动代码异常："+e.getMessage());
	    		logger.error("查询行动代码异常：+"+e.getMessage(),e);
	    }
		paraseJsonDateFormatDefault(result);
		return finish();
		
	}
	
	/**
	 * 新增行动代码 接口
	 * */
	public Object actSave(){
		HashMap<String, Object> result = new HashMap<String, Object>();
		try{
			final String caseId = request("caseId").stringValue();
			final String taskId = request("taskId").stringValue();
			
			final String positionId = request("positionId").stringValue();
			final String userId = request("userId").stringValue();
			
			String collectionCodeId = request("collectionCodeId").stringValue();
			String notifyDStr = request("notifyDate").stringValue();
			String memo=request("memo").stringValue();
			String linkMan=request("linkMan").stringValue();
			String linkMethod=request("linkMethod").stringValue();
			String ptpAmountStr=request("ptpAmount").stringValue();
			String ptpDateStr = request("ptpDate").stringValue();
			Timestamp notifyDate = null;
			if(!notifyDStr.equals("")){
				try {
					Date d = DateUtils.parse(notifyDStr, DateUtils.DEFAULT_PATTERN_S);
					notifyDate = new Timestamp(d.getTime());
				} catch (ParseException e) {
					throw Exceptions.code("约会日期错误");
				}
			}
			
			if(collectionCodeId == null || collectionCodeId.equals(""))
				throw Exceptions.code("行动代码为空错误");
			
			final CustCollection custCollection = new CustCollection();
			custCollection.setCaseId(caseId);
			final CaseSumNew caseSum = (CaseSumNew)HibernateTemplateEx.getInstance().get(CaseSumNew.class, caseId);
			//final Position position = (Position)HibernateTemplateEx.getInstance().get(Position.class, positionId);
			CollectionCode collectionCode = CollectionHandler.getInstance().getCollectionCode(collectionCodeId);
			if(collectionCode!=null){
				custCollection.setCollectionCodeId(collectionCode.getCollectionCodeId());
				custCollection.setCollectionCodeName(collectionCode.getCollectionCodeName());
				custCollection.setCollectionCodeComment(collectionCode.getCollectionCodeComment());
				if("Y".equals(collectionCode.getIsPtpAmount())){
					ptpAmountStr = StringUtils.trim(ptpAmountStr);
					Date ptpDate = null;
					try {
						ptpDate = DateUtils.parse(ptpDateStr, DateUtils.DEFAULT_PATTERN_S);
					}catch (ParseException e) {
						throw Exceptions.code("承诺日期错误");
					}
					BigDecimal ptpAmount = null;
					try{
						ptpAmount = new BigDecimal(ptpAmountStr);
					}catch (Exception e) {
						throw Exceptions.code("承诺金额错误");
					}
					custCollection.setPtpFlag("Y");
					custCollection.setCommitAmount(ptpAmount);
					custCollection.setCommitDate(ptpDate);
					custCollection.setIsfinished("N");
				}else{
					custCollection.setPtpFlag("N");
					custCollection.setIsfinished("Y");
					custCollection.setCloseDatetime(DateUtils.getBusinessTimestamp("0001"));
				}
				custCollection.setCollectionComment(memo);
				custCollection.setCollectionUser(userId);
				custCollection.setContactPerson(linkMan);
				custCollection.setContactType(linkMethod);
				custCollection.setContractNo(caseSum.getContractNo());
				custCollection.setNotifyTime(notifyDate);
				custCollection.setPositionId(positionId);
				custCollection.setTaskId(taskId);
				custCollection.setCreateDatetime(DateUtils.getSysTimestamp());//改为下行动代码操作系统当前时间 2017-08-17
				custCollection.setContractId(caseSum.getContractId());
			
				HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
				
					public Object doInHibernate(Session session) throws HibernateException {
						CollectionHandler.getInstance().custom(custCollection);
						CollectionHandler.getInstance().update(custCollection, caseId, taskId, positionId, userId, null);
						
						return null;
					}
				});
				result.put("state", "001");
			}else{
				throw Exceptions.code("没有匹配的行动代码");
			}
		}catch(Exception e){
	    		result.put("state", "000");
	    		result.put("msg", "添加行动代码异常："+e.getMessage());
	    		e.printStackTrace();
	    }
		paraseJsonDateFormatDefault(result);
		return finish();
	}

}
