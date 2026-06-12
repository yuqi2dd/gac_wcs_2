package workbench.apps.cc.functions.channel.batch;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.orm.hibernate3.HibernateTemplate;

import workbench.core.db.SQL;
import workbench.core.db.SQLMapService;
import workbench.core.ext.hibernate.EntityDao;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.model.ds.EnumLoader;
import workbench.core.services.BeanLoader;
import workbench.core.services.EntityManager;
import workbench.entities.generated.AutoCollection;
import workbench.entities.generated.MyCase;
import workbench.functions.channel.services.IChannelFilter;
import workbench.functions.channel.services.IValidator;
import workbench.utils.DateUtils;

//除了和SMSFilter中相同的过滤条件外,LetterFilter还多了一个检查信函地址为空的功能
public class GDBLetterFilter extends EntityDao implements IChannelFilter {
    
	private static GDBLetterFilter filter = new GDBLetterFilter();
    public String caseTypeId="0001";
	public JdbcTemplateEx jdbcTemplate;

	public static GDBLetterFilter getInstance() {
		if (BeanLoader.containsBean(GDBLetterFilter.class))
			return (GDBLetterFilter) BeanLoader.getBean(GDBLetterFilter.class);
		else {
			filter.setHibernateTemplate((HibernateTemplateEx) BeanLoader
					.getBean(HibernateTemplate.class));
			filter.setJdbcTemplate((JdbcTemplateEx) BeanLoader
					.getBean(JdbcTemplate.class));
			return filter;
		}
	}

	public JdbcTemplateEx getJdbcTemplateEx() {
		if (jdbcTemplate == null)
			jdbcTemplate = (JdbcTemplateEx) BeanLoader.getBean("jdbcTemplate");
		return jdbcTemplate;
	}

	public List produceSendList(Map needSendMap) {
		String taskType = needSendMap.get("taskType").toString();
		String channelType = needSendMap.get("channelType").toString();
		List caseIdList = produceSendList(taskType, channelType);
		return caseIdList;

	}

	// the method can be used by both batch send and single send
	public List produceSendList(String taskType, String channelType) {
		List caseList = new ArrayList();
		Map filterCondition = getFilterCondition(channelType);
		StringBuffer sqlStr = new StringBuffer("");
		// 如果没有设置过滤条件
		if (filterCondition == null) {
			sqlStr
					.append(
							"select c.case_id as caseId from cm_task task, cm_case c  where  task.case_id= c.case_id and task.task_type_id ='")
					.append(taskType).append(
							"' and task.status_id in ('0300','0400','0410')");
		} else {
			sqlStr
					.append("select c.case_id as caseId from cm_task task, cm_case c,cm_case_acct cacct, cm_account acct  ");
			// 过滤条件具体内容
			String isGoldFilter = filterCondition.get("gold").toString();
			String isPlatinumFilter = filterCondition.get("platinum")
					.toString();
			String isCustFilter = filterCondition.get("custFilter").toString();
			String isVip = filterCondition.get("vip").toString();
			// 根据过滤条件生成sql语句
			if (isCustFilter.equals("Y")) {
				sqlStr
				 .append(" ,cm_customer cust,tm_customized_filter filter, cm_case_sum sum where cust.cust_entity_id in(select cust_entity_id from cm_customer cust, tm_customized_filter f where (cust.custnbr=f.custnbr and cust.custbank=f.custbank) or cust.custidnbr=f.custidnbr or cust.custmphone=f.custmphone) and sum.cust_entity_id = cust.cust_entity_id ");
				sqlStr
						.append(" and c.case_id = task.case_id and sum.case_id = c.case_id and cacct.case_id = c.case_id and task.task_type_id ='");
				sqlStr.append(taskType).append("'");
			} else {
				sqlStr
						.append(" where c.case_id = task.case_id  and cacct.case_id = c.case_id and task.task_type_id ='");
				sqlStr.append(taskType).append("'");
			}

			if (isGoldFilter.equals("Y")) {
				sqlStr
						.append(" and acct.acctpdt in(select card_pdt_id from ct_card_product p where p.is_gold='Y')"); // 参数值需要再定
			}
			if (isPlatinumFilter.equals("Y")) {
				sqlStr
						.append(" and acct.acctpdt in (select card_pdt_id from ct_card_product p where p.is_platinum='Y')"); // 参数值需要再定
			}

		}

		SQL sql = SQL.begin().sql(sqlStr.toString()).end();
		List caseIdList = getJdbcTemplateEx().find(sql);
		// get the object of CaseSum by caseId
		Iterator it = caseIdList.iterator();
		while (it.hasNext()) {
			Map caseMap = (Map) it.next();
			String caseId = caseMap.get("caseId").toString();
			MyCase myCase = (MyCase) EntityManager.get(MyCase.class, caseId);
			caseList.add(myCase);
		}

		return caseList;
	}
	public List produceSendList(String taskType,String templateId, String channelType) {
		//List caseList = new ArrayList();
		List paras=new ArrayList(1);
		paras.add(taskType);
		SQL sql=SQLMapService.getSQLClassByName("getManualChannelSendIdList",paras);
	    
		String isNeedFilter=getIsNeedFilter(channelType);
	    
	    Timestamp nowTs=DateUtils.getBusinessTimestamp(caseTypeId);
	    
	    List caseList=JdbcTemplateEx.getInstance().find(sql);
	    int size=caseList.size();
	    List newUpdateList=new LinkedList();
	    int count=0;
	    for(int i=0;i<size;i++){
	     	newUpdateList.add(newAutoCollection(nowTs,isNeedFilter,(Map)caseList.get(i),taskType,templateId,channelType));
	     	count++;
	     	if(count%20==0){
	     		saveAll(newUpdateList);
	     		newUpdateList.clear();
	     	}
	    }
	   if(!newUpdateList.isEmpty()){
		   saveAll(newUpdateList);
		   newUpdateList.clear();
	   }
		return null;
	}
	
