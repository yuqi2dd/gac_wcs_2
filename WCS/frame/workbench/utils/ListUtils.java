package workbench.utils;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @author Canonical <canonical.cqh@gmail.com>
 */
public class ListUtils {
	public static String strip(String s){
		if(s == null)
			return null;
		s = s.trim();
		if(s.length() <= 0)
			return null;
		return s;
	}
	public static String[] objectArrToStringArr(Object[] objs){
		if(objs==null)
			return null;
		String[] str=new String[objs.length];
		for(int i=0;i<objs.length;i++){
			Object obj=objs[i];
			if(obj!=null)
				str[i]=obj.toString();
			else
				str[i]="";
		}
		return str;
		
	}
	public static String[] MapToStringArr(Map map){
		if(map==null)
			return null;
		String[] str=new String[map.size()];
		Set keySet=map.keySet();
	    Iterator it=keySet.iterator();
	    int i=0;
	    while(it.hasNext()){
	    	String key=(String)it.next();
	    	Object obj=map.get(key);
	    	if(obj!=null)
	    	str[i++]=obj.toString();
	    	else
	    	str[i++]="";
	    }
		return str;
		
	}
	public static List getListFromArray(Object[] arr){
		if(arr!=null){
			List status = new ArrayList(arr.length);
			for(int i=0;i < arr.length;i++){
				status.add(arr[i]);
			}
			return status;
		}else{
			return null;
		}
	}
}
