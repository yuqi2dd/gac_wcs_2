package workbench.functions.message.web;

import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;

import net.atos.wcs.app.common.utils.PushMessageUtil;
import net.atos.wcs.proc.ProcConstraint;

import workbench.app.cc.entities.generated.NoticeReader;
import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.EntityPageViewer;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.java.util.GenericBean;
import workbench.core.model.ds.DataSourceMeta;
import workbench.core.model.ds.EnumLoader;
import workbench.core.model.view.Pager;
import workbench.core.services.EntityManager;
import workbench.core.web.DaoWebAction;
import workbench.entities.generated.Message;
import workbench.entities.generated.MessageReceiver;
import workbench.entities.generated.Notice;
import workbench.entities.generated.Role;
import workbench.exceptions.Debug;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.sys.SysParamHandler;
import workbench.functions.user.helper.PositionHelper;
import workbench.functions.user.services.PositionHandler;
import workbench.utils.DateUtils;

/**
 * @author Tao Rong
 * @author Xu Ning
 */

public class NoticeWebAction extends DaoWebAction
{
	// int availableDays = 3;
	/**
	 * the current user only can see notice list he/she released and the list
	 * sequece is desc by date.
	 */
	// wang hua 2012-3-5 公告不能删除
	public Object actRemove() {
		String noticeIdString = request("noticeId").stripedStringValue();

		//修复漏洞：只可以删除自己发出的公告	by wusj 2024-6
		SqlBuilder sql = SQL.begin().sql("SELECT count(*) FROM SM_NOTICE sn WHERE NOTICE_ID = ? AND CREATE_USER = ?",noticeIdString,this.getUserId());
		int count = JdbcTemplateEx.getInstance().findInt(sql.end());
		if(count == 0){
			try {
				this.getResponse().getWriter().print("<b><font color='#FF0000'>警告：禁止越权访问[公告]</font></b>");
				throw Exceptions.code("越权访问-[公告]！");
			} catch (IOException e) {
				e.printStackTrace();
				success();
			}
		}
	    //删除 notice reader
	    String hql = SQL.begin().sql("delete from SM_NOTICE_READER   where notice_id=?",Integer.parseInt(noticeIdString)).end().toString();
	    
	    JdbcTemplateEx.getInstance().execute(hql);
	     //删除 自己
	    hql=SQL.begin().sql("delete from SM_NOTICE   where notice_id=?",Integer.parseInt(noticeIdString)).end().toString();
	    JdbcTemplateEx.getInstance().execute(hql);
	    
		return success();
		
	}
	public Object actQuery() {
		String userId = this.getUserId();
		String positionId = this.getPositionId();
		Debug.check(userId);
//		List positions = PositionHelper.getInstance().getPositions(userId);
//		List userIds = PositionHandler.getInstance().findChildUsersByPositionId(positions);
//		SQL hql = SQL.begin().sql(" where o.createUser").in(userIds).sql(
//				" order by o.createDatetime desc").end();
//		EntityPageViewer viewer = new EntityPageViewer(getEntityDao(), hql);
//		Pager pager = new Pager(viewer, getPageSize());
//	    thisObj.put(PAGER_NAME, pager);
		
		SQL sql0=getSqlBuilderByUserId(userId).sql(" order by notice_id desc)").end();	
		List noticeList =JdbcTemplateEx.getInstance().find(sql0);
		this.setTransientVar("noticeList", noticeList);
		
		this.setTransientVar("userId", userId);
		return finish();
	}
	
	private SqlBuilder getSqlBuilderByUserId(String userId){
		return SQL.begin()
				.sql("select * from (select  * from (SELECT *")
				.sql(" FROM sm_notice sn ")
				.sql(" where sn.create_user=? ",userId)
				.sql(" union ")
				.sql(" select sn.* ")
				.sql(" from sm_notice sn")
				.sql(" inner join sm_notice_reader snr on snr.notice_id=sn.notice_id ")
				.sql(" where snr.role_id in (SELECT distinct srp.role_id from sm_user_position sup inner join sm_role_position srp on sup.position_id=srp.position_id where sup.user_id=?)",userId)
				.sql(" and sn.create_user <> ?) ",userId);
	}
	
