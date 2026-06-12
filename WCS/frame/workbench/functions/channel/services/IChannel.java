package workbench.functions.channel.services;

import java.util.List;

public interface IChannel {
	//public boolean send(IContent content);
	public boolean send(IContent content,IValidator v);
	//public boolean send(List contentList);
}
