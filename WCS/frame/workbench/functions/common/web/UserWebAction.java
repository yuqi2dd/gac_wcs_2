package workbench.functions.common.web;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.atos.wcs.app.common.utils.AESUtil;
import net.atos.wcs.entity.userPwd.UserPassword;
import net.atos.wcs.logger.MaintainLogger;

import org.hibernate.HibernateException;
import org.hibernate.Session;

import sun.misc.BASE64Decoder;
import workbench.core.db.SQL;
import workbench.core.db.SQLMapService;
import workbench.core.ext.hibernate.EntityDao;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.HqlPageViewer;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.model.ds.DataSourceMeta;
import workbench.core.model.ds.DataSourceMetaLoader;
import workbench.core.model.ds.EntityRelation;
import workbench.core.model.view.Pager;
import workbench.core.services.EntityManager;
import workbench.core.web.CodeTableWebAction;
import workbench.core.web.util.XssShieldUtil;
import workbench.entities.generated.Position;
import workbench.entities.generated.RolePosition;
import workbench.entities.generated.User;
import workbench.entities.generated.UserPosition;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.security.EncryptPassWord;
import workbench.utils.DateUtils;
import workbench.utils.StringUtils;

public class UserWebAction extends CodeTableWebAction{
	EntityDao entityDao;
	public Object actModelRelation(){
		String pkValue=request("user").stringValue();
		if (pkValue == null)
			throw Exceptions.code("web.err_no_pk_value_specified");
		Object entity = this.getEntityDao().getEntity(pkValue);
		if (entity == null)
			throw Exceptions.code("ds.err_missing_entity").param(
					getEntityName()).param(pkValue);
		setTransientVar(RECORD_NAME, entity);
		EntityRelation relation = new EntityRelation();
		relation.setName("model");
		setTransientVar(PK_VALUE_NAME, pkValue);
		setTransientVar(RELATION_NAME, relation);
		/*User user = (User)EntityManager.get(User.class, pkValue);
		if (user == null)
			throw Exceptions.code("ds.err_missing_entity").param(
					getEntityName()).param(pkValue);
		Iterator Posit = user.getPositions().iterator();
		List roles=new ArrayList();
		while(Posit.hasNext()){
			Position pos=(Position)Posit.next();		
			roles.addAll(pos.getRoles());
		}
		List fieldlist = new ArrayList();
		Iterator roleIt = roles.iterator();
		while(roleIt.hasNext()){
			Map map = new HashMap();
			DataSourceMeta ds = (new DataSourceMetaLoader()).loadByName("Role");
			ds.getVisibleListableFields();
			
		}*/
		Map param = new HashMap();
		param.put("userid", pkValue);
		String sqlstr = SQLMapService.getSQLByName("getModelfromUser");
		SQL datasql = SQL.begin().sql(sqlstr,pkValue).end();
		sqlstr = SQLMapService.getSQLByName("getModelfromUsercnt");
		SQL cntsql = SQL.begin().sql(sqlstr,pkValue).end();
		HqlPageViewer view = new HqlPageViewer(this.getEntityDao().getSessionFactory(),cntsql,datasql);
		Pager pager = new Pager(view,getPageSize());
		pager.setName(PAGER_NAME);
		thisObj.put(PAGER_NAME, pager);
		DataSourceMeta ds = (new DataSourceMetaLoader()).loadByName("Model");
		//setTransientVar("roles", roles);
		setTransientVar(DS_META_NAME,ds);
		return success();
	}
	
