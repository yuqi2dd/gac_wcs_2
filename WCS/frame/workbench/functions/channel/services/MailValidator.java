package workbench.functions.channel.services;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MailValidator implements IValidator{
	
    private String patternString = "^\\w+([-+.]\\w+)*@\\w+([-.]\\w+)*\\.\\w+([-.]\\w+)*";
	public String  isSkip(IContent content){
		MailContent lc=(MailContent)content;
		StringBuffer result=new StringBuffer();
		boolean isOk=true;
		result.append(lc.getCaseID());
		result.append(",");
		result.append(lc.getContentTemplateId());
		String addr=lc.getEMail_Address();
		
		if(addr==null){
			isOk=false;
			result.append(",");
			result.append("{Email Address:null}");
		}else if(addr.indexOf('@')==-1){
			isOk=false;
			result.append(",");
			result.append("{Email Address_is_not_valid}");
			return result.toString();
		}
		else if(!Pattern.matches(patternString,addr)){
			isOk=false;
			result.append(",");
			result.append("{Email Address_is_not_valid}");
			return result.toString();
		}
		if(lc.getEMail_Content()==null){
			isOk=false;
			result.append(",");
			result.append("{EMail_Content:null}");
		}
		
		if(isOk)
			return null;
		return result.toString();
	}
//	public static void toBeDel(String args[]){
//		MailValidator mv=new MailValidator();
//		String patternString = "^\\w+([-+.]\\w+)*@\\w+([-.]\\w+)*\\.\\w+([-.]\\w+)*";
//		Pattern pattern = Pattern.compile(patternString);
//        Matcher matcher;
//        String content="1@163.com";
//        String content2="1163.com";
//        String content3="1@163";
//        String content4="1  @@163com";
//        System.out.println(content+":"+pattern.matches(patternString,content));
//        System.out.println(content2+":"+pattern.matches(patternString,content2));
//        System.out.println(content3+":"+pattern.matches(patternString,content3));
//        System.out.println(content4+":"+pattern.matches(patternString,content4));
//       
//	}
}
