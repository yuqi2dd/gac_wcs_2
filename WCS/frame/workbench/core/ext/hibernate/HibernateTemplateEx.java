package workbench.core.ext.hibernate;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.sql.SQLException;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Vector;
import org.apache.log4j.Logger;
import net.atos.wcs.CommonUtils;

import org.apache.log4j.Logger;
import org.hibernate.CacheMode;
import org.hibernate.Criteria;
import org.hibernate.EntityMode;
import org.hibernate.Filter;
import org.hibernate.FlushMode;
import org.hibernate.HibernateException;
import org.hibernate.Query;
import org.hibernate.SQLQuery;
import org.hibernate.ScrollMode;
import org.hibernate.ScrollableResults;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.DetachedCriteria;
import org.hibernate.engine.SessionImplementor;
import org.hibernate.metadata.ClassMetadata;
import org.hibernate.type.Type;
import org.springframework.beans.factory.BeanNameAware;
import org.springframework.context.ApplicationContext;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.orm.hibernate3.HibernateCallback;
import org.springframework.orm.hibernate3.HibernateTemplate;
import org.springframework.orm.hibernate3.SessionFactoryUtils;
import org.springframework.orm.hibernate3.SessionHolder;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.TransactionCallback;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.atos.batch.ApplicationInstance;
import com.atos.batch.BatchRunListener;

import workbench.core.db.SQL;
import workbench.functions.common.web.servlet.WorkbenchContextLoaderServlet;
import workbench.core.java.util.Coercions;
import workbench.core.services.BeanLoader;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.utils.StringUtils;

/**
 * @author Canonical <canonical.cqh@gmail.com>
 */
public class HibernateTemplateEx extends HibernateTemplate implements BeanNameAware{
	private static Logger logger = Logger.getLogger(HibernateTemplateEx.class);
	String beanName;
	HibernateTemplateEx hibernatetemplateEx=null;
	//private static ApplicationContext ctx = ApplicationInstance.getApplicationContextInstance();

	private static ApplicationContext ctx = null;

	private static ApplicationContext getContext() {
		if (ctx == null) {
			// 关键优化：在Web环境中优先使用已有的上下文，避免重复创建
			if (CommonUtils.isWebApp()) {
				ApplicationContext webCtx = WorkbenchContextLoaderServlet.getContext();
				if (webCtx != null) {
					ctx = webCtx;
				} else {
					// Web环境但上下文还未初始化（不应该发生）
					ctx = ApplicationInstance.getApplicationContextInstance();
				}
			} else {
				// 批处理/独立运行环境
				ctx = ApplicationInstance.getApplicationContextInstance();
			}
		}
		return ctx;
	}
	public HibernateTemplateEx(){}
	
	public HibernateTemplateEx(SessionFactory sessionFactory){
		super(sessionFactory);
	}
	public static HibernateTemplateEx getInstance(){
		HibernateTemplateEx templateEx=(HibernateTemplateEx) getContext().getBean("hibernateTemplateEx");
		return templateEx;
	}

	public static HibernateTemplateEx getInstanceBackup(){
		HibernateTemplateEx templateEx = (HibernateTemplateEx) getContext().getBean("hibernateTemplateExBackup");
		return templateEx;
	}

	public static HibernateTemplateEx getInstanceWcsMd(){
		HibernateTemplateEx templateEx = (HibernateTemplateEx) getContext().getBean("hibernateTemplateExWcsMd");
		return templateEx;
	}

	public static HibernateTemplateEx getInstanceWcsMdBackUp(){
		HibernateTemplateEx templateEx = (HibernateTemplateEx) getContext().getBean("hibernateTemplateExWcsMdBackup");
		return templateEx;
	}

	public String getBeanName() {
		return beanName;
	}

	public void setBeanName(String beanName) {
		this.beanName = beanName;
	}
	
	public Object executeWithFilters(final List filters, final HibernateCallback action){
		return this.execute(new HibernateCallback(){
			public Object doInHibernate(Session session) throws SQLException{
				enableFilters(session,filters);
				try{
					return action.doInHibernate(session);
				}finally{
					disableFilters(session,filters);
				}
			}
		});
	}

