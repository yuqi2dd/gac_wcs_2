package workbench.apps.cc.functions.data;


/*
 * @author KevinWong
 */

public class FatalException extends RuntimeException {

	public FatalException() {
		super();
	}

	public FatalException(String message) {
		super(message);
	}

	public FatalException(Throwable cause) {
		super(cause);
	}

	public FatalException(String message, Throwable cause) {
		super(message, cause);
	}

}


