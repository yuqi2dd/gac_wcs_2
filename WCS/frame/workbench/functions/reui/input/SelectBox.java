package workbench.functions.reui.input;

import java.util.Iterator;

import workbench.functions.reui.BaseFormElement;

public class SelectBox extends BaseFormElement{
	
	private static final long serialVersionUID = 5426836618717405998L;

	public String getHtmlForm() {
		StringBuffer text = new StringBuffer();
//		if(getLabel() != null) text.append(getLabel() + " ");
		text.append("<select name=\"" + getName() + "\" >");
//		text.append("\n");
		for (Iterator iter = getOptionList().iterator(); iter.hasNext();) {
			OptionItem optionItem = (OptionItem) iter.next();
			text.append("<option ");
			if(optionItem.isInvalidVal())
				text.append("style=\"color: #ff0000\" ");
//				text.append("style=\"background-color:#ff0000;color: #ff0000\" ");
			text.append(" value=\"" + optionItem.getKey() + "\" ");
			if(optionItem.isCheck())text.append("selected ");
			text.append(">");
			text.append(optionItem.getValue());
			text.append("</option>");
		}
		text.append("</select>");
		return text.toString();
	}
	
}
