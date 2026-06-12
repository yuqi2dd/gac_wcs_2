package workbench.functions.channel.services;

import workbench.entities.generated.MyCase;

public interface IChannelService{
	
	public boolean cancel(MyCase cs);
	
	public boolean send(MyCase cs, IContentTemplate template, IValidator validator);
	
	public void send(MyCase cs, IChannelBatchInfo batchInfo) throws InstantiationException, IllegalAccessException, ClassNotFoundException;

	public boolean send(IContent content, IValidator validator);
	public String send(IContent content, boolean isNeedValidtor);
}
