package workbench.functions.infmodule;

import java.sql.Timestamp;
import java.util.Date;
import java.util.List;

import workbench.core.services.BeanLoader;
import workbench.functions.channel.services.BatchChannelEntity;
import workbench.functions.channel.services.ChannelService;
import workbench.functions.channel.services.IBatchChannel;
import workbench.functions.infmodule.batch.IMainFrameBatch;
import workbench.functions.infmodule.batch.InterfaceFile;

public class BatchManager {
	private static BatchManager _instance=null;
private IBatchChannel batchLetter=null;
private IBatchChannel batchSMS=null;
private IBatchChannel batchMail=null;
private IMainFrameBatch mainframeBatch=null;
//private InterfaceFileLoader fileloader;


public static BatchManager getInstance(){
    if(_instance==null){
    	if(BeanLoader.containsBean(BatchManager.class)){
    		_instance=(BatchManager)BeanLoader.getBean(BatchManager.class);
    	}
    	else
    		_instance=new BatchManager();
    }
	return _instance;
}
//public InterfaceFileLoader getFileloader() {
//	
//	return fileloader;
//}
//public void setFileloader(InterfaceFileLoader fileloader) {
//	this.fileloader = fileloader;
//}
public void setBatchLetter(IBatchChannel letter){
	this.batchLetter=letter;
}
public IBatchChannel getBatchLetter(){
	if(this.batchLetter==null)
		this.batchLetter=(IBatchChannel)BeanLoader.getBean("batchLetter");
	return this.batchLetter;
}
public void setBatchMail(IBatchChannel mail){
	this.batchMail=mail;
}
public IBatchChannel getBatchMail(){
	if(this.batchMail==null)
		this.batchMail=(IBatchChannel)BeanLoader.getBean("batchMail");
	return this.batchMail;
}
public void setBatchSMS(IBatchChannel sms){
	this.batchSMS=sms;
}
public IBatchChannel getBatchSMS(){
	if(this.batchSMS==null)
		this.batchSMS=(IBatchChannel)BeanLoader.getBean("batchSMS");
	return this.batchSMS;
}

public void setMainframeBatch(IMainFrameBatch mfb){
	this.mainframeBatch=mfb;
}
public IMainFrameBatch getMainframeBatch(){
	if(this.mainframeBatch==null)
		this.mainframeBatch=(IMainFrameBatch)BeanLoader.getBean(IMainFrameBatch.class);
	return this.mainframeBatch;
}

public boolean sendMail(List contentList,String channelType){
	BatchChannelEntity bce=ChannelService.getInstance().getBatchChannelEntity(channelType);
	return batchMail.send(contentList,bce.getValidator());
	
} 
  public boolean sendSMS(List contentList,String channelType){
	 BatchChannelEntity bce=ChannelService.getInstance().getBatchChannelEntity(channelType);
	 return batchSMS.send(contentList,bce.getValidator());
	  
  }
  public boolean sendLetter(List contentList,String channelType){
	  BatchChannelEntity bce=ChannelService.getInstance().getBatchChannelEntity(channelType);
	 return  batchLetter.send(contentList,bce.getValidator());
	 // return true;
  }
  
  public InterfaceFile generateInterfaceFile(String name,Timestamp sendDateTime,List content){
	 return mainframeBatch.generateInterfaceFile(name,sendDateTime,content);
	//  return mainframeBatch.generateInterfaceFile(name,sendDate);
  }
  public boolean sendInterfaceFile(String name,Timestamp sendDateTime){
	  return mainframeBatch.sendInterfaceFile(name, sendDateTime);
  }
  public InterfaceFile getTodaySendFile(String fileType,Date today){
	  return mainframeBatch.getTodaySendFile(fileType, today);
  }
  public boolean transferInterfaceFile(InterfaceFile file){
	 return mainframeBatch.transferInterFaceFile(file);
  }
   
////  public boolean GenerateAgentDataFile(List contentList,String name){
////	  InterfaceFile agentfile=getFileloader().GenerateInterfaceFile(contentList,name);
////	 
////  }
////  public boolean GenerateSpecialDataFile(List contentList,String name){
////      InterfaceFile specialCase=getFileloader().GenerateInterfaceFile(contentList,name);
////	  return mainframeBatch.SpecailCase(specialCase);
////  }
//  public boolean sendAgentDataFile(){
//	  return mainframeBatch.AgentBatch(file);
//  }

}
