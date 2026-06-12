package workbench.functions.infmodule;

import java.util.HashMap;
import java.util.Map;

import workbench.utils.DateUtils;

public class MessageHeaderHelper {
	public  Map forMessageValueMap(String transCode,String userId) {
		Map paras = new HashMap();
		paras.put("OperatorID", userId);
		paras.put("TransCode", transCode);
		String time = DateUtils.getSysTime("HHmmss");;
		paras.put("LocalTransactionDate", DateUtils.getSysDate("yyyyMMdd"));
		paras.put("LocalTransactionTime", time);
		paras.put("TraceNumber", userId + time);
		if(userId.length()>8){
			userId=userId.substring(0, 8);
		}
		paras.put("TerminalID", userId);
		return paras;
	}
	public static MessageHeaderHelper getInstance(){
		return new MessageHeaderHelper();
	}
}
