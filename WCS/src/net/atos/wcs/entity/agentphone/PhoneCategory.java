package net.atos.wcs.entity.agentphone;
// default package

import java.util.Date;


/**
 * AgentPhone entity. @author MyEclipse Persistence Tools
 */

public class PhoneCategory  implements java.io.Serializable {


    // Fields    
	private String id;
    
	private String phoneNo;
     private String taskCategoryId;
     
	public String getPhoneNo() {
		return phoneNo;
	}
	public void setPhoneNo(String phoneNo) {
		this.phoneNo = phoneNo;
	}
	public String getTaskCategoryId() {
		return taskCategoryId;
	}
	public void setTaskCategoryId(String taskCategoryId) {
		this.taskCategoryId = taskCategoryId;
	}

	 public String getId() {
			return id;
		}
		public void setId(String id) {
			this.id = id;
		}
}