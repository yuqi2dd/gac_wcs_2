package workbench.apps.cc.functions.channel.service;

public interface IManualLetterVO {
	public String getCrdnbr();
	public void setCrdnbr(String crdnbr);
	public String getSendAddr();
	public void setSendAddr(String sendAddr);
	public String getSendCity();
	public void setSendCity(String sendCity);
	public String getSendZip();
	public void setSendZip(String sendZip);
	public String getDeliveryMethod();
	public void setDeliveryMethod(String deleveryMethod);
	public String getAddrType();
	public void setAddrType(String addrType);
	public String getTemplateId();
	public void setTemplateId(String templateId);
	
}
