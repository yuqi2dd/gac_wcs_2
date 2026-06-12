package workbench.functions.workflow;

import workbench.exceptions.global.exceptions.CommonException;

public class NoAuthException extends CommonException{

	public NoAuthException(String msg) {
		super(msg);
	}
}
