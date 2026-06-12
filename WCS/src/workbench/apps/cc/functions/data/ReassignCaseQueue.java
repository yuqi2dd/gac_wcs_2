/*
 * Created on Jun 6, 2007
 *
 * Copyright 2006-2007 Atos Origin. All rights reserved.
 *
 */
package workbench.apps.cc.functions.data;

import java.math.BigInteger;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.NoSuchElementException;

import workbench.core.ext.hibernate.HibernateTemplateEx;

/**
 * @author Ivan Yang
 *
 */
public class ReassignCaseQueue {

	private LinkedList queue = null;
	private int queueSize = 0;
	private int processed = 0;
	private int maxRows = 1000;
	
	public ReassignCaseQueue(){
		List list =  HibernateTemplateEx.getInstance().find("select cs.caseId from CaseSum cs");
		HibernateTemplateEx.getInstance().clear();
		queueSize = list.size();
		queue = splitIds(list);
		list.clear();
	}
	
	public IdBean getIdBean() throws NoSuchElementException{
		synchronized (queue) {
			if(queue.size() > 0){
				IdBean bean = (IdBean) queue.removeFirst();
				processed += bean.getCount();
				return bean;
			}
			else throw new NoSuchElementException();
		}
	}

	private LinkedList splitIds(List list){
		
		LinkedList idList = new LinkedList(list);
		Collections.sort(idList, new Comparator(){
			BigInteger b1 = null;
			BigInteger b2 = null;
			public int compare(Object o1, Object o2) {
				b1 = new BigInteger(o1.toString().trim());
				b2 = new BigInteger(o2.toString().trim());
				return b2.compareTo(b1);
			}
		});
		
		LinkedList batchList = new LinkedList();
		String start = null;
		String end = null;
		int count = 0;
		
		for (Iterator iter = idList.iterator(); iter.hasNext();) {
			end = (String) iter.next();
			if(start == null) start = end;
			count++;
			if(count >= maxRows){
				batchList.addLast(new IdBean(start, end, count));
				start = null;
				end = null;
				count = 0;
			}
		}
		if(start != null) batchList.addLast(new IdBean(start, end, count));
		return batchList;
	}


	public static class IdBean{
		
		private String start;
		private String end;
		private int count;
		/**
		 * @param end
		 * @param start
		 */
		public IdBean(String end, String start, int count) {
			super();
			this.end = end;
			this.start = start;
			this.count = count;
		}
		
		public String getEnd() {
			return end;
		}
		public void setEnd(String end) {
			this.end = end;
		}
		public String getStart() {
			return start;
		}
		public void setStart(String start) {
			this.start = start;
		}
		public int getCount() {
			return count;
		}
		public void setCount(int count) {
			this.count = count;
		}
	}


	public int getProcessed() {
		return processed;
	}

	public int getQueueSize() {
		return queueSize;
	}

	public int getMaxRows() {
		return maxRows;
	}

	public void setMaxRows(int maxRows) {
		this.maxRows = maxRows;
	}
	
}
