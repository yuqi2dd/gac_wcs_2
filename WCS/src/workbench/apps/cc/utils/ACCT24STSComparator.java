/**
 * Created on 2007-4-6
 * Copyright Atos Origin. All rights reserved.
 *
 */
package workbench.apps.cc.utils;

import java.util.Comparator;

/**
 * A comparator for account.acct24sts. 
 * 
 * @author <a href="mailto:wangtao.pkuss@gmail.com">Wang Tao</a> 2007-4-6
 */
public class ACCT24STSComparator implements Comparator {

	/** 
	 * @see java.util.Comparator#compare(java.lang.Object, java.lang.Object)
	 */
	public int compare(Object o1, Object o2) {
		String str1=(String) o1;
		String str2=(String) o2;
		return compare(str1, str2);
	}
	
	public static int compare(String str1,String str2) {
		int o1value = translate(str1);
		int o2value = translate(str2);
		return (o1value<o2value ? -1 : (o1value==o2value ? 0 : 1));
	}
	
	public static int translate(String str) {
		if(str.equals("Z")) {
			return -3;
		}else if (str.equals("C")) {
			return -1;
		}else if (str.equals("F")) {
			return -2;
		}else if (str.equals("")) {//TODO confirm
			return -3;
		}else if(str.compareTo("0")>=0&&str.compareTo("9")<=0){
			return Integer.parseInt(str);
		}else {
			return 0;
		}
	}

}
