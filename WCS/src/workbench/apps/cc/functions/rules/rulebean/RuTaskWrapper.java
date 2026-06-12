package workbench.apps.cc.functions.rules.rulebean;

import java.util.Date;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import workbench.utils.DateUtils;

import net.atos.wcs.entity.task.RuTask;

public class RuTaskWrapper {
	protected Log logger = LogFactory.getLog(this.getClass());

	Date currentDate;

	RuTask ruTask;

	String taskType;
	
	Integer overdueDD;
	
	String riskLevel;
	
	int taskEnterDay;

	public String getTaskType() {
		return taskType;
	}

	public void setTaskType(String taskType) {
		this.taskType = taskType;
	}

	public RuTaskWrapper() {
		super();
	}

	public RuTask getRuTask() {
		return ruTask;
	}

	public void setRuTask(RuTask ruTask) {
		this.ruTask = ruTask;
	}

	public RuTaskWrapper(RuTask ruTask,Integer overdueDD,String riskLevel) {
		super();
		this.ruTask = ruTask;
		this.overdueDD = overdueDD;
		this.riskLevel = riskLevel;
	}
	
	public RuTaskWrapper(RuTask ruTask) {
		super();
		this.ruTask = ruTask;
	}

	public Date getCurrentDate() {
		return currentDate;
	}

	public void setCurrentDate(Date currentDate) {
		this.currentDate = currentDate;
	}
	
	public String getTaskCategoryId(){
		return this.ruTask.getTaskCategoryId() == null ? "NONE":"".equals(ruTask.getTaskCategoryId().trim())?"NONE":ruTask.getTaskCategoryId();
	}

	public int getTaskEnterDay() {
		return taskEnterDay;
	}

	public void setTaskEnterDay(int taskEnterDay) {
		this.taskEnterDay = taskEnterDay;
	}

	public Integer getOverdueDD() {
		return overdueDD;
	}

	public void setOverdueDD(Integer overdueDD) {
		this.overdueDD = overdueDD;
	}
	
	public int getPlacDate() {
		int ret = 0;
		// 获得当前时间
		
		long currentTime = DateUtils.getBusinessDate("0001").getTime();
//		if (this.currentDate != null) {
//			currentTime = this.currentDate.getTime();
//		}
		long placDt = this.getRuTask().getCreateTime().getTime();
		//计算差值 返回天数
		ret = (int) ((currentTime - placDt) / (1000 * 60 * 60 * 24));
		return ret;
	}
	
	public String getRiskLevel() {
		return riskLevel;
	}

	public void setRiskLevel(String riskLevel) {
		this.riskLevel = riskLevel;
	}
}
