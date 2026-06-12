package workbench.app.cc.entities.generated;

import java.io.Serializable;
import java.sql.Timestamp;

public class CustomerField implements Serializable {
//	private String custnbr;
//	private String banknbr;
	
	private CustomerFieldId id;
	private String actionUser;
	private Timestamp modifyDatetime;
	private String customerComment;
	
	public CustomerField(){
		
	}
	
	public CustomerField(CustomerFieldId id,String actionUser,Timestamp modifyDatetime,String customerComment){
		this.id=id;
		this.actionUser=actionUser;
		this.modifyDatetime=modifyDatetime;
		this.customerComment=customerComment;
	}
	
	public String getActionUser() {
		return actionUser;
	}
	public void setActionUser(String actionUser) {
		this.actionUser = actionUser;
	}
	public Timestamp getModifyDatetime() {
		return modifyDatetime;
	}
	public void setModifyDatetime(Timestamp modifyDatetime) {
		this.modifyDatetime = modifyDatetime;
	}
	public String getCustomerComment() {
		return customerComment;
	}
	public void setCustomerComment(String customerComment) {
		this.customerComment = customerComment;
	}
	public CustomerFieldId getId() {
		return id;
	}
	public void setId(CustomerFieldId id) {
		this.id = id;
	}
	
	public String getBanknbr() {
		if (id==null)
			return null;
		return id.getBanknbr();
	}
	public void setBanknbr(String banknbr) {
		if (id==null)
			id = new CustomerFieldId();
		id.setBanknbr(banknbr);
	}
	
		public String getCustnbr(){
		if(id==null)
			return null;
		return id.getCustnbr();
	}

	public void setCustnbr(String custnbr){
		if(id==null)
			id= new CustomerFieldId();
		id.setCustnbr(custnbr);
	}
	
	

}
