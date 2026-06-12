package workbench.core.ext.hibernate;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import javax.sql.DataSource;

import net.atos.wcs.CommonUtils;

import org.hibernate.EntityMode;
import org.hibernate.HibernateException;
import org.hibernate.Query;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.engine.SessionFactoryImplementor;
import org.hibernate.metadata.ClassMetadata;
import org.hibernate.type.Type;
import org.springframework.context.ApplicationContext;
import org.springframework.orm.hibernate3.HibernateCallback;
import org.springframework.util.StringUtils;

import com.atos.batch.ApplicationInstance;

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
public class EntityDao extends AbstractHibernateDao {
	private static final long serialVersionUID = -7091108783208471994L;

	public static final String TYPE_NAME = "type";

	String entityName;

	String fromClause;

	boolean supportExtFields;

	transient Map propClasses;

	public EntityDao() {
	}

	public EntityDao(SessionFactory sessionFactory) {
		super(sessionFactory);

	}

	public JdbcTemplateEx getJdbcTemplateEx() {
		if (jdbcTemplate == null){
			if(CommonUtils.isWebApp()){
			setJdbcTemplate((JdbcTemplateEx) BeanLoader.getBean("jdbcTemplate"));
			}
			else{
				ApplicationContext ctx = ApplicationInstance
						.getApplicationContextInstance();
				setJdbcTemplate((JdbcTemplateEx) ctx.getBean("jdbcTemplate"));
			}
		}
		return jdbcTemplate;
	}

	public boolean isSupportExtFields() {
		return supportExtFields;
	}

	public void setSupportExtFields(boolean supportExtFields) {
		this.supportExtFields = supportExtFields;
	}

	public Map getPropClasses() {
		if (propClasses != null)
			return propClasses;
		Map ret = new HashMap();
		ClassMetadata meta = getClassMetadata();
		String id = meta.getIdentifierPropertyName();
		ret.put(id, meta.getIdentifierType().getReturnedClass());
		String[] props = meta.getPropertyNames();
		if (props != null && props.length > 0) {
			int i, n = props.length;
			for (i = 0; i < n; i++) {
				String prop = props[i];
				Type type = meta.getPropertyType(prop);
				ret.put(prop, type.getReturnedClass());
			}
		}
		propClasses = ret;
		return ret;
	}

	public String getFromClause() {
		if (fromClause == null)
			return entityName + " o ";
		return fromClause;
	}

	public void setFromClause(String fromClause) {
		this.fromClause = fromClause;
	}

	public String getEntityName() {
		return entityName;
	}

	public String getShortEntityName() {
		String s = entityName;
		if (s == null)
			return "";
		int pos = s.lastIndexOf('.');
		if (pos > 0)
			s = s.substring(pos + 1);
		return s;
	}

	public void setEntityName(String entityName) {
		Debug.check(entityName);
		this.entityName = entityName;
		normalize();
	}

	public void setEntityClass(Class clazz) {
		this.entityName = clazz.getName();
	}

	public void normalize() {
		SessionFactory sf = getSessionFactory();
		if (sf == null)
			throw Exceptions.code("ds.err_no_session_factory").param(this);

		ClassMetadata meta = getSessionFactory().getClassMetadata(entityName);
		if (meta == null) {
			SessionFactoryImplementor impl = (SessionFactoryImplementor) getSessionFactory();
			String className = impl.getImportedClassName(entityName);
			if (className != null)
				this.entityName = className;
		}
	}

	public Object getPropertyValue(Object entity, String propName) {
		return getClassMetadata().getPropertyValue(entity, propName,
				EntityMode.POJO);
	}

	public void setPropertyValue(Object entity, String propName,
			Object propValue) {
		getClassMetadata().setPropertyValue(entity, propName, propValue,
				EntityMode.POJO);
	}

	public ClassMetadata getClassMetadata() {
		return getHibernateTemplateEx().getClassMetadata(getEntityName());
	}

	public Class getEntityClass() {
		return getHibernateTemplateEx().getEntityClass(getEntityName());
	}

	public Class getIdentityClass() {
		return getHibernateTemplateEx().getIdentityClass(getEntityName());
	}

	public Object newEntity(Object id) {
		ClassMetadata meta = getClassMetadata();
		return meta.instantiate((Serializable) id, EntityMode.POJO);
	}

	public Object newEntity() {
		return newEntity(null);
	}

	public boolean isDynamicMap() {
		return getEntityClass() == Map.class;
	}