	public Object actRoleRelation(){
		String pkValue=request("user").stringValue();
		if (pkValue == null)
			throw Exceptions.code("web.err_no_pk_value_specified");
		Object entity = this.getEntityDao().getEntity(pkValue);
		if (entity == null)
			throw Exceptions.code("ds.err_missing_entity").param(
					getEntityName()).param(pkValue);
		setTransientVar(RECORD_NAME, entity);
		EntityRelation relation = new EntityRelation();
		relation.setName("role");
		setTransientVar(PK_VALUE_NAME, pkValue);
		setTransientVar(RELATION_NAME, relation);
		
		/*User user = (User)EntityManager.get(User.class, pkValue);
		if (user == null)
			throw Exceptions.code("ds.err_missing_entity").param(
					getEntityName()).param(pkValue);
		Iterator Posit = user.getPositions().iterator();
		List roles=new ArrayList();
		while(Posit.hasNext()){
			Position pos=(Position)Posit.next();		
			roles.addAll(pos.getRoles());
		}
		Iterator Roleit = roles.iterator();
		List models=new ArrayList();
		while(Roleit.hasNext()){
			Role role=(Role)Roleit.next();
			models.addAll(role.getModels());
		}*/
		Map param = new HashMap();
		param.put("userid", pkValue);
		String sqlstr = SQLMapService.getSQLByName("getRolefromUser");
		SQL datasql = SQL.begin().sql(sqlstr,pkValue).end();
		logger.info("datasql"+datasql.getText());
		logger.info("datasql params "+datasql.getParams().get(0).toString());
		sqlstr = SQLMapService.getSQLByName("getRolefromUsercnt");
		SQL cntsql = SQL.begin().sql(sqlstr,pkValue).end();
		logger.info("cntsql "+cntsql.getText());
		logger.info("cntsql params "+cntsql.getParams().get(0).toString());
		HqlPageViewer view = new HqlPageViewer(this.getEntityDao().getSessionFactory(),cntsql,datasql);
		Pager pager = new Pager(view,getPageSize());
		pager.setName(PAGER_NAME);
		thisObj.put(PAGER_NAME, pager);
		DataSourceMeta ds = (new DataSourceMetaLoader()).loadByName("Role");
		setTransientVar(DS_META_NAME, ds);
		//setTransientVar("models", models);
		
		return success();
	}
	
	public Object actTaskTypeRelation(){
		String pkValue=request("user").stringValue();
		if (pkValue == null)
			throw Exceptions.code("web.err_no_pk_value_specified");
		Object entity = this.getEntityDao().getEntity(pkValue);
		if (entity == null)
			throw Exceptions.code("ds.err_missing_entity").param(
					getEntityName()).param(pkValue);
		setTransientVar(RECORD_NAME, entity);
		EntityRelation relation = new EntityRelation();
		relation.setName("taskType");
		setTransientVar(PK_VALUE_NAME, pkValue);
		setTransientVar(RELATION_NAME, relation);
		
		String sqlstr = SQLMapService.getSQLByName("getTaskTypefromUser");
		SQL datasql = SQL.begin().sql(sqlstr,pkValue).end();
		logger.info("datasql"+datasql.getText());
		logger.info("datasql params "+datasql.getParams().get(0).toString());
		sqlstr = SQLMapService.getSQLByName("getTaskTypefromUsercnt");
		SQL cntsql = SQL.begin().sql(sqlstr,pkValue).end();
		logger.info("cntsql "+cntsql.getText());
		logger.info("cntsql params "+cntsql.getParams().get(0).toString());
		HqlPageViewer view = new HqlPageViewer(this.getEntityDao().getSessionFactory(),cntsql,datasql);
		Pager pager = new Pager(view,getPageSize());
		pager.setName(PAGER_NAME);
		thisObj.put(PAGER_NAME, pager);
		DataSourceMeta ds = (new DataSourceMetaLoader()).loadByName("TaskType");
		setTransientVar(DS_META_NAME, ds);
		
		return success();
	}
	
	public Object actuserPageMoveNext(){
	    this.actPageMoveNext();
		
		DataSourceMeta ds = DataSourceMeta.loadByName(request("dsMetaName").stringValue());
		String pkValue = request("userid").stringValue();
		if (pkValue == null)
			throw Exceptions.code("web.err_no_pk_value_specified");
		Object entity = this.getEntityDao().getEntity(pkValue);
		if (entity == null)
			throw Exceptions.code("ds.err_missing_entity").param(
					getEntityName()).param(pkValue);
		setTransientVar(RECORD_NAME, entity);
		EntityRelation relation = new EntityRelation();
		relation.setName(request("relation").stringValue());
		setTransientVar(RELATION_NAME, relation);
		setTransientVar(PK_VALUE_NAME, pkValue);
		setTransientVar(DS_META_NAME, ds);
		//setTransientVar("models", models);
		
		return success();
	}
	public Object actuserPageMovePrev(){
	    this.actPageMovePrev();
		
		DataSourceMeta ds = DataSourceMeta.loadByName(request("dsMetaName").stringValue());
		String pkValue = request("userid").stringValue();
		if (pkValue == null)
			throw Exceptions.code("web.err_no_pk_value_specified");
		Object entity = this.getEntityDao().getEntity(pkValue);
		if (entity == null)
			throw Exceptions.code("ds.err_missing_entity").param(
					getEntityName()).param(pkValue);
		setTransientVar(RECORD_NAME, entity);
		EntityRelation relation = new EntityRelation();
		relation.setName(request("relation").stringValue());
		setTransientVar(RELATION_NAME, relation);
		setTransientVar(PK_VALUE_NAME, pkValue);
		setTransientVar(DS_META_NAME, ds);
		//setTransientVar("models", models);
		
		return success();
	}
	
