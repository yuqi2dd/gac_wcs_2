package workbench.functions.content.services;

import java.util.List;
import java.util.Map;

import workbench.entities.generated.MyCase;

public interface IContentHelper {

	//this method is to fill the template fields with customerName and cardType 
	public List templateReplace(List templatelist,MyCase ccCase,ContentManager csv);
	
	
	//this method is, at present ,  the common action for Letter, SMS and Mail action
	public Map getCCase(MyCase cCase);
	 
	public List templateReplace(List templateCaseIdlist,ContentManager csv);
	
}
