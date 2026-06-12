package workbench.core.web;

import java.io.IOException;
import java.sql.Timestamp;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import javax.sql.DataSource;

import org.hibernate.SessionFactory;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.DefaultTransactionDefinition;

import workbench.apps.cc.entity.constants.CCaseConstants;
import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.EntityDao;
import workbench.core.ext.hibernate.EntityPageViewer;
import workbench.core.ext.hibernate.EntityTypeConverter;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.ext.hibernate.SqlPageViewer;
import workbench.core.java.util.GenericBean;
import workbench.core.model.ds.DataSourceMeta;
import workbench.core.model.ds.EntityRelation;
import workbench.core.model.ds.EnumLoader;
import workbench.core.model.ds.FieldMeta;
import workbench.core.model.stg.his.ModifyHistoryHandler;
import workbench.core.model.view.IPageViewer;
import workbench.core.model.view.Pager;
import workbench.core.services.BeanLoader;
import workbench.core.services.EntityManager;
import workbench.core.web.util.WebUtils;
import workbench.entities.constants.CaseConstants;
import workbench.entities.generated.ModifyHistory;
import workbench.entities.generated.MyCase;
import workbench.entities.generated.SystemParam;
import workbench.entities.generated.User;
import workbench.exceptions.Debug;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.security.EncryptPassWord;
import workbench.functions.sys.SysParamHandler;
import workbench.utils.DateUtils;
import workbench.utils.MappingFieldUtil;
/**
 * @author Canonical <canonical.cqh@gmail.com>
 */
public class DaoWebAction extends WebContext {
    public static Map tableMap=new HashMap();
	protected boolean flushSession = false;

	protected EntityDao entityDao;
	boolean transactional = false;

	protected String metaName;
	protected String keyWord;
	protected String selectField;

	public void setTransactional(boolean transactional) {
		  this.transactional = transactional;
	}

	public Object invokeAction() throws Throwable {
		if (transactional) {
			PlatformTransactionManager transactionManager = (PlatformTransactionManager) BeanLoader
					.getBean("transactionManager");
			TransactionStatus transactionStatus = transactionManager
					.getTransaction(new DefaultTransactionDefinition());
			try {
				Object ret = super.invokeAction();
				transactionManager.commit(transactionStatus);
				return ret;
			} catch (Throwable t) {
				transactionManager.rollback(transactionStatus);
				throw t;
			}
		} else {
			return super.invokeAction();
		}
	}

	public String getMetaName() {
		if (metaName == null) {
			if (entityDao != null)
				return entityDao.getShortEntityName();
			else
				return null;
		}
		return metaName;
	}

	public void setMetaName(String metaName) {
		this.metaName = metaName;
	}

	public void setSessionFactory(SessionFactory sessionFactory) {
		Debug.check(entityDao == null);
		setEntityDao(new EntityDao(sessionFactory));
	}

	public void setEntityDao(EntityDao entityDao) {
		Debug.check(entityDao);
		this.entityDao = entityDao;
	}

	public void setEntityName(String entityName) {
		if (entityDao == null)
			throw Exceptions.code("web.err_entity_dao_not_inited").param(this);

		entityDao.setEntityName(entityName);
	}

	public boolean isInited() {
		return super.isInited() && entityDao.isValid();
	}

	public void setFlushSession(boolean flushSession) {
		this.flushSession = flushSession;
	}

	public boolean isFlushSession() {
		return flushSession;
	}

	public EntityDao getEntityDao() {
		Debug.check(entityDao);
		return entityDao;
	}

	public void afterInit() {
		handleLanguage();
		loadDsMeta();
	}

	public Object onError(Throwable t) {
		/*
		 * if(t instanceof PropertyAccessExceptionsException){ return
		 * forward("invalidProperty"); }else if(t instanceof
		 * org.hibernate.id.IdentifierGenerationException){ return
		 * forward("noId"); }
		 */
		return super.onError(t);
	}

	public DataSourceMeta loadDsMeta() {
		DataSourceMeta dsMeta = (DataSourceMeta) thisObj.get(DS_META_NAME);
		boolean reload = false;
		if (dsMeta == null) {
			reload = true;
		}
		if (!reload) {
			metaName = getMetaName();

			if (dsMeta.getName().equals(metaName)) {
				return dsMeta;
			} else
				reload = true;
		}
		if (reload) {
			metaName = getMetaName();
			if (metaName == null || metaName.length() < 1)
				return null;
			dsMeta = DataSourceMeta.loadByName(metaName);
			thisObj.put(DS_META_NAME, dsMeta);
		}
		return dsMeta;
	}

	public String getEntityName() {
		return entityDao.getShortEntityName();
	}

	public String getPkField() {
		return loadDsMeta().getPkField();
	}

	public String requestPkValue() {
		String pkField = getPkField();
		Debug.check(pkField);
		String pkValue = request(pkField).stripedStringValue();
		return pkValue;
	}

	protected String mapFieldName(String name) {
		return loadDsMeta().getBaseName(name);
	}

	protected Map mapFieldNames(Map vars) {
		return loadDsMeta().transToBaseName(vars);
	}

	protected SQL getAppendCond() {
		return null;
	}

	protected void makePager_SQL(SQL cond) {
		IPageViewer viewer = this.getEntityDao().list_usingDATASQL_SQL(cond);
		Pager pager = new Pager(viewer, getPageSize());
		pager.setName(PAGER_NAME);
		thisObj.put(PAGER_NAME, pager);
	}
	
	protected void makePagerNew_SQL(SQL cond)
	{
		SQL getCountSql = SQL.begin().sql("select count(1) from (").sql(cond).sql(")").end();
		IPageViewer viewer = new SqlPageViewer(this.getEntityDao()
				.getSessionFactory(), getCountSql, cond);
		Pager pager = new Pager(viewer, getPageSize());
		pager.setName(PAGER_NAME);
		thisObj.put(PAGER_NAME, pager);
	}
	
	protected void makeBackupDBPager_SQL(SQL cond) {
		DataSource ds = JdbcTemplateEx.getDataSourceSecondDB();
		IPageViewer viewer = this.getEntityDao().list_usingBackupDB_SQL(ds, cond);
		Pager pager = new Pager(viewer, getPageSize());
		pager.setName(PAGER_NAME);
		thisObj.put(PAGER_NAME, pager);
	}

