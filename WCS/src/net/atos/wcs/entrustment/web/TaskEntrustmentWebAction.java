package net.atos.wcs.entrustment.web;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.hibernate.criterion.DetachedCriteria;
import org.hibernate.criterion.Restrictions;

import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.collectioncode.CollectionCode;
import net.atos.wcs.entity.collectioncode.CustCollection;
import net.atos.wcs.entity.collectioncode.SysCollection;
import net.atos.wcs.entity.entrustment.CaseEntrustment;
import net.atos.wcs.entity.task.RuTask;
import net.atos.wcs.entity.task.TaskCategory;
import net.atos.wcs.entrustment.service.EntrustmentService;
import net.atos.wcs.task.helper.TaskQueryHandler;

import workbench.apps.css.entities.generated.CityRegion;
import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.i18n.WebContextLocaleUtils;
import workbench.core.model.ds.EnumLoader;
import workbench.core.web.DaoWebAction;
import workbench.core.web.RequestVariant;
import workbench.entities.generated.Position;
import workbench.entities.generated.User;
import workbench.entities.generated.UserPosition;
import workbench.functions.quartznew.SchedulerService;

public class TaskEntrustmentWebAction extends DaoWebAction{
	
	private List<Position> listPosition;
	private List alllist;
	public static Map  entrustmentListMap=new HashMap();
	
	private EntrustmentService entrustmentService;
	
	public EntrustmentService getEntrustmentService() {
		return entrustmentService;
	}

	public void setEntrustmentService(EntrustmentService entrustmentService) {
		this.entrustmentService = entrustmentService;
	}

	//代管处理人员查询任务处理列表
	public Object actQueryTaskList(){		
		String taskCategoryId = this.request("taskCategoryId").stringValue();
		String isentrustment = this.request("isentrustment").stringValue();
		String regionCode = this.request("regionCode").stringValue();
		String paymentStatus = this.request("paymentStatus").stringValue();
		String etStatus = this.request("etStatus").stringValue();
		String balloonResCode = this.request("balloonResCode").stringValue();
		String ptpBroken = this.request("ptpBroken").stringValue();
		
		String []phoneNbr = this.request("phoneNbr").stringArrayValue();
		String []vehicleRegistrationNbr = this.request("vehicleRegistrationNbr").stringArrayValue();
		String []businessPartnerId = this.request("businessPartnerId").stringArrayValue();
		String []businessPartnerNme = this.request("businessPartnerNme").stringArrayValue();
		String []contractNo = this.request("contractNo").stringArrayValue();
		String []dueDate = this.request("dueDate").stringArrayValue();
		String []dueDate2 = this.request("dueDate2").stringArrayValue();
		String []rentalTerms = this.request("rentalTerms").stringArrayValue();
		String []rentalUnPaid = this.request("rentalUnPaid").stringArrayValue();
		String []od1DueDays = this.request("od1DueDays").stringArrayValue();
		String []stateNme = this.request("stateNme").stringArrayValue();
		String []mandataryUser = this.request("mandataryUser").stringArrayValue();
		
		SQL sqlData = entrustmentService.getUserTaskSQL(taskCategoryId,isentrustment,regionCode,phoneNbr,businessPartnerNme,businessPartnerId,contractNo,dueDate,dueDate2,rentalTerms,od1DueDays,stateNme,etStatus,balloonResCode,ptpBroken,rentalUnPaid,paymentStatus,vehicleRegistrationNbr,mandataryUser);
		this.makePager_SQL(sqlData);
		
		this.loadDsMeta();
		return finish();
	}
	
	private void listNode(Position root)
	{
		List<Position> children = GetChild(root);
		if(!children.isEmpty()){
			for(Position position:children){
				alllist.add(position.getPositionId());
				listNode(position);
			}
		}
	}
	
	private List<Position> GetChild(Position node)
	{
		List<Position> dp = new ArrayList<Position>();
		if(listPosition!=null){
			for (int i = 0; i < listPosition.size(); i++) {
				if(listPosition.get(i).getParentPosition().getPositionId()==node.getPositionId()){
					dp.add(listPosition.get(i));
				}
			}
		}
		return dp;
	}
	
	//查询前方法进入
	public Object actPreQuery(){
		String hql ="from Position p where p.parentPosition.positionId != p.positionId";
		listPosition = HibernateTemplateEx.getInstance().find(hql);
		Position position =(Position)HibernateTemplateEx.getInstance().get(Position.class, this.getPositionId());
		alllist = new ArrayList();
		listNode(position);
		alllist.add(position.getPositionId());
		if(alllist!=null && alllist.size()>0){
			SQL sql = SQL.begin().sql("SELECT {ty.*} from TH_TASK_CATEGORY ty where ty.CASE_TYPE_ID='PHONE_COLL' and ty.TASK_CATEGORY_ID in (SELECT TASK_CATEGORY_ID from TH_TASK_CATEGORY_POSITION where TH_TASK_CATEGORY_POSITION.POSITION_ID in (:param))").end();
			sql.setParams(alllist);
			Map map = new HashMap();
			map.put("ty", TaskCategory.class);
			List listcategory = HibernateTemplateEx.getInstance().findBySqlIn(sql, map);
			this.setTransientVar("listcategory", listcategory);
		}
		DetachedCriteria dcRegion= DetachedCriteria.forClass(CityRegion.class);
		List listRegion = HibernateTemplateEx.getInstance().findByCriteria(dcRegion);
		this.setTransientVar("listRegion", listRegion);
		return finish();
	}
	
