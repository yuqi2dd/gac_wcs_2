package workbench.functions.channel.services;

import java.util.Map;

public interface IContent {
	public String getContentTypeId();
	public void  initParams(String operator,String taskId,String caseId,Map paras);
}
