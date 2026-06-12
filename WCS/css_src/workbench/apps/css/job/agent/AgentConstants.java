package workbench.apps.css.job.agent;

public interface AgentConstants {

	public String REGEX_IMP_ERROR = ".*错误.*";

	public Integer RUNNING = 1, SUCCESS = 0, FAILURE = -1;

	public String PATTERN_TIME = "yy-MM-dd-HH-mm-ss";

	public String PATTERN_TIME_DB = "yy-mm-dd-hh24-mi-ss";

	public String REGEX_TIME = "\\d\\d-\\d\\d-\\d\\d-\\d\\d-\\d\\d-\\d\\d .*";
	
	public String FILE_PATH_LOG = "E:/TMF数据备份/AgentProcess/AgentProcess.log";
	
	public String WORKER_SCRIPT = "cmd /c E:/TMF数据备份/AgentProcess/dbimport.bat";
	
}
