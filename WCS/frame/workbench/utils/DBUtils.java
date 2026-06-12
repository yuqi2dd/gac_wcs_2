package workbench.utils;

import java.math.BigDecimal;

/**
 * Document ME!!!
 * @author WangTao wangtao.com@gmail.com
 * @date 2011-12-22
 */
public abstract class DBUtils {

	 /**
	  * for oracle and db2  field type for integer handling.
	 * @param obj
	 * @return
	 */
	public static Integer toInteger(Object obj){
	    	if(obj instanceof BigDecimal){
	    		return new Integer(((BigDecimal)obj).intValue());
	    	}else if(obj instanceof Integer){
	    		return (Integer)obj;
	    	}
	    	return null;
	    }
}
