package workbench.apps.cc.functions.channel.batch;

import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import workbench.apps.cc.entity.constants.CCaseConstants;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.services.EntityManager;
import workbench.entities.generated.ContentTemplate;
import workbench.entities.generated.MyCase;
import workbench.functions.channel.services.BatchChannelEntity;
import workbench.functions.channel.services.ChannelService;
import workbench.functions.channel.services.IChannelBatchJob;
import workbench.functions.channel.services.IChannelFilter;
import workbench.functions.channel.services.IContent;
import workbench.functions.channel.services.IContentTemplate;
import workbench.utils.DateUtils;

public class GDBChannelBatchNewJob implements IChannelBatchJob {
	

	public String caseTypeId="0001";
	public GDBChannelBatchNewJob(String case_type_id)
	{
		this.caseTypeId=case_type_id;
		
	}
	
	/*
	 * 判断是否有批量发送的需求:如果有，返回从cm_channel_batch表中查询的结果列表
	 * List的元素为map,map中只包含content_template_id 和task_type_id 和channel_type,send_datetime;
	 */
	
	public String getCaseTypeId() {
		return caseTypeId;
	}

	public void setCaseTypeId(String caseTypeId) {
		this.caseTypeId = caseTypeId;
	}

	private List  channelBatchSendNeedList()
	{
		//cm_channel_batch表查询
		Date toDate  = DateUtils.getBusinessDate(CCaseConstants.CASE_TYPE_COLLECTION_CASE);
		SQL sql = SQL.begin().sql("select content_template_id as contentTemplate, task_type_id as taskType, channel_type as channelType,send_datetime as sendDate from cm_channel_batch")
		                      .sql(" where status!='Y' and date(send_datetime) <= ? ", toDate).end();
		
		List batchSendList = JdbcTemplateEx.getInstance().find(sql);
		return batchSendList;
		
	}
	
	/*
	 *  (non-Javadoc)
	 * @see workbench.functions.channel.services.IChannelBatchJob#batchSend()
	 * @sendList the caseSum list that needs to be sent
	 * @sendContentList is the collecton of IContent to be sent, whose elements differ with send type
	 */
	public void batchSend() 
	{
		//对于每一种类型的content template生成发送人员列表(过滤条件)
		List needSend = channelBatchSendNeedList();
        //there is not anything need to be sent.
		if(needSend == null||needSend.isEmpty())  
			return;
		else
		{
			Date today=DateUtils.getBusinessDate(caseTypeId);
			//针对每条记录进行处理，一条记录对应一个模板类型和一个任务队列
			Iterator it = needSend.iterator();
			while(it.hasNext())
			{

				//map.keyset[batchId, contentTemplate, taskType,channelType,  sendDate]
				Map needSendMap =(Map)it.next();
				String sendType = needSendMap.get("channelType").toString();
				String taskTypeId=  needSendMap.get("taskType").toString();
				String templateId= needSendMap.get("contentTemplate").toString();
				// get channelEntity  is an object contains all class related to processing channel batch.
				BatchChannelEntity chnEntity = getChannelEntity(sendType);
				
				//System.out.println(chnEntity.getChannelName());
				//get the right ChannelFilter,and call the produceSendList() of ChannelFilter
				IChannelFilter  filter =(IChannelFilter) chnEntity.getFilter();
				
				//insert into the autocollction table let autocollection job to run the send job
			    filter.produceSendList(taskTypeId,templateId,sendType);
				//List sendCaseList = filter.produceSendList(needSendMap);
			    
			    
			    //delete the  sent cm_send_batch
			    List paras=new ArrayList(3);
			    paras.add(templateId);
			    paras.add(taskTypeId);
			    paras.add(sendType);
			    paras.add(today);
				
                String sqlstr="delete from cm_channel_batch where content_template_id=? " +
            		" and task_type_id=? and channel_type=? and status!='Y' and  date(send_datetime)<=?";
                SQL sql=new SQL(sqlstr,paras);
                JdbcTemplateEx.getInstance().update(sql);
			}			
		}
			
		
	}
/*	public List produceSendList(){
		
	    //从数据库表取出
		HashMap sendMap=ChannelFilterManager.getInstance().produceSendList();
		Iterator it=sendMap.keySet().iterator();
		while(it.hasNext()){
			String key=(String)it.next();
			ChannelService.getInstance().batchSend((List)(sendMap.get(key)),ChannelService.getInstance().getChannelEntity(key));
		}
	   //ChannelService.getInstance().batchSend(sendMap)
		return null;
	}*/
	
	/*
	 * ChannelEntity is a collection of classes related to a kind of send type
	 */
	public  BatchChannelEntity getChannelEntity(String sendType)
	{

		BatchChannelEntity chnEntity = null;
		chnEntity = (BatchChannelEntity)ChannelService.getInstance().getBatchChannelEntity(sendType);

		
		if(chnEntity != null)
		     return chnEntity;
		else
			return null;
		
	}
	
	
	public List getSendContentList(List sendList,BatchChannelEntity channelEntity,ContentTemplate contentTemplate)
	{
		
		IContentTemplate contentHelper = channelEntity.getTemplate();
		Iterator sendIt = sendList.iterator();
		List contentList = new ArrayList();
		//针对每一个caseSum 替换发送内容
		while(sendIt.hasNext())
		{
			MyCase myCase = (MyCase)sendIt.next();
			IContent content = contentHelper.format(myCase,contentTemplate);
			contentList.add(content);
		}
		return contentList;
	}

}
