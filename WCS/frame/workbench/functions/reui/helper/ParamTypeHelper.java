package workbench.functions.reui.helper;

import workbench.functions.reui.BaseParamType;


public class ParamTypeHelper {
	
	public static BaseParamType getNumber() throws InstantiationException, IllegalAccessException{
		return new BaseParamType("Number", BaseParamType.OPERTORS_NUMBER);
	}
	public static BaseParamType getString() throws InstantiationException, IllegalAccessException{
		return new BaseParamType("String", BaseParamType.OPERTORS_STRING);
	}
	public static BaseParamType getDate() throws InstantiationException, IllegalAccessException{
		return new BaseParamType("Date", BaseParamType.OPERTORS_DATE);
	}
	public static BaseParamType getBoolean() throws InstantiationException, IllegalAccessException{
		return new BaseParamType("Boolean", BaseParamType.OPERTORS_BOOLEAN);
	}
	public static BaseParamType getENum() throws InstantiationException, IllegalAccessException{
		return new BaseParamType("ENum", BaseParamType.OPERTORS_ENUM);
	}
}
