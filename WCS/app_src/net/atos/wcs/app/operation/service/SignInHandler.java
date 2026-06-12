package net.atos.wcs.app.operation.service;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

import org.hibernate.HibernateException;
import org.hibernate.Session;

import net.atos.wcs.entity.appinfo.AppRoute;
import net.atos.wcs.entity.appinfo.UserSign;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.EntityDao;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.utils.DateUtils;

@SuppressWarnings({"unchecked","rawtypes"})
public class SignInHandler extends EntityDao {
	public static final String TYPE_CHECKIN ="C";
	public static final String TYPE_SIGNIN ="S";
	public static final String TYPE_CHECKOUT ="O";
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private static SignInHandler inst = null;
	private static Object obj = new Object();
	
	public static SignInHandler getInstance(){
		if(inst == null){
			synchronized (obj) {
				if(inst == null)
					inst = new SignInHandler();
			}
		}
		return inst;
	}

	public Map singin(final String userId,final String currRouteId,final String type,final String taskLineId, double longitude,
			double latitude, String signAddress, String memoContent,final Double currDistance, final String flag) {
		final UserSign sign = new UserSign();
		final Map m = new HashMap();
		//sign.setCurrState("Y");
		sign.setLatitude(latitude);
		sign.setLongitude(longitude);
		sign.setMemoContent(memoContent);
		sign.setSignAddress(signAddress);
		sign.setType(type);
		
		sign.setSignDate(DateUtils.getBusinessDate("0001"));
		sign.setUserId(userId);
		//允许多次签入，签入前将当天已经的签入的currState更新
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
			public Object doInHibernate(Session session) throws HibernateException {
				Serializable id =HibernateTemplateEx.getInstance().save(sign);
				if(TYPE_CHECKIN.equals(type)){//新增一个行程，设置行程的起点id为签到id
					AppRoute r = new AppRoute();
					r.setUserId(userId);
					r.setCreateDate(DateUtils.getBusinessDate("0001"));
					r.setStartSignId(id.toString());
					r.setFlag(flag);
					Serializable routeId =HibernateTemplateEx.getInstance().save(r);
					m.put("currRouteId", routeId.toString());
					
				}else if(TYPE_SIGNIN.equals(type)){
					//签到时，先更新上一个行程的结束id为签到id，计算里程，然后新增一个行程，设置行程的起点id为签到id
					AppRoute r1 = getCurrAppRoute(currRouteId);
					if(r1!=null){
						r1.setEndSignId(id.toString());
						r1.setDistance(currDistance);//里程
						r1.setTaskLineId(taskLineId);
						r1.setFlag(flag);
						r1.setUpdateDate(DateUtils.getBusinessDate("0001"));
						HibernateTemplateEx.getInstance().update(r1);
					}
					AppRoute r = new AppRoute();
					r.setUserId(userId);
					r.setCreateDate(DateUtils.getBusinessDate("0001"));
					r.setStartSignId(id.toString());
					r.setFlag(flag);
					Serializable routeId =HibernateTemplateEx.getInstance().save(r);
					m.put("currRouteId", routeId.toString());
				}
				HibernateTemplateEx.getInstance().flush();
				HibernateTemplateEx.getInstance().clear();
				return null;
			}

		});
		return m;
	}
	
	public void checkOut(String userId,final String currRouteId,final String taskLineId, double longitude,
			double latitude, String signAddress, String memoContent,final double currDistance,final String flag) {
		final UserSign sign = new UserSign();
		sign.setLatitude(latitude);
		sign.setLongitude(longitude);
		sign.setMemoContent(memoContent);
		sign.setSignAddress(signAddress);
		sign.setType(TYPE_CHECKOUT);
		
		sign.setSignDate(DateUtils.getBusinessDate("0001"));
		sign.setUserId(userId);
		//允许多次签入，签入前将当天已经的签入的currState更新
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
			public Object doInHibernate(Session session) throws HibernateException {
				Serializable id =HibernateTemplateEx.getInstance().save(sign);
				
				AppRoute r1 = getCurrAppRoute(currRouteId);
				if(r1!=null){
					r1.setEndSignId(id.toString());
					r1.setDistance(currDistance);//里程
					r1.setTaskLineId(taskLineId);
					r1.setUpdateDate(DateUtils.getBusinessDate("0001"));
					r1.setFlag(flag);
					HibernateTemplateEx.getInstance().update(r1);
				}
				HibernateTemplateEx.getInstance().flush();
				HibernateTemplateEx.getInstance().clear();
				return null;
			}
		});
	}
	public AppRoute getCurrAppRoute(String currRouteId) {
		return (AppRoute) HibernateTemplateEx.getInstance().get(AppRoute.class, currRouteId);
	}

}
