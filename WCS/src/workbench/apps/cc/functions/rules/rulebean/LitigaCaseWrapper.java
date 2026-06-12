package workbench.apps.cc.functions.rules.rulebean;

import java.util.Date;

import workbench.utils.DateUtils;

import net.atos.wcs.entity.litiga.LitigaCase;

public class LitigaCaseWrapper {

	Date currentDate;
	
	LitigaCase litigaCase;
	Integer overdueDD;
	int repossDate;
	String taskType;
	Date repossInDate;
	
	public Date getRepossInDate() {
		return repossInDate;
	}

	public void setRepossInDate(Date repossInDate) {
		this.repossInDate = repossInDate;
	}

	public LitigaCaseWrapper(){
		super();
	}
	
	public LitigaCaseWrapper(LitigaCase litigaCase,Integer overdueDD,Date repossInDate){
		super();
		this.litigaCase = litigaCase;
		this.overdueDD = overdueDD;
		this.repossInDate = repossInDate;
	}
	
	public String getTaskType() {
		return taskType;
	}

	public void setTaskType(String taskType) {
		this.taskType = taskType;
	}
	
	public Date getCurrentDate() {
		return currentDate;
	}

	public void setCurrentDate(Date currentDate) {
		this.currentDate = currentDate;
	}
	
	public int getPlacDate() {
		int ret = 0;
		// 获得当前时间
		long currentTime = DateUtils.getBusinessDate("0001").getTime();
//		if (this.currentDate != null) {
//			//currentTime = this.currentDate.getTime();
//		}
		long placDt = this.getLitigaCase().getPlacDate().getTime();
		//计算差值 返回天数
		ret = (int) ((currentTime - placDt) / (1000 * 60 * 60 * 24));
		return ret;
	}
	
	public int getDueDate() {
		int ret = 0;
		// 获得当前时间
		long currentTime = DateUtils.getBusinessDate("0001").getTime();
//		if (this.currentDate != null) {
//			//currentTime = this.currentDate.getTime();
//		}
		if(this.getLitigaCase().getDueDate() == null){
			return 0;
		}
		long placDt = this.getLitigaCase().getDueDate().getTime();
		//计算差值 返回天数
		ret = (int) ((placDt - currentTime) / (1000 * 60 * 60 * 24));
		return ret;
	}
	
	public int getRepossDate(){
		int ret = 0;
		// 获得当前时间
		long currentTime = DateUtils.getBusinessDate("0001").getTime();
		if (this.currentDate != null) {
			//currentTime = this.currentDate.getTime();
		}
		if(getRepossInDate() == null){
			return 0;
		}
		long placDt = this.getRepossInDate().getTime();
		//计算差值 返回天数
		ret = (int)( (currentTime - placDt) / (1000 * 60 * 60 * 24));
		return ret;
	}

	public void setRepossDate(){
		
	}
	
	
	public LitigaCase getLitigaCase() {
		return litigaCase;
	}

	public void setLitigaCase(LitigaCase litigaCase) {
		this.litigaCase = litigaCase;
	}

	public Integer getOverdueDD() {
		return overdueDD;
	}

	public void setOverdueDD(Integer overdueDD) {
		this.overdueDD = overdueDD;
	}
}