	public Object executeWithSession(HibernateCallback action){
		return executeWithSession(action,isExposeNativeSession());
	}
	
	public Object executeWithSession(HibernateCallback action, boolean exposeNativeSession) throws DataAccessException {
		Session session = getSession();
		boolean existingTransaction = SessionFactoryUtils.isSessionTransactional(session, getSessionFactory());
		if (existingTransaction) {
			logger.debug("Found thread-bound Session for HibernateTemplate");
		}else {
			TransactionSynchronizationManager.bindResource(getSessionFactory(), new SessionHolder(session));
		}

		FlushMode previousFlushMode = null;
		try {
			previousFlushMode = applyFlushMode(session, existingTransaction);
			enableFilters(session);
			Session sessionToExpose = (exposeNativeSession ? session : createSessionProxy(session));
			Object result = action.doInHibernate(sessionToExpose);
			flushIfNecessary(session, existingTransaction);
			return result;
		}
		catch (HibernateException ex) {
			throw convertHibernateAccessException(ex);
		}
		catch (SQLException ex) {
			throw convertJdbcAccessException(ex);
		}
		finally {
			if (existingTransaction) {
				logger.debug("Not closing pre-bound Hibernate Session after HibernateTemplate");
				disableFilters(session);
				if (previousFlushMode != null) {
					session.setFlushMode(previousFlushMode);
				}
			}else {
				TransactionSynchronizationManager.unbindResource(getSessionFactory());
				SessionFactoryUtils.releaseSession(session, getSessionFactory());
			}
		}
	}	
	
	public Object findOneByHql(SQL hql){
		final String queryString = hql.getText();
		final Object[] values = hql.getParamsArray();
		return  execute(new HibernateCallback() {
			public Object doInHibernate(Session session) throws HibernateException {
				Query queryObject = session.createQuery(queryString);
				prepareQuery(queryObject);
				if (values != null) {
					for (int i = 0; i < values.length; i++) {
						queryObject.setParameter(i, values[i]);
					}
				}
				queryObject.setMaxResults(1);
				return queryObject.uniqueResult();
			}
		}, true);
	}	
	
	public int findInt(SQL sql, int defaultValue){
		Object obj = this.findOneByHql(sql);
		return Coercions.toInt(obj,defaultValue);
	}	
	public double findDouble(SQL sql, double defaultValue){
		Object obj = this.findOneByHql(sql);
		return Coercions.toDouble(obj,defaultValue);
	}
	public double findDouble(String sql, double defaultValue){
		
		Object obj = this.findOneBySql(SQL.begin().sql(sql).end());
		return Coercions.toDouble(obj,defaultValue);
	}	
	
	
	protected void addEntities(SQLQuery query, Map mapping){
		if(mapping == null || mapping.isEmpty())
			return;
		Iterator it = mapping.entrySet().iterator();
		while(it.hasNext()){
			Map.Entry entry = (Map.Entry)it.next();
			String name = (String)entry.getKey();
			Object o = entry.getValue();
			String entryName = o instanceof Class ?
					((Class)o).getName() : (String)o;
			query.addEntity(name,entryName);
		}
	}
	@Deprecated
	public Object findOneBySql(SQL sql, final Map mappings){
		//	if(mappings == null || mappings.isEmpty())
		//		return findOneByJdbc(sql);
		
		final String queryString = sql.getText();
		final Object[] values = sql.getParamsArray();
		return  execute(new HibernateCallback() {
			public Object doInHibernate(Session session) throws HibernateException {
				SQLQuery queryObject = session.createSQLQuery(queryString);
				addEntities(queryObject, mappings);
				if (values != null) {
					for (int i = 0; i < values.length; i++) {
						queryObject.setParameter(i, values[i]);
					}
				}
				queryObject.setMaxResults(1);
				return queryObject.uniqueResult();
			}
		}, true);		
	}
	public List findByHQL(SQL sql)
	{
		return this.find(sql.getText(),sql.getParamsArray());
	}
	
