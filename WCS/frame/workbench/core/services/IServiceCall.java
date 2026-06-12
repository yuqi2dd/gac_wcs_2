package workbench.core.services;

import java.util.Map;

/**
 * @author Canonical <canonical.cqh@gmail.com>
 * @since 2006-3-6
 */
public interface IServiceCall {
	
	public Object invoke(Map vars, IServiceContext context);
	
	/*
	 * added by Ivan Yang 20070713
	 */
	public void setSwitch(boolean flag);

}