	protected void makePager(SQL cond, boolean useFilter) {
		SQL appendCond = getAppendCond();
		if (appendCond != null) {
			if (cond == null) {
				cond = appendCond;
			} else {
				cond = cond.extend(appendCond);
			}
		}
		
		EntityPageViewer viewer = new EntityPageViewer(entityDao, cond);

		if (useFilter) {
			String filterField = request(FILTER_FIELD_NAME)
					.stripedStringValue(); 
			if (filterField != null) {
				String filterValue = request(FILTER_VALUE_NAME)
						.stripedStringValue();
				if (filterValue != null)
					viewer.setFilter(mapFieldName(filterField), filterValue);
			}
		}

		if (cond == null || cond.getText().indexOf("order ") < 0) {
			DataSourceMeta dsMeta = loadDsMeta();
			if (dsMeta.getOrderField() != null)
				viewer.addOrder(dsMeta.getOrderField(), dsMeta
						.getDefaultOrder());
		}

		Pager pager = new Pager(viewer, getPageSize());
		pager.setName(PAGER_NAME);
		thisObj.put(PAGER_NAME, pager);
	}

	protected void makePager(SQL cond) {
		SQL appendCond = getAppendCond();
		if (appendCond != null) {
			if (cond == null) {
				cond = appendCond;
			} else {
				cond = cond.extend(appendCond);
			}
		}
		IPageViewer viewer = this.getEntityDao().list_usingDATASQL(cond);
		Pager pager = new Pager(viewer, getPageSize());
		pager.setName(PAGER_NAME);
		thisObj.put(PAGER_NAME, pager);
		
	}


	public Object actQuery() {
		boolean noRequery = request("noRequery").booleanValue(false);

		if (noRequery) {
			Pager pager = getPager();
			if (pager != null) {
				pager.refresh();
				return finish();
			}
		}
		String fieldKey = request("sys_query_field").stringValue();
		String keyword = request("sys_query_value").stringValue();
		keyword = "%"+keyword+"%";
		
		SQL condition = null;
		
		if (fieldKey != null && !fieldKey.equals("")) {
			FieldMeta field = loadDsMeta().getField(fieldKey);
			Map<FieldMeta, String> searchFieldMap = loadDsMeta().getSearchFieldsmap();
			String express = searchFieldMap.get(field);
			condition = SQL.begin().sql(express,keyword).end();
		}
		
		/*String queryField = request(QUERY_FIELD_NAME).stripedStringValue();
		String queryValue = request(QUERY_VALUE_NAME).stripedStringValue();
		*//**
		 * 从查询页面取得关键字，并调用EntityDao.like函数进行模糊查询
		 * 曹宇，2008-11-27
		 *//*		
		keyWord = request("keyWord").stripedStringValue();
		selectField=request("selectField").stripedStringValue();

		logger.info("keyword:"+keyWord+"selectField:"+selectField);
		SQL cond = null;
		
		
		if (queryField != null) {
			cond = EntityDao.eq(mapFieldName(queryField), queryValue);
		}
		if(selectField != null &&  keyWord != null) {
			
			FieldMeta fieldMeta=loadDsMeta().getField(selectField);
			
			if(fieldMeta.getIdField()!=null && !"".equals(fieldMeta.getIdField().trim()))
				selectField = fieldMeta.getIdField();
			
			if(fieldMeta.isCompositeId())
				selectField = loadDsMeta().getPkField()+"."+selectField;
			
			if(fieldMeta.getEnumName()!=null&&!"".equals(fieldMeta.getEnumName().trim())) {
				//if enum list is not in DB, please don't make it queriable
				List enumList = new ArrayList();
				for (Iterator iterator = fieldMeta.getEnumDataList().iterator(); iterator.hasNext();) {
					Map item = (Map) iterator.next();
					//String itemString=(String)item.get("value");
					if(item.get("value")!=null&&((String)item.get("value")).indexOf(keyWord)>=0){
						enumList.add(item.get("id"));
					}
				}
				if(enumList.size()>0) {
					cond = EntityDao.in(selectField, enumList);
				}else {//TODO 
					cond = EntityDao.like(selectField, keyWord);
				}
			}else {
				String ftype=fieldMeta.getType();
				///if the ftype is float or related, please don't make it queriable
				if("string".equalsIgnoreCase(fieldMeta.getType())) {
					cond = EntityDao.like(selectField, keyWord);
				}else if ("long".equalsIgnoreCase(fieldMeta.getType())||"int".equalsIgnoreCase(fieldMeta.getType())||"BigDecimal".equalsIgnoreCase(fieldMeta.getType())) {
					cond = EntityDao.eq(selectField, keyWord);
				}else if ("date".equalsIgnoreCase(fieldMeta.getType())){
					DateFormat format1 = new SimpleDateFormat("yyyy-MM-dd"); 
					Date date = null;
					try{
							date = format1.parse(keyWord.trim());
							cond = EntityDao.eq(selectField, date);
					}catch (Exception e) {
						logger.error("Date format error!",e);
					}
					
				} else {
					Exceptions.code("error_query_unsupport_field_type").param(fieldMeta.getType());
				}
			}
		}*/
		
		//2010-7-3 yuanjun add 
		//解决无记录时取不到模板类型的bug
		String ctype = request("ctype").stringValue();
		if (ctype != null) {
			setTransientVar("ctype",ctype);
		}
		//makePager(cond, true);
		makePager(condition, true);
		return success();
	}

	public SQL getSQLFromEnumData(String enumName) {
		String sql = EnumLoader.getInstance().loadByName("List", enumName)
				.getSql();
		if (sql != null)
			return SQL.begin().sql(sql).end();
		return null;

	}

	public Object actPreUpdate() {
		String pkValue = requestPkValue();
		Object entity = entityDao.getEntity(pkValue);
		if (entity == null)
			throw Exceptions.code("ds.err_missing_entity").param(
					getEntityName()).param(pkValue);
		setTransientVar(PK_VALUE_NAME, pkValue);
		setTransientVar(RECORD_NAME, entity);
		//if(entity.getClass()==User.class)
			DataSourceMeta dsMeta = loadDsMeta();
		if (dsMeta.getName().equals("User"))
		{
			int pwdTime = Integer.parseInt(SysParamHandler.getInstance().getParamValue("PWD_AVAILABLE_TIME"));
			Date currDate = DateUtils.getSysDate();
			setTransientVar("pwdDteS", currDate);
			Calendar cal = Calendar.getInstance();
			cal.setTime(currDate);
			cal.add(Calendar.DATE, pwdTime);
			Date pwdDteE = cal.getTime();
			setTransientVar("pwdDteE", pwdDteE);
		}
		syncItemPos();
		return success();
	}