	public List findByHQL(SQL hql,Map params) {
		String[] paramNames = StringUtils.objectArrToStringArr(params.keySet().toArray());
		return this.findByNamedParam(hql.getText(), paramNames, params.values().toArray());
	}
	public Object findOneBySql(SQL sql){
		return findOneBySql(sql,null);
	}
	
	public boolean existsBySql(SQL sql){
		return findOneBySql(sql) != null;
	}
	public boolean existsByHQL(SQL sql){
		return this.findOneByHql(sql)!=null;
	}
	public List findBySql(SQL sql, final Map mappings){
		
		final String queryString = sql.getText();
		final Object[] values = sql.getParamsArray();
		return (List) execute(new HibernateCallback() {
			public Object doInHibernate(Session session) throws HibernateException {
				SQLQuery queryObject = session.createSQLQuery(queryString);
				addEntities(queryObject, mappings);
				if (values != null) {
					for (int i = 0; i < values.length; i++) {
						queryObject.setParameter(i, values[i]);
					}
				}
				return queryObject.list();
			}
		}, true);		
	}
	
	public List findBySqlIn(SQL sql, final Map mappings){
		final String queryString = sql.getText();
		final Object[] values = sql.getParamsArray();
		return (List) execute(new HibernateCallback() {
			public Object doInHibernate(Session session) throws HibernateException {
				SQLQuery queryObject = session.createSQLQuery(queryString);
				addEntities(queryObject, mappings);
				if (values != null) {
					queryObject.setParameterList("param", values);
				}
				return queryObject.list();
			}
		}, true);		
	}
		
