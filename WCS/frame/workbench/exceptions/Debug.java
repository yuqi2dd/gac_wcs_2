package workbench.exceptions;

import workbench.exceptions.global.exceptions.Exceptions;

public class Debug {
	static boolean debugOn = true;
	
	public static boolean isDebugOn(){
		return debugOn;
	}
	
	public static void turnOn(){
		debugOn = true;
	}
	
	public static void turnOff(){
		debugOn = false;
	}
	
	public static void check(Object o){
		check(o != null, "global.err_null_pointer");
	}
	
	public static void check(Object o, String msg){
		check(o != null,msg);
	}
	
	public static void check(boolean b){
		if(debugOn){
			if(!b)
				throw Exceptions.code("global.err_check_fail");
		}
	}
	
	public static void check(boolean b, String msg){
		if(debugOn){
			if(!b)
				throw Exceptions.code("global.err_check_fail").param(msg);
		}
	}
}