	Object _toEntity(Object o) {
		if (o == null)
			return null;
		if (o instanceof String) {
			Class clazz = getIdentityClass();
			if (AbstractCompositePK.class.isAssignableFrom(clazz)) {
				AbstractCompositePK pk = (AbstractCompositePK) GenericBean
						.instantiate(clazz);
				pk.parseFrom((String) o);
				return getHibernateTemplate().get(entityName, pk);
			}
			if (clazz == Integer.class) {
				o = Integer.valueOf(o.toString());
			} else if (clazz == Long.class) {
				o = Long.valueOf(o.toString());
			}
		}
		return getHibernateTemplate().get(entityName, (Serializable) o);
	}

	public List mapIdToEntities(Collection col) {
		List ret = new ArrayList(col.size());
		Iterator it = col.iterator();
		while (it.hasNext()) {
			Object o = it.next();
			o = _toEntity(o);
			if (o != null)
				ret.add(o);
		}
		return ret;
	}

	public Object getEntity(Serializable id) {
		if (id == null)
			return null;
		return _toEntity(id);
	}

	public boolean deleteEntity(Object entity) {
		if (entity == null)
			return false;
		getHibernateTemplate().delete(entity);
		return true;
	}

	public boolean deleteEntityById(Serializable id) {
		if (id == null)
			return false;
		return deleteEntity(_toEntity(id));
	}

	public void deleteAllEntity(Collection entities) {
		if (entities == null || entities.isEmpty())
			return;
		getHibernateTemplate().deleteAll(entities);
	}

	public void deleteAllEntityById(Collection ids) {
		deleteAllEntity(mapIdToEntities(ids));
	}

	public void deleteAllEntity() {
		getHibernateTemplateEx().executeUpdate(
				new SQL("delete from " + entityName));
	}

	public void deleteEntryByCond(SQL cond) {
		SQL delSql = appendCond(
				SQL.begin().sql("delete from ").sql(entityName), cond);
		String text = delSql.getText();
		if (text.indexOf(" order by ") >= 0) {
			text = text.substring(0, text.indexOf(" order by "));
		}
		text = StringUtils.replace(text, " o.", " ");
		delSql.setText(text);

		getHibernateTemplateEx().executeUpdate(delSql);
	}

	public Serializable saveEntity(Object entity) {
		// @if use entity name, it has to be fullName
		return getHibernateTemplate().save(entityName, entity);
	}

	public void saveAllEntity(Collection entities) {
		if (entities == null)
			return;
		Iterator it = entities.iterator();
		while (it.hasNext())
			saveEntity(it.next());
	}

	public void updateEntity(Object entity) {
		getHibernateTemplate().update(entityName, entity);
	}

	public void saveOrUpdateEntity(Object entity) {
		getHibernateTemplate().saveOrUpdate(entityName, entity);
	}

	public void saveOrUpdateAllEntity(Collection entities) {
		getHibernateTemplate().saveOrUpdateAll(entities);
	}

	public boolean isValid() {
		return super.isValid() && getEntityName() != null;
	}

	public IPageViewer list() {
		return new HqlPageViewer(getSessionFactory(), new SQL(
				"select count(*) from " + getFromClause()), new SQL("from "
				+ getFromClause()));
	}

	SQL appendCond(SqlBuilder sb, SQL cond) {
		if (cond == null)
			return sb.end();
		String text = cond.getText();
		String s = text.trim();
		if (s.startsWith("o."))
			sb.sql(" where ");
		sb.sql(cond);
		return sb.end();
	}

	public int count(SQL cond) {
		if (cond != null) {
			int pos = cond.getText().lastIndexOf(" order by ");
			if (pos > 0)
				cond.setText(cond.getText().substring(0, pos));
		}
		SQL cntSql = appendCond(SQL.begin().sql("select count(*) from ").sql(
				getFromClause()), cond);
		return this.getHibernateTemplateEx().findInt(cntSql, 0);
	}

	public List getAll(SQL cond) {
		SQL dataSql = appendCond(SQL.begin().sql("from ").sql(getFromClause()),
				cond);
		return orm().find(dataSql.getText(), dataSql.getParamsArray());
	}

	public List getAll() {
		return getAll(null);
	}

	public IPageViewer list(SQL cond) {
		if (cond == null || cond.isEmpty())
			return list();

		SQL cntSql = appendCond(SQL.begin().sql("select count(*) from ").sql(
				getFromClause()), cond);
		SQL dataSql = appendCond(SQL.begin().sql("from ").sql(getFromClause()),
				cond);

		return new HqlPageViewer(getSessionFactory(), cntSql, dataSql);
	}

