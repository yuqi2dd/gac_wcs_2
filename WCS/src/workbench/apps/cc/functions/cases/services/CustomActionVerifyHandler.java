package workbench.apps.cc.functions.cases.services;

import java.sql.Timestamp;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import workbench.apps.cc.entity.constants.CCaseConstants;
import workbench.core.ext.hibernate.EntityDao;
import workbench.core.services.BeanLoader;
import workbench.utils.DateUtils;

/**
 * Custome Action verifycation 's DAO class,Support customActionVerifyJob.class,
 *  
 * @author <a href="mailto:wangtao.pkuss@gmail.com">Wang Tao</a>
 * 2006-8-28
 */
	@Deprecated
public class CustomActionVerifyHandler extends EntityDao {
	
/**
	 * 
	 */
	private static final long serialVersionUID = 5762929340327121668L;

	//	private static CustomActionVerifyHandler instance=null;
    public static CustomActionVerifyHandler getInstance(){
    	if(BeanLoader.containsBean(CustomActionVerifyHandler.class))
    		return (CustomActionVerifyHandler)BeanLoader.getBean(CustomActionVerifyHandler.class);
    	else
    		return new CustomActionVerifyHandler();
    }
	public static final String TASK_COUNT = "TASKCOUNT";

	public static final String CASH_AMOUNT = "CASHAMOUNT";

	Log logger = LogFactory.getLog(this.getClass());

	/**
	 * DOCUMENT ME!
	 * adjust createTime to the start of the day, for no need to be precise to hour.
	 * This depends on precision rate of trans_date, if date just contains days info , 
	 * of course no need to be precese to hour. but if not, should follow requirements.
	 * @param createTime
	 * @param commitDate
	 * @param caseID
	 * @return
	 */
	
	public double getTransInAmount(Timestamp createTime, Timestamp commitDate,
			String caseID) {
//		Debug.check(createTime);
//		Debug.check(commitDate);
//		Debug.check(caseID);
//		logger.debug(createTime);
//		logger.debug(commitDate);
//		logger.debug(caseID);
////		createTime.
//		createTime.setHours(0);
//		createTime.setMinutes(0);
//		createTime.setSeconds(0);
//		createTime.setNanos(0);
//
//		SqlBuilder sqlBuilder = SQL.begin();
//	
//		SQL sql = sqlBuilder
//				.sql(
//						"select sum(trans_amount) as amount from cm_collection_case_a_trans where host_trans_type =?",
//						CCaseConstants.TRANS_TYPE).sql(
//						" and trans_date between ?", createTime).sql(" and ?",
//						commitDate).sql(" and case_id =?", caseID).end();
//		Map map = getJdbcTemplate().queryForMap(sql.getText(),
//				sql.getParamsArray());
//		logger.debug((Number) (map.get("AMOUNT")));
//		if (map.get("AMOUNT") != null) {
//			double amount = ((Number) (map.get("AMOUNT"))).floatValue();
//			return amount;
//		}
		return 0d;
	}

	public Timestamp getSysTimestamp() {
		return DateUtils.getBusinessTimestamp(CCaseConstants.BUSINESS_TIME_ID);
	}
}
