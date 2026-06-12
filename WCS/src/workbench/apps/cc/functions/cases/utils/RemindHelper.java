package workbench.apps.cc.functions.cases.utils;

import java.sql.Timestamp;
import java.text.SimpleDateFormat;

import workbench.apps.cc.entity.constants.CCaseConstants;
import workbench.utils.DateUtils;

public class RemindHelper {

	public static final String DAY = "d";
	public static final String HOUR = "h";
	public static final String MINUTE = "m";

	public static final long DAY_TIME = 24 * 60 * 60 * 1000;
	public static final long HOUR_TIME =  60 * 60 * 1000;
	public static final long MINUTE_TIME = 60 * 1000;
	
	public static final SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm");
	
	public static Timestamp getRemindTime(long interval, String unit){
		long time = DateUtils.getBusinessDate(CCaseConstants.BUSINESS_TIME_ID).getTime();
		if(DAY.equals(unit)) time += interval * DAY_TIME;
		else if(HOUR.equals(unit)) time += interval * HOUR_TIME;
		else if(MINUTE.equals(unit)) time += interval * MINUTE_TIME;
		else throw new RuntimeException("Action Template Id Error!");
		return new Timestamp(time);
	}
	public static Integer getRemindRate(int interval, String unit){
		//long time = DateUtils.getBusinessDateLong(CCaseConstants.BUSINESS_TIME_ID);
		int time=0;
		if(DAY.equals(unit)) time += interval * 24 * 60 ;
		else if(HOUR.equals(unit)) time += interval* 60;
		else if(MINUTE.equals(unit)) time += interval;
		else throw new RuntimeException("Action Template Id Error!");
		return new Integer(time);
	}

	public static String getRemindInfo(String actionTemplateId){
//		if(actionTemplateId == null) return "";
//		try {
//			ActionTemplate actionTemplate = (ActionTemplate) EntityManager.get(ActionTemplate.class, actionTemplateId);
//			String interval = actionTemplate.getInterval().toString().trim();
//			String unit = actionTemplate.getUnit().trim();
//			if(unit.trim().length() == 0 || interval.trim().length() == 0) return "";
//			return interval + "|" + unit;
//		} catch (Exception e) {
//			return "";
//		}
		return null;
	}
}
