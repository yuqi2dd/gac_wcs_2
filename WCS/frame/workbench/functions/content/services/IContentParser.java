package workbench.functions.content.services;

import org.dom4j.Element;

import workbench.core.xml.dom4j.Dom4jUtils;

public  class IContentParser {

	public 	Element readDoc(String content)
	{
		Dom4jUtils  dom4j = new Dom4jUtils();
		Element root = dom4j.load(content);
		return root;
	}
	
	
	
	//public abstract SearchContent parseDoc(String content);
}