	public Object actPreUpdate(){
		Integer noticeId=request("noticeId").intValue();
		Notice notice =(Notice) EntityManager.get(Notice.class, noticeId);
		setTransientVar("notice", notice);
		this.setTransientVar("businessDate", DateUtils.getBusinessDate(DateUtils.DATE_PATTERN_S, "0001"));
		return success();
	}
	public Object actShow(){
		String positionId = this.getPositionId();
		//当日约会案件数
		SQL sqlAppoint = SQL.begin().sql("select count(0) from th_ru_task where appoint_date=? and user_id=? and position_id=? and closed_time is null",DateUtils.getBusinessDate("0001"),this.getUserId(), positionId).end();
		Integer appointCount = JdbcTemplateEx.getInstance().findInt(sqlAppoint);
		this.setTransientVar("appointCount", appointCount);
		//当日任务数
		SQL sqlTask = SQL.begin().sql("select count(0) from th_ru_task where position_id=? and user_id=? and closed_time is null and IS_ENTRUSTMENT='N'",this.getPositionId(),this.getUserId()).end();
		Integer taskCount = JdbcTemplateEx.getInstance().findInt(sqlTask);
		this.setTransientVar("taskCount", taskCount);
		//外包/诉讼重分配任务数:
		SQL sqlOutTask = SQL.begin().sql("select count(0) from th_ru_task where follow_up_ps=?  and closed_time is null ",this.getUserId()).end();
		Integer outTaskCount = JdbcTemplateEx.getInstance().findInt(sqlOutTask);
		this.setTransientVar("outTaskCount", outTaskCount);
		//当前PTP任务数
		SQL sqlPtp = SQL.begin().sql("select count(0) from cm_case_sum cs, th_ru_task task where cs.ptp_status='Y' and cs.case_id=task.case_id and task.user_id=? and task.position_id=? and task.closed_time is null", this.getUserId(), positionId).end();
		Integer ptpCount = JdbcTemplateEx.getInstance().findInt(sqlPtp);
		this.setTransientVar("ptpCount", ptpCount);
		//当日审批件数量
		SQL sqlWf = SQL.begin().sql("select count(0) from wf_proc_inst where status=? and current_user=? and current_Position = ?", ProcConstraint.PROC_ALIVE,this.getUserId(),this.getPositionId()).end();
		Integer wfCount = JdbcTemplateEx.getInstance().findInt(sqlWf);
		this.setTransientVar("wfCount", wfCount);
		
		//String sql="from MessageReceiver where receiver = ? and isSender = null where rownum<5 order by msg desc";
		// 未读消息
		SQL sql = SQL.begin().sql("select r.mr_Id MRID, m.MESSAGE_ID MSGID,m.message_Title TITLE,m.SENDER_ID USERID,m.create_Time CREATETIME")
			.sql(" from SM_MESSAGE_RECEIVER r,SM_MESSAGE m where r.message_id=m.message_id and r.RECEIVER_ID=? and r.mread!='Y'and is_sender is null and rownum<5 order by m.create_time desc", this.getUserId())
			.end();
		List<?> messageList = JdbcTemplateEx.getInstance().find(sql);
		this.setTransientVar("messageList", messageList);
		
		// 未读回复
		SQL sqlUnreadReply = SQL.begin().sql("select msg.message_title msgTitle, reply.mr_id replyId,reply.replier_id replierId, reply.reply_time replyTime, reply.message_id MSGID from  SM_MESSAGE msg, SM_MESSAGE_REPLY reply where msg.message_id=reply.message_id and msg.sender_id=? and nvl(reply.mread,'N')!='Y' and rownum<5 order by reply.reply_time desc",this.getUserId()).end();
	
		List<?> unreadReplyList = JdbcTemplateEx.getInstance().find(sqlUnreadReply);
		this.setTransientVar("unreadReplyList", unreadReplyList);
		
		String userId = getUserId();
		Debug.check(userId);
		//List positions = PositionHelper.getInstance().getPositions(userId);
		//List userIds = PositionHandler.getInstance().findChildUsersByPositionId(positions);
		//.sql("select o from Notice o where ? < o.invalidDate ",new Date())
	    /* 
		SQL sql0 = SQL.begin().sql("select notice_id ID,TITLE,create_user CUSER,create_Datetime CREATEDATE from SM_NOTICE where create_User").in(userIds)
				.sql(" and ? < invalid_Date ",new Date())
				.sql(" and rownum < 6")
				.sql(" order by modify_Datetime desc,create_Datetime desc").end();
		*/
		//换成按照提醒角色显示公告 added by chenzhaoan
		SQL sql0 = getSqlBuilderByUserId(userId)
				.sql(" where ? < invalid_Date ", DateUtils.getBusinessDate("0001"))
				.sql(" order by notice_id desc)")
				.sql(" where rownum<6")
				.end();	
		List<?> notesList = JdbcTemplateEx.getInstance().find(sql0);
		this.setTransientVar("notesList", notesList);
		return success();
	}
	
