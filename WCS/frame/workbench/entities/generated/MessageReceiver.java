package workbench.entities.generated;

import java.io.Serializable;

public class MessageReceiver implements Serializable {
	
	private Integer mrId;
	private User receiver;
	private Message msg;
	private String msgRead;
	private String isSender;
	
	
	
	public Integer getMrId() {
		return mrId;
	}
	public void setMrId(Integer mrId) {
		this.mrId = mrId;
	}
	
	public User getReceiver() {
		return receiver;
	}
	public void setReceiver(User receiver) {
		this.receiver = receiver;
	}
	public Message getMsg() {
		return msg;
	}
	public void setMsg(Message msg) {
		this.msg = msg;
	}
	public String getMsgRead() {
		return msgRead;
	}
	public void setMsgRead(String msgRead) {
		this.msgRead = msgRead;
	}
	
	public String getIsSender() {
		return isSender;
	}
	public void setIsSender(String isSender) {
		this.isSender = isSender;
	}
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((msg.getMessageId() == null) ? 0 : msg.getMessageId().hashCode());
		result = prime * result
				+ ((receiver.getUserId() == null) ? 0 : receiver.getUserId().hashCode());
		return result;
	}
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (!(obj instanceof MessageReceiver))
			return false;
		MessageReceiver other = (MessageReceiver) obj;
		if (msg.getMessageId() == null) {
			if (other.msg.getMessageId() != null)
				return false;
		} else if (!msg.getMessageId().equals(other.msg.getMessageId()))
			return false;
		if (receiver.getUserId() == null) {
			if (other.receiver.getUserId() != null)
				return false;
		} else if (!receiver.getUserId().equals(other.receiver.getUserId()))
			return false;
		return true;
	}
	
	

}
