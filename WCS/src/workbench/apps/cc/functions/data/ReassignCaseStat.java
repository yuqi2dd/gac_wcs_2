/*
 * Created on Jun 6, 2007
 *
 * Copyright 2006-2007 Atos Origin. All rights reserved.
 *
 */
package workbench.apps.cc.functions.data;

/**
 * @author Ivan Yang
 *
 */
public class ReassignCaseStat {

	private int newCaseCount = 0;
	private int updateCaseCount = 0;
	private int satisfiedCaseCount = 0;
	private int errorCaseCount = 0;
	
	public int getNewCaseCount() {
		return newCaseCount;
	}
	public void addNewCaseCount() {
		this.newCaseCount++;
	}
	public int getSatisfiedCaseCount() {
		return satisfiedCaseCount;
	}
	public void addSatisfiedCaseCount() {
		this.satisfiedCaseCount++;
	}
	public void addErrorCaseCount() {
		this.errorCaseCount++;
	}
	public int getUpdateCaseCount() {
		return updateCaseCount;
	}
	public void addUpdateCaseCount() {
		this.updateCaseCount++;
	}
	
	public int getErrorCaseCount() {
		return errorCaseCount;
	}
	public void add(ReassignCaseStat stat){
		newCaseCount += stat.getNewCaseCount();
		updateCaseCount += stat.getUpdateCaseCount();
		satisfiedCaseCount += stat.getSatisfiedCaseCount();
		errorCaseCount += stat.getErrorCaseCount();
	}
	
}
