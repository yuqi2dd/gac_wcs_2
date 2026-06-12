package net.atos.wcs.app.operation.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import net.atos.wcs.entity.appinfo.AppSensitiveConfig;
import net.atos.wcs.entity.appinfo.AppSensitiveHis;
import net.sf.ehcache.Cache;
import net.sf.ehcache.CacheManager;
import net.sf.ehcache.Element;
import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.utils.DateUtils;
import workbench.utils.StringUtils;
/**
 * 敏感操作
 * @author Administrator
 *
 */
public class SensitiveHisHandler {
	
	public static final String OPERATE_NEW="新增";
	public static final String OPERATE_DELETE="删除";
	public static final String OPERATE_UPDATE="更新";
	public static final String OPERATE_DEAL="处理";
	Log logger = LogFactory.getLog(getClass());
	
	private static SensitiveHisHandler inst = null;
	private static Object obj = new Object();
	
	public static SensitiveHisHandler getInstance(){
		if(inst == null){
			synchronized (obj) {
				if(inst == null)
					inst = new SensitiveHisHandler();
			}
		}
		return inst;
	}

	
	public void saveLog(String userId,String modleType,String operateType,String result,String taskId,String caseId,String contractId,String contractNo,String record){
		AppSensitiveHis his = new AppSensitiveHis();
		StringBuffer operatecontent = new StringBuffer(operateType);
		if(!StringUtils.isNullOrEmpty(result)){
			operatecontent = operatecontent.append( " 结果："+result);
		}
		String content = getContent(operatecontent,record,taskId,caseId,contractId,contractNo);
		his.setContent(content);
		his.setOperator(userId);
		his.setOperateTime(DateUtils.getBusinessDate("0001"));
		his.setModleType(modleType);
		his.setOperateType(operateType);
		HibernateTemplateEx.getInstance().save(his);
		HibernateTemplateEx.getInstance().flush();
	}
	
	public String getContent(StringBuffer operatecontent,String record, String taskId,String caseId,String contractId,String contractNo){
		StringBuffer content = operatecontent;
		if(!StringUtils.isNullOrEmpty(record)){
			content =content.append(" 记录【"+record+"】");
		}
		if(!StringUtils.isNullOrEmpty(taskId)){
			content =content.append(" 任务Id【"+taskId+"】");
		}
		if(!StringUtils.isNullOrEmpty(caseId)){
			content =content.append(" CaseId【"+caseId+"】");
		}
		if(!StringUtils.isNullOrEmpty(contractId)){
			content =content.append(" 合同Id【"+contractId+"】");
		}
		if(!StringUtils.isNullOrEmpty(contractNo)){
			content =content.append(" 合同号【"+contractNo+"】");
		}
		return content.toString();
	}

	/**
	 * 敏感操作查询
	 * @param modleType
	 * @param operateType
	 * @param operator
	 * @param createTime1
	 * @param createTime2
	 * @return
	 */
	public SQL getViewList(String modleType, String operateType,
			String operator, String operateTime1, String operateTime2) {
		SqlBuilder sql = SQL.begin().sql("select o from AppSensitiveHis o where 1>0 ");
		if(!StringUtils.isNullOrEmpty(modleType)){
			sql.sql(" and o.modleType = ? ",modleType);
		}
		if(!StringUtils.isNullOrEmpty(operateType)){
			sql.sql(" and o.operateType = ? " ,operateType);
		}
		if(!StringUtils.isNullOrEmpty(operator)){
			sql.sql(" and o.operator = ? " ,operator);
		}
		if(!StringUtils.isNullOrEmpty(operateTime1)){
			sql.sql(" and to_char(o.operateTime,'YYYY-MM-DD HH24:mi:SS') >= ? " ,operateTime1);
		}
		if(!StringUtils.isNullOrEmpty(operateTime2)){
			sql.sql(" and to_char(o.operateTime,'YYYY-MM-DD HH24:mi:SS') <= ? " ,operateTime2);
		}
		sql.sql(" order by o.operateTime desc");
		return sql.end();
	}

	public List<AppSensitiveConfig>  getAllConfig(){
		SQL sql = SQL.begin().sql("select c from AppSensitiveConfig c where c.status = 'T' ").end();
		List<AppSensitiveConfig> r = HibernateTemplateEx.getInstance().findByHQL(sql);
		
		return r;
	}
	private static CacheManager m ;
	private static Cache sensitiveConfigCache;
	public void initCache(){
		//logger.info("初始化日志cache");
		if(m==null){
			m = CacheManager.create();
		}
		if(!m.cacheExists("userCache")){
			m.addCache("userCache"); 
		}
		sensitiveConfigCache = m.getCache("userCache");
		Map sensitiveConfig  = new HashMap();
		List<AppSensitiveConfig>  c = getAllConfig();
		if(c!=null&&!c.isEmpty()){
			for (AppSensitiveConfig o : c) {
				sensitiveConfig.put(o.getObjectName()+"_"+o.getObjectEvent(), o);
			}
		}
		Element obj = new Element("sensitiveConfigCache",sensitiveConfig);
		sensitiveConfigCache.put(obj);
	}
	public AppSensitiveConfig getSensitiveConfig(String objectName, String objectEvent) {
		if(StringUtils.isNullOrEmpty(objectName) || StringUtils.isNullOrEmpty(objectEvent)){
			return null;
		}
		if(sensitiveConfigCache == null||sensitiveConfigCache.get("sensitiveConfigCache") == null||sensitiveConfigCache.get("sensitiveConfigCache").getValue()==null){
			initCache();
		}
		 
		Map sensitiveConfig = (Map) sensitiveConfigCache.get("sensitiveConfigCache").getValue();
		//logger.info(sensitiveConfig==null||sensitiveConfig.isEmpty()?"sensitiveConfigCache没有数据":"sensitiveConfigCacheda大小:"+sensitiveConfig.size());
		
		if(sensitiveConfig.containsKey(objectName+"_"+objectEvent)){
			return (AppSensitiveConfig) sensitiveConfig.get(objectName+"_"+objectEvent);
		}
		return null;
	}

	public String getRequestValue(Map<String,String[]> request,String name) {
	
		if(StringUtils.isNullOrEmpty(name)){
			return null;
		}
		Set s = request.keySet();
		for (Object object : s) {
			String keyName = (String)object;
			if(keyName.trim().replace("_", "").toLowerCase().equals(name)){
				return request.get(object)[0];
			}
		}
		return null;
	}
}
