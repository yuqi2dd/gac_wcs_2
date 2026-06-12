package workbench.core.ext.ognl;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import ognl.Ognl;
import workbench.exceptions.Debug;
import workbench.exceptions.global.exceptions.Exceptions;

public class OgnlExpression {
	Object expr;
	
	public OgnlExpression(String exprText){
		expr = parseExpression(exprText);
	}
	
	public static Object parseExpression(String expr){
		try{
			return Ognl.parseExpression(expr);
		}catch(Exception e){
			throw Exceptions.source(e);
		}
	}
	
	public Object evaluate(Map context){
		try{
			return Ognl.getValue(expr,Collections.EMPTY_MAP,(Object)context);
		}catch(Exception e){
			throw Exceptions.source(e);
		}
	}
	
	public static void toBeDel(String[] args){
		Map vars = new HashMap();
		vars.put("a", new String("cb"));
		
		OgnlExpression expr = new OgnlExpression("a.length()");
		Object o = expr.evaluate(vars);
		Debug.check(o.toString().equals("2"));
		
		expr = new OgnlExpression("a.substring(1)");
		o = expr.evaluate(vars);
		Debug.check(o.toString().equals("b"));
	}
}
