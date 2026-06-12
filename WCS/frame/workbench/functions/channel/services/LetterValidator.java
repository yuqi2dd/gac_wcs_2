package workbench.functions.channel.services;

public class LetterValidator implements IValidator{
	public String  isSkip(IContent content){
		LetterContent lc=(LetterContent)content;
		StringBuffer result=new StringBuffer();
		boolean isOk=true;
		result.append(lc.getCaseID());
		result.append(",");
		result.append(lc.getContentTemplateId());
		
		
		if(lc.getLetterAddress()==null){
			isOk=false;
			result.append(",");
			result.append("{Letter Address:null}");
		}
		if(lc.getletterPost()==null){
			isOk=false;
			result.append(",");
			result.append("{Letter Post:null}");
		}
		if(lc.getLetterContent()==null){
			isOk=false;
			result.append(",");
			result.append("{Letter Content:null}");
		}
		if(isOk)
			return null;
		return result.toString();
	}
}
