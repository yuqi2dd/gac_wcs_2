package net.atos.wcs.batch.downAttachment;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import net.atos.wcs.CommonUtils;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.functions.sys.SysParamHandler;

/**
 *
 */

@SuppressWarnings({"rawtypes","unchecked"})
public class GetDownCaseQueue {

	private LinkedList queue = null;
	private int queueSize = 0;
	private int processed = 0;
	private int maxRows = 300; 
	protected final Log logger = LogFactory.getLog(getClass());
	public static final String RISK_LEVEL_L_MIN="RISK_LEVEL_L_MIN";
	public static final String RISK_LEVEL_L_MAX="RISK_LEVEL_L_MAX";
	public static final String RISK_LEVEL_H_MIN="RISK_LEVEL_H_MIN";
	public static final String RISK_LEVEL_H_MAX="RISK_LEVEL_H_MAX";
	public String getValidValue(String name){
		SQL sql = SQL.begin().sql("select PARAM_VALUE value from  sm_system_param  ssp where isvalid = 'Y' and param_name = ?" ,name).end();
		
		Map m = JdbcTemplateEx.getInstance().findFirst(sql);
		
		return m==null?"":(m.get("value")==null?"":(String)m.get("value"));
		
	}
	public GetDownCaseQueue(String busDate){
		int riskLevelLowMin =10;
		int riskLevelLowMax =20;
		int riskLevelHMin =1;
		int riskLevelHMax =10;
		String num =null;
		num = getValidValue(RISK_LEVEL_L_MIN);
		try{
			riskLevelLowMin = Integer.valueOf(num).intValue();
		}catch(Exception e){
			logger.error("RISK_LEVEL_L_MIN exception:"+e.getMessage(), e);
			riskLevelLowMin=10;
		}
		num =null;
		num =getValidValue(RISK_LEVEL_L_MAX);
		try{
			riskLevelLowMax = Integer.valueOf(num).intValue();
		}catch(Exception e){
			logger.error("RISK_LEVEL_L_MAX exception:"+e.getMessage(), e);
			riskLevelLowMax=20;
		}
		num =null;
		num =getValidValue(RISK_LEVEL_H_MIN);
		try{
			riskLevelHMin = Integer.valueOf(num).intValue();
		}catch(Exception e){
			logger.error("RISK_LEVEL_H_MIN exception:"+e.getMessage(), e);
			riskLevelHMin=1;
		}
		num =null;
		num =getValidValue(RISK_LEVEL_H_MAX);
		try{
			riskLevelHMax = Integer.valueOf(num).intValue();
		}catch(Exception e){
			logger.error("RISK_LEVEL_H_MAX exception:"+e.getMessage(), e);
			riskLevelHMax=10;
		}
		SQL sql = SQL.begin().sql("select cs.caseId from CaseSumNew cs where cs.displayFlag ='Y' and not exists (select 1 from ImageAttachment a where a.caseId= cs.caseId) ")
			.sql(" and ((cs.riskLevel in ('1','2') and cs.overdueDD between ? and ? ) ",riskLevelHMin,riskLevelHMax)
			.sql(" or (cs.riskLevel in ('3','4','5') and cs.overdueDD between ? and ? ))",riskLevelLowMin,riskLevelLowMax).end();
		List list =  HibernateTemplateEx.getInstance().findByHQL(sql);
		HibernateTemplateEx.getInstance().clear();
		queueSize = list.size();
		queue = splitIds(list);
		list.clear();
	}
	
	public List getIdList() {
		synchronized (queue) {
			if(queue.size() > 0){
				List idList= (List) queue.removeFirst();
				processed += idList.size();
				return idList;
			}
			else throw new NoSuchElementException();
		}
	}

	LinkedList splitIds(List list){
		LinkedList batchList = new LinkedList();
		List subList =new ArrayList();
		for (Iterator iterator = list.iterator(); iterator.hasNext();) {
			String caseId = (String) iterator.next();
			subList.add(caseId);
			if(subList.size()>=maxRows) {
				batchList.add(subList);
				subList=new ArrayList();
			}
		}
		if(subList.size()>0)
			batchList.add(subList);
		return batchList;
	}

	public int getQueueSize() {
		return queueSize;
	}

	public void setQueueSize(int queueSize) {
		this.queueSize = queueSize;
	}

	public int getProcessed() {
		return processed;
	}

	public void setProcessed(int processed) {
		this.processed = processed;
	}

	public int getMaxRows() {
		return maxRows;
	}

	public void setMaxRows(int maxRows) {
		this.maxRows = maxRows;
	}

	public void destroy(){
		if(this.queue != null)
			this.queue.clear();
	}
}