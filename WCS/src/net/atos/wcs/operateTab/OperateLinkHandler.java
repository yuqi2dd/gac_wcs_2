package net.atos.wcs.operateTab;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import net.atos.wcs.entity.operate.CaseOperate;
import net.sf.ehcache.Cache;
import net.sf.ehcache.CacheManager;
import net.sf.ehcache.Element;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.JdbcTemplateEx;

@SuppressWarnings("unchecked")
public class OperateLinkHandler {
	
	private static CacheManager cacheManager ;
	private static Cache operateLinkCache;
	public static Map<String, List<CaseOperate>> operateLinkMap = new HashMap<String, List<CaseOperate>>();
	//public static Map<String,CaseOperate> operateMap = new HashMap<String, CaseOperate>();
	
	public static String CASE_TYPE="C";
	public static String TASK_TYPE="T";

	/**
	 * 初始化 不同的阶段队列岗位 显示不同的功能按钮
	 * */
	public static void initial() {
		//分布式缓存改造，初始化分布式缓存，
		if(cacheManager==null){
			cacheManager = CacheManager.create();
		}
		if(!cacheManager.cacheExists("userCache")){
			cacheManager.addCache("userCache"); 
		}
		operateLinkCache = cacheManager.getCache("userCache");
		
		if(operateLinkCache.isKeyInCache("OPERATELINK")){
			operateLinkMap = (Map) operateLinkCache.get("OPERATELINK").getValue();
		}
		operateLinkMap.clear();
		SQL sql = new SQL("select case_type_id, "
				+ "       task_category_id,  "
				+ "       position_id, "
				+ "       co.display_flag, "
				+ "       ol.is_sme, "
				+ "       type,  "
				+ "       CO.operate_code, "
				+ "       operate_name, "
				+ "       operate_name_en, "
				+ "       operate_script, "
				+ "       button_icon, ol.operate_order "
				+ "  from ct_case_operate co, ct_case_operate_link ol    "
				+ " where co.operate_code = ol.operate_code    "
				+ " order by ol.operate_order asc");//按钮的前后顺序 通过此处排序控制
		List<?> list = JdbcTemplateEx.getInstance().find(sql);

		for (Iterator<?> it = list.iterator(); it.hasNext();) {
			Map<?, ?> m = (Map<?, ?>) it.next();
			String caseTypeId = (String) m.get("case_type_id")==null?"":(String) m.get("case_type_id");
			String taskCategoryId = (String) m.get("task_category_id")==null?"":(String) m.get("task_category_id");
			String positionId = (String) m.get("position_id")==null?"":(String) m.get("position_id");
			String displayFlag = (String) m.get("display_flag")==null?"0":(String) m.get("display_flag");
			String isSME = (String) m.get("IS_SME")==null?"0":(String) m.get("IS_SME");
			String type = (String) m.get("type")==null?"":(String) m.get("type");
			String operateCode = (String) m.get("operate_code")==null?"":(String) m.get("operate_code");
			String operateName = (String) m.get("operate_name")==null?"":(String) m.get("operate_name");
			String operateNameEn = (String) m.get("operate_name_en")==null?"":(String) m.get("operate_name_en");
			String operateScript = (String) m.get("operate_script")==null?"":(String) m.get("operate_script");
			String buttonIcon = (String) m.get("button_icon")==null?"":(String) m.get("button_icon");
			BigDecimal  operateOrder = m.get("operate_order")==null? BigDecimal.ZERO:(BigDecimal) m.get("operate_order");

			//CaseOperate caseOperate = operateMap.get(operateCode);
			//if (caseOperate == null) {
			CaseOperate	caseOperate = new CaseOperate();
			caseOperate.setOperateCode(operateCode);
			caseOperate.setOperateName(operateName);
			caseOperate.setOperateNameEn(operateNameEn);
			caseOperate.setOperateScript(operateScript);
			caseOperate.setButtonIcon(buttonIcon);
			caseOperate.setDisplayFlag(displayFlag);
			caseOperate.setOperateOrder(operateOrder.intValue());
			//	operateMap.put(operateCode, caseOperate);
			//}
			
			String operateLinkStr=isSME+type+caseTypeId.trim()+taskCategoryId.trim()+positionId.trim();
			List<CaseOperate> ctpList = operateLinkMap.get(operateLinkStr);
			if (ctpList == null) {
				ctpList = new LinkedList<CaseOperate>();
				operateLinkMap.put(operateLinkStr, ctpList);
			}
			ctpList.add(caseOperate);
		}
		
		//将缓存加入 分布式缓存中
		Element obj = new Element("OPERATELINK",operateLinkMap);
		operateLinkCache.put(obj);
//		Element obj2 = new Element("OPERATE",operateMap);
//		operateLinkCache.put(obj2);

	}
		
		
	/**
	 * 查询当前  阶段 、任务队列、 岗位  的功能按钮
	 * */
	public static List<CaseOperate> getOperateList(String caseTypeId,String taskCategoryId,String positionId,String isSME){
		//分布式缓存改造，初始化分布式缓存，
		if(cacheManager==null){
			cacheManager = CacheManager.create();
		}
		if(!cacheManager.cacheExists("userCache")){
			cacheManager.addCache("userCache"); 
		}
		operateLinkCache = cacheManager.getCache("userCache");
		//分布式缓存中 获取
		if(operateLinkCache.isKeyInCache("OPERATELINK")){
			operateLinkMap = (Map) operateLinkCache.get("OPERATELINK").getValue();
			if(operateLinkMap.size() == 0){
				initial();
			}
			
		}else{
			initial();
		}
		//查询到符合对应的value
		List<CaseOperate> cpList = new LinkedList<CaseOperate>();
		List<CaseOperate> cpList1 = operateLinkMap.get(isSME+TASK_TYPE);
		List<CaseOperate> cpList2 = operateLinkMap.get(isSME+TASK_TYPE + caseTypeId);

		List<CaseOperate> cpList3 = operateLinkMap.get(isSME+TASK_TYPE + caseTypeId + taskCategoryId);
		List<CaseOperate> cpList4 = operateLinkMap.get(isSME+TASK_TYPE + caseTypeId + taskCategoryId + positionId);
		List<CaseOperate> cpList5 = operateLinkMap.get(isSME+TASK_TYPE + caseTypeId+positionId);
		
		if(cpList1!=null){
			cpList.addAll(cpList1);
		}
		if(cpList2!=null){
			cpList.addAll(cpList2);
		}
		if(cpList3!=null){
			cpList.addAll(cpList3);
		}
		if(cpList4!=null){
			cpList.addAll(cpList4);
		}
		if(cpList5!=null){
			cpList.addAll(cpList5);
		}
		Collections.sort(cpList, new Comparator() {              
            public int compare(Object a, Object b) { 
            	int ret = 0; 
            	try{
            		CaseOperate a1 = (CaseOperate)a;
            		CaseOperate b1 = (CaseOperate)b;
            		ret = a1.getOperateOrder()>b1.getOperateOrder()?1:-1;
            	}catch(Exception e){
            		e.getMessage();
            	}
            	return ret;
            }
		});
		cpList = cleanList(cpList);
		return cpList;
	}

