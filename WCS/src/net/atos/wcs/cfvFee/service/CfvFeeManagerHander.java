package net.atos.wcs.cfvFee.service;


import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import org.hibernate.HibernateException;
import org.hibernate.Session;

import net.atos.wcs.app.operation.service.RoutePlanHandler;
import net.atos.wcs.entity.appinfo.AppTaskLine;
import net.atos.wcs.entity.cfvFee.CfvFee;
import net.atos.wcs.entity.cfvFee.CfvFeeApply;
import net.atos.wcs.proc.ProcConstraint;
import net.atos.wcs.proc.service.ProcessRuntimeService;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.utils.DateUtils;
import workbench.utils.StringUtils;


public class CfvFeeManagerHander {

	/**
	 * 
	 */
	private static CfvFeeManagerHander _inst = null;
	private static Object _obj = new Object();
	
	public static CfvFeeManagerHander getInstance(){
		if(_inst == null){
			synchronized (_obj) {
				if(_inst == null)
					_inst = new CfvFeeManagerHander();
			}
		}
		return _inst;
	}

	public boolean checkApplyExist( String routeId) {
	
		SQL sql = SQL.begin().sql(" from  CfvFeeApply a where a.routeId = ? and a.state = 'P'",routeId).end();
		return HibernateTemplateEx.getInstance().existsByHQL(sql);
	}

	public void applyFeeFill(HashMap<String,Object>m) throws Exception {

		
		CfvFeeApply a = null;
		try{
			a = saveApply(m);
			String title = "关于["+m.get("currentUser")+"]的费用补登申请";
			m.put("title", title);
			String routeId = m.get("routeId").toString();
			if(!StringUtils.isNullOrEmpty(routeId)){
				AppTaskLine line = RoutePlanHandler.getInstance().getAppTaskLineByRoute(routeId);
				if(line!=null&&!StringUtils.isNullOrEmpty(line.getContractNo())){
					m.put("contractNo",line.getContractNo());
					m.put("caseId", line.getCaseId());
					
				}else{
					m.put("contractNo", "CR000000");
					m.put("caseId", "000000");
				}
			}else{
				throw new Exception();
			}
			m.put("procKey",ProcConstraint.CFV_FEE_APPLY );
			
			String procInst = ProcessRuntimeService.getInstance().startProcess(m);
			a.setProcInstId(procInst);
			HibernateTemplateEx.getInstance().update(a);
			HibernateTemplateEx.getInstance().flush();
		}catch(Exception e){
			
			if(a!=null){
				a.setState("E");
				a.setFeeDemo("申请异常："+e.getCause());
				HibernateTemplateEx.getInstance().update(a);
			}
			throw e;
		}
		
	}
	
	public CfvFeeApply getApplyByProcId(String procId){
		SQL hql = SQL.begin().sql("from  CfvFeeApply a where a.procInstId = ? ",procId).end();
		Object o = HibernateTemplateEx.getInstance().findOneByHql(hql);
		return o==null?null:(CfvFeeApply)o;
	}
	
	public CfvFeeApply saveApply(Map m){
		CfvFeeApply apply = new CfvFeeApply();
		apply.setRouteId(m.get("routeId").toString());
		apply.setState("P");
		
		apply.setFeeDemo(m.get("comment").toString());
		apply.setCreateDate(DateUtils.getBusinessTimestamp("0001"));
		apply.setUserId(m.get("currentUser").toString());
		apply.setOldHotelFee(BigDecimal.valueOf((Double) m.get("oldHotelFee") ));
		apply.setOldOtherFee(BigDecimal.valueOf((Double) m.get("oldOtherFee") ));
		apply.setOldParkingFee(BigDecimal.valueOf((Double) m.get("oldParkingFee") ));
		apply.setOldRefuelingFee(BigDecimal.valueOf((Double) m.get("oldRefuelingFee") ));
		apply.setOldTollFee(BigDecimal.valueOf((Double) m.get("oldTollFee") ));
		
		apply.setHotelFee(BigDecimal.valueOf((Double) m.get("hotelFee") ));
		apply.setOtherFee(BigDecimal.valueOf((Double) m.get("otherFee") ));
		apply.setParkingFee(BigDecimal.valueOf((Double) m.get("parkingFee") ));
		apply.setRefuelingFee(BigDecimal.valueOf((Double) m.get("refuelingFee") ));
		apply.setTollFee(BigDecimal.valueOf((Double) m.get("tollFee") ));
		
		HibernateTemplateEx.getInstance().save(apply);
		HibernateTemplateEx.getInstance().flush();
		return apply;
	}

	public void approve(final String procInstId, final String currUserId, final String comments) {
		
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {

			@Override
			public Object doInHibernate(Session session)
					throws HibernateException {

				ProcessRuntimeService.getInstance().approve(procInstId, currUserId, comments,"");
				
				CfvFeeApply apply = getApplyByProcId(procInstId);
				apply.setState("F");
				String feeId = null;
				SQL sql = SQL.begin().sql("select id from app_cfv_fee where route_id= ?",apply.getRouteId()).end();
				Map idMap = JdbcTemplateEx.getInstance().findFirst(sql);
				if(idMap!=null){
					feeId = (String) idMap.get("id");
				}
				CfvFee cfvFee;
				if(!StringUtils.isNullOrEmpty(feeId)){
					cfvFee=(CfvFee)HibernateTemplateEx.getInstance().get(CfvFee.class, feeId);
				}else{
					cfvFee=new CfvFee();
					cfvFee.setRouteId(apply.getRouteId());
					cfvFee.setCreateDatetime(DateUtils.getBusinessTimestamp("0001"));
					cfvFee.setCreateUserId(apply.getUserId());
				}
				cfvFee.setFeeDemo((cfvFee.getFeeDemo()==null?"":cfvFee.getFeeDemo())+"\n"+apply.getFeeDemo());
				cfvFee.setHotelFee(cfvFee.getHotelFee()==null?apply.getHotelFee():cfvFee.getHotelFee().add(apply.getHotelFee()));
				cfvFee.setOtherFee(cfvFee.getOtherFee()==null?apply.getOldOtherFee():cfvFee.getOtherFee().add(apply.getOtherFee()));
				cfvFee.setParkingFee(cfvFee.getParkingFee()==null?apply.getParkingFee():cfvFee.getParkingFee().add(apply.getParkingFee()));
				cfvFee.setRefuelingFee(cfvFee.getRefuelingFee()==null?apply.getRefuelingFee():cfvFee.getRefuelingFee().add(apply.getRefuelingFee()));
				cfvFee.setTollFee(cfvFee.getTollFee()==null?apply.getTollFee():cfvFee.getTollFee().add(apply.getTollFee()));
				
				HibernateTemplateEx.getInstance().update(apply);
				HibernateTemplateEx.getInstance().saveOrUpdate(cfvFee);
				
				HibernateTemplateEx.getInstance().flush();
				return null;
			}
		});
	}
	
}
