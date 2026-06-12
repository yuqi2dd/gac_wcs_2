package net.atos.wcs.task.helper;

import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.services.EntityManager;
import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.operate.CaseOperate;
import net.atos.wcs.entity.operate.CaseOperateLink;

public class CaseOperateHandler {
	public static Map<String, List<CaseOperate>> operateMap = new HashMap<String, List<CaseOperate>>();
	public static Map<String,CaseOperate> operateMap2 = new HashMap<String, CaseOperate>();
	
	private static synchronized void initial(){
		if(operateMap.size() == 0){
			SQL sql = new SQL("select case_type_id CASETYPE,CO.OPERATE_CODE OPERATECODE,OPERATE_NAME OPENAME,OPERATE_NAME_EN OPENAMEEN,OPERATE_SCRIPT SCRIPT,BUTTON_ICON ICON from ct_case_operate co,ct_case_operate_link ol where co.operate_code=ol.operate_code");
			List<?> list = JdbcTemplateEx.getInstance().find(sql);
			
			for(Iterator<?> it=list.iterator();it.hasNext();){
				Map m = (Map)it.next();
				String caseType = (String)m.get("CASETYPE");
				String operateCode = (String)m.get("OPERATECODE");
				String name = (String)m.get("OPENAME");
				String nameEn = (String)m.get("OPENAMEEN");
				String script = (String)m.get("SCRIPT");
				String icon = (String)m.get("ICON");
				
				CaseOperate caseOpe = operateMap2.get(operateCode);
				if(caseOpe == null){
					caseOpe = new CaseOperate();
					caseOpe.setOperateCode(operateCode);
					caseOpe.setOperateName(name);
					caseOpe.setOperateNameEn(nameEn);
					caseOpe.setOperateScript(script);
					caseOpe.setButtonIcon(icon);
					
					operateMap2.put(operateCode, caseOpe);
				}
				
				List<CaseOperate> ctpList = operateMap.get(caseType);
				if(ctpList == null){
					ctpList = new LinkedList<CaseOperate>();
					operateMap.put(caseType, ctpList);
				}
				ctpList.add(caseOpe);
			}
			
		}
	}
	
	public static List<CaseOperate> getOperateListByCaseType(String caseTypeId){
		if(operateMap.size() == 0)
			initial();
		return operateMap.get(caseTypeId);
	}
	
	public static CaseOperate getOperate(String operateId){
		if(operateMap.size() == 0)
			initial();
		return operateMap2.get(operateId);
	}
	
	/**
	 * 更新手动入核心并且已车辆处置的状态
	 * @return
	 */
	public static boolean updateManWriteOffFlag(CaseSumNew caseSum,String opType) throws Exception{
		if(caseSum != null){
			String manWriteoffColl = caseSum.getManWriteoffColl();
			if(manWriteoffColl != null){
				if(opType.equals("W")){//人工转核销操作
					if( !manWriteoffColl.equals("P")){
						manWriteoffColl = "M";
					}else if( manWriteoffColl.equals("P")){
							manWriteoffColl = "Y";
					}
				}else if(opType.equals("P")){//车辆处置
					if( !manWriteoffColl.equals("M")){
						manWriteoffColl = "P";
					}else if( manWriteoffColl.equals("M")){
							manWriteoffColl = "Y";
					}
				}
			}else{
				if(opType.equals("W")){//人工转核销操作
						manWriteoffColl = "M";
				}else if(opType.equals("P")){
						manWriteoffColl = "P";
				}
			}
			caseSum.setManWriteoffColl(manWriteoffColl);
			HibernateTemplateEx.getInstance().update(caseSum);
			return true;
		}else{
			throw new Exception("案件信息为空！");
		}
	}
}
