package workbench.functions.reui;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import workbench.functions.reui.operator.After;
import workbench.functions.reui.operator.Before;
import workbench.functions.reui.operator.Contain;
import workbench.functions.reui.operator.DateEqual;
import workbench.functions.reui.operator.DateNotEqual;
import workbench.functions.reui.operator.EndWith;
import workbench.functions.reui.operator.EnumIn;
import workbench.functions.reui.operator.EnumNotIn;
import workbench.functions.reui.operator.False;
import workbench.functions.reui.operator.LessThan;
import workbench.functions.reui.operator.LessThanOrEqual;
import workbench.functions.reui.operator.MoreThan;
import workbench.functions.reui.operator.MoreThanOrEqual;
import workbench.functions.reui.operator.NotContain;
import workbench.functions.reui.operator.NotEndWith;
import workbench.functions.reui.operator.NotStartWith;
import workbench.functions.reui.operator.NumberEqual;
import workbench.functions.reui.operator.NumberNotEqual;
import workbench.functions.reui.operator.Others;
import workbench.functions.reui.operator.StartWith;
import workbench.functions.reui.operator.StringEqual;
import workbench.functions.reui.operator.StringIn;
import workbench.functions.reui.operator.StringMatch;
import workbench.functions.reui.operator.StringNotEqual;
import workbench.functions.reui.operator.StringNotIn;
import workbench.functions.reui.operator.True;

public class BaseParamType implements Serializable{
	
	private static final long serialVersionUID = -5754658179380934162L;

	public static final HashMap operatorMap = new HashMap();
	
	public static final Class[] OPERTORS_NUMBER = {Others.class, NumberEqual.class, NumberNotEqual.class, LessThan.class, LessThanOrEqual.class, MoreThan.class, MoreThanOrEqual.class};
	public static final Class[] OPERTORS_STRING = {Others.class, StringEqual.class, StringNotEqual.class, Contain.class, NotContain.class, StartWith.class, NotStartWith.class, EndWith.class, NotEndWith.class, StringIn.class,StringNotIn.class,StringMatch.class};
	public static final Class[] OPERTORS_DATE = {Others.class, DateEqual.class, DateNotEqual.class, Before.class, After.class};
	public static final Class[] OPERTORS_BOOLEAN = {Others.class, True.class, False.class};
	public static final Class[] OPERTORS_ENUM = {Others.class, EnumIn.class, EnumNotIn.class};
	
	static{
		addToMap(operatorMap, OPERTORS_NUMBER);
		addToMap(operatorMap, OPERTORS_STRING);
		addToMap(operatorMap, OPERTORS_DATE);
		addToMap(operatorMap, OPERTORS_BOOLEAN);
		addToMap(operatorMap, OPERTORS_ENUM);
	}
	
	private String note;
	private Class[] operators;
	
	public BaseParamType(String note, Class[] operators) throws InstantiationException, IllegalAccessException{
		setNote(note);
		setOperators(operators);
	}
	
	public List getOperatorList() throws InstantiationException, IllegalAccessException {
		List operatorList = new ArrayList();
		BaseOperator operator = null;
		for (int i = 0; i < operators.length; i++) {
			operator = (BaseOperator) operators[i].newInstance();
			operatorList.add(operator);
		}
		return operatorList;
	}

	public String getNote() {
		return note;
	}
	public void setNote(String note) {
		this.note = note;
	}
	public Class[] getOperators() {
		return operators;
	}
	public void setOperators(Class[] operators) {
		this.operators = operators;
	}
	
	public static BaseOperator getOperator(String key) throws InstantiationException, IllegalAccessException{
		return (BaseOperator) ((Class) operatorMap.get(key)).newInstance();
	}
	
	private static void addToMap(HashMap map, Class[] array){
		for (int i = 0; i < array.length; i++) {
			String name = array[i].getName();
			map.put(name.substring(name.lastIndexOf(".") + 1, name.length()), array[i]);
		}
	}
}