	public List findBySql(SQL dataSql,int startPos, int maxCount) {
		final int firstResult = startPos - 1;
		final int maxResults = maxCount;
		final String queryString = dataSql.getText();
		final Object[] values = dataSql.getParamsArray();
		return (List) execute(new HibernateCallback() {
			public Object doInHibernate(Session session) throws HibernateException {
				Query queryObject = session.createSQLQuery(queryString);
				if (values != null) {
					for (int i = 0; i < values.length; i++) {
						queryObject.setParameter(i, values[i]);
					}
				}
				if(firstResult > 0)
					queryObject.setFirstResult(firstResult);
				if(maxResults > 0)
					queryObject.setMaxResults(maxResults);
				return queryObject.list();
			}
		}, true);
	}	
	/*
	public List findBySql_withParaMap(SQL dataSql,Map paraMap,final Map classMap) {

		final String queryString = dataSql.getText();
		final Object[] values = dataSql.getParamsArray();
		final Map parasMap=paraMap;
		
		return (List) execute(new HibernateCallback() {
			public Object doInHibernate(Session session) throws HibernateException {
				Query queryObject = session.createQuery(queryString);
				//addEntities(queryObject, classMap);
				if (values != null) {
					for (int i = 0; i < values.length; i++) {
						queryObject.setParameter(i, values[i]);
					}
				}
				if(parasMap!=null)
			    {
					Iterator it=parasMap.entrySet().iterator(); 
				    while(it.hasNext())
				   {
					Map.Entry entry=(Map.Entry)it.next();
					String key=(String)entry.getKey();
					//if(entry.getValue().getClass().getName().equals(ArrayList.class.getClass().getName()))
						//queryObject.setParameterList(key,(Collection)entry.getValue());
					//else
					    queryObject.setParameter(key,entry.getValue());
				   }
			    }
				return queryObject.list();
			}
		}, true);
	}	*/
	public int ExcuteBatchUpdate(final SQL datasql,final Map paraMap){
		final String queryString = datasql.getText();
		final Object[] values = datasql.getParamsArray();
		final Map parasMap=paraMap;
		Object ret = 
		execute(new HibernateCallback(){
			public Object doInHibernate(Session session) throws HibernateException, SQLException {
				Query query = createQuery(session,datasql);
				if (values != null) {
					for (int i = 0; i < values.length; i++) {
						query.setParameter(i, values[i]);
					}
				}
				if(parasMap!=null)
			    {
					Iterator it=parasMap.entrySet().iterator(); 
				    while(it.hasNext())
				   {
					Map.Entry entry=(Map.Entry)it.next();
					String key=(String)entry.getKey();
					query.setParameter(key,entry.getValue());
				   }
			    }
				return new Integer(query.executeUpdate());
			}
			
		});
		return ((Number)ret).intValue();
	}
	/*
	public Object batchUpdate(SQL dataSql,Map paraMap,final Map classMap) {

		final String queryString = dataSql.getText();
		final Object[] values = dataSql.getParamsArray();
		final Map parasMap=paraMap;
		
	
		return (Object) execute(new HibernateCallback() {
			public Object doInHibernate(Session session) throws HibernateException {
				Query queryObject = session.createQuery(queryString);
				queryObject.getQueryString();
				//addEntities(queryObject, classMap);
				if (values != null) {
					for (int i = 0; i < values.length; i++) {
						queryObject.setParameter(i, values[i]);
					}
				}
				if(parasMap!=null)
			    {
					Iterator it=parasMap.entrySet().iterator(); 
				    while(it.hasNext())
				   {
					Map.Entry entry=(Map.Entry)it.next();
					String key=(String)entry.getKey();
					queryObject.setParameter(key,entry.getValue());
				   }
			    }
				return new Integer(queryObject.executeUpdate());
			}
		}, true);
	}
	*/
	public List findPart(final DetachedCriteria criteria, final int startPos, final int maxCount){
		return executeFind(new HibernateCallback(){
			public Object doInHibernate(Session session) throws HibernateException, SQLException{
				Criteria executableCriteria = criteria.getExecutableCriteria(session);
				prepareCriteria(executableCriteria);
				
				int firstResult = startPos -1;
				if (firstResult < 0) 
					firstResult = 0;
				
				//@info start from 1
				executableCriteria.setFirstResult(startPos-1);

				int maxResults = maxCount;
				if(maxResults <= 0)
					maxResults = 1;
				executableCriteria.setMaxResults(maxResults);
				return executableCriteria.list();				
			}			
		});		
	}
	public List findPart(final DetachedCriteria criteria, final int startPos, final int maxCount,final boolean readOnly){
		return executeFind(new HibernateCallback(){
			public Object doInHibernate(Session session) throws HibernateException, SQLException{
				
				Criteria executableCriteria = criteria.getExecutableCriteria(session);
				prepareCriteria(executableCriteria);
			
				int firstResult = startPos -1;
				if (firstResult < 0) 
					firstResult = 0;
				
				//@info start from 1
				executableCriteria.setFirstResult(startPos-1);
				int maxResults = maxCount;
				if(maxResults <= 0)
					maxResults = 1;
				executableCriteria.setMaxResults(maxResults);
				return executableCriteria.list();				
			}			
		});		
	}
	
	
	Query createQuery(Session session, SQL sql){
		Query queryObject = session.createQuery(sql.getText());
		prepareQuery(queryObject);
		List params = sql.getParams();
		if (params != null) {
			int i,n=params.size();
			for (i=0;i<n; i++) {
				Object param = params.get(i);
				/*if(param instanceof Collection){
					queryObject.setParameter(i,(Collection)param);
				}else if(param instanceof Object[]){
					queryObject.setParameterList(i,(Object[])param);
				}*/
				queryObject.setParameter(i,param);
			}
		}
		return queryObject;
	}
	Query createQuery(Session session, String  sql,Object params[]){
		Query queryObject = session.createQuery(sql);
		prepareQuery(queryObject);
		//List params = sql.getParams();
		if (params != null) {
			int i,n=params.length;
			for (i=0;i<n; i++) {
				Object param = params[i];
				/*if(param instanceof Collection){
					queryObject.setParameter(i,(Collection)param);
				}else if(param instanceof Object[]){
					queryObject.setParameterList(i,(Object[])param);
				}*/
				queryObject.setParameter(i,param);
			}
		}
		return queryObject;
	}
	public List findPartByHql(final SQL sql, int startPos, int maxCount){
		final int firstResult = startPos - 1;
		final int maxResults = maxCount;
		return (List) execute(new HibernateCallback() {
			public Object doInHibernate(Session session) throws HibernateException {
				Query queryObject = createQuery(session,sql);
				if(firstResult > 0)
					queryObject.setFirstResult(firstResult);
				if(maxResults > 0)
					queryObject.setMaxResults(maxResults);
				return queryObject.list();
			}
		}, true);		
	}
	public List findPartByHql(final String sql, int startPos, int maxCount,final Object[] params){
		final int firstResult = startPos - 1;
		final int maxResults = maxCount;
		return (List) execute(new HibernateCallback() {
			public Object doInHibernate(Session session) throws HibernateException {
				Query queryObject = createQuery(session,sql,params);
				if(firstResult > 0)
					queryObject.setFirstResult(firstResult);
				if(maxResults > 0)
					queryObject.setMaxResults(maxResults);
				return queryObject.list();
			}
		}, true);		
	}
	public List findPartByHql(final SQL sql, int startPos, int maxCount,final boolean readOnly){
		final int firstResult = startPos - 1;
		final int maxResults = maxCount;
		return (List) execute(new HibernateCallback() {
			public Object doInHibernate(Session session) throws HibernateException {
				Query queryObject = createQuery(session,sql);
				queryObject.setReadOnly(readOnly);
				if(firstResult > 0)
					queryObject.setFirstResult(firstResult);
				if(maxResults > 0)
					queryObject.setMaxResults(maxResults);
				return queryObject.list();
			}
		}, true);		
	}
	public int executeUpdate(final SQL sql){
		Object ret = 
		execute(new HibernateCallback(){
			public Object doInHibernate(Session session) throws HibernateException, SQLException {
				Query query = createQuery(session,sql);
				return new Integer(query.executeUpdate());
			}
			
		});
		return ((Number)ret).intValue();
	}
	
