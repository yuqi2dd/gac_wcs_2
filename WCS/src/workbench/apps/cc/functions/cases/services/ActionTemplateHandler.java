/**AM
 * Created on 2005-11-09
 * 
 */
package workbench.apps.cc.functions.cases.services;
/**
 * @author CN01417
 *
 */

import java.util.List;

import workbench.core.ext.hibernate.EntityDao;
import workbench.core.services.BeanLoader;
import workbench.functions.cases.services.AssignCase;

public class ActionTemplateHandler extends EntityDao
{

	private static final long serialVersionUID = -4271360039056251137L;

	public static ActionTemplateHandler getInstance(){
    	if(BeanLoader.containsBean(ActionTemplateHandler.class))
    		return (ActionTemplateHandler)BeanLoader.getBean(ActionTemplateHandler.class);
    	else
    		return new ActionTemplateHandler();
    }
	public static void autoNotify(){
		AssignCase as = new AssignCase();
		as.start();
	}

	public List findAll(boolean applyToAll)
	{
		String ql = "select template.actionTemplateID, template.relation, template.contactPerson, template.commitDate, template.commitAmount, template.notifyTime, template.applyToAllCases from ActionTemplate template";
		if(applyToAll)
		{
			ql += " where template.applyToAllCases = 'Y' ";
		}
	 
		return  getHibernateTemplateEx().find(ql);
	}
}