	/**
	 * update notice content and record the editor and edit date.
	 */
	public Object actUpdate() {
		DataSourceMeta dsMeta = loadDsMeta();
		List updatableFields = dsMeta.getUpdatableFieldNames();
		String title=request("title").stringValue();
		String body=request("body").stringValue();
		String strInvalidDate = request("invalidDate").stringValue();
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		Date invalidDate = new Date();
		try {
			invalidDate = sdf.parse(strInvalidDate);
		} catch (ParseException e) {
			// TODO Auto-generated catch block
			throw Exceptions.code("notice.save_erro, Date parse error");
		}
		Map vars = requestExistingVars(updatableFields);
		vars = mapFieldNames(vars);
		vars.put("modifyUser", this.getUserId());
		vars.put("modifyDatetime", DateUtils.getSysDate());
		vars.put("invalidDate", invalidDate);
		vars.put("title", title);
		vars.put("body", body);
		Integer pkValue = request("noticeId").intValue();
		Object entity = getEntityDao().getEntity(pkValue);
		Object input = getEntityDao().newEntity();
		GenericBean bean = wrapBean(input);
		bean.setPropertyValues(vars);
		bean.copyPropertiesTo(entity, vars.keySet());
		getEntityDao().updateEntity(entity);
		setTransientVar(PK_VALUE_NAME, pkValue);
		setTransientVar(RECORD_NAME, entity);
		HibernateTemplateEx.getInstance().flush();
		HibernateTemplateEx.getInstance().clear();
		return finish();
	}
	/**
	 * 保存公告内容
	 * 
	 * @return
	 */
	public Object actSaveNotice(){
		//checkAuth();
		try {
			saveNotice();
		} catch (ParseException e) {
			// TODO Auto-generated catch block
			throw Exceptions.code("notice.save_erro, Date parse error");
		}
		List roleList = roleList();
		setTransientVar("roleList", roleList);
		setTransientVar("result","success");
		HibernateTemplateEx.getInstance().flush();
		HibernateTemplateEx.getInstance().clear();
		return this.actQuery();
		//return success();
	}
	/**
	 * 获取公告内容
	 * 
	 * @return
	 */
    public Object actPreAdd()
    {
    	String operation = request("operation").stripedStringValue();
    	String noticeScroll = request("noticeScroll").stripedStringValue();
		if ("publish".equals(operation))
		{
			// check user
			//checkAuth();
			Calendar c =DateUtils.getSysCalendar();
			c.add(Calendar.DATE, SysParamHandler.getInstance().findAvailableDays());
			this.setTransientVar("invalidDate",DateUtils.format(c.getTime(), "yyyy-MM-dd"));
			//add all role list in WCS, Martin
			List roleList = roleList();
			setTransientVar("roleList", roleList);
			return success();
			//return this.forward("/base/general/notice/PublishNotice.jsp");
		} else if ("save".equals(operation))
		{
			//checkAuth();
			try {
				saveNotice();
			} catch (ParseException e) {
				// TODO Auto-generated catch block
				throw Exceptions.code("notice.save_erro, Date parse error");
			}
			return this.forward("/base/general/notice/success.jsp");
			//return new ActionForward("/WEB-INF/jsp/struts/default/Success.jsp");
		} else
		{
			List noticeList = this.findNewNotice();
			setTransientVar("notice", noticeList);
			setTransientVar("noticeScroll", noticeScroll);
			setTransientVar("userMap",EnumLoader.getInstance().loadByName("userListCache").getDataMap());
			return success();
		}
    	//return success();
    }
    