	public Object actPreAdd() {
		String pkValue = requestPkValue();
		setTransientVar(PK_VALUE_NAME, pkValue);
		
		DataSourceMeta dsMeta = loadDsMeta();
		if (dsMeta.getName().equals("User"))
		{
			int pwdTime = Integer.parseInt(SysParamHandler.getInstance().getParamValue("PWD_AVAILABLE_TIME"));
			Date currDate = DateUtils.getSysDate();
			Calendar cal = Calendar.getInstance();
			cal.setTime(currDate);
			cal.add(Calendar.DATE, pwdTime);
			Date pwdDteE = cal.getTime();
			setTransientVar("currDate", DateUtils.getSysDate());
			setTransientVar("pwdDteE", pwdDteE);
		}
		return success();
	}

	public Object actViewDetail() {
		String pkValue = requestPkValue();
		Object entity = entityDao.getEntity(pkValue);
		if (entity == null) {
			boolean allowEmpty = request("allowEmpty").booleanValue(false);
			if (allowEmpty) {
				setTransientVar(PK_VALUE_NAME, pkValue);
				return success();
			}
			throw Exceptions.code("ds.err_missing_entity").param(
					getEntityName()).param(pkValue);
		}
		setTransientVar(PK_VALUE_NAME, pkValue);
		setTransientVar(RECORD_NAME, entity);

		syncItemPos();
		return success();
	}

	public Object actRemove() {
		List pkValues = request(getPkField()).listValue();
		if (pkValues == null || pkValues.isEmpty()) {
			return finish();
		}
		try {
			/*  check whether the table needs modify-history log,if isLog is true, should get the entity info
			/*  check whether the table needs modify-history log,if isLog is true, should get the entity info
			 *  before deleted
			 *  @fieldIt  an iterator for table fields
			 *  @ entityList 由于参数pkValue是一个collection,即可能会出现同时删除多个实体的情况，此处entityList就是需要删除的
			 *      所有实体的集合
			 */

			/*String entityName = getEntityName();
			Class entityClass = entityDao.getEntityClass();
		
			String tableName = MappingFieldUtil.loadFromHBM_XML(entityClass.getName()).get("_table_name").toString();
			if(isLog(tableName))
			{
				//find all the fields in the table
				DataSourceMeta dsMeta = loadDsMeta();
				Map  fieldsMap = dsMeta.getFieldsMap();
				String pkField = dsMeta.getPkField();
				Iterator fieldIt = fieldsMap.keySet().iterator();
				
				String userId = getHttpSession().getAttribute("username").toString();
				//User user = (User)EntityManager.get(User.class,userId);
				List entityList = entityDao.mapIdToEntities(pkValues);
				Iterator it =  entityList.iterator();
				while(it.hasNext())
				{
					Object obj = it.next();
					GenericBean gd = new GenericBean(obj);
					String pkValue = gd.getPropertyValue(pkField).toString();
					while(fieldIt.hasNext())
					{
						String field = fieldIt.next().toString();
						String deletedValue = "";
				    	if(gd.getPropertyValue(field)!=null)
				    		deletedValue = gd.getPropertyValue(field).toString();
						ModifyHistoryHandler modifyHistoryHandler = ModifyHistoryHandler.getInstance();
						ModifyHistory record = new ModifyHistory();
						record.setEntityId(pkValue.toString());
						record.setEntityType(entityName);
						record.setFieldName(field);
						record.setNewValue("");
						record.setOldValue(deletedValue);
						record.setOperation(CaseConstants.OPERATION_REMOVE_ENTITY);
						record.setUpdaterId(userId);
						record.setUpdateDate(new Timestamp(System.currentTimeMillis()));
						modifyHistoryHandler.addModifyHistory(record);
						
					}
				}
					
			}*/
			//record the edit info
		    logRecord(CaseConstants.OPERATION_REMOVE_ENTITY,
		        		getEntityName(),entityDao.getEntityClass().getName(),getUserId(),null,null,null);
		    
			entityDao.deleteAllEntityById(pkValues);
		} catch (Exception e) {
			throw Exceptions.code("db.db.err_ConstraintDeleteExcption ").param(
					getEntityName()).param(pkValues);
		}
		if (flushSession)
			entityDao.flushSession();

		refreshPager();
		return success();
	}

	public GenericBean wrapBean(Object entity) {
		GenericBean bean = new GenericBean(entity);
		bean.setTypeConverter(new EntityTypeConverter(entityDao
				.getSessionFactory()));
		return bean;
	}
	/**
	 * 
	 * @param operator 操作符号：CaseConstants.OPERATION_MODIFY_FIELD
	 * @param entityName 实体名称
	 * @param className 实体类名
	 * @param userId   操作者
	 * @param gb       Genericbean对象
	 * @param pkValue  主键值
	 * @param vars  实体属性值
	 * @return
	 */
    public void logRecord(String operator,String entityName,String className,
    		String userId,GenericBean gb,String pkValue,Map vars){
    	
    	
    	String tableName=null;
    	if(tableMap.containsKey(className)){
    		tableName=(String)tableMap.get(className);
    	}else{
    		tableName = MappingFieldUtil.loadFromHBM_XML(className).get("_table_name").toString();
    		tableMap.put(className,tableName);
    	}
		if(isLog(tableName))
		{
			if(CaseConstants.OPERATION_REMOVE_ENTITY.equals(operator)){
				//find all the fields in the table
				DataSourceMeta dsMeta = loadDsMeta();
				Map  fieldsMap = dsMeta.getFieldsMap();
				String pkField = dsMeta.getPkField();
				List pkValues=request(getPkField()).listValue();
				Iterator fieldIt = fieldsMap.keySet().iterator();
				List entityList = entityDao.mapIdToEntities(pkValues);
				Iterator it =  entityList.iterator();
				while(it.hasNext())
				{
					Object obj = it.next();
					GenericBean gd = new GenericBean(obj);
					pkValue = gd.getPropertyValue(pkField).toString();
					while(fieldIt.hasNext())
					{
						String field = fieldIt.next().toString();
						String deletedValue = "";
				    	if(gd.getPropertyValue(field)!=null)
				    		deletedValue = gd.getPropertyValue(field).toString();
						ModifyHistoryHandler modifyHistoryHandler = ModifyHistoryHandler.getInstance();
						ModifyHistory record = new ModifyHistory();
						record.setEntityId(pkValue.toString());
						record.setEntityType(entityName);
						record.setFieldName(field);
						record.setNewValue("");
						record.setOldValue(deletedValue);
						record.setOperation(CaseConstants.OPERATION_REMOVE_ENTITY);
						record.setUpdaterId(userId);
						record.setUpdateDate(new Timestamp(System.currentTimeMillis()));
						modifyHistoryHandler.addModifyHistory(record);
						
					}
				}
				return ;
			}
			
			
		    Iterator it = vars.entrySet().iterator();
		    while (it.hasNext())
		    {
		    	Map.Entry entry = (Map.Entry)it.next();
		    	String field = entry.getKey().toString();
		    	String newValue = entry.getValue()==null?"":entry.getValue().toString();
		    	 
		    	String oldValue = "";
		    	if(gb!=null&&gb.getPropertyValue(field)!=null)
		    		oldValue = gb.getPropertyValue(field).toString();
		    	ModifyHistoryHandler mhl = ModifyHistoryHandler.getInstance();
		    	if(!oldValue.equals(newValue))
		    	{
		    		ModifyHistory record = new ModifyHistory();
					record.setEntityId(pkValue);
					record.setEntityType(entityName);
					record.setFieldName(entry.getKey().toString());
					record.setNewValue(entry.getValue()==null?"":entry.getValue().toString());
					record.setOldValue(oldValue);
					//CaseConstants.OPERATION_MODIFY_FIELD:
					record.setOperation(operator);
					record.setUpdaterId(userId);
					record.setUpdateDate(DateUtils.getSysTimestamp());
					mhl.addModifyHistory(record);
		    	}
		    }
		}
		
		
    }
   
