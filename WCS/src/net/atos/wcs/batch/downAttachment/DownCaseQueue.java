package net.atos.wcs.batch.downAttachment;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.NoSuchElementException;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;

/**
 *
 */

@SuppressWarnings({"rawtypes","unchecked"})
public class DownCaseQueue {

	private LinkedList queue = null;
	private int queueSize = 0;
	private int processed = 0;
	private int maxRows = 300;
	
	public DownCaseQueue(){
		SQL sql = SQL.begin().sql("select a.id from ImageAttachment a where a.downloadStatus !='Y' ")
			.end();
		
		List list =  HibernateTemplateEx.getInstance().findByHQL(sql);
		HibernateTemplateEx.getInstance().clear();
		System.out.println("wusj--DownCaseQueue--list=" + list);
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