package workbench.exceptions;

import workbench.exceptions.global.exceptions.CommonException;

/**
 * @author kevinwong
 *
 */
public class TaskLockedException extends CommonException {

	private static final long serialVersionUID = 7129832224250223143L;
	
	public TaskLockedException(String msg) {
		super(msg);
	}
}