	public Object actUpdate() {
		DataSourceMeta dsMeta = loadDsMeta();
		List updatableFields = dsMeta.getUpdatableFieldNames();
		Map vars = requestExistingVars(updatableFields);
		vars = mapFieldNames(vars);
		String pkValue = requestPkValue();

//		   aims for password encryption
		if (dsMeta.getName().equals("User")) {
			String pwd = (String) vars.get("password");
			String userID = pkValue;

			if (pwd != null) {
				if (userID == null)
					throw Exceptions.code("the parameter is missing").param(
							userID);
				String newPWD = EncryptPassWord.EncryptPwd(userID, pwd);
				
	 			 ////////guiling12.1.1////添加历史密码
	 			User curUser = 
	 				(User)HibernateTemplateEx.getInstance().get(User.class, userID);
	 			String password=curUser.getPassword();
	 			String hisPWD2=curUser.getHistryPWD2();
	 			String hisPWD3=curUser.getHistryPWD3();
	 			if(hisPWD2!=null)
	 			{
	 			vars.put("histryPWD1", hisPWD2);
	 			}
	 			vars.put("histryPWD2", hisPWD3);
	 			vars.put("password", newPWD);	
	 			vars.put("histryPWD3", newPWD);
	 			
	 			int pwdTime = Integer.parseInt(SysParamHandler.getInstance().getParamValue("PWD_AVAILABLE_TIME"));
				Date currDate = DateUtils.getSysDate();
				vars.put("pwdDteS", currDate);
				Calendar cal = Calendar.getInstance();
				cal.setTime(currDate);
				cal.add(Calendar.DATE, pwdTime);
				Date pwdDteE = cal.getTime();
				vars.put("pwdDteE", pwdDteE);
				 ////////guiling12.1.1///////////
			}
			Timestamp updateTime = DateUtils.getSysTimestamp();
			vars.put("updateTime", updateTime);
		}
		
		if (dsMeta.getName().equals("SystemParam")) {
			String caseTypeId = CCaseConstants.CASE_TYPE_COLLECTION_CASE;
			Date updateDate = DateUtils.getBusinessDate(caseTypeId);
			vars.put("updateDate", updateDate);
			
			//最大逾期天数只能输入数字判断
			SQL hql = SQL.begin().sql(" from SystemParam where id.paramName = 'MAX_DUE_DAYS' ").end();
			SystemParam systemParam = (SystemParam)HibernateTemplateEx.getInstance().findOneByHql(hql);
			String paramDesc = "最大预期天数";
			if(systemParam != null && systemParam.getParamDesc() !=null){
				paramDesc = systemParam.getParamDesc();
			}
			if(vars!=null && paramDesc.equals(vars.get("paramDesc"))){
				try {
					int tmpVal = Integer.parseInt(vars.get("paramValue").toString());
				} catch (Exception e) {
					throw Exceptions.code("SystemParam.MAX_DUE_DAYSError");//最大预期天数只能输入整数
				}
			}
		}
		
		if (dsMeta.getName().equals("Dealer")) {//经销商
			vars.put("isModify", "Y");//是否修改赋值为Y
			
			String dealerNewName = vars.get("dealerName").toString();
			JdbcTemplateEx.getInstance().update("update cm_case_sum t set t.dealer_nme = '" + dealerNewName + "' where t.dealer_id = '" + pkValue + "'");//更新案件的经销商名称
		}
		
		//check whether the table needs modify-history log,if isLog is true, should get the entity info
		//before updating 
		//String entityName = getEntityName();
		/*Class entityClass = entityDao.getEntityClass();
		
		String tableName = MappingFieldUtil.loadFromHBM_XML(entityClass.getName()).get("_table_name").toString();
		if(isLog(tableName))
		{
			//get the old data , new data, fields of the entity 
			
			 * @vars : new data, updatablefields
			 * @      : old data
			 
		    Object obj = entityDao.getEntity(pkValue);
		    GenericBean gb = new GenericBean(obj);
		    Iterator it = vars.entrySet().iterator();
		    String userId = getHttpSession().getAttribute("username").toString();
			//User user = (User)EntityManager.get(User.class,userId);
		    while (it.hasNext())
		    {
		    	
		    	Map.Entry entry = (Map.Entry)it.next();
		    	String field = entry.getKey().toString();
		    	String newValue = entry.getValue().toString();
		    	String oldValue = "";
		    	if(gb.getPropertyValue(field)!=null)
		    		oldValue = gb.getPropertyValue(field).toString();
		    	ModifyHistoryHandler mhl = ModifyHistoryHandler.getInstance();
		    	if(!oldValue.equals(newValue))
		    	{
		    		ModifyHistory record = new ModifyHistory();
					record.setEntityId(pkValue);
					record.setEntityType(entityName);
					record.setFieldName(entry.getKey().toString());
					record.setNewValue(entry.getValue().toString());
					record.setOldValue(oldValue);
					record.setOperation(CaseConstants.OPERATION_MODIFY_FIELD);
					record.setUpdaterId(userId);
					record.setUpdateDate(DateUtils.getSysTimestamp());
					mhl.addModifyHistory(record);
		    	}
		    }
		}
		*/
		
      
		Object entity = entityDao.getEntity(pkValue);
		if (entity == null)
			throw Exceptions.code("web.err_missing_entity").param(
					getEntityName()).param(requestPkValue());

		GenericBean gb = new GenericBean(entity);
		
		//record the edit info
	    logRecord(CaseConstants.OPERATION_MODIFY_FIELD,
	        		getEntityName(),entityDao.getEntityClass().getName(),getUserId(),gb,pkValue,vars);
	    
		Object input = entityDao.newEntity();
		if (entityDao.isDynamicMap()) {
			GenericBean bean = wrapBean(input);
			vars = bean.convertValues(vars, entityDao.getPropClasses());
			((Map) entity).putAll(vars);
		} else {
			GenericBean bean = wrapBean(input);
			bean.setPropertyValues(vars);
			bean.copyPropertiesTo(entity, vars.keySet());
		}
		entityDao.updateEntity(entity);
		if (flushSession)
			entityDao.flushSession();

		setTransientVar(PK_VALUE_NAME, pkValue);
		setTransientVar(RECORD_NAME, entity);

		return success();
	}

