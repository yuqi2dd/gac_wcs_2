package workbench.apps.cc.functions.history.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.jdbc.core.JdbcTemplate;

import workbench.app.cc.entities.hs.CaseSumHS;
import workbench.app.cc.entities.hs.CustomerHS;
import workbench.app.cc.entities.hs.MyCaseHS;
import workbench.app.cc.entities.hs.TaskHS;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.EntityDao;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.services.BeanLoader;
import workbench.core.services.EntityManager;
import workbench.entities.constants.WfConstantsImpl;

import workbench.exceptions.global.exceptions.Exceptions;

public class CaseSumHsHandler extends EntityDao {

	static CaseSumHsHandler _instance = new CaseSumHsHandler();

	public static Map sqlMap = new HashMap();

	public static CaseSumHsHandler getInstance() {
		if (BeanLoader.containsBean(CaseSumHsHandler.class))
			return (CaseSumHsHandler) BeanLoader
					.getBean(CaseSumHsHandler.class);
		else {
			if (_instance.getHibernateTemplateEx() == null) {
				_instance.setHibernateTemplate(HibernateTemplateEx
						.getInstance());
			}
			// _instance.setHibernateTemplate((HibernateTemplateEx) BeanLoader
			// .getBean(HibernateTemplate.class));
			if (_instance.getJdbcTemplateEx() == null) {
				_instance.setJdbcTemplate((JdbcTemplateEx) BeanLoader
						.getBean(JdbcTemplate.class));
			}
			return _instance;
		}
	}

	/**
	 * 
	 * @param customer
	 * @return
	 */
	public CaseSumHS findCaseSumHsByCustomerHs(CustomerHS customerHs) {

		SQL sql = SQL.begin().sql(
				"from CaseSumHS  o where o.customer.custEntityId=?",
				customerHs.getCustEntityId()).end();
		List caseSumHsList = HibernateTemplateEx.getInstance().findByHQL(sql);
		return (CaseSumHS) caseSumHsList.get(0);
	}

	public List findCSByCustBank_Custnbr(String custnbr, String custbank,
			List cols) {
		int size = cols.size();
		if (size <= 0)
			return null;
		StringBuffer sb = new StringBuffer();
		for (int i = 0; i < size; i++) {
			sb.append(',');
			sb.append((String) cols.get(i));

		}
		sb.setCharAt(0, ' ');

		sb
				.append(" from CaseSumHS O where O.customerHS.custnbr=? and O.customerHS.custbank=? ");
		String sqlstr = "select " + sb.toString();
		SQL sql = SQL.begin().sql(sqlstr, custnbr, custbank).end();
		return HibernateTemplateEx.getInstance().findByHQL(sql);

	}

	public SQL getSQL_findCSByCustBank_Custnbr(String custnbr, String custbank,
			List cols) {
		int size = cols.size();
		if (size <= 0)
			return null;
		StringBuffer sb = new StringBuffer();
		for (int i = 0; i < size; i++) {
			sb.append(',');
			sb.append("O.");
			sb.append((String) cols.get(i));

		}
		sb.setCharAt(0, ' ');

		sb
				.append(" from CaseSumHS O where O.customerHS.custnbr=? and O.customerHS.custbank=? ");
		String sqlstr = "select " + sb.toString();
		SQL sql = SQL.begin().sql(sqlstr, custnbr, custbank).end();
		return sql;

	}

	public static CaseSumHS getCCaseById(String caseId) {
		CaseSumHS cc = (CaseSumHS) EntityManager.get(CaseSumHS.class, caseId);
		if (cc == null)
			throw Exceptions.code("ds.err_missing_entity").param(
					CaseSumHS.class.getName()).param(caseId);
		return cc;
	}

	public static CaseSumHS castToCaseSum(TaskHS t) {
		String caseId = t.getMyCaseHS().getCaseId();
		CaseSumHS cs = (CaseSumHS) EntityManager.get(CaseSumHS.class, caseId);
		return cs;
	}

	public static CaseSumHS castToCaseSum(MyCaseHS c) {
		String caseId = c.getCaseId();
		CaseSumHS cs = (CaseSumHS) EntityManager.get(CaseSumHS.class, caseId);
		return cs;
	}

	public static MyCaseHS getCaseById(String caseId) {
		MyCaseHS cc = (MyCaseHS) EntityManager.get(MyCaseHS.class, caseId);
		if (cc == null)
			throw Exceptions.code("ds.err_missing_entity").param(
					MyCaseHS.class.getName()).param(caseId);
		return cc;
	}

	public List getAllNoteActions(final MyCaseHS cc) {
		Set tasks = cc.getTasksHS();
		if (tasks == null || tasks.size() == 0)
			return null;
		SQL sql = SQL.begin().sql("from ActionHS action where action.taskHS ")
				.in(tasks).sql(" and action.actionType.actionTypeId =?",
						WfConstantsImpl.getInstance().getActTypeNote()).sql(
						" order by action.createDatetime desc").end();
		return this.getHibernateTemplateEx().findByHQL(sql);
	}

