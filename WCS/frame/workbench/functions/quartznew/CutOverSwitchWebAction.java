package workbench.functions.quartznew;

import java.util.Date;
import java.util.List;

import net.atos.wcs.batch.GacBatchHandler;


import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.web.DaoWebAction;
import workbench.entities.generated.CutOver;

/*
 * @author Chenzhaoan
 */

public class CutOverSwitchWebAction extends DaoWebAction {
	public Object actCutOverSwitch() {
		CutOver cutOver = GacBatchHandler.getWcsCutOver();
		setTransientVar("cutOver", cutOver);
		return success();
	}

	public Object actCutOverUpdate() {
		Date   nextDate=request("nextDate").dateValue();
		CutOver cutOver = GacBatchHandler.getWcsCutOver();
		cutOver.setNextDate(nextDate);
		HibernateTemplateEx.getInstance().save(cutOver);
		HibernateTemplateEx.getInstance().flush();
		HibernateTemplateEx.getInstance().clear();
		cutOver = GacBatchHandler.getWcsCutOver();
		setTransientVar("cutOver", cutOver);
		return success();
	}
}
