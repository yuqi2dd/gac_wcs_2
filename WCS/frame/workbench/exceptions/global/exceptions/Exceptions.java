package workbench.exceptions.global.exceptions;

public class Exceptions {
	public static CommonException code(String errorCode){
		return new CommonException(errorCode);
	}
	
	public static RuntimeException source(Throwable e){
		if(e instanceof RuntimeException)
			return (RuntimeException)e;
		return new CommonException("global.err_fail",e);
	}
	
	public static CommonException notAllowed(){
		return code("global.err_not_allowed");
	}
}