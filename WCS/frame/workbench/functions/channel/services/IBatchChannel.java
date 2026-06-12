package workbench.functions.channel.services;

import java.util.List;

public interface IBatchChannel {

	 
	 
	 /*
	  * @contentList  发送内容数据
	  */
     public boolean send(List contentList,IValidator iv);
     
     public void flushCacheToFile();
     
     public void clearUp();

}
