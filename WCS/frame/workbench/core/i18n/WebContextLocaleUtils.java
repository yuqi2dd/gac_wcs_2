package workbench.core.i18n;

import java.util.Locale;

import org.springframework.context.i18n.LocaleContextHolder;

public class WebContextLocaleUtils {
	public static Locale getWebContextLocale() {
		Locale locale=LocaleContextHolder.getLocale();
		if(locale==null) {
			locale=Locale.getDefault();
		}
		return locale;
	}
	
	/**
	 * Setting web context locale with session parameter language.
	 * @param language
	 * @return
	 */
	public static Locale setWebContextLocale(String language) {
		if(language==null)language="zh_CN";
		String[] temp=language.split("_");		
		Locale locale=new Locale(temp[0],temp[1].toUpperCase(),"");
		LocaleContextHolder.setLocale(locale);
		return locale;
	}
	
	public static String postFixLocale(String originString) {
		if(getWebContextLocale().equals(Locale.getDefault())) {
			return originString;
		}else {
			return originString+"_"+getWebContextLocale().getLanguage();
		}
	}
	
	
	
	

}