	public IPageViewer list_usingDATASQL(SQL dataSql) {
		if (dataSql == null || dataSql.isEmpty())
			return list();
		SQL cntSql = SQL.getCount_HQL(dataSql);
		return new HqlPageViewer(getSessionFactory(), cntSql, dataSql);
	}

	public IPageViewer list_usingDATASQL_SQL(SQL dataSql) {
		if (dataSql == null || dataSql.isEmpty())
			return list();
		SQL cntSql = SQL.getCount_SQL(dataSql);
		return new SqlPageViewer(getSessionFactory(), cntSql, dataSql);
	}
	
	public IPageViewer list_usingBackupDB_SQL(DataSource ds,SQL dataSql) {
		if (dataSql == null || dataSql.isEmpty())
			return list();
		SQL cntSql = SQL.getCount_SQL(dataSql);
		return new SqlPageViewer(ds, cntSql, dataSql);
	}

	public Object findFirst(SQL cond) {
		if (cond.getText().indexOf(" from ") != -1)
			return getHibernateTemplateEx().findOneByHql(cond);
		SQL sql = appendCond(SQL.begin().sql("from ").sql(getFromClause()),
				cond);
		return getHibernateTemplateEx().findOneByHql(sql);
	}

	public static SQL orderCond(String orderField, boolean desc) {
		if (orderField == null)
			return null;
		return SQL.begin().sql(" order by o.").sql(orderField).sql(
				desc ? " desc " : " asc ").end();
	}

	public static SQL eq(String field, Object value) {
		return SQL.begin().sql(" o.").sql(field).sql("=? ", value).end();
	}
	public static SQL like(String field, Object value) {
		/**
		 * @param field	模糊查询Hibernate对应的字段名称
		 * @param value	模糊查询需要进行搜索的关键字
		 * @return	返回组装好的Hibernate查询条件HQL语句
		 * 其中查询条件的组装，可以用sql(String text)的方式进行，
		 * 也可以利用占位符？，然后替换。中文查询通过会出错，最好使用占位符。
		 * 这里没有使用，SQL类在处理占位符的地方有问题。希望调试好后进行替换。
		 * 曹宇，2008-11-27
		 */
		SQL likeSQL;
		likeSQL =SQL.begin().sql(" o.").sql(field).sql(" like ? ","%"+value+"%").end();
		return likeSQL;
	}
	public static SQL in(String field, Collection enumList) {
		/**
		 * @param field	模糊查询Hibernate对应的字段名称
		 * @param value	模糊查询需要进行搜索的关键字
		 * @return	
		 * WangTao, CaoYu，2008-12-30
		 */
		SQL likeSQL;
		likeSQL =SQL.begin().sql(" o.").sql(field).in(enumList)
		.end();
		return likeSQL;
	}

	public List findAll(Class clazz) {
		return getHibernateTemplate().find("from " + clazz.getName());
	}

	public Integer findCount(Class clazz) {
		return (Integer) getHibernateTemplateEx().findOneByHql(
				SQL.begin().sql(" select count(*) from " + clazz.getName())
						.end());
	}
	
	public List getListbyHQL(final String hqlStr, final Object[] args,
			final int startIndex, final int length) {
		List list = new ArrayList();
		try {
			list = (List) getHibernateTemplateEx().execute(
					new HibernateCallback() {
						public Object doInHibernate(Session session)
								throws HibernateException {
							session.flush();
							Query myQuery = session.createQuery(hqlStr);
							for (int i = 0; i < args.length; i++) {
								myQuery.setParameter(i, args[i]);
							}
							myQuery.setFirstResult(startIndex);
							myQuery.setMaxResults(length);
							return myQuery.list();
						}
					});

		} catch (org.springframework.orm.hibernate3.HibernateObjectRetrievalFailureException ee) {
			log.error("RootBean getListByHQL HibernateObjectRetrievalFailureException:"
							+ ee.getLocalizedMessage());
		} catch (java.lang.ClassCastException cce) {
			log.error("RootBean getListByHQL ClassCastException:"
					+ cce.getLocalizedMessage());
		} catch (HibernateException he) {
			log.error("RootBean getListByHQL HibernateException:"
					+ he.getMessage());
			throw Exceptions.code("RootBean getListByHQL HibernateException:").param(he);
		} catch (Exception he) {
			log.error("RootBean getListByHQL Exception:" + he.getMessage());
		} finally {

		}
		return list;
	}

}
