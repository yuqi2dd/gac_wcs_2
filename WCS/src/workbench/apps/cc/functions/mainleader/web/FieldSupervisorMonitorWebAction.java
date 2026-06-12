package workbench.apps.cc.functions.mainleader.web;

import java.util.List;

import workbench.apps.cc.functions.mainleader.service.FieldKpiHelper;
import workbench.apps.cc.functions.mainleader.service.FieldSupervisorMonitorHandler;
import workbench.apps.css.functions.field.service.FieldTaskHandler;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HqlPageViewer;
import workbench.core.model.view.IPageViewer;
import workbench.core.model.view.Pager;
import workbench.core.web.DaoWebAction;

public class FieldSupervisorMonitorWebAction extends DaoWebAction {
	
    private FieldSupervisorMonitorHandler fieldSupervisorMonitorHandler;
    public void setFieldSupervisorMonitorHandler(
    		FieldSupervisorMonitorHandler fieldSupervisorMonitorHandler) {
    	this.fieldSupervisorMonitorHandler = fieldSupervisorMonitorHandler;
    }
   
    public Object actRegionMonitorList() {
    	String currPositionId = this.getPositionId();
    	List<FieldKpiHelper> fieldKpiList4Region = 
    		this.fieldSupervisorMonitorHandler.getFieldKpi4Region(currPositionId);
    	thisObj.put("fieldKpiList4Region", fieldKpiList4Region);
    	return success();
    }
   
    public Object actUserMonitorList() {
    	String regionCode = request("regionCode").stringValue();
    	
    	List<FieldKpiHelper> fieldKpiList4User = 
    		this.fieldSupervisorMonitorHandler.getFieldKpi4User(regionCode);
    	thisObj.put("fieldKpiList4User", fieldKpiList4User);
    	return success();
    }
	
    public Object actQueryTaskByUser() {
    	String regionCode = request("regionCode").stringValue();
    	String userId = request("userId").stringValue();
    	
    	SQL countSql = 
    		FieldTaskHandler.getInstance().getFieldMonitorTaskListCountSql(regionCode, userId);
    	
    	SQL dataSql = 
    		FieldTaskHandler.getInstance().getFieldMonitorTaskListDataSql(regionCode, userId);
    	
    	IPageViewer viewer = 
    		new HqlPageViewer(this.getEntityDao().getSessionFactory(), countSql, dataSql);
    	Pager pager = new Pager(viewer, 15);
	
    	thisObj.put(PAGER_NAME, pager);
    	return success();
    }
}
