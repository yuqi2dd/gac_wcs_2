package workbench.apps.css.entities.generated;

import java.io.Serializable;
import java.util.Locale;

import org.springframework.context.i18n.LocaleContextHolder;



public class CityRegion implements Serializable {
	
	
	
	private String regionCode; //	  "REGION_CODE" IS '区域代码',
	private String regionName; //	  "REGION_NAME" IS '区域名称',
	private String regionDesc; //     "REGION_DESC" IS '区域描述',
	private String regionNameEn; //	  "REGION_NAME" IS '区域名称',
	private String regionDescEn; //     "REGION_DESC" IS '区域描述',
	private String isvalid;    //	  "IS_VALID" IS '是否有效'
	public String getRegionCode() {
		return regionCode;
	}
	public void setRegionCode(String regionCode) {
		this.regionCode = regionCode;
	}
	public String getRegionName() {
		return regionName;
	}
	public void setRegionName(String regionName) {
		this.regionName = regionName;
	}
	public String getRegionDesc() {
		return regionDesc;
	}
	public void setRegionDesc(String regionDesc) {
		this.regionDesc = regionDesc;
	}
	
	
	public String getIsvalid() {
		return isvalid;
	}
	public void setIsvalid(String isvalid) {
		this.isvalid = isvalid;
	}
	public String getRegionNameEn() {
		return regionNameEn;
	}
	public void setRegionNameEn(String regionNameEn) {
		this.regionNameEn = regionNameEn;
	}
	public String getRegionDescEn() {
		return regionDescEn;
	}
	public void setRegionDescEn(String regionDescEn) {
		this.regionDescEn = regionDescEn;
	}
	public CityRegion() {
		
	}
	
	
	
	
	public CityRegion(String regionCode, String regionName, String regionDesc,
			String regionNameEn, String regionDescEn, String isvalid) {
		super();
		this.regionCode = regionCode;
		this.regionName = regionName;
		this.regionDesc = regionDesc;
		this.regionNameEn = regionNameEn;
		this.regionDescEn = regionDescEn;
		this.isvalid = isvalid;
	}
	
	
	public CityRegion(String regionCode, String isvalid) {
		super();
		this.regionCode = regionCode;
		this.isvalid = isvalid;
	}
	public String getRegionNameI18N() {
    	Locale locale = LocaleContextHolder.getLocale();
		if(Locale.US.equals(locale)){
			return getRegionNameEn();
		}
        return getRegionName(); 
    }
	public String getRegionDescI18N() {
    	Locale locale = LocaleContextHolder.getLocale();
		if(Locale.US.equals(locale)){
			return getRegionDescEn();
		}
        return getRegionDesc(); 
    }
		
	
	
	


}
