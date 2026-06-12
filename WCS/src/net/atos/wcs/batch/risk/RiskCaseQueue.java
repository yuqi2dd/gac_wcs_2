package net.atos.wcs.batch.risk;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.JdbcTemplateEx;

public class RiskCaseQueue {
	private LinkedList queue = null;
	private int queueSize = 0;
	private int processed = 0;
	private int maxRows = 800;
	
	public RiskCaseQueue(){
		SQL sql = SQL.begin().sql("SELECT CC.CASE_ID AS CASE_ID FROM CM_CASE_SUM CC where cc.display_Flag = 'Y'")
			.end();
		List list =  JdbcTemplateEx.getInstance().find(sql);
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
		int start = 0;
		LinkedList batchList = new LinkedList();
		List subList =new ArrayList();
		for (Iterator iterator = list.iterator(); iterator.hasNext();) {
			Map m = (Map)iterator.next();
			String caseId = m.get("CASE_ID").toString();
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
