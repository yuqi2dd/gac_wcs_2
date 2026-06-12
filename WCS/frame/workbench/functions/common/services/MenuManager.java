package workbench.functions.common.services;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.i18n.WebContextLocaleUtils;
import workbench.entities.constants.ParamConstants;
import workbench.functions.common.menu.Menu;
import workbench.functions.sys.SysParamHandler;

public class MenuManager {

	public static Map<String, Menu> getMenus(String positionId, String userId){
		String sql = "select a.model_id,a.model_name,a.model_url,a.model_name_eng,b.model_type_id,b.modeltype_name,b.modeltype_name_en,b.icon, b.sort "
			+"from sm_model a, ct_model_type b where a.model_type_id=b.model_type_id and a.model_id in("
			+"select distinct r_mod.model_id from sm_role_model r_mod,sm_role_position r_pos where r_mod.role_id=r_pos.role_id and r_pos.position_id=?)"
			+" order by b.sort,a.model_type_id,a.model_id";
		if(!inCommissionAuthorityList(userId)){//不在白名单的用户，将栏目“我的服务费”和“我的服务费结算申请”剔除。
			sql = "select a.model_id,a.model_name,a.model_url,a.model_name_eng,b.model_type_id,b.modeltype_name,b.modeltype_name_en,b.icon, b.sort "
				+"from sm_model a, ct_model_type b where a.model_type_id=b.model_type_id and a.model_id in("
				+"select distinct r_mod.model_id from sm_role_model r_mod,sm_role_position r_pos where r_mod.role_id=r_pos.role_id and r_pos.position_id=?)"
				+" and  a.model_id not in ('5000000201','5000000202')"
				+" order by b.sort,a.model_type_id,a.model_id";
		}
		String[] paras = new String[1];
		paras[0] = positionId;
		List models=JdbcTemplateEx.getInstance().queryForList(sql,paras);
		
		Map<String, Menu> menuMap = new LinkedHashMap<String, Menu>();
		
		String testOri = "t";
		String test = WebContextLocaleUtils.postFixLocale(testOri);
		String modelNameKey = "model_name";
		String modelTypeKey = "modeltype_name";
		if(!test.equals(testOri)){
			modelNameKey = "model_name_eng";
			modelTypeKey = "modeltype_name_en";
		}
		
		for(Iterator it=models.iterator();it.hasNext();){
			Map map = (Map) it.next();
			
			String modelId = (String)map.get("model_id");
			String modelName = (String)map.get(modelNameKey);
			String modelUrl = (String)map.get("model_url");
			
			String modelTypeId = (String)map.get("model_type_id");
			String modelTypeName = (String)map.get(modelTypeKey);
			String icon = (String)map.get("icon");
			
			Menu subMenu = new Menu();
			subMenu.setId(modelId);
			subMenu.setName(modelName);
			subMenu.setUrl(modelUrl);
			
			Menu menuCategory = null;
			
			if(menuMap.containsKey(modelTypeId)){
				menuCategory = menuMap.get(modelTypeId);
			}else{
				menuCategory = new Menu();
				menuCategory.setId(modelTypeId);
				menuCategory.setName(modelTypeName);
				menuCategory.setIcon(icon);
				
				menuMap.put(modelTypeId, menuCategory);
			}
			menuCategory.addSubMenus(subMenu);
		}
		return menuMap;
	}

	private static boolean inCommissionAuthorityList(String userId){
		boolean result = false;
		String commissionUsers = ","+SysParamHandler.getInstance().getParamValue(ParamConstants.SYS_COMMISSION_AUTHORITY)+",";
		if(commissionUsers != null && commissionUsers.contains(","+userId+",")){
			result = true;
		}

		return result;
	}
}
