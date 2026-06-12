package workbench.apps.cc.functions.job;


public interface ISystemAction {
	
	public void init() throws Exception;

	public void doAction() throws Exception;

	public String SYS_ACT_UNLO = "UNLO";
	
	public String SYS_ACT_UNLO_DESC = "SYSTEM UNLO ACTION";
	
	public String SYS_ACT_BPR = "BPR";
	
	public String SYS_ACT_BPR_DESC = "SYSTEM BROKEN PROMISE";
	
	public String SYS_USER_NAME = "SYSTEM";
	
	public String SYS_ACT_SUPR = "SUPR";
	
	public String SYS_ACT_SUPR_DESC = "SYSTEM SUPR ACTION";

}