	public void iterate(final SQL sql, final IEntityProcessor proc){
		execute(new HibernateCallback(){
			public Object doInHibernate(Session session) throws HibernateException,SQLException{
				Query query = createQuery(session,sql);
				Iterator it = query.iterate();
				while(it.hasNext()){
					if(!proc.process(it.next(),session))
						break;
				}
				return proc.getResult();
			}
		},true);
	}

	/**
	 * 以只读、流式（ScrollableResults FORWARD_ONLY）方式遍历 HQL 结果。
	 * 适用于大结果集：避免一次性 list 导致 OOM，且无需 offset 分页。
	 *
	 * 每行在交给 handler 前会先 evict，使实体及其 PersistentCollection 与当前
	 * Session 脱钩，便于 handler 跨 Session 将其保存到目标库。定期 clear 维持
	 * Session 一级缓存稳定。
	 *
	 * @param sql       HQL
	 * @param fetchSize JDBC fetchSize，<=0 时使用驱动默认值；建议 500~2000
	 * @param proc      行处理回调；返回 false 表示提前终止
	 */
	public void scrollByHql(final SQL sql, final int fetchSize, final IEntityProcessor proc){
		execute(new HibernateCallback(){
			public Object doInHibernate(Session session) throws HibernateException, SQLException {
				Query query = createQuery(session, sql);
				query.setReadOnly(true);
				if (fetchSize > 0) {
					query.setFetchSize(fetchSize);
				}
				query.setCacheMode(CacheMode.IGNORE);

				ScrollableResults scroll = query.scroll(ScrollMode.FORWARD_ONLY);
				long rowNum = 0;
				try {
					while (scroll.next()) {
						Object row = scroll.get(0);
						// 先 evict 再交给 handler：EvictVisitor 会对实体上的
						// PersistentCollection 调用 unsetSession，避免 handler 跨
						// Session save 时抛 "associate a collection with two open sessions"
						if (row != null) {
							try {
								session.evict(row);
							} catch (Exception ignore) {
								// row 可能不是受管实体（如投影），evict 失败忽略
							}
						}
						boolean cont = proc.process(row, session);
						if (!cont) {
							break;
						}
						if (++rowNum % 1000 == 0) {
							session.clear();
						}
					}
				} finally {
					try {
						scroll.close();
					} catch (Exception ignore) {
					}
				}
				return proc.getResult();
			}
		}, true);
	}
	
