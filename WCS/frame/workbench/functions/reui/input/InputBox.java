package workbench.functions.reui.input;

import workbench.functions.reui.BaseFormElement;

public class InputBox extends BaseFormElement{
	
	private static final long serialVersionUID = -8836217774489788488L;

	public String getHtmlForm() {
		StringBuffer text = new StringBuffer();
//		if(getLabel() != null) text.append(getLabel() + " ");
		text.append("<input ");
		text.append("name=\"" + getName() + "\" ");
		text.append("type=\"text\" ");
		if(getValue() != null) text.append("value=\"" + getValue() + "\" ");
		if(getDataType() != null && getDataType().length() != 0)
			text.append("dataType=\"" + getDataType()+"\" ");
		text.append(">");
		return text.toString();
	}
	
}
