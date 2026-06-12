package workbench.apps.cc.functions.mainleader.web;

import java.util.ArrayList;
import java.util.List;

import workbench.apps.cc.functions.mainleader.service.KpiHelperForPosition;
import workbench.apps.cc.functions.mainleader.service.PositionRealEfficiencyHandler;
import workbench.core.services.EntityManager;
import workbench.core.web.DaoWebAction;
import workbench.entities.generated.Position;
import workbench.functions.common.Perspective;

public class PositionRealEfficiencyWebAction extends DaoWebAction {
	private PositionRealEfficiencyHandler realEfficiencyHandler;

	/**
	 * get kpi information by position
	 * @return
	 */
	/*** Modified By LIUCHAOFAN ***/
	public Object actGetKPIInfor(){
		realEfficiencyHandler=new PositionRealEfficiencyHandler();
		realEfficiencyHandler.clear();
		String positionId = getRequest().getParameter("positionId");
		//如果前台没有传递过来positionId则说明用户是在功能树中点击的绩效模块查看操作员同岗的组间绩效
		boolean getSonPositionKpi = false;
		if(positionId==null){
			positionId = this.getPositionId();
		}
		else{
			getSonPositionKpi = true;
		}
		List list = null;
		try {
			/*** Add BY LIUCHAOFAN
			Perspective perspective = (Perspective) this.getHttpSession().getAttribute("perspective");
			if(perspective.getId().equals("PositionRealEfficiencyPerspective")) {
				realEfficiencyHandler.setGroupChangeToUser(true);
			}
			***/
			list = realEfficiencyHandler.getKPIInfor(positionId,getSonPositionKpi);
		} catch (Exception e) {
			e.printStackTrace();
		}

		if(("GROUP").equals(realEfficiencyHandler.getKpiModel()))
		{
			for(int i = 0; i < list.size(); i ++)
			{
				KpiHelperForPosition kpi = (KpiHelperForPosition)list.get(i);
				String pId = kpi.getPositionId();
				if(pId != null){
					String id = null;
					if(pId.endsWith("GROUP")){
						String pIds[]  = pId.split("_GROUP");
						id = pIds[0];
					}
					else
						id = pId;
				
				Position pos = (Position)EntityManager.get(Position.class,id);
					if(pos!=null){
						String positionName = pos.getPositionName();
						kpi.setPositionName(positionName);
				}
				if(!pId.equals(id))
					kpi.setPositionName(kpi.getPositionName()+"_GROUP");
					
				}

			}
		}
		setTransientVar("kpiModel",realEfficiencyHandler.getKpiModel());
		setTransientVar("helperList",list);
		List nameList = new ArrayList();
		nameList.addAll(realEfficiencyHandler.getPropertyNames());
		setTransientVar("nameList",nameList);
		setTransientVar("lastPositionNoUser", realEfficiencyHandler.getLastPositionNoUser());
		if(getSonPositionKpi){
			realEfficiencyHandler.getPropertyNames("USER");
			setTransientVar("selfUserNameList",realEfficiencyHandler.getPropertyNames());
			setTransientVar("selfUserKpiList",realEfficiencyHandler.getSelfUserKpiList());
		}
		return success();
	}	
	public PositionRealEfficiencyHandler getPositionRealEfficiencyHandler() {
		return realEfficiencyHandler;
	}
	public void setPositionRealEfficiencyHandler(PositionRealEfficiencyHandler realEfficiencyHandler) {
		this.realEfficiencyHandler = realEfficiencyHandler;
	}
}
