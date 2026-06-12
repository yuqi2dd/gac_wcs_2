package net.atos.wcs.terminalUser.web;

import java.sql.Timestamp;
import java.util.List;

import net.atos.wcs.entity.terminalUser.TerminalUser;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.web.DaoWebAction;
import workbench.utils.DateUtils;

/***
 * 终端用户管理WEB类
 * 
 * */

public class TerminalUserManagerWebAction extends DaoWebAction {
	/**
	 * 查询终端用户关系列表
	 * 
	 * */
	public Object actQueryList() {
		SQL sqlStr = SQL.begin()
				.sql("select * from sm_terminal_user ").end();
		List listStr = JdbcTemplateEx.getInstance().find(sqlStr);

		this.setTransientVar("list", listStr);

		return finish();
	}

	/**
	 * 查询终端用户关系列表
	 * 
	 * */
	public Object actPreAdd() {

		return finish();
	}

	/**
	 * 新增终端用户关系列表
	 * 
	 * */
	public Object actAdd() {
		
		String userId = request("userId").stringValue();
		String terminalId = request("terminalId").stringValue();
		String isValid = request("isValid").stringValue();
		String positionId = request("positionId").stringValue();
		String isMonitor = request("isMonitor").stringValue();
		String isLeader = request("isLeader").stringValue();
		String createUser = this.getUserId();
		Timestamp createDatetime=DateUtils.getBusinessTimestamp("0001");
		TerminalUser terminalUser = new TerminalUser();
		
		terminalUser.setUserId(userId);
		terminalUser.setTerminalId(terminalId);
		terminalUser.setIsValid(isValid);
		terminalUser.setPositionId(positionId);
		terminalUser.setIsMonitor(isMonitor);
		terminalUser.setIsLeader(isLeader);
		terminalUser.setCreateDatetime(createDatetime);
		terminalUser.setCreateUser(createUser);
		
		HibernateTemplateEx.getInstance().save(terminalUser);
		HibernateTemplateEx.getInstance().flush();
		
		return actQueryList();
	}

	/**
	 * 查询终端用户关系列表
	 * 
	 * */
	public Object actPreUpdate() {
		String id = request("id").stringValue();
		TerminalUser terminalUser = (TerminalUser) HibernateTemplateEx
				.getInstance().get(TerminalUser.class, id);

		this.setTransientVar("terminalUser", terminalUser);

		return finish();
	}

	/**
	 * 查询终端用户关系列表
	 * 
	 * */
	public Object actUpdate() {
		String id = request("id").stringValue();
		String userId = request("userId").stringValue();
		String terminalId = request("terminalId").stringValue();
		String isValid = request("isValid").stringValue();
		String positionId = request("positionId").stringValue();
		String isMonitor = request("isMonitor").stringValue();
		String isLeader = request("isLeader").stringValue();
		String updateUser = this.getUserId();
		Timestamp updateDatetime=DateUtils.getBusinessTimestamp("0001");
		
		TerminalUser terminalUser = (TerminalUser) HibernateTemplateEx
				.getInstance().get(TerminalUser.class, id);
		
		terminalUser.setUserId(userId);
		terminalUser.setTerminalId(terminalId);
		terminalUser.setIsValid(isValid);
		terminalUser.setPositionId(positionId);
		terminalUser.setIsMonitor(isMonitor);
		terminalUser.setIsLeader(isLeader);
		terminalUser.setUpdateDatetime(updateDatetime);
		terminalUser.setUpdateUser(updateUser);
		
		HibernateTemplateEx.getInstance().save(terminalUser);
		HibernateTemplateEx.getInstance().flush();
		

		return actQueryList();
	}


	/**
	 * 查询终端用户关系列表
	 * 
	 * */
	public Object actDelete() {
		logger.info("终端用户删除操作，操作用户：" + this.getUserId());
		String id = request("id").stringValue();
		
		TerminalUser terminalUser = (TerminalUser) HibernateTemplateEx
				.getInstance().get(TerminalUser.class, id);

		HibernateTemplateEx.getInstance().delete(terminalUser);
		HibernateTemplateEx.getInstance().flush();
		
		return actQueryList();
	}
	
	/**
	 * 新增终端用户关系时，判断是否存在 了该组关系，存在怎么不允许新增。
	 * 
	 * */
	public Object actCheckExists(){
		String userId = request("userId").stringValue();
		String terminalId = request("terminalId").stringValue();
		
		
		SQL sqlStr = SQL.begin()
				.sql("select * from sm_terminal_user where user_id=? and terminal_id=?",userId,terminalId).end();
		List listStr = JdbcTemplateEx.getInstance().find(sqlStr);
		String isExists = "N";
		if(listStr!=null&&listStr.size()>0){
			isExists="Y";
		}
		
		this.setTransientVar("ajaxString",isExists);
		return finish();
	}

}
