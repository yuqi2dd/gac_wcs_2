package workbench.apps.cc.functions.channel.batch;

import java.util.List;

import workbench.entities.generated.TaskType;
import workbench.functions.channel.services.IChannelFilter;
import workbench.functions.channel.services.IValidator;

public class GDBSMSFilter extends GDBLetterFilter implements IChannelFilter {
	public List produceSendList(IValidator validator){
		return null;
	}
	

	public List produceSendList(TaskType taskType,IValidator validator){

		return null;
	}





}
