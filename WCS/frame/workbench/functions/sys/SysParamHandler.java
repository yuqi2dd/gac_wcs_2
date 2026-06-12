package workbench.functions.sys;

import java.sql.Timestamp;
import java.util.Arrays;
import java.util.List;

import com.atos.batch.ApplicationInstance;
import net.atos.wcs.CommonUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import org.springframework.context.ApplicationContext;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.EntityDao;
import workbench.core.model.ds.EnumLoader;
import workbench.core.model.ds.EnumMeta;
import workbench.core.services.BeanLoader;
import workbench.entities.constants.ParamConstants;
import workbench.entities.generated.SystemParam;
import workbench.entities.generated.SystemParamId;
import workbench.exceptions.Debug;

public class SysParamHandler extends EntityDao {

	private Log logger = LogFactory.getLog(this.getClass());

	private static final long serialVersionUID = 5081932605154563160L;

	public SysParamHandler() {
		setEntityClass(SystemParam.class);
	}

	public static SysParamHandler getInstance() {
		if(CommonUtils.isWebApp()) {
			if (BeanLoader.containsBean(SysParamHandler.class)) {
				return (SysParamHandler) BeanLoader.getBean(SysParamHandler.class);
			} else {
				return new SysParamHandler();
			}
		}else {
			ApplicationContext ctx = ApplicationInstance.getApplicationContextInstance();
			SysParamHandler sysParamHandler=(SysParamHandler) ctx.getBean("sysParamHandler");
			return sysParamHandler;
		}

	}

	public SystemParam getOrgParam(String orgId, String paramId) {
		SystemParamId pk = new SystemParamId();
		pk.setOrgId(orgId);
		pk.setParamName(paramId);
		return (SystemParam) getParamEntity(pk);
	}

	/**
	 * 数据库版本
	 */
	  private SystemParam getParamEntityDB(SystemParamId pk) {
		
		if(pk.getOrgId()==null){
        	pk.setOrgId(ParamConstants.ORG_ALL);
        }
        if(pk.getTaskTypeId()==null){
        	pk.setTaskTypeId(ParamConstants.TASK_TYPE_ALL);
        }
        if(pk.getParamName()==null){
        	return null;
        }
        SQL hql=SQL.begin().sql("from SystemParam sp where sp.isvalid='Y' and sp.id.paramName=?",pk.getParamName()).
        sql(" and ((sp.id.orgId=? and sp.id.taskTypeId=?)",pk.getOrgId(),pk.getTaskTypeId()).
        sql(" or (sp.id.orgId=? and sp.id.taskTypeId=?)",pk.getOrgId(),ParamConstants.TASK_TYPE_ALL).
        sql(" or (sp.id.orgId=? and sp.id.taskTypeId=?)",ParamConstants.ORG_ALL,pk.getTaskTypeId()).
        sql(" or (sp.id.orgId=? and sp.id.taskTypeId=?))",ParamConstants.ORG_ALL,ParamConstants.TASK_TYPE_ALL)
        .end();
        return (SystemParam)this.getHibernateTemplateEx().findOneByHql(hql);
	}
	/**
	 * 缓存版本
	 */
    private SystemParam getParamEntity(SystemParamId pk) {
		
		if(pk.getOrgId()==null){
        	pk.setOrgId(ParamConstants.ORG_ALL);
        }
        if(pk.getTaskTypeId()==null){
        	pk.setTaskTypeId(ParamConstants.TASK_TYPE_ALL);
        }
        if(pk.getParamName()==null){
        	return null;
        }
        EnumMeta em=null;
        try{
        em=EnumLoader.getInstance().loadByName(ParamConstants.ENUMNAME);
        }catch(Exception e)
        {
        }
        if(ParamConstants.SYS_PARAM_VILDCODE_FLAG.equals(pk.getParamName()) || em==null){//手机验证码开关从数据库实时获取	 by wusj 2020-08-13
          return getParamEntityDB(pk);
        }
        
        String pkStr=pk.getOrgId()+pk.getTaskTypeId()+pk.getParamName();
        String value=em.getItemValue(pkStr,ParamConstants.PARAMVALUE);
        if(value!=null){
        	SystemParam sys=new SystemParam(pk,value,ParamConstants.ISVALID);
        	return sys;
        }
        else if((ParamConstants.ORG_ALL.compareTo(pk.getOrgId())==0)
        	 &&(ParamConstants.TASK_TYPE_ALL.compareTo(pk.getTaskTypeId())==0)){
           return null;
        }else if(ParamConstants.ORG_ALL.compareTo(pk.getOrgId())!=0
        		&&(ParamConstants.TASK_TYPE_ALL.compareTo(pk.getTaskTypeId())==0)){
        	     pk.setOrgId(ParamConstants.ORG_ALL);
              return getParamEntity(pk);
        }else if(ParamConstants.ORG_ALL.compareTo(pk.getOrgId())==0
        		&&(ParamConstants.TASK_TYPE_ALL.compareTo(pk.getTaskTypeId())!=0)){
        	   pk.setTaskTypeId(ParamConstants.TASK_TYPE_ALL);
               return getParamEntity(pk);
        }else{
        	  pk.setOrgId(ParamConstants.ORG_ALL);
              return getParamEntity(pk);
        }
	}
   
