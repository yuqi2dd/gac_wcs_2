package workbench.functions.channel.services;

import java.util.List;
import java.util.Map;

import net.atos.wcs.entity.sms.CaseSumSms;

import workbench.entities.generated.ContentTemplate;
import workbench.entities.generated.MyCase;

public interface IContentTemplate {

	public IContent format(MyCase cs);
	public IContent format(CaseSumSms css);
	public IContent format(MyCase cs,Map paras);//Added by Huanghm @2012-01-12	
	public IContent format(CaseSumSms css,Map paras);
	public IContent format(Map cs,Map colList);
	public List format(List sendItemList);
	
	public List format(MyCase cs, IChannelBatchInfo batchInfo);
	
	public void setContentTemplate(ContentTemplate contentTemplate);
	
	public ContentTemplate getContentTemplate();
	
//  this is for batch send 
	public IContent format(Object entity,ContentTemplate contentTemplate);
}