	public ClassMetadata getClassMetadata(String entityName){
		ClassMetadata meta = getSessionFactory().getClassMetadata(entityName);
		if(meta == null)
			throw Exceptions.code("ds.err_missing_entity").param(entityName);
		return meta;
	}
	
	public Class getEntityClass(String entityName){
		ClassMetadata meta = getClassMetadata(entityName);
		Class clazz = meta.getMappedClass(EntityMode.POJO);
		return clazz;
	}
	
	public Class getIdentityClass(String entityName){
		ClassMetadata meta = getClassMetadata(entityName);
		Type type = meta.getIdentifierType();
		return type.getReturnedClass();
	}
	
	public final Session getSession(boolean allowCreate)
    	throws DataAccessResourceFailureException, IllegalStateException {

		return (!allowCreate ?
		    SessionFactoryUtils.getSession(getSessionFactory(), false) :
				SessionFactoryUtils.getSession(
						getSessionFactory(),
						this.getEntityInterceptor(),
						this.getJdbcExceptionTranslator()));
	}	
	
	public Session getCurrentSession(){
		Session session = getSession(false);
		if(session == null)
			throw Exceptions.code("ds.err_no_existing_session");
		return session;
	}
	
	public void flushSession(){
		Session session =  null;
		try{
			session = getSession(false);
		}catch(IllegalStateException e){
			// .. ignore silently
		}
		if(session != null)
			session.flush();
	}
	
	public Filter enableFilter(String filterName){
		return getCurrentSession().enableFilter(filterName);
	}
	
	public boolean containsEntity(Object o){
		return getCurrentSession().contains(o);
	}
	
	public Object toEntityId(Object entity){
		if(entity == null)
			return null;
		ClassMetadata meta = getSessionFactory().getClassMetadata(guessEntityName(entity));
		if(meta == null){
			return entity;
		}
		return meta.getIdentifier(entity,EntityMode.POJO);
	}	
	
	public String guessEntityName(Object entity){
		return ((SessionImplementor)getCurrentSession()).bestGuessEntityName(entity);
	}
	
	public Object getEntityId(Object entity){
		if(entity == null)
			return null;
		ClassMetadata meta = getClassMetadata(guessEntityName(entity));
		return meta.getIdentifier(entity,EntityMode.POJO);
	//	String propName = meta.getIdentifierPropertyName();
	//	GenericBean bean = new GenericBean(entity,false);
	//	return bean.getPropertyValue(propName);
	}
	
	public static Filter enableFilter(Session session, SQL sql){
		Filter filter = session.enableFilter(sql.getText());
		Map params = sql.getNamedParams();
		if(params != null){
			Iterator it = params.entrySet().iterator();
			while(it.hasNext()){
				Map.Entry entry = (Map.Entry)it.next();
				String name = (String)entry.getKey();
				Object value = entry.getValue();
				if(value instanceof Collection){
					filter.setParameterList(name,(Collection)value);
				}else if(value instanceof Object[]){
					filter.setParameterList(name,(Object[])value);
				}else{
					filter.setParameter(name,value);
				}
			}
		}
		return filter;		
	}
	
	public static void enableFilters(Session session, List sqls){
		if(sqls != null){
			int i,n=sqls.size();
			for(i=0;i<n;i++){
				SQL sql = (SQL)sqls.get(i);
				enableFilter(session,sql);
			}
		}
	}
	
	public void enableFilters(List sqls){
		enableFilters(getCurrentSession(),sqls);
	}
	
	public Filter enableFilter(SQL sql){
		return enableFilter(getCurrentSession(),sql);
	}
	
	public static void disableFilters(Session session, List filters){
		if(filters != null){
			int i,n=filters.size();
			for(i=0;i<n;i++){
				Object o = filters.get(i);
				if(o instanceof SQL){
					session.disableFilter(((SQL)o).getText());
				}else{
					session.disableFilter(o.toString());
				}
			}
		}
	}
	
