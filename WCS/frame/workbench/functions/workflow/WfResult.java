package workbench.functions.workflow;

import java.io.Serializable;

/**
 * @author Canonical <canonical.cqh@gmail.com>
 */
public class WfResult implements Serializable{

	private static final long serialVersionUID = -1169695025461961872L;

	String resultCode;
	String comment;
	
	public String getComment() {
		return comment;
	}
	public void setComment(String comment) {
		this.comment = comment;
	}
	public String getResultCode() {
		return resultCode;
	}
	public void setResultCode(String resultCode) {
		this.resultCode = resultCode;
	}
	
	
}
