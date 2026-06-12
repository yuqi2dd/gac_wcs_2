package workbench.core.db.monitor;

import java.util.ArrayList;
import java.util.List;

/**
 * @author Canonical <canonical.cqh@gmail.com>
 * @since 2006-3-8
 */
public class MonitorLog {
	String latestSql;
	String createTimeStack;
	String latestStack;
	List sqlHistory = new ArrayList();
	
	public String toString(){
		return "<br/>latestSql="+latestSql+"\r\n<br/>createTimeStack="+createTimeStack+",\r\n<br/>latestStack="+latestStack
		   +",\r\n<br/>"+sqlHistory;
	}
}