	public List find2TransListByCaseId(List itemList, String caseId,
			String number) {

		if (itemList == null || itemList.size() == 0) {
			return null;
		}
		String sql = "select";
		int len = itemList.size();
		for (int i = 0; i < len; i++) {
			sql = sql + "," + (String) itemList.get(i);
		}
		sql = sql.replaceFirst(",", " ");
		sql = sql + " from TransactionHS o where o.accountHS.caseId=?)";
		SQL hql = SQL.begin().sql(sql, caseId).end();
		return this.getHibernateTemplateEx().findPartByHql(hql, 0, 2);

	}

	public List find2TransListByCaseId(String caseId, int number) {

		if (number == 0)
			return null;
		String sql = " from TransactionHS o where o.accountHS.caseId=?)";
		SQL hql = SQL.begin().sql(sql, caseId).end();
		return this.getHibernateTemplateEx().findPartByHql(hql, 0, number);
	}

	public List find2NoteListByCaseId(String caseId, int number) {
		if (number == 0)
			return null;
		String sql = " from ActionHS o where o.actionTypeId=? and o.caseId=? ";
		SQL hql = SQL.begin().sql(sql,
				WfConstantsImpl.getInstance().getActTypeNote(), caseId).end();
		return this.getHibernateTemplateEx().findPartByHql(hql, 0, number);
	}

	public List find2ActionListByCaseId(List columnList, String caseId,
			int number) {
		if (number == 0)
			return null;
		String[] paras = new String[2];
		paras[0] = caseId;
		paras[1] = WfConstantsImpl.getInstance().getActTypeNote();

		return this
				.getInfoListByColumnListHQL(
						columnList,
						"ActionHS",
						"o.caseId=? and o.actionTypeId!=? order by o.createDatetime desc",
						paras, "AllAction", number);
	}

	public List getInfoListByColumnListHQL(List columnList, String className,
			String whereList, Object[] paras, String keyName, int number) {
		if (keyName == null) {
			keyName = className;
		}
		if (!sqlMap.containsKey(keyName)) {
			initSqlStr(columnList, className, whereList, keyName);
		}

		return HibernateTemplateEx.getInstance().findPartByHql(
				(String) sqlMap.get(keyName), 0, number, paras);

	}

	private void initSqlStr(List columnList, String className,
			String whereList, String keyName) {
		if (whereList == null) {
			whereList = "o.caseId=?";
		}
		Iterator it = columnList.iterator();
		String result = "";
		while (it.hasNext()) {
			String columnStr = (String) it.next();
			result = result + ",o." + columnStr;
		}
		if (result.startsWith(",")) {
			result = result.substring(1);
		}
		String sqlstr = "select " + result + " from " + className + " o where "
				+ whereList;
		if (keyName == null) {
			keyName = className;
		}
		sqlMap.put(keyName, sqlstr);
	}

	public List countAcctTLDByCaseId(String caseId) {

		String sqlstr = "select a.acctcurr as id,sum(a.acctupamt) as value from cm_account_hs a "
				+ "where a.case_id=? group by a.acctcurr";
		SQL sql = SQL.begin().sql(sqlstr, caseId).end();
		return this.getJdbcTemplateEx().find(sql);
	}

	public List getAccountInfo(List fieldList, String caseId) {
		if (fieldList == null || fieldList.size() == 0) {
			return null;
		}
		Iterator it = fieldList.iterator();
		String sql = "select ";
		Map fieldMap = new HashMap(fieldList.size());
		int i = 0;
		while (it.hasNext()) {
			String fieldName = (String) it.next();
			sql = sql + "o." + fieldName + ",";
			fieldMap.put(String.valueOf(i++), fieldName);
		}
		sql = sql.substring(0, sql.lastIndexOf(","));
		sql = sql
				+ " from AccountHS o,CardHS card  where card.acctEntityId=o.acctEntityId  and o.caseId=? ";
		SQL sqlObj = SQL.begin().sql(sql, caseId).end();
		List result = this.getHibernateTemplateEx().findByHQL(sqlObj);
		List newResult = new ArrayList(result.size());
		it = result.iterator();
		if (result != null) {
			while (it.hasNext()) {
				Object[] objs = (Object[]) it.next();
				Map record = changeObjectArrayToMap(objs, fieldList);
				newResult.add(record);
			}

		}
		return newResult;
	}

	public Map changeObjectArrayToMap(Object[] obj, List fieldList) {

		Map resultMap = new HashMap(fieldList.size());
		Iterator it = fieldList.iterator();
		int i = 0;
		while (it.hasNext()) {
			String fieldName = (String) it.next();
			resultMap.put(fieldName, obj[i++]);
		}
		return resultMap;
	}
}
