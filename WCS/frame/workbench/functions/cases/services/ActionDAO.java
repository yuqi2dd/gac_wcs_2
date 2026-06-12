package workbench.functions.cases.services;

import java.util.List;

import workbench.core.ext.hibernate.EntityDao;
public class ActionDAO extends EntityDao
{
	
	public List getAllNoteActions_HS(String caseID)
	{
		String[]paras=new String[1];
		paras[0]=caseID;
		return getHibernateTemplateEx().findByNamedQuery("getAllNoteActions",paras);
	}
	public List getAllNoteActions_Meta(String caseID)
	{
		String[]paras=new String[1];
		paras[0]=caseID;
		return getHibernateTemplateEx().findByNamedQuery("getAllNoteActionsHS",paras);
	}

}
