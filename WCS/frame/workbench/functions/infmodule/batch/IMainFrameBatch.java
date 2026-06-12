package workbench.functions.infmodule.batch;

import java.sql.Timestamp;
import java.util.Date;
import java.util.List;
import java.util.Map;

public interface IMainFrameBatch {
//	/**
//	 * 上传批量修改委外标志文件
//	 * @return
//	 */
//public boolean AgentBatch(InterfaceFile file);
///**
// * 上传批量修改特殊催收标志文件
// * @return
// */
//public boolean SpecailCase(InterfaceFile file);
//
///**
// * 批量上传批量修改特殊催收标志文件
// * @return
// */
//public boolean SpecailCase(Date sendDate);
//
///**
// * 上传批量修改委外标志文件
// * @return
// */
//public boolean AgentBatch(Date sendDate);
public InterfaceFile generateInterfaceFile(String fileType,Timestamp sendDateTime,List content);
public boolean sendInterfaceFile(String fileType,Timestamp sendDateTime);
public InterfaceFile getTodaySendFile(String fileType,Date today);
public boolean transferInterFaceFile(InterfaceFile sendInterfaceFile);
}
