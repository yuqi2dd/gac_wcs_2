package workbench.functions.user;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.EntityDao;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.entities.generated.LogonHis;

public class LogonHsHandler extends EntityDao {
	public static LogonHsHandler getInstance(){
		HibernateTemplateEx tpl = HibernateTemplateEx.getInstance();
		LogonHsHandler log = new LogonHsHandler();
		log.setHibernateTemplate(tpl);
		return log;
	}
	
	public void addLogonHs(LogonHis lh){
		this.saveEntity(lh);
	}
	
	public void updateLogonHs(LogonHis lh){
		this.updateEntity(lh);
	}
	/*
	 * 修正系统退出错误
	 * @2011-12-19
	 */
//	public LogonHis findLogonHsByUserId(String userId,Date today){
//		SQL hql=SQL.begin().sql("from LogonHis where userId=? and date(loginTime)=? and logoutTime is null order by loginTime desc",userId,today).end();
//	    return (LogonHis)HibernateTemplateEx.getInstance().findOneByHql(hql);
//	}
//	public List findLogonHsByDate(Date today){
//		SQL hql=SQL.begin().sql("from LogonHis where date(loginTime)=? and logoutTime is null order by loginTime desc",today).end();
//		return HibernateTemplateEx.getInstance().findByHQL(hql);
//	}
	public LogonHis findLogonHsByUserId(String userId,Date today){
		SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
		SQL hql=SQL.begin().sql("from LogonHis where userId=? and to_char(loginTime,'YYYY-MM-DD')=? and logoutTime is null order by loginTime desc",userId, simpleDateFormat.format(today)).end();
	    return (LogonHis)HibernateTemplateEx.getInstance().findOneByHql(hql);
	}
	public List findLogonHsByDate(Date today){
		SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
		SQL hql=SQL.begin().sql("from LogonHis where to_char(loginTime,'YYYY-MM-DD')=? and logoutTime is null order by loginTime desc",simpleDateFormat.format(today)).end();
		return HibernateTemplateEx.getInstance().findByHQL(hql);
	}
	/*
	 * end by wang shuguan 
	 */
	
	public LogonHis findLogonHisBySessionId(String sessionId) {
		SQL hql=SQL.begin().sql("from LogonHis where sessionId=?",sessionId).end();
	    return (LogonHis)HibernateTemplateEx.getInstance().findOneByHql(hql);
	}
}
