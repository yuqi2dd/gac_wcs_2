package workbench.apps.css.job;

import java.util.ArrayList;
import java.util.List;

import org.quartz.JobExecutionContext;

import workbench.apps.css.functions.ccs.batch.ColleRecordGenerator;
import workbench.functions.quartznew.JobTask;

public class TMFColleRecordGen extends JobTask {

	@Override
	public void rollBack(JobExecutionContext context) throws Exception {
		// TODO Auto-generated method stub

	}

	@Override
	public void run(JobExecutionContext context) {
		addMessage("开始生成催收记录...");
		List list = new ArrayList();
		try {
			ColleRecordGenerator.getInstance().generateFile(list);
			int count = list.size();
		} catch (Exception e) {
			throw new RuntimeException("生成催收记录文件失败...",e);
		}
		addMessage("成功处理记录数" + list.size());
	}

}
