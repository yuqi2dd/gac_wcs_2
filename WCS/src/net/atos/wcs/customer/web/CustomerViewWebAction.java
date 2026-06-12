package net.atos.wcs.customer.web;

import java.util.List;
import java.util.Map;

import net.atos.wcs.litiga.helper.LitigaDetailHelper;

import org.apache.commons.lang.StringUtils;

import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.i18n.WebContextLocaleUtils;
import workbench.core.model.ds.EnumLoader;
import workbench.core.model.ds.FieldMeta;
import workbench.core.model.view.Pager;
import workbench.core.web.DaoWebAction;
import workbench.core.web.WebConstants;
import workbench.core.xml.dom4j.Dom4jUtils;
import workbench.entities.constants.ParamConstants;
import workbench.entities.generated.ContentTemplate;
import workbench.entities.generated.SystemParam;
import workbench.functions.channel.services.TemplateService;
import workbench.functions.content.services.ContentSQLManager;
import workbench.functions.content.services.ExportContentParser;
import workbench.functions.content.services.ITemplateContent;
import workbench.functions.content.services.SearchContentParser;
import workbench.functions.content.services.SortContentParser;
import workbench.functions.sys.SysParamHandler;

public class CustomerViewWebAction extends DaoWebAction {
	
	public Object actQuery() {
		String caseId = request("caseId").stringValue();
		
		SQL sqlCustomerStr = SQL.begin().sql("SELECT bc.ROLE_DSC,CS.CONTRACT_ID,cb.BUSINESS_PARTNER_ID,bm.BUSINESS_PARTNER_NME,bm.BUSINESS_PARTNER_NBR,lc.LOAN_CLASSIFICATION_DSC,oc.OCCUPATION_DSC,bi.gender_sts,(SELECT ID_CARD_DSC FROM ID_CARD_TYPE WHERE ID_CARD_CDE = bi.id_type_cde) AS ID_CARD_TYPE,bi.DOB_DTE FROM CM_CASE_SUM cs LEFT JOIN CONTRACT ct ON CS.CONTRACT_ID = CT.CONTRACT_ID LEFT JOIN CONTRACT_BP cb ON CS.CONTRACT_ID = cb.CONTRACT_ID LEFT JOIN BP_ROLE br ON cb.BUSINESS_PARTNER_ID = br.BUSINESS_PARTNER_ID LEFT JOIN BP_ROLE_CODE bc ON br.ROLE_CDE = bc.ROLE_CDE LEFT JOIN BP_INDIVIDUAL bi ON cb.BUSINESS_PARTNER_ID=bi.BUSINESS_PARTNER_ID LEFT JOIN OCCUPATION_CODE oc ON bi.OCCUPATION_CDE = oc.OCCUPATION_CDE LEFT JOIN LOAN_CLASSIFICATION_CODE lc ON ct.LOAN_CLASSIFICATION_CDE = lc.LOAN_CLASSIFICATION_CDE LEFT JOIN BP_MAIN bm ON cb.BUSINESS_PARTNER_ID = bm.BUSINESS_PARTNER_ID where CASE_ID = '"+ caseId +"' AND cb.ROLE_CDE in('00003','00004','00005')").end();
		List customerList = JdbcTemplateEx.getInstance().find(sqlCustomerStr);
		this.setTransientVar("customerList", customerList);
		
		SQL sqlPhoneStr = SQL.begin().sql("SELECT bc.ROLE_DSC,CS.CONTRACT_ID,cb.BUSINESS_PARTNER_ID,bm.BUSINESS_PARTNER_NME,bm.BUSINESS_PARTNER_NBR,bp.AREA_CDE,BP.PHONE_NBR,(SELECT PHONE_TYPE_DSC FROM PHONE_TYPE_CODE WHERE PHONE_TYPE_CDE=BP.PHONE_TYPE_CDE) AS PHONE_TYPE_CDE FROM CM_CASE_SUM cs LEFT JOIN CONTRACT ct ON CS.CONTRACT_ID = CT.CONTRACT_ID LEFT JOIN CONTRACT_BP cb ON CS.CONTRACT_ID = cb.CONTRACT_ID LEFT JOIN BP_ROLE br ON cb.BUSINESS_PARTNER_ID = br.BUSINESS_PARTNER_ID LEFT JOIN BP_ROLE_CODE bc ON br.ROLE_CDE = bc.ROLE_CDE LEFT JOIN BP_MAIN bm ON cb.BUSINESS_PARTNER_ID = bm.BUSINESS_PARTNER_ID LEFT JOIN BP_PHONE bp ON cb.BUSINESS_PARTNER_ID = bp.BUSINESS_PARTNER_ID where CASE_ID = '"+ caseId +"' AND cb.ROLE_CDE in('00003','00004','00005')").end();
		List phoneList = JdbcTemplateEx.getInstance().find(sqlPhoneStr);
		this.setTransientVar("phoneList", phoneList);
		
		SQL sqlAddressStr = SQL.begin().sql("SELECT bc.ROLE_DSC,CS.CONTRACT_ID,cb.BUSINESS_PARTNER_ID,bm.BUSINESS_PARTNER_NME,(SELECT ADDRESS_TYPE_DSC FROM ADDRESS_TYPE_CODE WHERE ADDRESS_TYPE_CDE = ba.ADDRESS_TYPE_CDE) AS ADDRESS_TYPE_CDE,ba.BUILDING_NME,ba.postal_cde,(SELECT CITY_NME FROM CITY_CODE WHERE CITY_CDE = ba.city_cde) AS city_cde,(SELECT STATE_NME FROM STATE_CODE WHERE STATE_CDE = ba.state_cde) AS state_cde FROM CM_CASE_SUM cs LEFT JOIN CONTRACT ct ON CS.CONTRACT_ID = CT.CONTRACT_ID LEFT JOIN CONTRACT_BP cb ON CS.CONTRACT_ID = cb.CONTRACT_ID LEFT JOIN BP_ROLE br ON cb.BUSINESS_PARTNER_ID = br.BUSINESS_PARTNER_ID LEFT JOIN BP_ROLE_CODE bc ON br.ROLE_CDE = bc.ROLE_CDE LEFT JOIN BP_MAIN bm ON cb.BUSINESS_PARTNER_ID = bm.BUSINESS_PARTNER_ID LEFT JOIN BP_ADDRESS ba ON cb.BUSINESS_PARTNER_ID = ba.BUSINESS_PARTNER_ID where CASE_ID = '"+ caseId +"' AND cb.ROLE_CDE in('00003','00004','00005')").end();
		List addressList = JdbcTemplateEx.getInstance().find(sqlAddressStr);
		this.setTransientVar("addressList", addressList);
		
		return success();
	}
	
	public String getUserBySysParam()
	{
		String userId = this.getUserId();
		String positionId = this.getPositionId();
		SystemParam sys = SysParamHandler.getInstance().getParam(
				ParamConstants.SYS_LI_MANAGER_POSITION);
		if (sys != null)
		{
			String sysValue = sys.getParamValue();
			if (sysValue != null)
			{
				String[] arry = sysValue.split(",");
				if (arry.length > 0)
				{
					for (int i = 0; i < arry.length; i++)
					{
						if ((arry[i].trim()).equals(positionId.trim()))
						{
							userId = "";
							break;
						}
					}
				}
			}
		}
		return userId;
	}

}
