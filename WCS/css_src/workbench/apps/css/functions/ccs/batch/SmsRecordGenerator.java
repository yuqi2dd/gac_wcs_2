package workbench.apps.css.functions.ccs.batch;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.apache.log4j.Logger;

import workbench.apps.css.InterfaceConstant;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.services.BeanLoader;
import workbench.utils.DateUtils;
/**
 * @author wang shuguan
 *生成短信记录文件
 */
public class SmsRecordGenerator implements CCSRecordGenerator{
	Logger logger = Logger.getLogger(this.getClass());
	private String PATH = InterfaceConstant.CCS_PATH;
	private String TYPE = "Sms_";
	private FileWriter fileWriter;
	private File initFile;
	private String dateStr;
	
	static SmsRecordGenerator _instance=new SmsRecordGenerator();
	public static SmsRecordGenerator getInstance() {
		if(BeanLoader.containsBean(SmsRecordGenerator.class))
    		return (SmsRecordGenerator)BeanLoader.getBean(SmsRecordGenerator.class);
    	else {
    		return _instance;
    	}
	}

	public void generateStsFile() throws IOException {
		File stsFile = new File(PATH + PRIFIX + TYPE + dateStr + ".STS");
		try {
			stsFile.createNewFile();
		} catch (Exception e) {
			throw new RuntimeException(stsFile + "创建状态文件失败",e);
		}
	}

	public void initFile() throws IOException {
		try {
			this.initFile = new File(PATH + PRIFIX + TYPE + dateStr + ".DAT");
			initFile.createNewFile();
		} catch (Exception e) {
			throw new RuntimeException(initFile + "初始化短信记录文件失败",e);
		}
		this.fileWriter = new FileWriter(this.initFile);		
	}
    //sql
	/*
	 select r.seq, r.send_time, r.user_id, u.user_name_cn, r.send_type, r.bp_fullname, r.sms_phone, t.content_document, c.contract_no
     from cm_case_sum c, cm_channel_record r, sm_user u, tm_content t, tm_content_entity e, cm_action a
     where to_char(a.create_datetime) = '2011-02-02 00:00:00' and a.action_id = r.action_id and r.channel_type = 1 and c.case_id = r.case_id and r.user_id = u.user_id and r.action_id = e.entity_id and e.content_id = t.content_id
	 */
	public int writeFile(List list) throws IOException {
		int count = 0;
		int errorCount = 0;
		String createDate = DateUtils.getBusinessDate("yyyy-MM-dd", "0001");
		SQL sql = 
		SQL.begin()
		.sql("select r.seq, to_char(r.send_time, 'yyyy-MM-dd HH:mm:ss'), r.user_id, u.user_name_cn, r.send_type, r.bp_fullname, r.sms_phone, t.content_document, c.contract_no ")
//		.sql("from cm_case_sum c, cm_channel_record r, sm_user u, tm_content t, tm_content_entity e, cm_action a ")
		.sql("from cm_case_sum c, tm_content t, tm_content_entity e, cm_action a, cm_channel_record r left join sm_user u on u.user_id=r.user_id ")
		.sql("where to_char(a.create_datetime, 'yyyy-MM-dd') = ? ", createDate)
//		.sql("and a.action_id = r.action_id and r.channel_type = 1 and c.case_id = r.case_id and r.user_id = u.user_id and r.action_id = e.entity_id and e.content_id = t.content_id")
		.sql("and a.action_id = r.action_id and r.channel_type = 1 and c.case_id = r.case_id and r.action_id = e.entity_id and e.content_id = t.content_id")
		.end();
		List smsList = JdbcTemplateEx.getInstance().find(sql);
		for (Iterator iterator = smsList.iterator(); iterator.hasNext();) {
			Map map = (Map) iterator.next();
			String str = "";
			try {
				for (Iterator iterator2 = map.keySet().iterator(); iterator2.hasNext();) {
					String key = (String) iterator2.next();
					String value = map.get(key) == null ? "" : map.get(key).toString();
					str += value + (iterator2.hasNext() ? "∥" : "");
				}
				str += "\n";
				fileWriter.write(str);
				fileWriter.flush();
				count++;

			} catch (Exception e) {
				errorCount++;
			}
		}
		fileWriter.close();
		generateStsFile();
		list.addAll(smsList);
		logger.info("written count: " + count);
		logger.error("短信记录失败条数: " + errorCount);
		return count;
	}

	public synchronized void generateFile(List list) throws Exception{
		try {
			this.dateStr = DateUtils.getBusinessDate("yyyyMMddHHmmss", "0001");
			initFile();
			writeFile(list);
		} catch (Exception e) {
			throw e;
		}finally{
			if (this.fileWriter != null) {
				this.fileWriter.close();
			}
		}
	}

}
