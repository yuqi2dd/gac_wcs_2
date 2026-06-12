package net.atos.wcs.operateTab;

import java.math.BigDecimal;
import java.util.*;

import net.atos.wcs.entity.tabPage.TabPage;
import net.sf.ehcache.Cache;
import net.sf.ehcache.CacheManager;
import net.sf.ehcache.Element;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.JdbcTemplateEx;

@SuppressWarnings("unchecked")
public class TabPageLinkHandler {
	
	private static CacheManager cacheManager ;
	private static Cache tabPageLinkCache;
	private static Map<String, List<TabPage>> tabPageLinkMap = new HashMap<String, List<TabPage>>();
	//private static Map<String,TabPage> tabPageMap = new HashMap<String, TabPage>();
	
	public static String CASE_TYPE="C";
	public static String TASK_TYPE="T";

	/**
	 * 初始化 不同的阶段队列岗位 显示不同的tab页
	 */
	public static void initial() {
		//分布式缓存改造，初始化分布式缓存，
		if(cacheManager==null){
			cacheManager = CacheManager.create();
		}
		if(!cacheManager.cacheExists("userCache")){
			cacheManager.addCache("userCache"); 
		}
		tabPageLinkCache = cacheManager.getCache("userCache");
		
		if(tabPageLinkCache.isKeyInCache("TABPAGELINK")){
			tabPageLinkMap = (Map) tabPageLinkCache.get("TABPAGELINK").getValue();
		}
		tabPageLinkMap.clear();
		//tabPageMap.clear();
		SQL sql = new SQL("select case_type_id,                          "
				+ "       task_category_id,                           "
				+ "       position_id,                           "
				+ "       co.display_flag,                       "
				+ "       ol.IS_SME,                       "
				+ "       type,                                  "
				+ "       CO.tab_page_code,ol.page_order,        "
				+ "       tab_page_name,                         "
				+ "       tab_page_name_en,                      "
				+ "       tab_page_script,                       "
				+ "       tab_page_url                           "
				+ "  from ct_tab_page co, ct_tab_page_link ol    "
				+ " where co.tab_page_code = ol.tab_page_code    "
				+ " order by ol.page_order ");//按钮的前后顺序 通过此处排序控制
		
		List<?> list = JdbcTemplateEx.getInstance().find(sql);
		//System.out.println(list.size());
		for (Iterator<?> it = list.iterator(); it.hasNext();) {
			Map<?, ?> m = (Map<?, ?>) it.next();
			String caseTypeId = (String) m.get("case_type_id")==null?"":(String) m.get("case_type_id");
			String taskCategoryId = (String) m.get("task_category_id")==null?"":(String) m.get("task_category_id");
			String positionId = (String) m.get("position_id")==null?"":(String) m.get("position_id");
			String displayFlag = (String) m.get("display_flag")==null?"0":(String) m.get("display_flag");
			String isSME = (String) m.get("IS_SME")==null?"0":(String) m.get("IS_SME");
			String type = (String) m.get("type")==null?"":(String) m.get("type");
			String tabPageCode = (String) m.get("tab_page_code")==null?"":(String) m.get("tab_page_code");
			String tabPageName = (String) m.get("tab_page_name")==null?"":(String) m.get("tab_page_name");
			String tabPageNameEn = (String) m.get("tab_page_name_en")==null?"":(String) m.get("tab_page_name_en");
			String tabPageScript = (String) m.get("tab_page_script")==null?"":(String) m.get("tab_page_script");
			String tabPageUrl = (String) m.get("tab_page_url")==null?"":(String) m.get("tab_page_url");
			BigDecimal  tabPageOrder = m.get("page_order")==null?new BigDecimal(0):(BigDecimal) m.get("page_order");

			//TabPage tabPage = tabPageMap.get(tabPageCode);
			//if (tabPage == null) {
				TabPage tabPage = new TabPage();
				tabPage.setTabPageCode(tabPageCode);
				tabPage.setTabPageName(tabPageName);
				tabPage.setTabPageNameEn(tabPageNameEn);
				tabPage.setTabPageScript(tabPageScript);
				tabPage.setTabPageUrl(tabPageUrl);
				tabPage.setTabPageOrder(tabPageOrder.intValue());
				tabPage.setDisplayFlag(displayFlag);
				//tabPageMap.put(tabPageCode, tabPage);
			//}

			String tabPageLinkStr=isSME+type+ caseTypeId+taskCategoryId+positionId;
			List<TabPage> ctpList = tabPageLinkMap.get(tabPageLinkStr);
			if (ctpList == null) {
				ctpList = new LinkedList<TabPage>();
				tabPageLinkMap.put(tabPageLinkStr, ctpList);
			}
			ctpList.add(tabPage);
		}
		
		//将缓存加入 分布式缓存中
		Element obj = new Element("TABPAGELINK",tabPageLinkMap);
		tabPageLinkCache.put(obj);
//		Element obj2 = new Element("TABPAGE",tabPageMap);
//		tabPageLinkCache.put(obj2);

	}
		
		
	/**
	 * 案件类型 查询当前  阶段 、任务队列、 岗位  的tab页 
	 * */
	public static List<TabPage> getTabPageList(String caseTypeId,String taskCategoryId,String positionId,String isSME){
		//分布式缓存改造，初始化分布式缓存，
		if(cacheManager==null){
			cacheManager = CacheManager.create();
		}
		if(!cacheManager.cacheExists("userCache")){
			cacheManager.addCache("userCache"); 
		}
		tabPageLinkCache = cacheManager.getCache("userCache");
		//String[] tabPageLink = type+ caseTypeId+positionId ;
		//分布式缓存中 获取tabPageLinkMap
		if(tabPageLinkCache.isKeyInCache("TABPAGELINK")){
			tabPageLinkMap = (Map) tabPageLinkCache.get("TABPAGELINK").getValue();
			if(tabPageLinkMap.size() == 0){
				initial();
			}
		}else{
			initial();
		}
		//查询到符合对应的value
		List<TabPage> tabPageList = new LinkedList<TabPage>();
		List<TabPage> tabPageList1 = tabPageLinkMap.get(isSME+TASK_TYPE);
		List<TabPage> tabPageList2 = tabPageLinkMap.get(isSME+TASK_TYPE + caseTypeId);
		List<TabPage> tabPageList3 = tabPageLinkMap.get(isSME+TASK_TYPE + caseTypeId + taskCategoryId);
		List<TabPage> tabPageList4 = tabPageLinkMap.get(isSME+TASK_TYPE + caseTypeId + taskCategoryId + positionId);
		if(tabPageList1!=null){
			tabPageList.addAll(tabPageList1);
		}
		if(tabPageList2!=null){
			tabPageList.addAll(tabPageList2);
		}
		if(tabPageList3!=null){
			tabPageList.addAll(tabPageList3);
		}
		if(tabPageList4!=null){
			tabPageList.addAll(tabPageList4);
		}

		Collections.sort(tabPageList, new Comparator() {
            public int compare(Object a, Object b) {
            	int ret = 0;
            	try{
            		TabPage a1 = (TabPage)a;
            		TabPage b1 = (TabPage)b;
            		ret = a1.getTabPageOrder()>b1.getTabPageOrder()?1:-1;
            	}catch(Exception e){
            		e.getMessage();
            	}
            	return ret;
            }
		});
		// 根据tabPageCode去重
		Map<String, TabPage> uniqueTabPages = new LinkedHashMap<String, TabPage>();
		for(TabPage tabPage : tabPageList) {
			uniqueTabPages.put(tabPage.getTabPageCode(), tabPage);
		}
		
		return new ArrayList<TabPage>(uniqueTabPages.values());
		
	}

	
	/**
	 * 任务类型 查询当前   岗位  的tab页 
	 * positionId 岗位id
	 * isSME	  是否是SME，0否，1是
	 * */
	public static List<TabPage> getTabPageList(String positionId,String isSME){
		//分布式缓存改造，初始化分布式缓存，
		if(cacheManager==null){
			cacheManager = CacheManager.create();
		}
		if(!cacheManager.cacheExists("userCache")){
			cacheManager.addCache("userCache"); 
		}
		tabPageLinkCache = cacheManager.getCache("userCache");
		//String[] tabPageLink = type+ caseTypeId+positionId ;
		//分布式缓存中 获取tabPageLinkMap
		if(tabPageLinkCache.isKeyInCache("TABPAGELINK")){
			tabPageLinkMap = (Map) tabPageLinkCache.get("TABPAGELINK").getValue();
			if(tabPageLinkMap.size() == 0){
				initial();
			}
			
		}else{
			initial();
		}
		
		//查询到符合对应的value
		List<TabPage> tabPageList = new ArrayList<TabPage>();
		List<TabPage> tabPageList1 = tabPageLinkMap.get(isSME+CASE_TYPE);
		List<TabPage> tabPageList2 = tabPageLinkMap.get(isSME+CASE_TYPE + positionId);
		
		if(tabPageList1!=null){
			tabPageList.addAll(tabPageList1);
		}
		if(tabPageList2!=null){
			tabPageList.addAll(tabPageList2);
		}
		Collections.sort(tabPageList, new Comparator() {              
            public int compare(Object a, Object b) { 
            	int ret = 0; 
            	try{
            		TabPage a1 = (TabPage)a;
            		TabPage b1 = (TabPage)b;
            		ret = a1.getTabPageOrder()>b1.getTabPageOrder()?1:-1;
            	}catch(Exception e){
            		e.getMessage();
            	}
            	return ret;
            }
		});
		// 根据tabPageCode去重
		Map<String, TabPage> uniqueTabPages = new LinkedHashMap<String, TabPage>();
		for(TabPage tabPage : tabPageList) {
			uniqueTabPages.put(tabPage.getTabPageCode(), tabPage);
		}

		return new ArrayList<TabPage>(uniqueTabPages.values());
	}
}
