package workbench.core.xml.jdom;

import java.io.File;

import org.jdom.Element;
import org.jdom.input.SAXBuilder;

import workbench.exceptions.global.exceptions.Exceptions;

public class JDOMUtils {
	public static Element load(File file){
		SAXBuilder builder = new SAXBuilder();
		try{
			return builder.build(file).getRootElement();		
		}catch(Exception e){
			throw Exceptions.source(e);
		}
	}
}
