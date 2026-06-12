package workbench.apps.cc.functions.rules.rulebean;

import java.util.Date;

import net.atos.wcs.entity.outsource.OutsourceCase;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import workbench.utils.DateUtils;

public class OutsourceCaseWrapper {
	protected Log logger = LogFactory.getLog(this.getClass());
	
	OutsourceCase outsourceCase;
	Integer overdueDD;
	
	Date currentDate;
	
	String taskType;
	
	public OutsourceCaseWrapper(){
		super();
	}
	
	public OutsourceCaseWrapper(OutsourceCase outsourceCase,Integer overdueDD){
		super();
		this.outsourceCase = outsourceCase;
		this.overdueDD = overdueDD;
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
//			currentTime = this.currentDate.getTime();
//		}
		long placDt = this.getOutsourceCase().getPlacDate().getTime();
		//计算差值 返回天数
		ret = (int)( (currentTime - placDt) / (1000 * 60 * 60 * 24));
		return ret;
	}
	
	public int getDueDate() {
		int ret = 0;
		// 获得当前时间
		long currentTime = DateUtils.getBusinessDate("0001").getTime();
//		if (this.currentDate != null) {
//			currentTime = this.currentDate.getTime();
//		}
		long duedt = this.getOutsourceCase().getDueDate().getTime();
		//计算差值 返回天数
		ret = (int) ((duedt - currentTime) / (1000 * 60 * 60 * 24));
		return ret;
	}
	
	public String getPlacType() {
		return this.outsourceCase.getPlacType() == null ? "NONE": "".equals(outsourceCase.getPlacType().trim())?"NONE":outsourceCase.getPlacType();
	}

	public OutsourceCase getOutsourceCase() {
		return outsourceCase;
	}

	public void setOutsourceCase(OutsourceCase outsourceCase) {
		this.outsourceCase = outsourceCase;
	}

	public Integer getOverdueDD() {
		return overdueDD;
	}

	public void setOverdueDD(Integer overdueDD) {
		this.overdueDD = overdueDD;
	}
}