	/*Add to fix E067 begin*/
	public Object addAndReturn(){
		DataSourceMeta dsMeta = loadDsMeta();
		List addableFields = dsMeta.getAddableFieldNames();
		Map vars = requestExistingVars(addableFields);
		vars = mapFieldNames(vars);

		// added by Lihuijuan , aims for password encryption
		if (dsMeta.getName().equals("User")) {
			String pwd = (String) vars.get("password");
			String userID = (String) vars.get("userId");
			if (userID == null)
				throw Exceptions.code("ds.userId_is_null");
			if (pwd == null)
				throw Exceptions.code("ds.pwd_is_null").param(pwd);
			String newPWD = EncryptPassWord.EncryptPwd(userID, pwd);
			vars.put("password", newPWD);
			/////////////////guiling 12.1.2
			vars.put("histryPWD3", newPWD);
			////////////////guiling 12.1.2
			Timestamp createTime = DateUtils.getSysTimestamp();
			vars.put("createTime", createTime);
			vars.put("updateTime", createTime);
			//////////////////guiling12.1.3
			int pwdTime = Integer.parseInt(SysParamHandler.getInstance().getParamValue("PWD_AVAILABLE_TIME"));
			Date currDate = DateUtils.getSysDate();
			vars.put("pwdDteS", currDate);
			setTransientVar("pwdDteS", currDate);
			Calendar cal = Calendar.getInstance();
			cal.setTime(currDate);
			cal.add(Calendar.DATE, pwdTime);
			Date pwdDteE = cal.getTime();
			vars.put("pwdDteE", pwdDteE);
			setTransientVar("pwdDteE", pwdDteE);
			//////////////guiling12.1.3
		}
		
		if (dsMeta.getName().equals("SystemParam")) {
			String caseTypeId = CCaseConstants.CASE_TYPE_COLLECTION_CASE;
			Date updateDate = DateUtils.getBusinessDate(caseTypeId);
			vars.put("updateDate", updateDate);
		}

		Object entity = entityDao.newEntity();
		if (entityDao.isDynamicMap()) {
			GenericBean bean = wrapBean(entity);
			vars = bean.convertValues(vars, entityDao.getPropClasses());
			((Map) entity).putAll(vars);
		} else {
			GenericBean bean = wrapBean(entity);
			bean.setPropertyValues(vars);
		}
		Object pkValue = entityDao.saveEntity(entity);
		if (flushSession)
			entityDao.flushSession();

		setTransientVar(PK_VALUE_NAME, pkValue);
		setTransientVar(RECORD_NAME, entity);
		
		//record the edit info
	    logRecord(CaseConstants.OPERATION_ADD_ENTITY,
	        		getEntityName(),entityDao.getEntityClass().getName(),getUserId(),null,pkValue.toString(),vars);
	    
		refreshPager();

		return entity;
	}
	/*Add to fix E067 end*/
	
	public Object actAdd() {
		DataSourceMeta dsMeta = loadDsMeta();
		List addableFields = dsMeta.getAddableFieldNames();
		Map vars = requestExistingVars(addableFields);
		vars = mapFieldNames(vars);

		// added by Lihuijuan , aims for password encryption
		if (dsMeta.getName().equals("User")) {
			String pwd = (String) vars.get("password");
			String userID = (String) vars.get("userId");
			if (userID == null)
				throw Exceptions.code("ds.userId_is_null");
			if (pwd == null)
				throw Exceptions.code("ds.pwd_is_null").param(pwd);
			String newPWD = EncryptPassWord.EncryptPwd(userID, pwd);
			vars.put("password", newPWD);
			/////////////////guiling 12.1.2
			vars.put("histryPWD3", newPWD);
			////////////////guiling 12.1.2
			Timestamp createTime = DateUtils.getSysTimestamp();
			vars.put("createTime", createTime);
			vars.put("updateTime", createTime);
			//////////////////guiling12.1.3
			int pwdTime = Integer.parseInt(SysParamHandler.getInstance().getParamValue("PWD_AVAILABLE_TIME"));
			Date currDate = DateUtils.getSysDate();
			vars.put("pwdDteS", currDate);
			setTransientVar("pwdDteS", currDate);
			Calendar cal = Calendar.getInstance();
			cal.setTime(currDate);
			cal.add(Calendar.DATE, pwdTime);
			Date pwdDteE = cal.getTime();
			vars.put("pwdDteE", pwdDteE);
			setTransientVar("pwdDteE", pwdDteE);
			//////////////guiling12.1.3
		}
		
		if (dsMeta.getName().equals("SystemParam")) {
			String caseTypeId = CCaseConstants.CASE_TYPE_COLLECTION_CASE;
			Date updateDate = DateUtils.getBusinessDate(caseTypeId);
			vars.put("updateDate", updateDate);
		}

		Object entity = entityDao.newEntity();
		if (entityDao.isDynamicMap()) {
			GenericBean bean = wrapBean(entity);
			vars = bean.convertValues(vars, entityDao.getPropClasses());
			((Map) entity).putAll(vars);
		} else {
			GenericBean bean = wrapBean(entity);
			bean.setPropertyValues(vars);
		}
		Object pkValue = entityDao.saveEntity(entity);
		if (flushSession)
			entityDao.flushSession();

		setTransientVar(PK_VALUE_NAME, pkValue);
		setTransientVar(RECORD_NAME, entity);

//		check whether the table needs modify history log
/*		String entityName = getEntityName();
		Class entityClass = entityDao.getEntityClass();
		
		String tableName = MappingFieldUtil.loadFromHBM_XML(entityClass.getName()).get("_table_name").toString();
	
		if(isLog(tableName))
		{
			//get all the added fields and values
			String userId = getHttpSession().getAttribute("username").toString();
			//User user = (User)EntityManager.get(User.class,userId);
			//String userName = user.getUserId();
			Iterator it = vars.entrySet().iterator();
			ModifyHistoryHandler mhl = ModifyHistoryHandler.getInstance();
			while(it.hasNext())
			{
				Map.Entry entry = (Map.Entry)it.next();
				ModifyHistory modifyHistory = new ModifyHistory();
				modifyHistory.setEntityId(pkValue.toString());
				modifyHistory.setEntityType(entityName);
				modifyHistory.setFieldName(entry.getKey().toString());
				modifyHistory.setNewValue(entry.getValue().toString());
				modifyHistory.setOperation(CaseConstants.OPERATION_ADD_ENTITY);
				modifyHistory.setUpdaterId(userId);
				modifyHistory.setUpdateDate(new Timestamp(System.currentTimeMillis()));
				mhl.addModifyHistory(modifyHistory);
			}

		}*/
		
		//record the edit info
	    logRecord(CaseConstants.OPERATION_ADD_ENTITY,
	        		getEntityName(),entityDao.getEntityClass().getName(),getUserId(),null,pkValue.toString(),vars);
	    
		refreshPager();

		return success();
	}

