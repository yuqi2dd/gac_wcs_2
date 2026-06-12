package workbench.functions.channel.services;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import org.apache.log4j.Logger;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.quartz.JobExecutionContext;

import workbench.core.db.SQL;
import workbench.core.db.SQLMapService;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.entities.constants.WfConstantsImpl;
import workbench.entities.generated.AutoCollection;
import workbench.entities.generated.TmpChannelRecord;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.content.services.ContentSQLHelper;
import workbench.functions.quartznew.JobTask;

/**
 * 自动催收job,从autoColletion表中取出需要发送的case列表
 * 调用工作流,进行记录action和任务状态变化
 * @author CN01350
 *
 */
public class AutoCollectionThread extends Thread {

	Logger logger = Logger.getLogger( AutoCollectionThread.class );

	private List channelTypeList=null;
	private Date bizDate=null;
	private int commitSize=20;
	private String channelType="1003";
	private boolean terminateFlag = false;
	private JobTask jobTask;
	private String systemUser=WfConstantsImpl.getInstance().getSystemUser();
	Throwable ex = null;
	
	public Throwable getEx() {
		return ex;
	}
	public void setEx(Throwable ex) {
		this.ex = ex;
	}
	public AutoCollectionThread(String channelType,Date bizDate,JobTask jobTask){
		this.channelType=channelType;
		this.bizDate=bizDate;
		this.jobTask=jobTask;
	}
	public Date getBizDate() {
		return bizDate;
	}

	public String getChannelType() {
		return channelType;
	}

	public void setChannelType(String channelType) {
		this.channelType = channelType;
	}

	public String getSystemUser() {
		return systemUser;
	}

	public void setSystemUser(String systemUser) {
		this.systemUser = systemUser;
	}

	public AutoCollectionThread(Date bizDate){
		super();
		this.bizDate=bizDate;
	}
	
/*	public Date getBizDate() {
		return bizDate;
	}
*/
	public void setBizDate(Date bizDate) {
		this.bizDate = bizDate;
	}

	public List getChannelTypeList() {
		return channelTypeList;
	}

	public void setChannelTypeList(List channelTypeList) {
		this.channelTypeList = channelTypeList;
	}

	public  void run(){
		try{
			if(this.getChannelType()==null){
				logger.error("error channel type");
				return ;
			}
			long a=System.currentTimeMillis();
			logger.info("-== AutoMutileJob start ==:"+this.getChannelType());
			this.batchSend();
			logger.info("-== AutoMutileJob end ==-"+this.getChannelType()+":cost time:"+(System.currentTimeMillis()-a));
			//System.out.println("-== AutoCollectionJob end ==-");
		}catch (Throwable e) {
//			e.printStackTrace();
			ex = e;
			logger.fatal("AutoCollectionThread:"+this.getChannelType()+"faild!", e);
		}
	}
	public  void singleRun(){
	
		long a=System.currentTimeMillis();
		logger.info("-== AutoSingleJob start ==:"+this.getChannelType());
		try{
			this.batchSend();
		}catch(Exception e){
			ex = e;
		}
			
		logger.info("-== AutoSingleJob end:"+this.getChannelType()+"==-:cost time:"+(System.currentTimeMillis()-a));
		//System.out.println("-== AutoCollectionJob end ==-");
	}
	public void rollBack(JobExecutionContext context) throws Exception{
		
	}
	
	private Map  channelBatchSendNeedList() throws Exception
	{  
	    HibernateTemplateEx htx=HibernateTemplateEx.getInstance();
	    long a=System.currentTimeMillis();
	    Object[] para=new Object[1];
	    para[0]=getBizDate();
	    List paras=new ArrayList(1);
	    paras.add(getChannelType());
	    SQL hql=SQLMapService.getSQLClassByName("getSendTemplateId",paras);
	    List list=HibernateTemplateEx.getInstance().findByHQL(hql);
	         Map sendMap=new HashMap(list.size());
			 Iterator it=list.iterator();
			while(it.hasNext()){
				Object[] obj=(Object[])it.next();
				List dataList=null;
				try {
					dataList=ContentSQLHelper.getInstance()
					.generateSendData(htx,(String)obj[0],(String)obj[1],(String)obj[2],para);
				} catch (Exception e) {
					String info = "Error generating send data;"+"ChannelType:"+obj[2]+"ContentTemplateId"+obj[1];
					jobTask.addMessages(info);
					logger.error(info,e);
				}
			
				if(dataList==null||dataList.isEmpty()){
					continue;
				}
				ChannelTemplateKey tk=new ChannelTemplateKey((String)obj[0],(String)obj[1],(String)obj[2]);
                sendMap.put(tk,dataList);
			  
			}
	    logger.info("channelBatchSendNeedList:(ms)"+(System.currentTimeMillis()-a));
		return sendMap;
	}
	