	protected String getIsNeedFilter(String channelType){
		String isNeedFilter="N";
		
		Map filterCondition = getFilterConditionNew(channelType);
		if(filterCondition==null||filterCondition.isEmpty()){
			return isNeedFilter;
		}
		
	    String isCustomer=(String)filterCondition.get("CUSTOM_FILTER");
	    String isGOLD_CARD=(String)filterCondition.get("GOLD_CARD");
	    String isPLATINUM=(String)filterCondition.get("PLATINUM");
	    String isVip=(String)filterCondition.get("VIP");
	    if("Y".equals(isCustomer)){
	    	isNeedFilter="C";
	    }else{
	    	if(!"NNN".equals(isGOLD_CARD+isPLATINUM+isVip)){
	    		isNeedFilter="Y";
	    	}
	    }
	    return isNeedFilter;
	}
	
	public void saveAll(final List addList){
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable(){
			public Object doInHibernate(Session session) throws HibernateException {
				HibernateTemplateEx.getInstance().saveOrUpdateAll(addList);
				session.flush();
				session.clear();
				return null;
			}
		});
		
	}
	public AutoCollection newAutoCollection(Timestamp ts,String isNeedCustFilter,Map paras,String taskType,String templateId, String channelType){
		AutoCollection ac=new AutoCollection();
    	ac.setCaseId((String)paras.get("caseId"));
    	ac.setTaskId((String)paras.get("taskId"));
    	ac.setCaseTypeId(caseTypeId);
    	ac.setChannelType(channelType);
    	ac.setContentTemplateId(templateId);
    	ac.setTaskTypeId(taskType);
    	ac.setContentTypeId(channelType);
    	ac.setFrequency(new Integer(0));
    	ac.setIsFilter(isNeedCustFilter);
    	ac.setNextRuntime(ts);
    	ac.setPreviousRuntime(ts);
    	ac.setStatus("Y");
    	return ac;
	}
	public List produceSendList(IValidator validator) {
		return null;
	}

	private Map getFilterCondition(String channelType) {
		
		
		String filterType = "";
		List filterTypeList = new ArrayList();
		if (channelType.equals("1001"))// mail
		{
			filterType = "2";
		} else if (channelType.equals("1002"))// letter
		{
			filterType = "1";
		} else {
			filterType = "3";
		}
		SQL sql = SQL
				.begin()
				.sql(
						"select custom_filter as custFilter, gold_card as gold, platinum as platinum,vip from tm_channel_filter where filter_type= ?",
						filterType).end();
		Map filterCondition = getJdbcTemplateEx().findFirst(sql);
		return filterCondition;
	}
	
	private Map getFilterConditionNew(String channelType) {
		  List list=EnumLoader.getInstance().loadByName("ChannelFilter").getData();
		  if(list!=null){
			  for(int i=0;i<list.size();i++){
				  Map map=(Map)list.get(i);
				  if(map.get("id").toString().equals(channelType))
					  return map;
			  }
		  }
		  return null;
	}
	public boolean canSend(MyCase c, String channelType) {
		return true;
		// not completed
		// CaseSum caseSum=CCaseHandler.castToCaseSum(c);
		//	    
		// String sql="from ChannelFilter o where o.filterType='"+channelType+"'
		// " +
		// " and ( goldCard='Y' or platinum='Y' or vip='Y' or
		// customFilter='Y')";
		//	    
		// SQL hql=SQL.begin().sql(sql).end();
		// List filters= this.getHibernateTemplateEx().findByHQL(hql);
		// if(filters==null||filters.isEmpty()){
		// return true;
		// }
		// Map paras=new HashMap();
		// caseSum
		// Iterator it=filters.iterator();
		// while(it.hasNext()){
		// ChannelFilter cf=(ChannelFilter)it.next();
		//	    
		// }
		// return true;
	}

}