	public Object actReload() {
		thisObj.remove(DS_META_NAME);
		loadDsMeta();
		return actQuery();
	}

	public Object actRestore() {
		return success();
	}

	public Object actViewRelation() {
		String pkValue = request(getPkField()).stripedStringValue();
		if (pkValue == null)
			throw Exceptions.code("web.err_no_pk_value_specified");
		Object entity = entityDao.getEntity(pkValue);
		if (entity == null)
			throw Exceptions.code("ds.err_missing_entity").param(
					getEntityName()).param(pkValue);
		setTransientVar(RECORD_NAME, entity);

		String relationName = request(RELATION_NAME).stripedStringValue();
		if (relationName == null)
			throw Exceptions.code("web.err_no_relation_arg");
		/*EntityRelation relation = loadDsMeta().getEntityRelation(relationName);
		if (relation == null)
			throw Exceptions.code("web.err_unknown_relation").param(
					relationName).param(getEntityName());

		String localField = relation.getLocalField();
		// GenericBean bean = wrapBean(entity);
		if (relation.isToOne()) {
			Object localFieldValue = entityDao.getPropertyValue(entity,
					localField);
			Object relatedIdValue = entityDao.getHibernateTemplateEx()
					.toEntityId(localFieldValue);
			setTransientVar("relatedIdValue", relatedIdValue);
		} else if (relation.isToMany()) {
			setTransientVar("relatedIdValue", pkValue);
		} else if (relation.isToMapping()) {
			// setTransientVar("relatedEnum",loadRelatedEnum(relation));
			setTransientVar("relatedValues", entityDao.getPropertyValue(entity,
					localField));
			setTransientVar("relatedIdValue", pkValue);
		}*/

		setTransientVar(PK_VALUE_NAME, pkValue);
		//setTransientVar(RELATION_NAME, relation);
		return success();
	}

	List loadRelatedEnum(EntityRelation relation) {
		Debug.check(relation.isToMapping());

		EntityDao dao = new EntityDao(entityDao.getSessionFactory());
		dao.setEntityName(relation.getRelatedEntityName());
		SQL filter = relation.getFilter();
		SQL cond = null;
		if (filter != null) {
			List params = WebUtils.evaluateExprList(filter.getParams(), this);
			cond = filter.copy();
			cond.setParams(params);
		}
		List data = dao.list(cond).getAll();
		
		/*
		 * if(data == null || data.isEmpty()) return null; List fields =
		 * Arrays.asList(new
		 * String[]{relation.getRelatedField(),relation.getRelatedNameField()});
		 * GenericBean bean = new GenericBean("",false); int i,n=data.size();
		 * List ret = new ArrayList(n); for(i=0;i<n;i++){
		 * bean.setWrappedInstance(data.get(i)); Map row =
		 * bean.getPropertyValuesMap(fields); ret.add(row); } return ret;
		 */
		return data;
	}

