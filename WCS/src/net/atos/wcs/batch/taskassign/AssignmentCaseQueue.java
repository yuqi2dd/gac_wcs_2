/*
 * Created on Jun 6, 2007
 *
 * Copyright 2006-2007 Atos Origin. All rights reserved.
 *
 */
package net.atos.wcs.batch.taskassign;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.NoSuchElementException;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;

/**
 * @author Ivan Yang
 *
 */
public class AssignmentCaseQueue {

	private LinkedList queue = null;
	private int queueSize = 0;
	private int processed = 0;
	private int maxRows = 800;
	
	public AssignmentCaseQueue(Date bizDate){
		//List list =  HibernateTemplateEx.getInstance().find("select cs.caseId from CaseSum cs, MyCase c where cs.caseId = c.caseId and ( cs.displayFlag != 'N' or c.statusId != '0090' ) order by cs.totalOdAmt desc");
		//SQL sql = SQL.begin().sql("select cs.caseId from CaseSum cs, MyCase c where cs.caseId = c.caseId and c.taskCount=0 and trunc(c.lastAssignDate,'DD')<trunc(?,'DD') and ( cs.displayFlag != 'N' or c.statusId != '0090' ) order by cs.totalOdAmt desc",bizDate)
		SQL sql = SQL.begin().sql("select cs.caseId from CaseSumNew cs, MyCase c where cs.caseId = c.caseId and (trunc(c.lastAssignDate,'DD')<trunc(?,'DD') or c.lastAssignDate is null) and cs.displayFlag ='Y' order by (case cs.balloonRestructureStatus when 'T' then 0 else 1 end) asc ,cs.totalOdAmt desc,cs.overdueDD desc",bizDate)
			.end();
		
		//修改分案逻辑，增加百灵案件数量金额分配均衡
		
		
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
		int start = 0;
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