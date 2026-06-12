package workbench.functions.channel.services;

import java.io.Serializable;

import workbench.entities.constants.MapEntity;

public class SMSContent extends MapEntity implements Serializable, IContent {

	private static final long serialVersionUID = 8108994962490029054L;

	private String mobilephone = null;

	private String smsContent = null;
	

	//private String mailType=null;

	public String getMobilephone() {
		return this.mobilephone;
	}

	public void setMobilephone(String mbphone) {
		this.mobilephone = mbphone;
	}

	public String getSmsContent() {
		return this.smsContent;
	}

	public void setSmsContent(String ct) {
		this.smsContent = ct;
	}
   public String toString(){
	   return "number:"+this.mobilephone+"|content:"+this.smsContent;
   }
	
     

}
