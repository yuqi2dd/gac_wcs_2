package workbench.apps.css.job;

import java.util.ArrayList;
import java.util.List;

import org.quartz.JobExecutionContext;

import workbench.apps.css.functions.ccs.batch.MailRecordGenerator;
import workbench.functions.quartznew.JobTask;

public class TMFMailRecordGen extends JobTask {

	@Override
	public void rollBack(JobExecutionContext context) throws Exception {
		// TODO Auto-generated method stub

	}

	@Override
	public void run(JobExecutionContext context) {
		addMessage("开始生成信函记录...");
		List list = new ArrayList();
		try {
			MailRecordGenerator.getInstance().generateFile(list);
			int count = list.size();
		} catch (Exception e) {
			e.printStackTrace();
			throw new RuntimeException("生成信函记录文件失败...",e);
		}
		try {
			CssJobService.getInstance().handleCcsFiles();
		} catch (Exception e) {
			addMessage("文件拷贝失败");
		}
		addMessage("成功处理记录数" + list.size());
	}

}