	public Object actuserPageMoveTo(){
	    this.actPageMoveTo();
		
		DataSourceMeta ds = DataSourceMeta.loadByName(request("dsMetaName").stringValue());
		String pkValue = request("userid").stringValue();
		if (pkValue == null)
			throw Exceptions.code("web.err_no_pk_value_specified");
		Object entity = this.getEntityDao().getEntity(pkValue);
		if (entity == null)
			throw Exceptions.code("ds.err_missing_entity").param(
					getEntityName()).param(pkValue);
		setTransientVar(RECORD_NAME, entity);
		EntityRelation relation = new EntityRelation();
		relation.setName(request("relation").stringValue());
		setTransientVar(RELATION_NAME, relation);
		setTransientVar(PK_VALUE_NAME, pkValue);
		setTransientVar(DS_META_NAME, ds);
		//setTransientVar("models", models);
		
		return success();
	}
	public Object actViewRelation() {
		String pkValue = request(getPkField()).stripedStringValue();
		if (pkValue == null)
			throw Exceptions.code("web.err_no_pk_value_specified");
		entityDao=getEntityDao();
		Object entity = entityDao.getEntity(pkValue);
		if (entity == null)
			throw Exceptions.code("ds.err_missing_entity").param(
					getEntityName()).param(pkValue);
		setTransientVar(RECORD_NAME, entity);

		/*String relationName = request(RELATION_NAME).stripedStringValue();
		if (relationName == null)
			throw Exceptions.code("web.err_no_relation_arg");
		EntityRelation relation = loadDsMeta().getEntityRelation(relationName);
		if (relation == null)
			throw Exceptions.code("web.err_unknown_relation").param(
					relationName).param(getEntityName());

		String localField = relation.getLocalField();
		// GenericBean bean = wrapBean(entity);
		if (relation.isToOne()) {
			Object localFieldValue = entityDao.getPropertyValue(entity,
					localField);
			Object relatedIdValue = entityDao.getHibernateTemplateEx()
					.toEntityId(localFieldValue);
			setTransientVar("relatedIdValue", relatedIdValue);
		} else if (relation.isToMany()) {
			setTransientVar("relatedIdValue", pkValue);
		} else if (relation.isToMapping()) {
			// setTransientVar("relatedEnum",loadRelatedEnum(relation));
			setTransientVar("relatedValues", entityDao.getPropertyValue(entity,
					localField));
			//Object propertyValue = entityDao.getPropertyValue(entity,localField);
			setTransientVar("relatedIdValue", pkValue);
		}*/
		setTransientVar(PK_VALUE_NAME, pkValue);
		//setTransientVar(RELATION_NAME, relation);
		return success();
	}