	private  void  batchSend() throws Exception{
		Map needSendMap = channelBatchSendNeedList();
	    Exception t=null;
        //there is not anything need to be sent.
		if(needSendMap == null||needSendMap.isEmpty())  
			return ;
		else
		{
			//针对每条记录进行处理，一条记录对应一个模板类型和一个任务队列
	
			long a=0;
			Iterator it=needSendMap.entrySet().iterator();//needSendMap(key:caseType+templateId+channelType)
			while(it.hasNext()){
				Map.Entry entry=(Map.Entry)it.next();
				ChannelTemplateKey key=(ChannelTemplateKey)entry.getKey();
				String channelType=key.getChannelType();
				List sendList=(List)entry.getValue();
				List contentList=ChannelService.getInstance().getIContentList_BatchNew(sendList,channelType,key.getTemplateId(),systemUser,null);
				try{
					a=System.currentTimeMillis();
					ChannelService.getInstance().batchSend(contentList,channelType);
					logger.info(channelType+"-"+key.getTemplateId()+":"+String.valueOf(System.currentTimeMillis()-a));
				    finishSend(key);
				}catch(Exception e){
//					e.printStackTrace();
					t=e;
					logger.error("channelType send error:"+channelType,e);
					logger.warn("Error BatchSend:"+"templateId:"+key.getTemplateId()+"Channel:"+channelType);
					jobTask.addMessages("Error BatchSend:"+"templateId:"+key.getTemplateId()+"Channel:"+channelType);
					continue;
				}
			}
			ChannelService.getInstance().flushChannelCache(channelType);
		}		
	}
	private void finishSend(ChannelTemplateKey tk){
		//String caseType=tk.getCaseTypeId();
		//String templateId=tk.getTemplateId();
		//String channelType=tk.getChannelType();
		// SQL hql=SQL.begin().sql("from AutoCollection a where  a.contentTemplateId=? and a.channelType=? and a.caseTypeId=? and Date(",templateId,channelType,caseType).end();
         List paras=new ArrayList(3);
         paras.add(tk.getTemplateId());
         paras.add(tk.getChannelType());
         paras.add(tk.getCaseTypeId());
         paras.add(getBizDate());
		 SQL hql= SQLMapService.getSQLClassByName("getAvailableAutoCC",paras);
		 List list=HibernateTemplateEx.getInstance().findByHQL(hql);
		 paras.clear();
         List updateList=new LinkedList();
         List deleteList=new LinkedList();
         List insertList=new LinkedList();
	    Iterator it=list.iterator();
	    while(it.hasNext()){
	    	AutoCollection ac=(AutoCollection)it.next();
		    if(ac.getFrequency().intValue()==0){
		    	deleteList.add(ac);
		    	 if(deleteList.size()==commitSize){
		    		 
		    		 this.commitDelete(deleteList);
		    		 deleteList.clear();
		    	 }
			   
		    }else{
			     Timestamp next=ac.getNextRuntime();
			     ac.setPreviousRuntime(next);
			     Calendar cl=Calendar.getInstance();
			     cl.setTimeInMillis(next.getTime());
			     cl.add(Calendar.DATE,ac.getFrequency().intValue());
			     ac.setNextRuntime(new Timestamp(cl.getTimeInMillis()));
			     ac.setStatus("Y");
			     updateList.add(ac);
			     if(updateList.size()==commitSize){
			    	commitUpdate(updateList);
			    	updateList.clear();
			     }
		   }
		    TmpChannelRecord tcr=new TmpChannelRecord(ac.getCaseId(),ac.getContentTemplateId(),ac.getChannelType(),ac.getTaskTypeId());
		    
		    insertList.add(tcr);
		    if(insertList.size()==commitSize){
		    	commitUpdate(insertList);
		    	insertList.clear();
		    }
	
	    }
	    if(!updateList.isEmpty()){
	    	commitUpdate(updateList);
	    	updateList.clear();
	    }
	    if(!insertList.isEmpty()){
	    	commitUpdate(insertList);
	    	insertList.clear();
	    }
	    if(!deleteList.isEmpty()){
	    	commitDelete(deleteList);
	    	deleteList.clear();
	    }
	    logger.info("finish ok"+tk.getChannelType());
    }
	    
	private void commitDelete(final List delList){
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable(){
			public Object doInHibernate(Session session) throws HibernateException {
				HibernateTemplateEx.getInstance().deleteAll(delList);
				HibernateTemplateEx.getInstance().flush();
				return null;
			}
		});
	}
	private void commitUpdate(final List updateList){
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable(){
			public Object doInHibernate(Session session) throws HibernateException {
				HibernateTemplateEx.getInstance().saveOrUpdateAll(updateList);
				HibernateTemplateEx.getInstance().flush();
				return null;
			}
		});
	}
//	private void finishSend(AutoCollection ac){
//		
//			  if(ac.getFrequency().intValue()==0){
//				   EntityManager.getInstance().delete(ac);
//			   }else{
//				     Timestamp next=ac.getNextRuntime();
//				     ac.setPreviousRuntime(next);
//				     Calendar cl=Calendar.getInstance();
//				     cl.setTimeInMillis(next.getTime());
//				     cl.add(Calendar.DATE,ac.getFrequency().intValue());
//				     ac.setNextRuntime(new Timestamp(cl.getTimeInMillis()));
//				     ac.setStatus("Y");
//				     //ac.setFrequency(new Integer(ac.getFrequency().intValue()-1));
//				     EntityManager.getInstance().saveOrUpdate(ac);
//			   }
//		
//		
//		
//	}
//    
	 

	public int getCommitSize() {
		return commitSize;
	}

	public void setCommitSize(int commitSize) {
		this.commitSize = commitSize;
	}

	public boolean isTerminateFlag() {
		return terminateFlag;
	}

	public void setTerminateFlag(boolean terminateFlag) {
		this.terminateFlag = terminateFlag;
	}


	
	
}
