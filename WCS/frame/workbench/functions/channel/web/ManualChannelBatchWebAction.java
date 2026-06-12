package workbench.functions.channel.web;

import java.sql.Timestamp;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.EntityDao;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.model.ds.DataSourceMeta;
import workbench.core.model.ds.EnumLoader;
import workbench.core.model.view.Pager;
import workbench.core.services.EntityManager;
import workbench.core.web.DaoWebAction;
import workbench.entities.generated.ChannelBatch;
import workbench.entities.generated.TaskType;
import workbench.functions.content.services.ContentTemplateHandler;
import workbench.utils.DateUtils;

public class ManualChannelBatchWebAction extends DaoWebAction{
	public void afterInit() {
		super.afterInit();
		setPageSize(15);
	}
	public Object actPreAddBatch()
	{
		String channel = request("channel").stringValue();
		
		//get the taskType List
		 //临时方法 取得TaskType
//		SQL sql = SQL.begin().sql("select task_type_id as taskTypeId , task_type_name as taskTypeName from cm_task_type").end();
//	      
//		List taskTypeList = this.getEntityDao().getJdbcTemplateEx().find(sql);
//		Integer size = new Integer(taskTypeList.size());
		
		//get the template list according to channel;
		List templateList = ContentTemplateHandler.getInstance().getTemplatesByContentType(channel);
		setTransientVar("templateList",templateList);
		//setTransientVar("size",size); 
		setTransientVar("taskTypeList",EnumLoader.getInstance().loadByName("taskType"));
		setTransientVar("channel",channel);
		return success();
	}
	
	public Object actAddBatch() throws ParseException 
	{
		List entityList = new ArrayList();
		//在session中获得用户ID
		String userId =this.getUserId();
		//页面中共有多少行记录
		int size = request("size").intValue();
		String channel = request("channel").stringValue();
		//取得entityDao
		EntityDao entityDao = this.getEntityDao();
			

//		取得页面中的值，放入Map中
		for(int i=1; i <= size; i++)
		{   
			String taskTypeObj = "taskTypeId_" + i;
		    String templateObj = "templateId_" + i;
		    String sendDateObj = "sendDatetime_" + i;
			String taskTypeId = request(taskTypeObj).stringValue();
			if(taskTypeId == null)
				continue;			
			
			String templateId = request(templateObj).stringValue();
		    long sendDate =DateUtils.parse(request(sendDateObj).stringValue(),"yyyy-MM-dd HH:mm:ss").getTime();	
			Timestamp sendDatetime = new Timestamp(sendDate);
			TaskType taskType =(TaskType) EntityManager.get(TaskType.class,taskTypeId);
			
			
			ChannelBatch channelBatch = new ChannelBatch();
			channelBatch.setChannelType(channel);
			channelBatch.setContentTemplateId(templateId);
			channelBatch.setCreateDatetime(DateUtils.getBusinessTimestamp("0001"));
			channelBatch.setOperator(userId);
			channelBatch.setSendDatetime(sendDatetime);
			channelBatch.setStatus("N");
			channelBatch.setTaskType(taskType);

			//Object pkValue = entityDao.saveEntity(channelBatch);
			//channelBatch.setBatchId(pkValue.toString());
			entityList.add(channelBatch);
		}
		HibernateTemplateEx.getInstance().saveOrUpdateAll(entityList);
	    
		this.actQuery();
		//setTransientVar("entityList",entityList);
		return success();
	}
	public Object actQuery(){
		boolean noRequery = request("noRequery").booleanValue(false);
		if (noRequery) {
			Pager pager = getPager();
			if (pager != null) {
				pager.refresh();
				return finish();
			}
		}
		String queryField1 = "status";
		String queryValue1 = "N";
		SQL cond1 = null;
		if (queryField1 != null) {
			cond1 = EntityDao.eq(mapFieldName(queryField1), queryValue1);
		}
		//String queryField = request("channel").stripedStringValue();
		String queryValue = request("channel").stripedStringValue();
		SQL cond=null;
		if (queryValue != null) {
			cond = EntityDao.eq(mapFieldName("channelType"), queryValue);
			if(cond!=null){
				cond1=cond1.extend(new SQL(" and "));
			}
		}
		
		makePager(cond1.extend(cond), true);
		return success();
	}
}
