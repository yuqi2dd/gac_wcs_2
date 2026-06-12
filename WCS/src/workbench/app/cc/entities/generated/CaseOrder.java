package workbench.app.cc.entities.generated;

public class CaseOrder {
	
	private long orderId;
	private String orderUser;   //´ßÊÕÔ±±àºÅ
	private String orderTaskId;  //ÈÎÎñ¶ÓÁÐ±àºÅ
	private String orderField;  //ÅÅÐò×Ö¶Î
	private String asceDesce;  //ÉýÐò½µÐò£º1£¬ÉýÐò£¬0£¬½µÐò
	
	public long getOrderId() {
		return orderId;
	}
	public void setOrderId(long orderId) {
		this.orderId = orderId;
	}
	public String getOrderUser() {
		return orderUser;
	}
	public void setOrderUser(String orderUser) {
		this.orderUser = orderUser;
	}
	public String getOrderTaskId() {
		return orderTaskId;
	}
	public void setOrderTaskId(String orderTaskId) {
		this.orderTaskId = orderTaskId;
	}
	public String getOrderField() {
		return orderField;
	}
	public void setOrderField(String orderField) {
		this.orderField = orderField;
	}
	public String getAsceDesce() {
		return asceDesce;
	}
	public void setAsceDesce(String asceDesce) {
		this.asceDesce = asceDesce;
	}
	

}
