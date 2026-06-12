package workbench.apps.cc.utils;

import java.sql.Timestamp;

import workbench.apps.cc.entity.constants.CCaseConstants;
import workbench.utils.DateUtils;

public class CCDateUtils{

public static Timestamp getCCDate(){
	return DateUtils.getBusinessTimestamp(CCaseConstants.BUSINESS_TIME_ID);
}

}
