package workbench.apps.cc.functions.hx.web;

import java.util.Hashtable;

import workbench.apps.cc.functions.bulk.ServiceOperationProcess;
import workbench.apps.cc.functions.fileUpload.FileUploadBean;
import workbench.core.services.BeanLoader;
import workbench.core.web.DaoWebAction;
import workbench.utils.DateUtils;

public class HxDataUploadWebAction extends DaoWebAction {

	public Object actUpload() {
		try {
			FileUploadBean theBean = new FileUploadBean();

			theBean.doUpload(getRequest());
			theBean.setUpLoadTime(DateUtils.getSysTimestamp());
			setTransientVar("theBean", theBean);
			//Import Hx Data Job
			executeImportHxDateJob();
		} catch (Exception ex) {
		}
		return this.success();
	}

	public void executeImportHxDateJob() {

		ServiceOperationProcess p = (ServiceOperationProcess) BeanLoader
				.getBean("HXExternalData");
		Hashtable hashtb = new Hashtable();
		p.execute(hashtb);

	}

}
