package workbench.functions.reui.input;

import workbench.functions.reui.BaseFormElement;

public class CheckBox extends BaseFormElement{

	private static final long serialVersionUID = 2925928191558234808L;

	public String getHtmlForm() {
		StringBuffer text = new StringBuffer();
		text.append("<input ");
		text.append("name=\"" + getName() + "\" ");
		text.append("type=\"checkbox\" ");
		text.append("value=\"" + getValue() + "\" ");
		if(getChecked() != null) text.append("checked ");
		text.append(">");
		return text.toString();
	}
	
}
