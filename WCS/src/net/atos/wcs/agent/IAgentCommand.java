package net.atos.wcs.agent;

import java.util.List;
import java.util.Map;

import net.atos.wcs.entity.task.TaskCategory;

public interface IAgentCommand {
	List<AbstractAgentCase> handleError(String currUserId);
	String executeAssignRule(AssignBean assignBean);
	void preAssignAgentCase(AssignBean assignBean,TaskCategory targetCategory,Map<String,String> agentMap);
	void assignAgentCase(AssignBean assignBean,String assignChannel);
	
}
