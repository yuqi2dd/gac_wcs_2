/**
 * 
 */
package workbench.apps.cc.functions.job;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import workbench.functions.quartz.job.AbstractJob;

/**
 * Batch job to calc collected placement amount.
 * @author <a href="mailto:wangtao.pkuss@gmail.com">Wang Tao</a>
 * 2006-10-21
 */
public class CalcPlacementCLTDAmountJob extends AbstractJob {

	Log logger = LogFactory.getLog(this.getClass());

	public void run() {

		logger.debug("--=====CalcPlacementCLTDAmountJob begin=====----");
//		// get all non withdraw placement from db, upatetotalcollectedAmount
//		// directly.
//		List unclosedPlacementList = PlacementHandler.getInstance()
//				.findUnclosedPlacements();
//		for (Iterator it = unclosedPlacementList.iterator(); it.hasNext();) {
//			Placement placement = (Placement) it.next();
//			double amount = PlacementHandler.getInstance().calculateCLTDAmount(
//					placement);
//			placement.setTotalCollectedAmount(amount);
//			// placement.setModifyDatetime(new
//			// Timestamp(System-.currentTimeMillis()));
//			placement.setModifyDatetime(DateUtils
//					.getBusinessTimestamp(CCaseConstants.BUSINESS_TIME_ID));
//			if (logger.isDebugEnabled()) {
//				logger.debug("placement:" + placement.getTaskID());
//				logger.debug("collectedAmount:"
//						+ placement.getTotalCollectedAmount());
//				logger.debug("modified date:" + placement.getModifyDatetime());
//			}
//			EntityManager.getInstance().save(placement);
//		}
//		try {
//		} catch (Exception ex) {
//			MessageManager.getInstance().saveMessage(
//					"CalcPlacementCLTDAmountJob", ex);
//		}
		logger.debug("--=====CalcPlacementCLTDAmountJob end=====----");
	}

}
