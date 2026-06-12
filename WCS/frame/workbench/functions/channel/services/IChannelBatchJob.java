package workbench.functions.channel.services;

import java.util.List;

public interface IChannelBatchJob {
	 

	 /*
	  * 
	  * 对于不同的渠道可能发送的实现方式不同（实时发送，写文件）；
	  */
	 public void batchSend();
	 
	 
	// public List produceSendList();


}
