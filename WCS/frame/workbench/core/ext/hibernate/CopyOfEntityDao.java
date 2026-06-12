package workbench.core.ext.hibernate;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.hibernate.EntityMode;
import org.hibernate.SessionFactory;
import org.hibernate.engine.SessionFactoryImplementor;
import org.hibernate.metadata.ClassMetadata;
import org.hibernate.type.Type;
import org.springframework.util.StringUtils;

import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.java.util.GenericBean;
import workbench.core.model.ds.AbstractCompositePK;
import workbench.core.model.view.IPageViewer;
import workbench.core.services.BeanLoader;
import workbench.exceptions.Debug;
import workbench.exceptions.global.exceptions.Exceptions;

/**
 * @author Canonical <canonical.cqh@gmail.com>
 */
public class CopyOfEntityDao implements Serializable{
	private static final long serialVersionUID = -7091108783208471994L;
	public static final String TYPE_NAME = "type";
	
	String entityName;
	String fromClause;
	
	boolean supportExtFields;
	
	transient Map propClasses;
	
	public CopyOfEntityDao(){}
	/*
	public CopyOfEntityDao(SessionFactory sessionFactory){
		super(sessionFactory);
		
	}
	public JdbcTemplateEx getJdbcTemplateEx(){
		if(jdbcTemplate==null)
			setJdbcTemplate((JdbcTemplateEx)BeanLoader.getBean("jdbcTemplate"));
		return jdbcTemplate;
	}
	public boolean isSupportExtFields(){
		return supportExtFields;
	}
	
	public void setSupportExtFields(boolean supportExtFields){
		this.supportExtFields = supportExtFields;
	}
	
	public Map getPropClasses(){
		if(propClasses != null)
			return propClasses;
		Map ret = new HashMap();
		ClassMetadata meta = getClassMetadata();
		String id = meta.getIdentifierPropertyName();
		ret.put(id, meta.getIdentifierType().getReturnedClass());
		String[] props = meta.getPropertyNames();
		if(props != null && props.length > 0){
			int i,n=props.length;
			for(i=0;i<n;i++){
				String prop = props[i];
				Type type = meta.getPropertyType(prop);
				ret.put(prop,type.getReturnedClass());
			}
		}
		propClasses = ret;
		return ret;
	}
	
	public String getFromClause(){
		if(fromClause == null)
			return entityName + " o ";
		return fromClause;
	}
	
	public void setFromClause(String fromClause){
		this.fromClause = fromClause;
	}
	
	public String getEntityName(){
		return entityName;
	}
	
	public String getShortEntityName(){
		String s  = entityName;
		if(s==null)
			return "";
		int pos = s.lastIndexOf('.');
		if(pos > 0)
			s = s.substring(pos+1);
		return s;
	}
	
	public void setEntityName(String entityName){
		Debug.check(entityName);
		this.entityName = entityName;
		normalize();
	}
	
	public void setEntityClass(Class clazz){
		this.entityName = clazz.getName();
	}
	
	public void normalize(){
		SessionFactory sf = getSessionFactory();
		if(sf == null)
			throw Exceptions.code("ds.err_no_session_factory").param(this);
		
		ClassMetadata meta = getSessionFactory().getClassMetadata(entityName);
		if(meta == null){
			SessionFactoryImplementor impl = (SessionFactoryImplementor)getSessionFactory();
			String className = impl.getImportedClassName(entityName);
			if(className != null)
				this.entityName = className;
		}		
	}
	
	public Object getPropertyValue(Object entity, String propName){
		return getClassMetadata().getPropertyValue(entity,propName, EntityMode.POJO);
	}
	
	public void setPropertyValue(Object entity, String propName, Object propValue){
		getClassMetadata().setPropertyValue(entity,propName,propValue,EntityMode.POJO);
	}
	
	public ClassMetadata getClassMetadata(){
		return getHibernateTemplateEx().getClassMetadata(getEntityName());
	}
	
	public Class getEntityClass(){
		return getHibernateTemplateEx().getEntityClass(getEntityName());
	}
	
	public Class getIdentityClass(){
		return getHibernateTemplateEx().getIdentityClass(getEntityName());
	}
	
	public Object newEntity(Object id){
		ClassMetadata meta = getClassMetadata();
		return meta.instantiate((Serializable)id,EntityMode.POJO);
	}
	
	public Object newEntity(){
		return newEntity(null);
	}
	
	public boolean isDynamicMap(){
		return getEntityClass() == Map.class;
	}
	
	Object _toEntity(Object o){
		if(o == null)
			return null;
		if(o instanceof String){
			Class clazz = getIdentityClass();
			if(AbstractCompositePK.class.isAssignableFrom(clazz)){
				AbstractCompositePK pk = (AbstractCompositePK)GenericBean.instantiate(clazz);
				pk.parseFrom((String)o);
				return getHibernateTemplate().get(entityName,pk);
			}
			if(clazz == Integer.class){
				o = Integer.valueOf(o.toString());
			}else if(clazz == Long.class){
				o = Long.valueOf(o.toString());
			}
		}
		return getHibernateTemplate().get(entityName,(Serializable)o);
	}
	
	public List mapIdToEntities(Collection col){
		List ret = new ArrayList(col.size());
		Iterator it = col.iterator();
		while(it.hasNext()){
			Object o = it.next();
			o = _toEntity(o);
			if(o != null)
				ret.add(o);
		}
		return ret;
	}
	
	public Object getEntity(Serializable id){
		if(id == null)
			return null;
		return _toEntity(id);
	}
	
	public boolean deleteEntity(Object entity){
		if(entity == null)
			return false;
		getHibernateTemplate().delete(entity);
		return true;
	}
	
	public boolean deleteEntityById(Serializable id){
		if(id == null)
			return false;
		return deleteEntity( _toEntity(id) );		
	}
	
	public void deleteAllEntity(Collection entities){
		if(entities == null || entities.isEmpty())
			return;
		getHibernateTemplate().deleteAll(entities);
	}
	
	public void deleteAllEntityById(Collection ids){
		deleteAllEntity(mapIdToEntities(ids));		
	}
	
	public void deleteAllEntity(){
		getHibernateTemplateEx().executeUpdate(new SQL("delete from "+entityName));
	}
	
	public void deleteEntryByCond(SQL cond){
		SQL delSql = appendCond(SQL.begin().sql("delete from ").sql(entityName),cond);
		String text = delSql.getText();
		if(text.indexOf(" order by ") >= 0){
			text = text.substring(0,text.indexOf(" order by "));
		}
		text = StringUtils.replace(text, " o."," ");
		delSql.setText(text);
		
		getHibernateTemplateEx().executeUpdate(delSql);
	}
	
	public Serializable saveEntity(Object entity){
		//@if use entity name, it has to be fullName
		return getHibernateTemplate().save(entityName, entity);
	}
	
	public void saveAllEntity(Collection entities){
		if(entities == null)
			return;
		Iterator it = entities.iterator();
		while(it.hasNext())
			saveEntity(it.next());
	}
	
	public void updateEntity(Object entity){
		getHibernateTemplate().update(entityName, entity);
	}
	
	public void saveOrUpdateEntity(Object entity){
		getHibernateTemplate().saveOrUpdate(entityName, entity);
	}
	
	public void saveOrUpdateAllEntity(Collection entities){
		getHibernateTemplate().saveOrUpdateAll(entities);
	}
	
	public boolean isValid(){
		return super.isValid() && getEntityName() != null;
	}
	
	public IPageViewer list(){
		return new HqlPageViewer(getSessionFactory(),
				new SQL("select count(*) from "+getFromClause()), new SQL("from "+getFromClause()));
	}
	
	SQL appendCond(SqlBuilder sb, SQL cond){
		if(cond == null)
			return sb.end();
		String text = cond.getText();
		String s = text.trim();
		if(s.startsWith("o."))
			sb.sql(" where ");
		sb.sql(cond);
		return sb.end();
	}
	
	public int count(SQL cond){
		if(cond != null){
			int pos = cond.getText().lastIndexOf(" order by ");
			if(pos > 0)
				cond.setText(cond.getText().substring(0,pos));
		}
		SQL cntSql = appendCond(SQL.begin().sql("select count(*) from ").sql(getFromClause()),cond);
		return this.getHibernateTemplateEx().findInt(cntSql,0);
	}
	
	public List getAll(SQL cond){
		SQL dataSql = appendCond(SQL.begin().sql("from ").sql(getFromClause()),cond);		
		return orm().find(dataSql.getText(),dataSql.getParamsArray());
	}
	
	public List getAll(){
		return getAll(null);
	}
	
	public IPageViewer list(SQL cond){
		if(cond == null || cond.isEmpty())
			return list();
		
		SQL cntSql = appendCond(SQL.begin().sql("select count(*) from ").sql(getFromClause()),cond);
		SQL dataSql = appendCond(SQL.begin().sql("from ").sql(getFromClause()),cond);
		
		return new HqlPageViewer(getSessionFactory(), cntSql,dataSql);
	}
	public IPageViewer list_usingDATASQL(SQL dataSql){
		if(dataSql == null || dataSql.isEmpty())
			return list();	
		SQL cntSql = SQL.getCount_HQL(dataSql);
		return new HqlPageViewer(getSessionFactory(), cntSql,dataSql);
	}
	public IPageViewer list_usingDATASQL_SQL(SQL dataSql)
	{
		if(dataSql == null || dataSql.isEmpty())
			return list();	
		SQL cntSql = SQL.getCount_HQL(dataSql);
		return new SqlPageViewer(getSessionFactory(),cntSql,dataSql);
	}
	public Object findFirst(SQL cond){
		if(cond.getText().indexOf(" from ")!=-1)
			return getHibernateTemplateEx().findOneByHql(cond); 
		SQL sql = appendCond(SQL.begin().sql("from ").sql(getFromClause()),cond);
		return getHibernateTemplateEx().findOneByHql(sql);
	}
	
	public static SQL orderCond(String orderField, boolean desc){
		if(orderField == null)
			return null;
		return SQL.begin().sql(" order by o.").sql(orderField)
		                  .sql(desc ? " desc " : " asc ")
		          .end();
	}
	
	public static SQL eq(String field, Object value){
		return SQL.begin().sql(" o.").sql(field).sql("=? ",value).end();
	}
	*/
}
