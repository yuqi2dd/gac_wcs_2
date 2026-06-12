
package workbench.functions.channel.services;

/**
 * 
 *
 * Creation Date : Oct 15, 2006
 * @author : <a href="mailto:gtivan@gmail.com">Ivan Yang</a>
 * 
 */
public interface IChannelBatchInfo {

	public String getTemplate();
	
	public String getTemplateId();
	
	public int getActionTimes();

	public int getIntervalDays();
	
}
