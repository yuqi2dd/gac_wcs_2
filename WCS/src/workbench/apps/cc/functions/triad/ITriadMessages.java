package workbench.apps.cc.functions.triad;

public interface ITriadMessages {

	public String MESSAGE_INITIAL_START = "初始化装载容器开始进行...";

	public String MESSAGE_INITIAL_FINISH = "初始化装载容器成功完成!";

	public String MESSAGE_VALIDATE_SFILE_START = "验证状态文件开始进行...";

	public String MESSAGE_VALIDATE_SFILE_FINISH = "验证状态文件成功完成!";

	public String MESSAGE_FTP_FILE_START = "采用FTP模式下载文件开始进行...";

	public String MESSAGE_FTP_FILE_FINISH = "采用FTP模式下载文件成功完成!";

	public String MESSAGE_VALIDATE_DFILE_START = "验证数据文件开始进行...";

	public String MESSAGE_VALIDATE_DFILE_FINISH = "验证数据文件成功完成!";

	public String MESSAGE_VALIDATE_RESULT = "需要发送策略/实际发送策略 ";

	public String MESSAGE_WORKER_START = "采用多线程加载开始进行...";

	public String MESSAGE_WORKER_FINISH = "采用多线程加载成功完成!";

	public String MESSAGE_DOWNLOAD_TOTAL = "需要处理数量 ";

	public String MESSAGE_DOWNLOAD_STATUS = "当前处理总数 ";

	public String MESSAGE_LOAD_RESULT_SUCCESS = "读取成功/解析成功/新入成功/更新成功 ";

	public String MESSAGE_LOAD_RESULT_FAILURE = "读取失败/解析失败/存储失败 ";

	public String MESSAGE_SYNCHRONIZE_START = "同步策略-客户-案件关系开始进行...";

	public String MESSAGE_SYNCHRONIZE_FINISH = "同步策略-客户-案件关系成功完成!";

	public String ERROR_VALIDATE_SFILE = "验证状态文件发生错误!";

	public String ERROR_VALIDATE_DFILE = "验证数据文件发生错误!";

	public String ERROR_FTP_FILE = "采用FTP模式下载文件发生错误!";

	public String ERROR_VALIDATE_COUNT = "验证策略数目发生错误!需要发送/实际发送:";

	public String ERROR_VALIDATE_INVALID = "验证策略条目发生错误!实际无效记录:";

	public String ERROR_SAVE_BATCH_ERROR = "批量存储策略记录失败,开始单笔记录存储...";

}