	public Object actPreSetMapping() {
		String pkValue = request(getPkField()).stripedStringValue();
		if (pkValue == null)
			throw Exceptions.code("web.err_no_pk_value_specified");
		Object entity = entityDao.getEntity(pkValue);
		if (entity == null)
			throw Exceptions.code("ds.err_missing_entity").param(
					getEntityName()).param(pkValue);
		setTransientVar(RECORD_NAME, entity);

		String relationName = request(RELATION_NAME).stripedStringValue();
		if (relationName == null)
			throw Exceptions.code("web.err_no_relation_arg");
		/*EntityRelation relation = loadDsMeta().getEntityRelation(relationName);
		if (relation == null)
			throw Exceptions.code("web.err_unknown_relation").param(
					relationName).param(getEntityName());

		// GenericBean bean = new GenericBean(entity, false);
		String localField = relation.getLocalField();
		setTransientVar("relatedValues", entityDao.getPropertyValue(entity,
				localField));
		Debug.check(relation.isToMapping());

		setTransientVar("relatedEnum", loadRelatedEnum(relation));*/

		setTransientVar(PK_VALUE_NAME, pkValue);
		//setTransientVar(RELATION_NAME, relation);
		
		/*if (entity.getClass()==Role.class && relation.getName().equals("models"))
		{
			List modelExs = ModelHandler.getInstance().findAllModelEx();
			setTransientVar("modelEx",modelExs);
		}
*/
		return success();
	}
/*
	public Object actSetRelation() {
		// Map map = getRequest().getParameterMap();
		String pkValue = request(getPkField()).stripedStringValue();
		if (pkValue == null)
			throw Exceptions.code("web.err_no_pk_value_specified");
		Object entity = entityDao.getEntity(pkValue);
		if (entity == null)
			throw Exceptions.code("ds.err_missing_entity").param(
					getEntityName()).param(pkValue);
		setTransientVar(RECORD_NAME, entity);

		String relationName = request(RELATION_NAME).stripedStringValue();
		if (relationName == null)
			throw Exceptions.code("web.err_no_relation_arg");
		EntityRelation relation = loadDsMeta().getEntityRelation(relationName);
		if (relation == null)
			throw Exceptions.code("web.err_unknown_relation").param(
					relationName).param(getEntityName());

		String localField = relation.getLocalField();
		// GenericBean bean = wrapBean(entity);
		if (relation.isToOne()) {
			String relatedValue = request(localField).stripedStringValue();
			
			String entityName = getEntityName();
			
			String className=entityDao.getEntityClass().getName();
			String tableName =null;

	    	if(tableMap.containsKey(className)){
	    		tableName=(String)tableMap.get(className);
	    	}else{
	    		tableName = MappingFieldUtil.loadFromHBM_XML(className).get("_table_name").toString();
	    		tableMap.put(className,tableName);
	    	}
			if(isLog(tableName)){
				String userId = getHttpSession().getAttribute("username").toString();
				ModifyHistoryHandler mhl = ModifyHistoryHandler.getInstance();
				
					ModifyHistory modifyHistory = new ModifyHistory();
					modifyHistory.setEntityId(pkValue.toString());
					modifyHistory.setEntityType(entityName.substring(0, 3)+relation.getName().substring(0, 3));
					modifyHistory.setFieldName("");
					modifyHistory.setNewValue(relatedValue);
					String oldValue = "";
			    	if(entityDao.getPropertyValue(entity, localField)!=null)
			    		oldValue = entityDao.getPropertyValue(entity, localField).toString();
					modifyHistory.setOldValue(oldValue);
					modifyHistory.setOperation(CaseConstants.OPERATION_MODIFY_FIELD);
					modifyHistory.setUpdaterId(userId);
					modifyHistory.setUpdateDate(new Timestamp(System.currentTimeMillis()));
					mhl.addModifyHistory(modifyHistory);
				
			}
			
			entityDao.setPropertyValue(entity, localField, relatedValue);
		} else if (relation.isToMany() || relation.isToMapping()) {
			List relatedValues = request(localField).listValue();
			Collection col = (Collection) entityDao.getPropertyValue(entity,
					localField);
			if (relatedValues == null || relatedValues.isEmpty()) {
				String entityName = getEntityName();
				
				String className=entityDao.getEntityClass().getName();
				String tableName =null;

		    	if(tableMap.containsKey(className)){
		    		tableName=(String)tableMap.get(className);
		    	}else{
		    		tableName = MappingFieldUtil.loadFromHBM_XML(className).get("_table_name").toString();
		    		tableMap.put(className,tableName);
		    	}
		    	if(isLog(tableName)){
					String userId = getHttpSession().getAttribute("username").toString();
					ModifyHistoryHandler mhl = ModifyHistoryHandler.getInstance();
					Iterator it = col.iterator();
					
					while(it.hasNext()){
						ModifyHistory modifyHistory = new ModifyHistory();
						modifyHistory.setEntityId(pkValue.toString());
						modifyHistory.setEntityType(entityName.substring(0, 3)+relation.getName().substring(0, 3));
						modifyHistory.setFieldName("");
						modifyHistory.setNewValue("");
						try {
							modifyHistory.setOldValue(BeanUtils.getProperty(it.next(), relation.getRelatedField()));
						} catch (IllegalAccessException e) {
							// TODO Auto-generated catch block
							e.printStackTrace();
						} catch (InvocationTargetException e) {
							// TODO Auto-generated catch block
							e.printStackTrace();
						} catch (NoSuchMethodException e) {
							// TODO Auto-generated catch block
							e.printStackTrace();
						}
						modifyHistory.setOperation(CaseConstants.OPERATION_MODIFY_FIELD);
						modifyHistory.setUpdaterId(userId);
						modifyHistory.setUpdateDate(new Timestamp(System.currentTimeMillis()));
						mhl.addModifyHistory(modifyHistory);
					}
				}
				col.clear();
			} else {
				EntityDao dao = new EntityDao(entityDao.getSessionFactory());
				dao.setEntityName(relation.getRelatedEntityName());
				List relatedEntities = dao.mapIdToEntities(relatedValues);
				
				String entityName = getEntityName();
				
				String className=entityDao.getEntityClass().getName();
				String tableName =null;

		    	if(tableMap.containsKey(className)){
		    		tableName=(String)tableMap.get(className);
		    	}else{
		    		tableName = MappingFieldUtil.loadFromHBM_XML(className).get("_table_name").toString();
		    		tableMap.put(className,tableName);
		    	}
		    	if(isLog(tableName)){
					String userId = getHttpSession().getAttribute("username").toString();
					ModifyHistoryHandler mhl = ModifyHistoryHandler.getInstance();
					List list1 = new ArrayList();
					list1.addAll(col);
					List list2 = new ArrayList();
					list2.addAll(relatedEntities);
					list1.removeAll(list2);
					Iterator it = list1.iterator();
					while(it.hasNext()){
						ModifyHistory modifyHistory = new ModifyHistory();
						modifyHistory.setEntityId(pkValue.toString());
						modifyHistory.setEntityType(entityName.substring(0, 3)+relation.getName().substring(0, 3));
						modifyHistory.setFieldName("");
						modifyHistory.setNewValue("");
						try {
							modifyHistory.setOldValue(BeanUtils.getProperty(it.next(), relation.getRelatedField()));
						} catch (IllegalAccessException e) {
							// TODO Auto-generated catch block
							e.printStackTrace();
						} catch (InvocationTargetException e) {
							// TODO Auto-generated catch block
							e.printStackTrace();
						} catch (NoSuchMethodException e) {
							// TODO Auto-generated catch block
							e.printStackTrace();
						}
						modifyHistory.setOperation(CaseConstants.OPERATION_MODIFY_FIELD);
						modifyHistory.setUpdaterId(userId);
						modifyHistory.setUpdateDate(new Timestamp(System.currentTimeMillis()));
						mhl.addModifyHistory(modifyHistory);
					}
					list1.clear();
					list1.addAll(col);
					list2.removeAll(list1);
					it=list2.iterator();
					while(it.hasNext()){
						ModifyHistory modifyHistory = new ModifyHistory();
						modifyHistory.setEntityId(pkValue.toString());
						modifyHistory.setEntityType(entityName.substring(0, 3)+relation.getName().substring(0, 3));
						modifyHistory.setFieldName("");
						try {
							modifyHistory.setNewValue(BeanUtils.getProperty(it.next(), relation.getRelatedField()));
						} catch (IllegalAccessException e) {
							// TODO Auto-generated catch block
							e.printStackTrace();
						} catch (InvocationTargetException e) {
							// TODO Auto-generated catch block
							e.printStackTrace();
						} catch (NoSuchMethodException e) {
							// TODO Auto-generated catch block
							e.printStackTrace();
						}
						modifyHistory.setOldValue("");
						modifyHistory.setOperation(CaseConstants.OPERATION_MODIFY_FIELD);
						modifyHistory.setUpdaterId(userId);
						modifyHistory.setUpdateDate(new Timestamp(System.currentTimeMillis()));
						mhl.addModifyHistory(modifyHistory);
					}
				}
				
				col.retainAll(relatedEntities);
				relatedEntities.removeAll(col);
				col.addAll(relatedEntities);
			}
		} else {
			throw Exceptions.code("web.err_unknown_relation_type").param(
					relation);
		}
		if (flushSession)
			entityDao.flushSession();

		setTransientVar(PK_VALUE_NAME, pkValue);
		setTransientVar(RELATION_NAME, relation);
		return success();
	}
*/
	public Object actRemoveQueried() {
		Pager pager = getPager();
		if (pager == null)
			return success();

		EntityPageViewer viewer = (EntityPageViewer) pager.getViewer();
		SQL cond = viewer.getCondition(false);
		try{
			entityDao.deleteEntryByCond(cond);
		}
		catch(Exception e){
			throw Exceptions.code("db.db.err_ConstraintDeleteExcption ").param(
					getEntityName());
		}
		pager.refresh();// refresh the pager count
		return success();
	}

