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
 *生成信函记录文件
 */
public class MailRecordGenerator implements CCSRecordGenerator{
	Logger logger = Logger.getLogger(this.getClass());
	private String PATH = InterfaceConstant.CCS_PATH;
	private String TYPE = "Mail_";
	private FileWriter fileWriter;
	private File initFile;
	private String dateStr;
    
	static MailRecordGenerator _instance=new MailRecordGenerator();
	public static MailRecordGenerator getInstance() {
		if(BeanLoader.containsBean(MailRecordGenerator.class))
    		return (MailRecordGenerator)BeanLoader.getBean(MailRecordGenerator.class);
    	else {
    		return _instance;
    	}
	}
	public void generateStsFile() throws IOException {
		File stsFile = new File(PATH + PRIFIX + TYPE + dateStr + ".STS");
		try {
			stsFile.createNewFile();
		} catch (Exception e) {
			throw new RuntimeException(stsFile + "生成状态文件失败",e);
		}
	}

	public void initFile() throws IOException {
		try {
			initFile = new File(PATH + PRIFIX + TYPE + dateStr + ".DAT");
			initFile.createNewFile();
		} catch (Exception e) {
			throw new RuntimeException(initFile + "初始化文件失败",e);
		}
		this.fileWriter = new FileWriter(this.initFile);
	}

	//sql
	/*
	 select r.seq, r.send_time, r.user_id, u.user_name_cn, r.send_type, r.bp_fullname, r.letter_addr, r.template_id, r.template_name,c.contarct_no, l.postal_code, l.country, l.province, l.city, l.address, l.receiver_name, l.receiver_title, l.borrower_name, l.borrower_title, l.od_due_date, l.total_od_amt, l.last_deduct_day, l.dateline, l.create_date
     from cm_case_sum c, cm_channel_record r, sm_user u, cm_action a, cm_letter_content l
     where c.case_id = r.case_id and to_char(a.create_datetime) = '2011-02-02 00:00:00' and a.action_id = r.action_id and r.channel_type = 3 and r.user_id = u.user_id and r.action_id = l.action_id
	 */
	public int writeFile(List list) throws IOException {
		int count = 0;
		int errorCount = 0;
		String createDate = DateUtils.getBusinessDate("yyyy-MM-dd", "0001");
/**
 *数据库中没有信件方式字段，默认"PAPER"
 * cm_letter_content中的字段需要在一个分隔符内填写，并且用"||"分隔
 */
/*
 *SQL sql = SQL.begin().sql("select case_id, input_date, output_date, contract_id, city_nme, update_flag from cm_case_sum where rownum < 100").end(); 
 */
		SQL sql = SQL.begin().sql("select r.seq, to_char(r.send_time, 'yyyy-MM-dd HH:mm:ss'), r.user_id, u.user_name_cn, r.send_type, 'PAPER', r.bp_fullname, r.letter_addr, r.template_id, r.template_name, l.postal_code||'||'||l.country||'||'||l.province||'||'||l.city||'||'||l.address||'||'||l.receiver_name||'||'||l.receiver_title||'||'||l.borrower_name||'||'||l.borrower_title||'||'||to_char(l.od_due_date,'yyyy-MM-dd')||'||'||l.total_od_amt||'||'||to_char(l.last_deduct_day,'yyyy-MM-dd')||'||'||to_char(l.dateline,'yyyy-MM-dd')||'||'||to_char(l.create_date,'yyyy-MM-dd'), c.contract_no ")
		.sql("from cm_case_sum c, cm_action a, cm_letter_content l, cm_channel_record r left join sm_user u on r.user_id=u.user_id ")
		.sql("where c.case_id = r.case_id and to_char(a.create_datetime, 'yyyy-MM-dd') = ? ", createDate)
		.sql("and a.action_id = r.action_id and r.channel_type = 3 and r.action_id = l.action_id")
		.end();
		List mailList = JdbcTemplateEx.getInstance().find(sql);
		for (Iterator iterator = mailList.iterator(); iterator.hasNext();) {
			Map map = (Map) iterator.next();
			String str = "";
			try {
				for (Iterator iterator2 = map.keySet().iterator(); iterator2.hasNext();) {
					String key = (String) iterator2.next();
					String value = map.get(key) == null ? "" : map.get(key)
							.toString();
					str += value + (iterator2.hasNext() ? "∥" : "");

				}
				str = str + "\n";
				fileWriter.write(str);
				fileWriter.flush();
				count++;
				
			} catch (Exception e) {
				errorCount++;
			}
		}
		fileWriter.close();
		generateStsFile();
		list.addAll(mailList);
		logger.error("error count: " + errorCount);
		return count;
	}
	public synchronized void generateFile(List list) throws Exception {
		try {
			this.dateStr =  DateUtils.getBusinessDate("yyyyMMddHHmmss", "0001");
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
