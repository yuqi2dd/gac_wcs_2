package workbench.core.ext.ognl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public class OgnlUtils {
	public static List evaluateList(List exprs, Map context){
		if(exprs == null)
			return null;
		List ret = new ArrayList(exprs.size());
		int i,n=exprs.size();
		for(i=0;i<n;i++){
			String expr = (String)exprs.get(i);
			Object o = new OgnlExpression(expr).evaluate(context);
			ret.add(o);
		}
		return ret;
	}
	
	public static Map evaluateMapValues(Map exprs, Map context){
		if(exprs == null)
			return null;
		Map ret = new HashMap(exprs.size());
		Iterator it = ret.entrySet().iterator();
		while(it.hasNext()){
			Map.Entry entry = (Map.Entry)it.next();
			String name = (String)entry.getKey();
			Object o = new OgnlExpression((String)entry.getValue()).evaluate(context);
			ret.put(name,o);
		}
		return ret;
	}
}
