package workbench.apps.css.functions.ccs.batch;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.apache.log4j.Logger;
import org.apache.xmlbeans.impl.schema.StscChecker;

import workbench.apps.css.InterfaceConstant;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.services.BeanLoader;
import workbench.utils.DateUtils;
/**
 * @author wang shuguan
 *生成催收记录文件
 */
public class ColleRecordGenerator implements CCSRecordGenerator {
	Logger logger = Logger.getLogger(this.getClass());
	private String PATH = InterfaceConstant.CCS_PATH;
	private String TYPE = "Colle_";
	private FileWriter fileWriter;
	private File initFile;
	private String bizDate;
	
	static ColleRecordGenerator _instance=new ColleRecordGenerator();
	public static ColleRecordGenerator getInstance() {
		if(BeanLoader.containsBean(ColleRecordGenerator.class))
    		return (ColleRecordGenerator)BeanLoader.getBean(ColleRecordGenerator.class);
    	else {
    		return _instance;
    	}
	}
	
	public synchronized void generateFile(List list) throws Exception{
		try {
			this.bizDate =  DateUtils.getBusinessDate("yyyyMMddHHmmss", "0001");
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
	
	public void initFile(){
		try {
			this.initFile = new File(PATH + PRIFIX + TYPE + bizDate + ".DAT");
			this.initFile .createNewFile();
			this.fileWriter = new FileWriter(this.initFile);
		} catch (Exception e) {
			throw new RuntimeException(initFile + "初始化文件失败", e);
		}
		
	}

	public int writeFile(List list) throws IOException {
		int count = 0;
		// 从数据库查出催收记录
		/*
		 * select a.action_id, a.create_datetime, a.action_user, u.user_name_cn,
		 * p.phase, ca.contact_person, a.action_status_code, a.action_comment,
		 * c.contract_no from cm_case_sum c, cm_action a, sm_user u, sm_position
		 * p, cm_cust_action ca where to_char(a.create_datetime) = '2012/2/1
		 * 22:00:12' and c.case_id = a.case_id and p.position_id = a.position_id
		 * and ca.action_id = a.action_id
		 */

		 String createDate = DateUtils.getBusinessDate("yyyy-MM-dd", "0001");
		 SQL sql = SQL.begin().sql("select a.action_id, to_char(a.create_datetime, 'yyyy-MM-dd HH:mm:ss'),a.action_user, u.user_name_cn, p.phase, ca.contact_person,a.action_status_code||'||'||s.action_status_descp, a.action_comment, c.contract_no ")
		 .sql("from cm_case_sum c,cm_cust_action ca, cm_action a left join sm_user u on a.action_user = u.user_id left join sm_position p on p.position_id = a.position_id left join ct_action_status s on s.action_status_code = a.action_status_code ")
		 .sql("where to_char(a.create_datetime,'yyyy-MM-dd') = ? ", createDate)
		 .sql("and c.case_id = a.case_id and a.action_type_id = '00000001' and ca.action_id = a.action_id ")
		 .end();
		 List rList = JdbcTemplateEx.getInstance().find(sql);
		 for (Iterator iterator = rList.iterator(); iterator.hasNext();) {
			Map<?, ?> map = new HashMap();
			map = (Map) iterator.next();
			String str = "";
				for (Iterator iterator2 = map.entrySet().iterator(); iterator2
						.hasNext();) {
					Map.Entry<?, ?> entry = (Entry) iterator2.next();
					String value = entry.getValue() == null ? "" : entry
							.getValue().toString();
					str += value + (iterator2.hasNext() ? "∥" : "");
				}
				str += "\n";
				fileWriter.write(str);
				fileWriter.flush();
				count++;
		}
		fileWriter.close();
		generateStsFile();
		list.addAll(rList);
		return count;
	}

	public void generateStsFile(){
		File stsFile = new File(PATH + PRIFIX + TYPE + bizDate + ".STS");
		try {
			stsFile.createNewFile();
		} catch (Exception e) {
			throw new RuntimeException(stsFile + "生成状态文件失败", e);
		}

	}
}