	public Object actViewList() {
		SQL sql = SQL.begin().sql("select o from User o").end();
		this.makePager(sql);
		return success();
	}
	public Object actViewDetail() {
		String userId = request("userId").stringValue();
		//获取请求的页面,从“用户信息”点击进来则只能查看本人的用户信息，防止越权访问敏感信息  by wusj 2020-8-1
		String url=getRequestURI().replace("//", "/").replace(getRequest().getContextPath()+"/", "");
		if("personalinfo.jsp".equals(url) || "noticePwd.jsp".equals(url)||"changePhone.jsp".equals(url)){
			userId = getUserId();
		}else{
			this.validateAuth("0000000103","用户管理");
		}
		User user = (User)this.getEntityDao().getEntity(userId);
		setTransientVar("user", user);
		setTransientVar("userId", userId);
		return success();
	}
	
	
	public Object actViewDetail(String userId) {
		User user = (User)this.getEntityDao().getEntity(userId);
		setTransientVar("user", user);
		setTransientVar("userId", userId);
		return success();
	}
	public Object actPreUpdate() {
		this.validateAuth("0000000103","用户管理");
		String userId = request("userId").stringValue();
		return this.actViewDetail();
	}
	//remove
	public Object actRemove() {
		final String userId = request("userId").stringValue();
		final User user = (User)this.getEntityDao().getEntity(userId);
		final String operator=(String)getHttpSession().getAttribute("username");
		
		
		
		
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
			public Object doInHibernate(Session session) throws HibernateException {
				HibernateTemplateEx.getInstance().delete(user);
				
				//add by yuqi ,删除用户的历史密码信息
				String sql="delete  from sm_user_password where user_id='"+userId+"'";
				JdbcTemplateEx.getInstance().execute(sql);
				MaintainLogger ml=new MaintainLogger(operator, MaintainLogger.USER);
				ml.recordDel(userId);
				return null;
			}
		});
		HibernateTemplateEx.getInstance().flush();
		HibernateTemplateEx.getInstance().clear();
		return this.actViewList();
	}
	//Update
	public Object actUpdate() {
		String userId = request("userId").stringValue();
		String employeeNum=request("employeeNum").stringValue();
		String userNameCn=request("userNameCn").stringValue();
		String userNameEn=request("userNameEn").stringValue();
		String employeeIdNum=request("employeeIdNum").stringValue();
		String salaryClass=request("salaryClass").stringValue();
		String phoneNum=request("phoneNum").stringValue();
		String phoneExtNum=request("phoneExtNum").stringValue();
		String employeeOutName=request("employeeOutName").stringValue();
		Date joinDate=request("joinDate").dateValue();
		Date dimissionDate=request("dimissionDate").dateValue();
		Date   pwdDteS=request("pwdDteS").dateValue();
		Date   pwdDteE=request("pwdDteE").dateValue();
		String nativePlace=request("nativePlace").stringValue();
		String memo=request("memo").stringValue();
		String kpiResult=request("kpiResult").stringValue();
		String mlId=request("mlId").stringValue();
		Integer loginS=request("loginS").intValue();
		Integer loginE=request("loginE").intValue();
		String haltCode=request("haltCode").stringValue();
		String haltReason=request("haltReason").stringValue();
		Date haltDate=request("haltDate").dateValue();
		String password=request("repeate").stringValue();
		String userType=request("userType").stringValue();
		User user = (User)this.getEntityDao().getEntity(userId);
		user.setEmployeeNum(employeeNum);
		user.setUserNameCn(userNameCn);
		user.setUserNameEn(userNameEn);
		user.setEmployeeIdNum(employeeIdNum);
		user.setSalaryClass(salaryClass);
		user.setPhoneNum(phoneNum);
		user.setPhoneExtNum(phoneExtNum);
		user.setEmployeeOutName(employeeOutName);
		user.setJoinDate(joinDate);
		user.setDimissionDate(dimissionDate);
		user.setPwdDteS(pwdDteS);
		if(pwdDteS!=null && pwdDteE!=null && ((pwdDteE.getTime() - pwdDteS.getTime()) / 86400000>90)){
			Calendar c= Calendar.getInstance();
			c.setTime(pwdDteS);
			//密码到期日为起始日期推后90天
			c.add(c.DATE, 90);
			pwdDteE = c.getTime();
		}
		user.setPwdDteE(pwdDteE);
		user.setNativePlace(nativePlace);
		user.setMemo(memo);
		user.setKpiResult(kpiResult);
		user.setMlId(mlId);
		user.setLoginS(loginS);
		user.setLoginE(loginE);
		user.setHaltCode(haltCode);
		user.setHaltReason(haltReason);
		user.setHaltDate(haltDate);
		user.setUpdateTime(DateUtils.getSysTimestamp());
		user.setUserType(userType);
		HibernateTemplateEx.getInstance().update(user);
		
		HibernateTemplateEx.getInstance().flush();
		HibernateTemplateEx.getInstance().clear();
		return this.actViewDetail();
	}
	
	public Object actViewPosition(){
		String userId = request("userId").stringValue();
		return this.actViewDetail();
	}
	//PreAdd
	public Object actPreAdd(){
		this.validateAuth("0000000103","用户管理");
		return success();
	}
	//Add
	public Object actAdd(){
		
		final String userId=request("userId").stringValue();
		String userNameCn=request("userNameCn").stringValue();
		String userNameEn=request("userNameEn").stringValue();
		String employeeIdNum=request("employeeIdNum").stringValue();
		String phoneNum=request("phoneNum").stringValue();
		String phoneExtNum=request("phoneExtNum").stringValue();
		Date   joinDate=request("joinDate").dateValue();
		Date   dimissionDate=request("dimissionDate").dateValue();
		Date   pwdDteS=request("pwdDteS").dateValue();
		Date   pwdDteE=request("pwdDteE").dateValue();
		String memo=request("memo").stringValue();
		Integer loginS=request("loginS").intValue();
		Integer loginE=request("loginE").intValue();
		
		String haltCode=request("haltCode").stringValue();
		String haltReason=request("haltReason").stringValue();
		String password=request("repeate").stringValue();
		String userType =request("userType").stringValue();
		//
		final User   user=new User();
		user.setUserId(userId);
		user.setEmployeeNum(user.getUserId());
		user.setUserNameCn(userNameCn);
		user.setUserNameEn(userNameEn);
		user.setEmployeeIdNum(employeeIdNum);
		user.setPhoneNum(phoneNum);
		user.setPhoneExtNum(phoneExtNum);
		user.setJoinDate(joinDate);
		user.setPwdDteS(pwdDteS);
		if(pwdDteS!=null && pwdDteE!=null && ((pwdDteE.getTime() - pwdDteS.getTime()) / 86400000>90)){
			Calendar c= Calendar.getInstance();
			c.setTime(DateUtils.getSysDate());
			//密码到期日为起始日期推后90天
			c.add(c.DATE, 90);
			pwdDteE = c.getTime();
		}
		user.setPwdDteE(pwdDteE);
		user.setDimissionDate(dimissionDate);
		user.setMemo(memo);
		user.setLoginS(loginS);
		user.setLoginE(loginE);
		user.setHaltCode(haltCode);
		user.setHaltReason(haltReason);
		if(user.getHaltCode().equals("Y")){
			user.setHaltDate(DateUtils.getSysDate());
		}
		user.setPassword(EncryptPassWord.EncryptPwd(userId, password));
		user.setCreateTime(DateUtils.getSysTimestamp());
		user.setUpdateTime(DateUtils.getSysTimestamp());
		user.setUserType(userType);
		//添加历史密码记录 add by YuQi
		final UserPassword userpassword=new UserPassword();
		userpassword.setCreateTime(DateUtils.getSysDate());
		userpassword.setPassWord(EncryptPassWord.EncryptPwd(userId, password));
		userpassword.setUserId(userId);
		
		
		final String operator=(String)getHttpSession().getAttribute("username");
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
			public Object doInHibernate(Session session) throws HibernateException {
				HibernateTemplateEx.getInstance().save(user);
				HibernateTemplateEx.getInstance().save(userpassword);//add by YuQi
				MaintainLogger ml=new MaintainLogger(operator, MaintainLogger.USER);
				ml.recordNew(userId);
				return null;
			}
		});
		
		HibernateTemplateEx.getInstance().flush();
		HibernateTemplateEx.getInstance().clear();
		return this.actViewDetail();
	}
	
	
	//PreSetMapping
	public Object actPreSetMapping(){
		String userId = request("userId").stringValue();
		List<Position> ret =new ArrayList();
		User user = (User)this.getEntityDao().getEntity(userId);
		this.setTransientVar("user", user);
		Set<Position> pos=user.getPositions();
		List params = new ArrayList();
		for(Iterator iter = pos.iterator(); iter.hasNext();){
			Position position=(Position)iter.next();
			params.add(position.getPositionId());
		}
		ret=HibernateTemplateEx.getInstance().find("from Position");
		if(params.size()==0){
		}else{
			 for(int i=0;i<params.size();i++){
				
				   for(int j=0;j<ret.size();j++)
				   {
					   if(ret.get(j).getPositionId()==params.get(i))
						   ret.remove(ret.get(j));
				   }
			    }
		}
		setTransientVar("positionlist", ret);
		return success();
	}
	//UpdatePosition
	public Object actUpdatePosition(){
		  String userId = request("userId").stringValue();
		   String[] savelist=request("list1").stringArrayValue();
		   User user = (User)this.getEntityDao().getEntity(userId);
		   String sql0 = "from UserPosition where user = ? ";
		   List<UserPosition> flist= HibernateTemplateEx.getInstance().find(sql0,user);
		   Iterator flistit = flist.iterator();
		   while (flistit.hasNext()) 
		   {   UserPosition up1=(UserPosition) flistit.next();
			   
			   HibernateTemplateEx.getInstance().delete(up1);
		   }
	      if(savelist!= null){
	  		for(int i=0;i<savelist.length;i++){
	  			UserPosition userposition=new UserPosition();
	  			String sql = "from Position where positionId = ? ";
	  			List<Position> positionlist= HibernateTemplateEx.getInstance().find(sql,savelist[i]);
	  			userposition.setUser(user);
	  			userposition.setPosition(positionlist.get(0));
	  			HibernateTemplateEx.getInstance().save(userposition);} 
	      }
	      else{
	      }
			HibernateTemplateEx.getInstance().flush();
			HibernateTemplateEx.getInstance().clear();
			 return this.actViewPosition();
	   }
		
	//ViewRole
	public Object actViewRole(){
		String userId = request("userId").stringValue();
		List<Position> plist = new ArrayList();
		List<RolePosition> rolelistall=new ArrayList();
		User user = (User)this.getEntityDao().getEntity(userId);
		Set<Position> pset=user.getPositions();
	    Iterator iter=pset.iterator();
	    while(iter.hasNext())
	    {
	    	Position position=(Position) iter.next();
	    	plist.add(position);
	    }
	    if(plist!=null){
	    	for(int i=0;i<plist.size();i++){
	    		String sql="from RolePosition where position = ? ";
	    		
				List<RolePosition> rolelistone=HibernateTemplateEx.getInstance().find(sql,plist.get(i));
	    		rolelistall.addAll(rolelistone);
	    	}
	    }
	    setTransientVar("rolelistall", rolelistall);
		setTransientVar("userId", userId);
		
		return success();
	}
	//PersonalDetail
	public Object actPersonalDetail(){
		String userId=request("userId").stringValue();
		return this.actViewDetail();
	}
	//ChangPaw
	public Object actChangPaw() throws UnsupportedEncodingException, IOException, Exception{
		String password=request("repeatePas").stringValue();
		String userId=request("userIdPas").stringValue();

		try{
			userId = AESUtil.decryptLogin(userId);
			password = AESUtil.decryptLogin(password);
		}catch(Exception e){
			e.printStackTrace();
			throw e;
		}
		password = XssShieldUtil.getInstance().stripXss(password);
		
		User user = (User)this.getEntityDao().getEntity(userId);
		if(password!="" && password!=null){
			String newPWD = EncryptPassWord.EncryptPwd(userId, password);
			
			//add by yuqi
			UserPassword userpassword=new UserPassword();
			userpassword.setCreateTime(DateUtils.getSysTimestamp());
			userpassword.setPassWord(newPWD);
			userpassword.setUserId(userId);
			HibernateTemplateEx.getInstance().save(userpassword);//add by YuQi
			
			user.setPassword(newPWD);
		}
		HibernateTemplateEx.getInstance().update(user);
		
		HibernateTemplateEx.getInstance().flush();
		HibernateTemplateEx.getInstance().clear();
		return this.actViewDetail(userId);
		
	}

	/**
	 * 验证旧密码
	 *
	 * @return
	 */
	public Object actVerifyOldPassword() {
		String userId = request("userId").stringValue();
		String oldPassword = request("oldPassword").stringValue();
		logger.info("用户：" + this.getUserId() + "修改密码验证旧密码，userId:" + userId);
		try {
			userId = AESUtil.decryptLogin(userId);
			oldPassword = AESUtil.decryptLogin(oldPassword);
		} catch (Exception e) {
			logger.error("验证旧密码时发生异常",  e);
			this.setTransientVar("ajaxString", "N");
		}
		User user = (User) EntityManager.get(User.class, userId);

		if (EncryptPassWord.EncryptPwd(userId, oldPassword).compareTo(user.getPassword())==0) {
			this.setTransientVar("ajaxString", "Y");
		} else {
			this.setTransientVar("ajaxString", "N");
		}
		return success();
	}

	/**expiredPawChange 
	 * add by YuQi
	 * 密码预过期，修改密码方法
	 * @throws IOException 
	 * @throws UnsupportedEncodingException 
	*/
	public Object actExpiredPawChange() throws UnsupportedEncodingException, IOException, Exception{
		String userId=  (String) this.getHttpSession().getAttribute("username");
		
		if(StringUtils.isNullOrEmpty(userId)){
			throw Exceptions.code("用户为空");
		}
		String password=request("repeatePas").stringValue();

		try{
			password = AESUtil.decryptLogin(password);
		}catch(Exception e){
			e.printStackTrace();
			throw e;
		}
		password = XssShieldUtil.getInstance().stripXss(password);
		
		User user = (User)this.getEntityDao().getEntity(userId);
		if(password!="" && password!=null){
			String newPWD = EncryptPassWord.EncryptPwd(userId, password);
			
			//add by yuqi
			UserPassword userpassword=new UserPassword();
			userpassword.setCreateTime(DateUtils.getSysTimestamp());
			userpassword.setPassWord(newPWD);
			userpassword.setUserId(userId);
			HibernateTemplateEx.getInstance().save(userpassword);//add by YuQi
			
			user.setPassword(newPWD);
		}
		
		Calendar c= Calendar.getInstance();
		c.setTime(DateUtils.getSysDate());
		//密码到期日为当前日期推后100天
		c.add(c.DATE, 90);//改成90天 by wusj 2020-08-17
		Date NewPwdDteE=c.getTime();
		user.setPwdDteE(NewPwdDteE);
		HibernateTemplateEx.getInstance().update(user);
		
		HibernateTemplateEx.getInstance().flush();
		HibernateTemplateEx.getInstance().clear();
		return this.actViewDetail(userId);
		
	}
	
	/*add by YuQi
	 * 20140928
	 * 判断最近10次历史密码是否与提交的密码相同，如果相同则返回"N"
	 * */
	public Object actCheckHistoryPaw() throws UnsupportedEncodingException, IOException{
		try{
			String password=request("repeate").stringValue();
			String userId=request("userId").stringValue();

			try{
				userId = AESUtil.decryptLogin(userId);
				password = AESUtil.decryptLogin(password);
			}catch(Exception e){
				e.printStackTrace();
				throw e;
			}
			password = XssShieldUtil.getInstance().stripXss(password);

			User user = (User)this.getEntityDao().getEntity(userId);
			UserPassword userPassword=new UserPassword();
			String HisPWD=null;
			String NewPWD=EncryptPassWord.EncryptPwd(userId, password);
			SQL sql=SQL.begin().sql("select * from (select * from sm_user_password s where user_id=? order by create_time desc) where rownum<=10",userId).end();
			List userpasswordlist=JdbcTemplateEx.getInstance().find(sql);
			Iterator iter=userpasswordlist.iterator();
			for(int i=0;i<userpasswordlist.size();i++){
				Map map=(Map) userpasswordlist.get(i);
				HisPWD=(String) map.get("PASS_WORD");
				if(HisPWD.equals(NewPWD)){//判断历史密码是否与提交密码一致
					this.setTransientVar("ajaxString","N");
					return this.actViewDetail();
				}
			}
		}catch(Exception e){
			logger.error("出现异常", e);
			this.setTransientVar("ajaxString","E");
		}
		return this.actViewDetail();
	 }

	/**
	 * add by wusj
	 * 修改手机号
	 */
	public Object actSavePhoneNum(){
		String userId=  (String) this.getHttpSession().getAttribute("username");
		String phoneNum=request("phoneNum").stringValue();

		if(StringUtils.isNullOrEmpty(userId)){
			throw Exceptions.code("用户为空");
		}
		User user = (User)this.getEntityDao().getEntity(userId);
		user.setPhoneNum(phoneNum);
		HibernateTemplateEx.getInstance().update(user);

		HibernateTemplateEx.getInstance().flush();
		HibernateTemplateEx.getInstance().clear();
		return this.actViewDetail(userId);

	}
 }
	
	