package workbench.apps.cc.functions.cases.services;



import workbench.core.ext.hibernate.EntityDao;
import workbench.core.services.BeanLoader;

public class DQHandler extends EntityDao
{
	
	
	
	private static final long serialVersionUID = 2058188981733620280L;
	public static DQHandler getInstance(){
    	if(BeanLoader.containsBean(DQHandler.class))
    		return (DQHandler)BeanLoader.getBean(DQHandler.class);
    	else
    		return new DQHandler();
    }
    
   public void countAccountDQDays(){
	  getJdbcTemplateEx().callProc("countDelinquentDays",null);
   }
}
