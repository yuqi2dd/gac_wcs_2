package workbench.functions.channel.services;

import java.util.List;

public interface IValidator {
    //determine whether this content can be send ,
	//if false,return null;
	//if true,return the reason why can not be sent
	public String  isSkip(IContent content);
	//public List deleteSkip(List caseIdList);
	
}