	//查询案件代管处理案件
	public Object actUserEntrustment(){
		SQL sqlData = entrustmentService.getUsereNntrustemntSQL(getUserId(),getPositionId());
		SQL rownumEntrustSQL =entrustmentService.getRownumSQL(getUserId(),getPositionId());//查询出任务列表以及排列出的序号的SQL，用于之后的任务跳转
		//将查询来的任务列表按序号排列起来
		List rownumEntrustList=JdbcTemplateEx.getInstance().find(rownumEntrustSQL);
		this.makePager_SQL(sqlData);
		this.loadDsMeta();
		if(entrustmentListMap.containsKey(this.getUserId())){//如果缓存里有当前用户的记录，则删除该用户的任务列表存储记录
			entrustmentListMap.remove(this.getUserId());
		}
		entrustmentListMap.put(this.getUserId(),rownumEntrustList);
		return finish();
	}
	
	//准备代管前方法
	public Object actPreEntrustment(){
		SqlBuilder sb = SQL.begin();
		sb.sql("SELECT sp.POSITION_ID,sp.POSITION_NAME FROM TH_TASK_CATEGORY tc LEFT JOIN TH_TASK_CATEGORY_POSITION tp ON tc.TASK_CATEGORY_ID = TP.TASK_CATEGORY_ID LEFT JOIN SM_POSITION sp ON tp.POSITION_ID = sp.POSITION_ID WHERE CASE_TYPE_ID='PHONE_COLL' GROUP BY sp.POSITION_ID,SP.POSITION_NAME ORDER BY SP.POSITION_ID");
		List positionList = JdbcTemplateEx.getInstance().find(sb.end());
		/*String users = request("users").stringValue();
		String []user = users.split(",");
		String newusers = "";
		for (int i = 0; i < user.length; i++) {
			newusers += "'"+user[i]+"',";
		}
		newusers = newusers.substring(0,newusers.length()-1);
		List userlist = entrustmentService.findUserList(newusers);
		this.setTransientVar("userlist", userlist);
		*/
		this.setTransientVar("positionList", positionList);
		return finish();
	}
	
	//案件代管保存方法
	public Object actEntrustmentSave(){
		String taskids = request("taskid").stringValue();
		String task[] = taskids.split(",");
		String userid[] = request("userid").stringArrayValue();
		int days = request("days").intValue();
		String remark = request("remark").stringValue();
		String users = request("users").stringValue();
		String positionId = request("postion").stringValue();
		String []user = users.split(",");
		String newusers = "";
		for (int i = 0; i < user.length; i++) {
			newusers += "'"+user[i]+"',";
		}
		newusers = newusers.substring(0,newusers.length()-1);
		if(userid!=null&&userid.length>0){
			if(task!=null && task.length>0){
				Date bizDate = SchedulerService.getBizDate("0001");
				Timestamp begintimes = new Timestamp(bizDate.getTime());
				Timestamp endtimes = new Timestamp(bizDate.getTime()+(1000*60*60*24*days));
				String hql = "from CollectionCode cc where cc.collectionCodeName='BENT'";
				List<CollectionCode> list = HibernateTemplateEx.getInstance().find(hql);
				CollectionCode cc = null;
				if(list!=null && list.size()>0){
					cc = list.get(0);
				}
				entrustmentService.saveEntrustmentTask(task,userid,days,remark,begintimes,endtimes,getUserId(),getPositionId(),cc,newusers,positionId);
			}
		}
		this.setTransientVar("type", "EntrustmentSave");
		return finish();
	}
	
	//取消代管
	public Object actEntrustmentCancel(){
		String taskids = request("taskid").stringValue();
		String task[] = taskids.split(",");
		if(task!=null && task.length>0){
			for (int i = 0; i < task.length; i++) {
				String taskid = task[i];
				RuTask rtask = (RuTask)HibernateTemplateEx.getInstance().get(RuTask.class, taskid);
				if(rtask!=null && "Y".equals(rtask.getIsentrustment())){
					rtask.setIsentrustment("N");
					CaseEntrustment cet = entrustmentService.findEntrustmentObj(taskid);
					if(cet!=null){
						cet.setValid("N");
						Timestamp begintimes = new Timestamp(System.currentTimeMillis());
						cet.setArtcancelDate(begintimes);
						entrustmentService.updateEntrustmentTask(cet, rtask);
					}
				}
			}
		}
		return finish();
	}
}
