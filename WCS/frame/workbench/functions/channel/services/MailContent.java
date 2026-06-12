package workbench.functions.channel.services;

import java.io.Serializable;

import workbench.entities.constants.ChannelConstants;
import workbench.entities.constants.MapEntity;

public class MailContent extends MapEntity implements Serializable, IContent {
	
	private static final long serialVersionUID = 5032659878370043977L;

	protected String EMail_Address = null;

	protected String EMail_Title = null;

	protected String EMail_Content = null;
	
	protected String fromAddress=null;
	protected String userName=null;
	protected String password=null;
	protected String displayName=null;
	protected String receiverName=null;
    protected String mailType=null;
    
    protected int channelType = ChannelConstants.VAR_CHANNELLOG_TYPE_MAIL;
    protected int addrType = ChannelConstants.VAR_CHANNELLOG_ADDR_MAIL;
    


	
	public int getChannelType() {
		return channelType;
	}

	public void setChannelType(int channelType) {
		this.channelType = channelType;
	}

	public int getAddrType() {
		return addrType;
	}

	public void setAddrType(int addrType) {
		this.addrType = addrType;
	}
	
	public String getFromAddress() {
		return this.fromAddress;
	}

	public void setUserName(String username) {
		this.userName = username;
	}
	public String getUserName() {
		return this.userName;
	}
    
	public void setMailType(String type) {
		this.mailType = type;
	}
	public String getMailType() {
		return this.mailType;
	}
	
	public void setPassword(String pwd) {
		this.password = pwd;
	}
	public String getPassword() {
		return this.password;
	}
	public void setDisplayName(String displayname) {
		this.displayName = displayname;
	}
	public String getDisplayName() {
		return this.displayName;
	}
	public void setReceiverName(String receivername) {
		this.receiverName = receivername;
	}
	public String getReceiverName() {
		return this.receiverName;
	}
	public void setFromAddress(String from) {
		this.fromAddress = from;
	}
	
	public String getEMail_Address() {
		return this.EMail_Address;
	}

	public void setEMail_Address(String address) {
		this.EMail_Address = address;
	}

	public String getEMail_Title() {
		return this.EMail_Title;
	}

	public void setEMail_Title(String title) {
		this.EMail_Title = title;
	}

	public String getEMail_Content() {
		return this.EMail_Content;
	}

	public void setEMail_Content(String content) {
		this.EMail_Content = content;
	}
	public String toString(){
		return "emailaddress:"+this.EMail_Address+"|content:"+this.EMail_Content+"|title:"+this.EMail_Title;
	}
}