	public void disableFilters(List filters){
		disableFilters(getCurrentSession(),filters);
	}
	
	public void disableFilter(String filterName){
		getCurrentSession().disableFilter(filterName);
	}
	
	public void disableFilter(SQL sql){
		disableFilter(sql.getText());
	}
	
	public Object reloadEntity(Object entity){
		if(entity == null)
			return null;
		String entityName = guessEntityName(entity);
		ClassMetadata meta = getClassMetadata(entityName);
		//String propName = meta.getIdentifierPropertyName();
		//Object id = meta.getPropertyValue(entity,propName,EntityMode.POJO);
		//GenericBean bean = new GenericBean(entity,false);
		//Object id = bean.getPropertyValue(propName);
		Serializable id = meta.getIdentifier(entity,EntityMode.POJO);
		return this.get(entityName,id);
	}
	
	public void evictEntity(Object entity){
		getCurrentSession().evict(entity);
	}	
	
	public void writeEntity(ObjectOutputStream os, Object entity)throws IOException{
		os.writeObject(entity == null ? "":guessEntityName(entity));
		os.writeObject(getEntityId(entity));
	}
	
	public Object readEntity(ObjectInputStream is) throws IOException, ClassNotFoundException{
		String entityName = (String)is.readObject();
		Object id = is.readObject();
		if(entityName == null || entityName.length() <= 0){
			return null;
		}
		return this.get(entityName,(Serializable)id);
	}	
	
	public void writeEntityList(ObjectOutputStream os, List list)throws IOException{
		int i,n = list == null ? -1:list.size();
		os.writeInt(n);
		for(i=0;i<n;i++){
			Object entity = list.get(i);
			writeEntity(os,entity);
		}
	}
	
	public List readEntityList(ObjectInputStream is) throws IOException, ClassNotFoundException{
		int n = is.readInt();
		if(n < 0)
			return null;
		List ret = new Vector(n);
		int i;
		for(i=0;i<n;i++){
			Object entity = readEntity(is);
			ret.add(entity);
		}
		return ret;
	}
	
	public Object runInTransaction(final HibernateRunnable callback) {
		PlatformTransactionManager transactionManager;
		if(CommonUtils.isWebApp()){
			transactionManager = (PlatformTransactionManager) BeanLoader.getBean("transactionManager");
		}
		else{
		   transactionManager = (PlatformTransactionManager) ApplicationInstance.ctx.getBean("transactionManager");
		}
		TransactionTemplate transactionTemplate = new TransactionTemplate(transactionManager);
		return transactionTemplate.execute(new TransactionCallback(){
			public Object doInTransaction(TransactionStatus status) {
				Session session = HibernateTemplateEx.getInstance().getSession(true);
				Object ret = callback.doInHibernate(session);
				return ret;
			}
		});
//		TransactionStatus transactionStatus = transactionManager.getTransaction(new DefaultTransactionDefinition());
//
//		Session session = HibernateTemplateEx.getInstance().getSession(false);
//		
//		try {
//			Object ret = callback.doInHibernate(session);
//			transactionManager.commit(transactionStatus);
//			return ret;
//		} catch (Throwable t) {
//			t.printStackTrace();
//			transactionManager.rollback(transactionStatus);
//			throw Exceptions.source(t);
//		}
	}
	
public Object runInTransaction(final HibernateRunnable callback,final HibernateTemplateEx templateEx,ApplicationContext ctx) {
	PlatformTransactionManager transactionManager=(PlatformTransactionManager) ctx.getBean("transactionManager");
		//PlatformTransactionManager transactionManager = (PlatformTransactionManager) BeanLoader.getBean("transactionManager");
		TransactionTemplate transactionTemplate = new TransactionTemplate(transactionManager);
		return transactionTemplate.execute(new TransactionCallback(){
			public Object doInTransaction(TransactionStatus status) {
				Session session = templateEx.getSession(false);
				Object ret = callback.doInHibernate(session);
				return ret;
			}
		});

	}
}
