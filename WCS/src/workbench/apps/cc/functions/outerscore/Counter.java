package workbench.apps.cc.functions.outerscore;


public class Counter {
	private int total=0;
	private int success=0;
	private int error=0;
	public int getError() {
		return error;
	}
	public int getSuccess() {
		return success;
	}
	public int getTotal() {
		return total;
	}
	public void setError(int error) {
		this.error = error;
	}
	public void setSuccess(int success) {
		this.success = success;
	}
	public void setTotal(int total) {
		this.total = total;
	}
	
	public void add(Counter counter) {
		this.error+=counter.getError();
		this.total+=counter.getTotal();
		this.success+=counter.getSuccess();
	}
}