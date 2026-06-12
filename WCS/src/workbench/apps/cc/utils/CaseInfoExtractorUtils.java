/**
 * Created on 2007-4-6
 * Copyright Atos Origin. All rights reserved.
 *
 */
package workbench.apps.cc.utils;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.apache.commons.io.FileUtils;

/**
 * DOCUMENT ME!
 * extract info from db sql with comment.
 * @author <a href="mailto:wangtao.pkuss@gmail.com">Wang Tao</a> 2007-4-6
 */
public abstract class CaseInfoExtractorUtils {
	
	public static final String LINE_PREFIX="COMMENT";
	public static final String ON_COLUMN = "ON COLUMN ";
	public static final String IS = " IS ";
	
	public static Map extractFieldName(String fileName,String tableName,List aliasList) {
		Map fieldMap = new HashMap();
		try {
			List lines = FileUtils.readLines(new File(fileName), "GBK");
			for (Iterator iter = lines.iterator(); iter.hasNext();) {
				String line = (String) iter.next();
				if(line.trim().startsWith(LINE_PREFIX)) {
					if(getTableName(getTableColumn(line)).equals(tableName)) {
						for (Iterator iterator = aliasList.iterator(); iterator
								.hasNext();) {
							String alias = (String) iterator.next();
							if(getComment(line).indexOf(alias)>=0) {
								String fieldName =columnName2FieldName(getColumnName(getTableColumn(line)));
								fieldMap.put(fieldName, alias);
								break;
							}
						}
					}
				}
			}
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			throw new RuntimeException(e);
		}
		return fieldMap;
	}
	
	public static String getTableName(String tableColumn) {
		return tableColumn.substring(0,tableColumn.indexOf(".")>=0?tableColumn.indexOf("."):0);
	}
	
	public static String getColumnName(String tableColumn) {
		return tableColumn.substring(tableColumn.indexOf(".")+1);
	}
	
	public static String getTableColumn(String line) {
		int start =line.lastIndexOf(ON_COLUMN)+ON_COLUMN.length();
		int end = line.indexOf(IS);
		return line.substring(start, end);
	}
	
	public static String getComment(String line) {
		int start = line.indexOf(IS)+IS.length();
		return line.substring(start);
	}
	
	public static String columnName2FieldName(String columnName) {
		String [] separate=columnName.split("_"); 
		StringBuffer sb = new StringBuffer();
		for (int i = 0; i < separate.length; i++) {
			String letter = separate[i].toLowerCase();
			sb.append(letter.substring(0, 1).toUpperCase()).append(letter.substring(1)==null?"":letter.substring(1));
		}
		sb.replace(0, 1, sb.substring(0, 1).toLowerCase());
		return sb.toString();
		
	}
	
	

	
	
	
}
