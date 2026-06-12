package workbench.core.services;

import net.atos.wcs.CommonUtils;

import org.springframework.context.ApplicationContext;

import com.atos.batch.ApplicationInstance;

/**
 * @author Canonical <canonical.cqh@gmail.com>
 * @since 2006-3-24
 */
public class EntityManager {
	static IEntityManager _instance;
	
	public static IEntityManager getInstance(){
		if(_instance == null){
			if (CommonUtils.isWebApp()) {
			_instance = (IEntityManager)BeanLoader.getBean(EntityManager.class);
			}
			else{
				ApplicationContext ctx = ApplicationInstance
						.getApplicationContextInstance();
				_instance = (IEntityManager) ctx
						.getBean("entityManager");
			}
		}
		return _instance;
	}
	
	public static Object get(Class clazz, Object id){
		return getInstance().get(clazz.getName(),id);
	}
	
	
//	public void saveOrUpdate(Object entity){
//		getInstance().saveOrUpdate(entity);
//	}
//	public static List getListbyHQL(String hqlStr,Object[] args,int startIndex,int length){
//		return getInstance().getListbyHQL(hqlStr,args,startIndex,length);
//	}
}
