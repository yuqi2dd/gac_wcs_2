package workbench.core.db.monitor;

import workbench.core.web.WebContext;

/**
 * @author Canonical <canonical.cqh@gmail.com>
 * @since 2006-3-7
 */
public class DsMonitorWebAction extends WebContext{
	MonitorDataSource ds;
	
	public void setMonitorDataSource(MonitorDataSource ds){
		this.ds = ds;
	}
	
	public Object actGetDs(){
		setTransientVar("ds",ds);
		return finish();
	}
	
	public Object actCloseActiveConnections(){
		ds.closeActiveConnections();
		setTransientVar("ds",ds);
		return finish();
	}
	
	public Object actSetMonitoring(){
		boolean monitoring = request("monitoring").booleanValue(false);
		ds.setMonitoring(monitoring);
		setTransientVar("ds",ds);
		return finish();
	}
}