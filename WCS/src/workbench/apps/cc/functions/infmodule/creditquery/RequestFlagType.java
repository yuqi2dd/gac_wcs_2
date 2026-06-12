package workbench.apps.cc.functions.infmodule.creditquery;

import java.util.HashMap;
import java.util.Map;

public class RequestFlagType {

	public static final int RETURN_SUCCESSFUL = 0;
	public static final int NEWLY_ADDED = 1;
	public static final int AWAITING_RESPONSE =2;
	public static final int QUERY_FAILURE = -1;
	public static final int NO_QUERY = -2;
	
	public static final Map<Integer,String> flagMap = new HashMap<Integer,String>();
	
	static {
		flagMap.put(-2, "尚无查询");
		flagMap.put(-1, "查询报告失败");
		flagMap.put( 0, "查询报告成功");
		flagMap.put( 1, "等待申请提交");
		flagMap.put( 2, "等待报告返回");
	}
}
