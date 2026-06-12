package workbench.apps.cc.functions.history.service;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.orm.hibernate3.HibernateTemplate;

import workbench.app.cc.entities.hs.MyCaseHS;
import workbench.apps.cc.entity.constants.CCaseConstants;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.EntityDao;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.services.BeanLoader;
import workbench.utils.DateUtils;

public class CaseHsHandler extends EntityDao {
	
	static CaseHsHandler _instance = new CaseHsHandler();

	public static CaseHsHandler getInstance() {
		if (BeanLoader.containsBean(CaseHsHandler.class))
			return (CaseHsHandler) BeanLoader.getBean(CaseHsHandler.class);
		else {
			_instance.setHibernateTemplate((HibernateTemplateEx) BeanLoader
					.getBean(HibernateTemplate.class));
			_instance.setJdbcTemplate((JdbcTemplateEx) BeanLoader
					.getBean(JdbcTemplate.class));
			return _instance;
		}
	}
	/**
	 * 
	 * @param caseId
	 * @return Mycase
	 */
	public MyCaseHS findMyCaseByCaseId(String caseId){
		SQL sql = SQL.begin().sql("from MyCaseHS caseHs where caseHs.caseId =?", caseId).end();
		List myCaseList  = HibernateTemplateEx.getInstance().findByHQL(sql);
		return (MyCaseHS)myCaseList.get(0);
	}

	/**
	 * 
	 * @return
	 */
	public MyCaseHS createACaseHs() {
		MyCaseHS caseHs = new MyCaseHS();
		caseHs.setCaseTypeId(CCaseConstants.CASE_TYPE_COLLECTION_CASE);
		caseHs
				.setCreateDate(DateUtils
						.getBusinessTimestamp(CCaseConstants.CASE_TYPE_COLLECTION_CASE));
		caseHs.setStatusId(CCaseConstants.STATUS_ID_CASE_OPEN);
		caseHs.setUpdateFlag(CCaseConstants.CASE_UPDATE_FLAG_NEW);
		
		caseHs.setProjectId(CCaseConstants.PROJECT_COLLECTION_CASE);
		caseHs.setWfid(new Integer(0));
		return caseHs;
	}
}