	public List findByHQL(SQL hql) {
		if (hql == null)
			return null;
		// return
		// this.getEntityDao().getHibernateTemplateEx().findBySql(hql,mapping);
		if (hql.getParams() == null || hql.getParams().size() == 0)
			return getEntityDao().getHibernateTemplate().find(hql.getText());
		return getEntityDao().getHibernateTemplate().find(hql.getText(),
				hql.getParamsArray());
	}

	public Object findFirstByHQL(SQL hql) {
		if (hql == null)
			throw Exceptions.code("dw.hql_entity_is_null");
		return this.getEntityDao().getHibernateTemplateEx().findOneByHql(hql);
		// return null;
	}
	public List findPartByHQL(SQL hql,int startpos,int maxMount) {
		if (hql == null)
			throw Exceptions.code("dw.hql_entity_is_null");
		return this.getEntityDao().getHibernateTemplateEx().findPartByHql(hql,startpos,maxMount);
		// return null;
	}
	public List executeNameQuery(String queryName, List objArr) {
		if (queryName == null || queryName.length() <= 0)
			return null;
		if (objArr == null || objArr.size() <= 0)
			return getEntityDao().getHibernateTemplateEx().findByNamedQuery(
					queryName);
		else
			return getEntityDao().getHibernateTemplateEx().findByNamedQuery(
					queryName, objArr.toArray());
	}

	public int excuteSQL(SQL sql) {
		if (sql == null)
			return -1;
		if (sql.getParams() == null || sql.getParams().size() == 0)
			return this.getEntityDao().getJdbcTemplateEx()
					.update(sql.getText());
		else
			return this.getEntityDao().getJdbcTemplateEx().update(
					sql.getText(), sql.getParamsArray());
	}

	public void setPropertyUsingRequestParams(List fdList, Object obj) {// According
																		// to
																		// the
																		// parameters
																		// of
																		// ther
																		// request,set
																		// the
																		// properties
																		// listed
																		// in
																		// the
																		// fdList锟斤拷
		Map parasMap = this.requestExistingVars(fdList);

		GenericBean genbean = new GenericBean(obj);
		Map paraMap = genbean.convertValuesTo(parasMap);
		genbean.setPropertyValues(paraMap);
	}

	
	public List querySQL(SQL sql) {
		return getEntityDao().getJdbcTemplateEx().find(sql);
	}
	
	// to check whether the table need log or not 
	public boolean isLog(String entityName)
	{
		
		return EnumLoader.getInstance().loadByName("getIsLog").getItemValue(entityName)!=null;
//		
//		List list = new ArrayList();
//		list.add(entityName);
//		SQL sql = SQLMapService.getSQL("getIsLog",list);
//		Map result = entityDao.getJdbcTemplateEx().findFirst(sql);
//		if (result==null)
//			return false;
//		else if ((result.get("ISLOG")).equals("Y"))
//			return true;
//		return false;
	}

	public String requestTaskTypeId() {
		String taskTypeId = request("taskTypeId").stringValue();
		return taskTypeId;
	}


	public MyCase requestCase() {
		String caseId=requestCaseId();
		return (MyCase) EntityManager.get(MyCase.class, caseId);
	}
	public String requestCaseId() {
		String caseId = request("caseId").stringValue();
		if (caseId == null)
			throw Exceptions.code("wf.err_null_case_id");
	
		return caseId;
	}
	public String requestTaskId() {
		String taskId = request("taskId").stringValue();
		if (taskId == null)
			throw Exceptions.code("wf.err_null_task_id");
	
		return taskId;
	}

	//校验当前岗位是否具备指定栏目的访问权限
	public void validateAuth(String modelId, String modelName){
		SQL validSql = SQL.begin().sql("SELECT model_id FROM SM_ROLE_MODEL srm ,SM_ROLE_POSITION srp WHERE srm.ROLE_ID = srp.ROLE_ID AND srp.POSITION_ID = ? and srm.model_id = ? ", this.getPositionId(), modelId).end();
		List validList = JdbcTemplateEx.getInstance().find(validSql);
		if(validList != null && validList.size()>0){

		}else{
			try {
				this.getResponse().getWriter().print("<b><font color='#FF0000'>警告：禁止越权访问</font></b>");
				throw Exceptions.code("用户：" + this.getUserId() + "，越权访问"+modelName !=null?"["+ modelName +"]！":"");
			} catch (IOException e) {
				e.printStackTrace();
				success();
			}
		}

	}

	//校验当前岗位是否具备指定栏目列表的访问权限
	public void validateAuth(List<String> modelIdList){
		if(modelIdList == null || modelIdList.isEmpty()){
			return;
		}

		// 构建IN查询条件
		SqlBuilder validSql = SQL.begin()
			.sql("SELECT DISTINCT model_id FROM SM_ROLE_MODEL srm, SM_ROLE_POSITION srp ")
			.sql("WHERE srm.ROLE_ID = srp.ROLE_ID AND srp.POSITION_ID = ? ", this.getPositionId())
			.sql("AND srm.model_id IN (");
		
		// 添加IN条件的参数
		for(int i = 0; i < modelIdList.size(); i++){
			if(i > 0){
				validSql.sql(", ");
			}
			validSql.sql("?", modelIdList.get(i));
		}
		validSql.sql(")");

		List validList = JdbcTemplateEx.getInstance().find(validSql.end());
		
		// 检查是否有权限（只要有一个modelId有权限就通过）
		if(validList != null && validList.size() > 0){
			// 有权限，通过验证
		}else{
			try {
				this.getResponse().getWriter().print("<b><font color='#FF0000'>警告：禁止越权访问</font></b>");
				String errorMsg = "用户：" + this.getUserId() + "，越权访问";
				throw Exceptions.code(errorMsg);
			} catch (IOException e) {
				e.printStackTrace();
				success();
			}
		}
	}
}