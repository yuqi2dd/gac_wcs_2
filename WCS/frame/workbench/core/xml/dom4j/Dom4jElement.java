package workbench.core.xml.dom4j;

import java.util.ArrayList;
import java.util.List;

import org.dom4j.Attribute;
import org.dom4j.Element;

import workbench.exceptions.Debug;

public class Dom4jElement{
	Element element;
	
	public Dom4jElement(Element element){
		Debug.check(element);
		this.element = element;
	}
	
	public Element getDom4jElement(){
		return element;
	}
	
	protected Dom4jElement wrapElement(Element elm){
		if(elm == null)
			return null;
		return new Dom4jElement(elm);
	}
	
	List wrapElements(List elms){
		if(elms == null)
			return null;
		List ret = new ArrayList(elms.size());
		int i,n=elms.size();
		for(i=0;i<n;i++){
			Element elm = (Element)elms.get(i);
			Dom4jElement node = wrapElement(elm);
			ret.add(node);
		}
		return ret;
	}
	
	public Object objectValue(){
		return element.getStringValue();
	}
	
	public List getChildren(){
		return wrapElements(element.elements());
	}
	
	public Dom4jElement existingChild(String name){
		return wrapElement(element.element(name));
	}
	
	public String getAttribute(String name){
		return element.attributeValue(name);
	}
	
	public void setAttribute(String name, Object value){
		element.addAttribute(name,value == null ? null : value.toString());
	}
	
	public void removeAttribute(String name){
		Attribute attr = element.attribute(name);
		if(attr != null)
			element.remove(attr);
	}
	
	public Dom4jElement cloneNode(){
		return new Dom4jElement(element.createCopy());
	}
	
	public boolean isRoot(){
		return element.isRootElement();
	}
	
	public List selectNodes(String xpath){
		return wrapElements(element.selectNodes(xpath));
	}
	
	public Dom4jElement selectSingleNode(String xpath){
		return wrapElement((Element)element.selectSingleNode(xpath));
	}
}