    public Object actNoticeScollList() {
    	String noticeScroll = request("noticeScroll").stripedStringValue();
		List noticeList = this.findNewNotice();
		setTransientVar("notice", noticeList);
		setTransientVar("noticeScroll", noticeScroll);
		setTransientVar("userMap",EnumLoader.getInstance().loadByName("userListCache").getDataMap());
		return success();
    }
	/**
	 * 对公告内容进行解析
	 * 
	 * @param source
	 * @param oldString
	 * @param newString
	 * @return String 替换好的内容字符串
	 */
    public static String Replace(String source, String oldString, String newString) {
        StringBuffer output = new StringBuffer();

        int lengthOfSource = source.length();   
        int lengthOfOld = oldString.length();   

        int posStart = 0;   
        int pos;            

        while ((pos = source.indexOf(oldString, posStart)) >= 0) {
            output.append(source.substring(posStart, pos));

            output.append(newString);
            posStart = pos + lengthOfOld;
        }

        if (posStart < lengthOfSource) {
            output.append(source.substring(posStart));
        }

        return output.toString();
    }
	/**
	 * 对页面公告内容中的特殊符号进行html标签替换
	 * @throws ParseException 
	 * 
	 */
	private void saveNotice() throws ParseException
			
	{
		// TODO Auto-generated method stub
		String title = request("title").stripedStringValue();
		if (title == null || title.equals(""))
			throw new IllegalArgumentException("title cannot be null");
		String body = request("body").stripedStringValue();
		if (body == null || body.equals(""))
			throw new IllegalArgumentException("body cannot be null");
		String[] roles = request("roles").stringArrayValue();
		if (roles == null || roles.length <=0) {
			throw new IllegalArgumentException("role cannot be null");
		}
		String strinvalidDate = request("invalidDate").stringValue();
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		Date invalidDate = sdf.parse(strinvalidDate);
		body = Replace(body, "\r\n", "<br>");
        body = Replace(body, "\n", "<br>");
        body = Replace(body, "\r", "<br>");
        body = Replace(body, "\n\r", "<br>");
		String userId = getUserId();
		Notice notice = new Notice();
		notice.setTitle(title);
		notice.setBody(body);
		notice.setCreateDatetime(DateUtils.getBusinessDate("0001"));//DateUtils.getSysTimestamp()
		notice.setCreateUser(userId);
		notice.setInvalidDate(invalidDate);
		String isPushMessage=request("isPushMessage").stripedStringValue();//是否推送消息的标识
		//save reader by roles. Martin, Sep 25th, 2010
		Object object = EntityManager.getInstance().save(notice);
		Integer noticeId = new Integer(0);
		if (object != null) {
			noticeId = (Integer)object;
			for (String roleId : roles) {
				if("Y".equals(isPushMessage)){
					String resultStr=PushMessageUtil.sendPushByRole(roleId, body);
					logger.info(resultStr);
				}
				NoticeReader noticeReader = new NoticeReader();
				noticeReader.setNotice((Notice)EntityManager.get(Notice.class, noticeId));
				noticeReader.setRole((Role)EntityManager.get(Role.class, roleId));
				EntityManager.getInstance().save(noticeReader);
			}
		} 
		
		
	}
	/**
	 * 查找浏览时间没有过期的公告 *
	 * 
	 * @return List 没有过期的公告列表
	 * 
	 * Modified by Martin, Sep 25th, 2010
	 */
	public List findNewNotice() {
		List<Map<String, Object>> list = getRoleIdByUserId();
		if (list == null) {
			return null;
		}
		List<String> roleList = new ArrayList<String>();
		for (Map map : list) {
			roleList.add((String)map.get("ROLE_ID"));
		}
		SQL sqlNoticeId = SQL.begin().sql("select noticeReader.notice.noticeId from NoticeReader noticeReader where noticeReader.role.roleId ").in(roleList).end();
		List noticeIdList = this.findByHQL(sqlNoticeId);
		if (noticeIdList == null || noticeIdList.size() <=0) {
			return null;
		}
		SQL sqlNotice = SQL.begin().sql("from Notice notice where ? < notice.invalidDate ",new Date())
				.sql("and notice.noticeId ").in(noticeIdList)
				.sql(" order by notice.modifyDatetime desc, notice.createDatetime desc")
				.end();
		return this.findByHQL(sqlNotice);
	}
	
