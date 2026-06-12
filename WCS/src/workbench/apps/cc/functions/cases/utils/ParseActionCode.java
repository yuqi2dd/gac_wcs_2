package workbench.apps.cc.functions.cases.utils;

import java.util.Date;
import java.util.List;
import java.util.Map;

import workbench.apps.cc.entity.constants.CCaseConstants;
import workbench.apps.cc.functions.system.CCSysParamHandler;
import workbench.utils.DateUtils;

public class ParseActionCode {
	public static final String[] FIELDS = {"ID", "NAME", "PTPAMOUNT",
		"TIMEUNIT", "REMINDDAYS", "MAXDAYS"};
	public static StringBuffer parseActionTemplate(List actionTemplates) {
		StringBuffer temp = new StringBuffer();

		temp.append("	var fields = new Array(");
		for (int i = 0; i < FIELDS.length; i++) {
			if (i == FIELDS.length - 1)
				temp.append("'" + FIELDS[i] + "');\n");
			else
				temp.append("'" + FIELDS[i] + "' ,");
		}
		temp.append("	var templates = new Array();\n");
		for (int i = 0; i < actionTemplates.size(); i++) {
			temp.append("	templates[" + i + "] = new Array(");
			Map template = (Map) actionTemplates.get(i);
			for (int j = 0; j < FIELDS.length; j++) {
				// templates[i]=new Array("","");
				if (j == FIELDS.length - 1)
					temp.append("'" + template.get(FIELDS[j])
							+ "');\n");
				else
					temp.append("'" + template.get(FIELDS[j])
							+ "' ,");
			}
		}
		// actionTemplate code
		temp.append("\n");
		temp.append("	var codeArray = [");
		for (int i = 0; i < actionTemplates.size(); i++) {
			Map template = (Map) actionTemplates.get(i);
			if (i == actionTemplates.size() - 1)
				temp.append("[\"").append(template.get("NAME")).append("\",\"").append(template.get("NAME")).append("\"] ");
			else
				temp.append("[\"").append(template.get("NAME")).append("\",\"").append(template.get("NAME")).append("\"], ");
		}
		temp.append("]");
		return temp;
	}

	public static String getMaxNotifyTime() {
		String limitHours = CCSysParamHandler.getSpecialInstance()
				.getPtpMaxNotifyCheckTime();
		if(limitHours==null){
			limitHours="10";
		}
		long curTime = DateUtils.getBusinessDate(CCaseConstants.BUSINESS_TIME_ID).getTime();
		long dTime = Integer.parseInt(limitHours) * 60 * 60 * 1000L;
		String s = new Date(curTime + dTime).getTime() + "";
		return s;
	}

	/**
	 * 得到最晚的承诺日期，精确到天
	 * 
	 * @return
	 */
	public static String getMaxCommitDate() {
		String limitDays = CCSysParamHandler.getSpecialInstance()
				.getPtpMaxCommitCheckDay();
		if(limitDays==null){
			limitDays="10";
		}
		long curTime = DateUtils.getBusinessDate(CCaseConstants.BUSINESS_TIME_ID).getTime();
		long dTime = Integer.parseInt(limitDays) * 24 * 60 * 60 * 1000L;
		String s = new Date(curTime + dTime).getTime() + "";
		return s;
	}
}
