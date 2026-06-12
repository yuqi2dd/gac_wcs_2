/*
 * Created on Mar 23, 2007
 *
 * Copyright 2006-2007 Atos Origin. All rights reserved.
 *
 */
package workbench.apps.cc.functions.agent.task;

import java.math.BigDecimal;
import java.util.Calendar;
import java.util.Date;
import java.util.Iterator;

import workbench.apps.cc.functions.agent.services.AgentConstant;
import workbench.utils.DateUtils;

/**
 * 
 * @author Ivan Yang 2007-5-16
 */
public class CalcAssignPowerHelper implements AgentConstant {
	
	/**
	 * Change the date to specific month before or after, and then formatted to specific dateStr, 
	 * For example,
	 * Date :		2007-01-01
	 * Format: 		"yyyyMM"
	 * MonthDiff: 	1
	 * Result:   	2007-02
	 * 
	 * @param date
	 * @param monthDiff
	 * @return
	 */
	public static String getMonthStr(Date date, int monthDiff) {
		Calendar cal = Calendar.getInstance();
		cal.setTime(date);
		cal.add(Calendar.MONTH, monthDiff);
		return DateUtils.format(cal.getTime(), MONTH_FORMAT);
	}
	
	/**
	 * 
	 * @param branch	分行
	 * @param hand		手别
	 * @param agentId	委外机构
	 * @return
	 */
	public static String generateKey(String branch, Integer hand, String agentId, String month){
		return branch.trim() + "|" + hand.toString() + "|" + agentId.trim() + "|" + month;
	}
	
	/**
	 * 
	 * @param branch	分行
	 * @param hand		手别
	 * @return
	 */
	public static String generateKey(String branch, Integer assignHand, Integer hand){
		return branch.trim() + "|" + assignHand.toString() + "|" + hand.toString();
	}

	public static String generateKey(String branch, Integer hand){
		return branch.trim() + "|" + hand.toString();
	}
	
	public static BigDecimal calcTotalWeight(Iterator it){
		BigDecimal total = new BigDecimal(0);
		while (it.hasNext()) {
			total = total.add((BigDecimal) it.next());
		}
		return total;
	}
}
