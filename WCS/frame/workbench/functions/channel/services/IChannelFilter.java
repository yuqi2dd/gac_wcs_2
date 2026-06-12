package workbench.functions.channel.services;

import java.util.List;
import java.util.Map;

import workbench.entities.generated.MyCase;

public interface IChannelFilter {
	public List produceSendList(IValidator validator);
	
	//this method is designed for sending a single SMS/LRT/Mail
	public List produceSendList(String taskType, String channelType);
	
	//this method is designed for channel Batch send 
	public List produceSendList(Map needSendMap);
	
	public boolean canSend(MyCase c,String channelType);
 
	//this method is designed for channel manual batch send
	public List produceSendList(String taskType, String templateId,String channelType);
	
}
