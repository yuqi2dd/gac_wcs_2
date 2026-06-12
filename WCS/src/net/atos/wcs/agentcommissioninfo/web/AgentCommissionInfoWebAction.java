package net.atos.wcs.agentcommissioninfo.web;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.List;
import java.util.Map;

import net.atos.wcs.entity.agentcommission.AgentCommission;

import com.oreilly.servlet.MultipartRequest;

import workbench.app.cc.entities.generated.Agent;
import workbench.apps.css.functions.attachment.service.AttachmentHandler;
import workbench.apps.css.functions.attachment.web.CSSFileUploadRenamePolicy;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.model.ds.DataSourceMeta;
import workbench.core.model.ds.EnumLoader;
import workbench.core.services.EntityManager;
import workbench.core.web.DaoWebAction;
import workbench.core.web.exception.DuplicateFileException;
import workbench.entities.generated.User;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.utils.DateUtils;

public class AgentCommissionInfoWebAction extends DaoWebAction {
	public Object actView() {
		 SQL sqlList = SQL.begin().sql("select t1.AGENT_NAME,t.* from PM_AGENT_COMMISSION t left join BD_AGENT_INFOMATION t1 on t.agent_id=t1.agent_id")
	 				   .end();
	 		List commissionList = JdbcTemplateEx.getInstance().find(sqlList);
	 		
	 		this.setTransientVar("commissionList", commissionList);
		return finish();
	}
	
}
