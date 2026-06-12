package workbench.functions.channel.services;

public class SMSValidator implements IValidator{
	public String  isSkip(IContent content){
		SMSContent lc=(SMSContent)content;
		StringBuffer result=new StringBuffer();
		boolean isOk=true;
		result.append(lc.getCaseID());
		result.append(",");
		result.append(lc.getContentTemplateId());
		if(lc.getMobilephone()==null){
			isOk=false;
			result.append(",");
			result.append("{Mobilephone:null}");
			
		}
		if(lc.getSmsContent()==null){
			isOk=false;
			result.append(",");
			result.append("{SMS content:null}");
		}
		
		if(isOk)
			return null;
		return result.toString();
	}
}