	public SystemParam getTaskTypeParam(String taskType, String paramId) {
		SystemParamId pk = new SystemParamId();
		pk.setTaskTypeId(taskType);
		pk.setParamName(paramId);
		return (SystemParam) getParamEntity(pk);
	}

	public SystemParam getParam(String paramId) {
		SystemParamId pk=new SystemParamId(ParamConstants.ORG_ALL,ParamConstants.TASK_TYPE_ALL,paramId);
		pk.setParamName(paramId);
		return (SystemParam) getParamEntity(pk);
	}

	public String getParamValue(String paramId) {
		SystemParamId pk = new SystemParamId();
		pk.setParamName(paramId);
		SystemParam sp = (SystemParam) getParamEntity(pk);
		if (sp != null)
			return sp.getParamValue();
		return null;
	}
	public String getParamValueWithDefault(String paramId,String defaultValue) {
		SystemParamId pk = new SystemParamId();
		pk.setParamName(paramId);
		SystemParam sp = (SystemParam) getParamEntity(pk);
		if (sp != null)
			return sp.getParamValue();
		return defaultValue;
	}
	public SystemParam getParamValue(SystemParamId pk) {
		if (pk != null)
			return (SystemParam) getParamEntity(pk);
		return null;
	}

	/**
	 * 直接数据库查询系统参数值
	 * @param paramId
	 * @return
	 */
	public String getParamValueDb(String paramId) {
		SystemParamId pk = new SystemParamId();
		pk.setParamName(paramId);
		SystemParam sp = (SystemParam) getParamEntityDB(pk);
		if (sp != null)
			return sp.getParamValue();
		return null;
	}

	/**
	 * 直接数据库查询系统参数值，如果未找到系统参数，则返回默认参数值
	 * @param paramId
	 * @param defaultValue
	 * @return
	 */
	public String getParamValueDbWithDefault(String paramId,String defaultValue) {
		SystemParamId pk = new SystemParamId();
		pk.setParamName(paramId);
		SystemParam sp = (SystemParam) getParamEntityDB(pk);
		if (sp != null)
			return sp.getParamValue();
		return defaultValue;
	}

	public String getParamValue(String paramId, String taskTypeId) {
		SystemParamId pk = new SystemParamId();
		pk.setParamName(paramId);
		pk.setTaskTypeId(taskTypeId);
		SystemParam s = getParamValue(pk);
		if (s != null)
			return s.getParamValue();
		return null;
		// return getParamValue(pk).getParamValue();
	}

