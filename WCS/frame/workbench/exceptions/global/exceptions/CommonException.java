package workbench.exceptions.global.exceptions;

import java.util.ArrayList;
import java.util.List;

public class CommonException extends RuntimeException{
    static final long serialVersionUID = 1034897190745766933L;
	
	List params;
	
	public CommonException(String msg, Throwable source){
		super(msg,source);
	}
	
	public CommonException(String msg){
		super(msg);
	}
	
	public List getParams(){
		return params;
	}
	
	public Object[] getParamsArray(){
		if(params == null)
			return new Object[0];
		return params.toArray();
	}
	
	public CommonException cause(Throwable t){
		initCause(t);
		return this;
	}
	
	public CommonException param(Object param){
		if(params == null)
			params = new ArrayList(5);
		params.add(param);
		return this;
	}
	
	public CommonException param(double d){
		return param(new Double(d));
	}
	
	public CommonException param(int d){
		return param(new Integer(d));
	}
	
	public String getErrorCode(){
		return super.getMessage();
	}
	
	public String getMessage(){
		return super.getMessage() + "|"+params;
	}
}