package net.atos.wcs.letter.service;

import java.util.List;
import java.util.Properties;

import org.apache.log4j.Logger;

import workbench.apps.css.entity.constants.CMSCodeTableConstants;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.utils.PropertiesFileUtil;

/**
 * @author Administrator
 *
 */

public class CCLetterService{
	
	static Properties p =PropertiesFileUtil.loadProperties("Interface.properties", 5); 
	
	Logger logger = Logger.getLogger(CCLetterService.class );
	
	public List getAddressbyContract(Long contractId){
		SQL sql = SQL.begin().sql("SELECT brc.role_cde as ROLECODE,brc.role_dsc as ROLEDSC,cbp.business_partner_id as BPID,bpm.BUSINESS_PARTNER_NME as BPNAME,")
				.sql("(SELECT COUNTRY_NME from COUNTRY_CODE where COUNTRY_CDE = bpp.COUNTRY_CDE) as countryName,(SELECT STATE_NME from STATE_CODE WHERE STATE_CDE = bpp.STATE_CDE) as provinceName,(SELECT CITY_NME from CITY_CODE where CITY_CDE = bpp.CITY_CDE) as cityName,bpp.BUILDING_NME as BUILDINGNAME,")
				.sql("bpp.POSTAL_CDE AS POSTALCDE,bpp.ADDRESS_TYPE_CDE as addressType,")
				.sql("'CMS' as infoSrc")
				.sql(" FROM CONTRACT_BP cbp")
				.sql(" LEFT JOIN BP_ROLE_CODE brc ON cbp.role_cde = brc.role_cde LEFT JOIN BP_MAIN bpm ON cbp.business_partner_id = bpm.business_partner_id")
				.sql(" LEFT JOIN BP_ADDRESS bpp ON cbp.business_partner_id = bpp.business_partner_id")
				.sql(" where cbp.CONTRACT_ID =?",contractId)
				.sql(" AND bpp.address_type_cde='00001'")
				.sql(" AND brc.role_cde in(?,?,?) ",CMSCodeTableConstants.ROLE_CDE_BORROWER,CMSCodeTableConstants.ROLE_CDE_COBORROWER,CMSCodeTableConstants.ROLE_CDE_GUARANTOR)
				.sql(" order by brc.role_dsc").end();
		return JdbcTemplateEx.getInstance().find(sql);
	}
    
}