	public String getParamValue(String paramName, String taskTypeId, String orgId) {
		SystemParamId pk = new SystemParamId();
		pk.setParamName(paramName);
		pk.setTaskTypeId(taskTypeId);
		pk.setOrgId(orgId);
		SystemParam s = getParamValue(pk);
		if (s != null)
			return s.getParamValue();
		return null;
		/*
		 * SQL sql = SQL.begin().sql("SELECT PARAM_VALUE FROM SM_SYSTEM_PARAM ")
		 * .sql("WHERE PARAM_ID=?", paramId) .sql(" AND TASK_TYPE_ID=?",
		 * taskTypeId) .sql(" AND ORG_ID=?", orgId) .end(); Map m
		 * =JdbcTemplateEx.getInstance().findFirst(sql); if (m==null ||
		 * (!m.containsKey("PARAM_VALUE"))) return null; return
		 * m.get("PARAM_VALUE").toString();
		 */
	}

	/*
	 * public String getTaskQueueDueDays(String paramId, String taskTypeId,
	 * String orgId) { SQL sql = SQL.begin().sql("SELECT PARAM_VALUE FROM
	 * SM_SYSTEM_PARAM ") .sql("WHERE PARAM_ID=?", paramId) .sql(" AND
	 * TASK_TYPE_ID=?", taskTypeId) .sql(" AND ORG_ID=?", orgId) .end(); Map m =
	 * getJdbcTemplateEx().findFirst(sql); if (m == null) if
	 * (!taskTypeId.equals("ALL")) return null; else return
	 * getTaskQueueDueDays(paramId, "ALL", orgId); return
	 * m.get("PARAM_VALUE").toString(); }
	 */

	public Timestamp getTaskQueueDueDate(long curDate, String taskTypeId,
			String orgId) {
		long days = Integer
				.parseInt(getParamValue(
						ParamConstants.TASK_QUEUE_DUE_DAYS_PARAM_ID,
						taskTypeId, orgId));
		Timestamp resultTimeStamp = new Timestamp(curDate);
		resultTimeStamp.setTime(curDate + days * 24 * 60 * 60 * 1000L);
		return resultTimeStamp;

	}

	public String getExportLimit() {
		return getParamValue(ParamConstants.SYS_PARAM_EXPORT_LIMIT);
	}

	public String getAssignType(String taskType) {
		String rs = getParamValue(ParamConstants.SYS_PARAM_ASSIGN_STRATEGY, taskType);
		if(rs == null) {
			rs = "COUNT_AMOUNT_PROPORTION";
		}
		return rs;
	}

	public List getManageLevel(String taskType) {
		String manageLevel = getParamValue(
				ParamConstants.SYS_PARAM_MANAGE_LEVEL, taskType);
		Debug.check(manageLevel);
		return Arrays.asList(manageLevel.split(","));
	}

	public String getLocalCurrencyCode() {
		return getParamValue(ParamConstants.SYS_PARAM_LOCAL_CURRENCE_CODE);
	}
	
	/**
	 * 获取用户自定义的通告浏览天数参数
	 * @return int 公告浏览天数
	 */
	public int findAvailableDays(){
		//SystemParamId pk=new SystemParamId(ParamConstants.ORG_ALL,ParamConstants.TASK_TYPE_ALL,ParamConstants.SYS_PARAM_AVAILABLE_DAYS);
	    SystemParam param = getParam(ParamConstants.SYS_PARAM_AVAILABLE_DAYS);
		int availableDays = new Integer(param.getParamValue()).intValue();
		return availableDays;
	}
	
	// GDB METHOD FOR AGENT MODEL
	/**
	 * 获取委外白名单上传记录数
	 * @author Derek @ 2010-01-25
	 * @return
	 */
	public String getPMWhiteListCount(){
		SystemParam sp = getParam(ParamConstants.SYS_PM_WHITE_LIST_COUNT);
		if(sp == null)
			return null;
		else
			return sp.getParamValue();
		//return getParamValue(ParamConstants.SYS_PM_WHITE_LIST_COUNT);
	}
	
}