	//过滤掉重复的
	private static List<CaseOperate> cleanList(List<CaseOperate> sourceList){
		List<CaseOperate> returnList = new LinkedList<CaseOperate>();
		for(Iterator it=sourceList.iterator();it.hasNext();){
			CaseOperate tempCO = (CaseOperate)it.next();
			if(!hasCO(returnList,tempCO)){
				returnList.add(tempCO);
			}
		}
		return returnList;
	}

	private static boolean hasCO(List<CaseOperate> cpList, CaseOperate caseOperate){
		boolean result = false;
		if(cpList==null || cpList.size()==0){

		}else{
			for(Iterator it=cpList.iterator();it.hasNext();){
				CaseOperate tempCO = (CaseOperate)it.next();
				if(tempCO.getOperateCode().equals(caseOperate.getOperateCode())){
					result = true;
					return result;
				}
			}
		}

		return result;
	}
	
	/**
	 * 查询当前  岗位  的功能按钮
	 * */
	public static List<CaseOperate> getOperateList(String positionId,String isSME){
		//分布式缓存改造，初始化分布式缓存，
		if(cacheManager==null){
			cacheManager = CacheManager.create();
		}
		if(!cacheManager.cacheExists("userCache")){
			cacheManager.addCache("userCache"); 
		}
		operateLinkCache = cacheManager.getCache("userCache");
		//分布式缓存中 获取
		if(operateLinkCache.isKeyInCache("OPERATELINK")){
			operateLinkMap = (Map) operateLinkCache.get("OPERATELINK").getValue();
			if(operateLinkMap.size() == 0){
				initial();
			}
			
		}else{
			initial();
		}
		//查询到符合对应的value
		List<CaseOperate> cpList = new LinkedList<CaseOperate>();
		List<CaseOperate> cpList1 = operateLinkMap.get(isSME+CASE_TYPE);
		List<CaseOperate> cpList2 = operateLinkMap.get(isSME+CASE_TYPE + positionId);
		if(cpList1!=null){
			cpList.addAll(cpList1);
		}
		if(cpList2!=null){
			cpList.addAll(cpList2);
		}
		Collections.sort(cpList, new Comparator() {              
            public int compare(Object a, Object b) { 
            	int ret = 0; 
            	try{
            		CaseOperate a1 = (CaseOperate)a;
            		CaseOperate b1 = (CaseOperate)b;
            		ret = a1.getOperateOrder()>b1.getOperateOrder()?1:-1;
            	}catch(Exception e){
            		e.getMessage();
            	}
            	return ret;
            }
		});
		return cpList;
	}
	
}