	/**
	 * 列出系统所有角色
	 * Added by Martin, Sep 25th, 2010
	 */
	private List roleList() {
		SQL sql = SQL.begin().sql("from Role role").end();
		return this.findByHQL(sql);
	}
	
	/**
	 * 根据用户ID查找角色
	 * Added by Martin, Sep 25th, 2010
	 */
	private List<Map<String, Object>> getRoleIdByUserId() {
		String userId = getUserId();
		SQL sql = SQL.begin().sql("select role_id from sm_role_position where position_Id in (select position_Id from sm_user_position where user_id = ?)",userId).end();
		return JdbcTemplateEx.getInstance().find(sql);
	}
	
	/**
	 * 获取用户自定义的通告浏览天数参数
	 * 
	 * @return int 公告浏览天数
	 */
	public int findAvailableDays() {
		return SysParamHandler.getInstance().findAvailableDays();
	}
	
	public Object actViewDetail() {
		//修复漏洞：张三登录后可查看任何公告，改为只能查看自己发出或发给自己的公告	by wusj 2024-6
		SqlBuilder sql = SQL.begin().sql("SELECT count(*) FROM sm_notice sn INNER JOIN sm_notice_reader snr ON snr.notice_id = sn.notice_id");
		sql.sql(" WHERE sn.NOTICE_ID = ? ", requestPkValue());
		sql.sql(" AND (snr.role_id IN (");
		sql.sql(" SELECT DISTINCT srp.role_id FROM sm_user_position sup");
		sql.sql(" INNER JOIN sm_role_position srp ON sup.position_id = srp.position_id");
		sql.sql(" WHERE sup.user_id = ?)", this.getUserId());
		sql.sql(" OR sn.create_user = ?)", this.getUserId());

		int count = JdbcTemplateEx.getInstance().findInt(sql.end());
		if(count == 0){
			try {
				this.getResponse().getWriter().print("<b><font color='#FF0000'>警告：禁止越权访问[公告]</font></b>");
				throw Exceptions.code("越权访问-[公告]！");
			} catch (IOException e) {
				e.printStackTrace();
				success();
			}
		}

		this.setTransientVar("userId", this.getUserId());
		return super.actViewDetail();
	}	
	
	/**
	 * 在公告栏显示公告详细信息
	 * 
	 * Added by chenzhaoan 
	 */
	public Object actViewDetailPub() {
		String pkValue = requestPkValue();
		Object entity = entityDao.getEntity(pkValue);
		if (entity == null) {
			boolean allowEmpty = request("allowEmpty").booleanValue(false);
			if (allowEmpty) {
				setTransientVar(PK_VALUE_NAME, pkValue);
				return success();
			}
			throw Exceptions.code("ds.err_missing_entity").param(
					getEntityName()).param(pkValue);
		}
		setTransientVar(PK_VALUE_NAME, pkValue);
		setTransientVar(RECORD_NAME, entity);

		syncItemPos();
		return this.forward("/base/notice/noticeviewpub.jsp");
	}
	

}
