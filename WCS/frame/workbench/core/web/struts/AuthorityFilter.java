package workbench.core.web.struts;

import net.sf.json.JSONArray;
import org.apache.commons.lang.StringUtils;
import org.apache.ecs.html.S;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.exceptions.global.exceptions.Exceptions;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AuthorityFilter implements Filter {

	private static final Logger logger = LoggerFactory.getLogger(AuthorityFilter.class);

    @Override
    public void destroy() {
        // TODO Auto-generated method stub

    }

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain) throws IOException, ServletException {
    	HttpServletRequest request = (HttpServletRequest) req;
		HttpServletResponse response = (HttpServletResponse) res;

		//获取请求的页面
		String url=request.getRequestURI().replace("//", "/").replace(request.getContextPath()+"/", "");
		//获取请求的类
		String action=request.getParameter("objectName");
		//获取请求方法
		String method=request.getParameter("objectEvent");
        String userId=""+request.getSession(true).getAttribute("username");

		//处理SQL注入	2023-07
		String queryString = request.getQueryString(); //获取请求参数
		if (queryString != null) {
			String completeUri = url + "?" + queryString; //将请求参数拼接在URI后面
			if(this.hasInjection(completeUri)){
				logger.error("Illegal injection,url=" + completeUri);
				response.getWriter().print("<b><font color='#FF0000'>警告：禁止非法注入</font></b>");
				throw Exceptions.code("非法注入！");
			}
		}

		if(isAppModel_notLeader(action,method)){
		    if(StringUtils.isNotBlank(userId)){
		        this.dealAppIllegal(request,userId,"N");
            }
        }else if(isAppModel_leader(action,method)){
            if(StringUtils.isNotBlank(userId)){
                this.dealAppIllegal(request,userId,"Y");
            }
        }else{
            String modelId = "";
            String extParam = "";
            if("DataSelector".equals(action) && "QueryTable".equals(method)){
                extParam = "&tableId=" + request.getParameter("tableId");
                modelId = this.getModelId(url, action, method, extParam);
            }else if ("TemplateMG".equals(action) && "Query".equals(method)){
                extParam = "&contentType=" + request.getParameter("contentType");
                modelId = this.getModelId(url, action, method, extParam);
            }else if ("base/systemcode/syatem_entity_manage.jsp".equals(url)){
                modelId = this.getModelId(url, null, null, null);
            }else if("OutImportExport".equals(action) && "PreImport".equals(method)){

            }else{
                modelId = this.getModelId(url, action, method, extParam);
            }

            if(StringUtils.isNotBlank(modelId)){
                //获取当前岗位
                String positionId=""+request.getSession(true).getAttribute("positionId");
                if(this.checkValid(modelId, positionId)){

                }else{
                    String loginfo="用户："+userId+"在进行越权操作!";
                    //没有权限，抛出错误
                    response.getWriter().print("<b><font color='#FF0000'>警告：禁止越权操作,请切换相应权限的模块或岗位</font></b>");
                    response.getWriter().print("<br/>");
//				response.getWriter().print(loginfo);
                    logger.info(loginfo + ",模块ID:" + modelId + "页面:"+url+",类："+action+",方法："+method);
                    throw Exceptions.code("越权访问！");
                }
            }
        }


        chain.doFilter(request, response);
    }

    @Override  
    public void init(FilterConfig arg0) throws ServletException {  
        // TODO Auto-generated method stub  
  
    }

    //判断是否只能（非主管角色的）app用户可访问的接口
    private boolean isAppModel_notLeader(String action, String event){
        boolean result = false;
        if("AppTaskManager".equals(action) && ("QueryTaskList".equals(event) || "GetAddressInfo".equals(event))){//我的任务
            result = true;
        }else if("AppRoutePlan".equals(action)){//我的工作
            result = true;
        }else if("AppCfvFeeManager".equals(action) && "GetFeeByRoute".equals(event)){//费用
            result = true;
        }else if("AppTrack".equals(action) && "QueryRoute".equals(event)){//我的行程
            result = true;
        }else if("AppTrack".equals(action) && "GetWorkTime".equals(event)){//签入签出
            result = true;
        }

        return result;
    }

    //判断是否只能（主管角色的）app用户可访问的接口
    private boolean isAppModel_leader(String action, String event){
        boolean result = false;
        if("AppFeeWaiveOff".equals(action)){//费用减免
            result = true;
        }else if("AppCfvFeeManager".equals(action) && "MonitorCfvFee".equals(event)){//工作监控
            result = true;
        }else if("AppTaskMonitor".equals(action) && "CFVMonitor".equals(event)){//主管监控
            result = true;
        }else if("AppTrack".equals(action) && "GetTrackUser".equals(event)){//实时监控
            result = true;
        }

        return result;
    }

    private void dealAppIllegal(HttpServletRequest request, String userId, String isLeader){
        SQL sql = SQL.begin().sql("SELECT USER_ID FROM SM_TERMINAL_USER WHERE IS_VALID ='Y' AND IS_LEADER = ? AND USER_ID = ?",isLeader,userId).end();
        List resultlist = JdbcTemplateEx.getInstance().find(sql);
        if(resultlist == null || resultlist.size()==0){
            Map result = new HashMap();
            result.put("state", "000");
            result.put("data", "illegal access!");
            JSONArray jsonArray  = JSONArray.fromObject(result);
            String json = jsonArray.toString();
            request.setAttribute("ajaxString", json);
            logger.info("APP越权访问！userId=" + userId + "，isLeader="+isLeader);
            throw Exceptions.code("APP越权访问！");
        }
    }

    private String getModelId(String url, String action, String method, String extParam){
    	String modelId = null;
    	String searchUrl = url + "?objectName="+ action +"&objectEvent=" + method + extParam;
    	if(StringUtils.isNotBlank(url) && StringUtils.isBlank(action)){
			searchUrl = url;
		}

		SQL sql = SQL.begin().sql("SELECT model_id FROM SM_MODEL WHERE MODEL_URL LIKE '%"+ searchUrl +"%'").end();
		List resultlist = JdbcTemplateEx.getInstance().find(sql);
		if(resultlist != null && resultlist.size()>0){
			modelId = ((Map)resultlist.get(0)).get("model_id").toString();
		}

    	return modelId;
	}

	private boolean checkValid(String modelId, String positionId){
    	boolean result = false;
		SQL sql = SQL.begin().sql("SELECT model_id FROM SM_ROLE_MODEL srm ,SM_ROLE_POSITION srp WHERE srm.ROLE_ID = srp.ROLE_ID AND srp.POSITION_ID = ? and srm.model_id = ?", positionId,modelId).end();
		List resultlist = JdbcTemplateEx.getInstance().find(sql);
		if(resultlist != null && resultlist.size()>0){
			result = true;
		}

    	return result;
	}

	private boolean hasInjection(String url){
    	boolean result = false;
    	if(url.contains("'")){
    		result = true;
		}else if(url.contains("\"")){
			result = true;
		}else if(url.contains("\'")){
			result = true;
		}else if(url.contains("(") && !url.contains("signAddress=")){
			result = true;
		}else if(url.contains(")") && !url.contains("signAddress=")){
			result = true;
//		}else if(url.contains(";")){
//			result = true;
		}else if(url.contains("--")){
			result = true;
		}else if(url.contains("+") && !url.contains("objectName=SystemParam&")){
			result = true;
//		}else if(url.toLowerCase().contains("select")){
//			result = true;
		}else if(url.toLowerCase().contains("drop")){
			result = true;
		}else if(url.contains("%27")){
    		result = true;
		}else if(url.contains("%28")){
			result = true;
		}else if(url.contains("%29")){
			result = true;
		}else if(url.contains("%3B")){
			result = true;
		}else if(url.contains("%2D%2D")){
			result = true;
		}else if(url.contains("%2B")){
			result = true;
		}else if(url.contains("%73%65%6C%65%63%74")){
			result = true;
		}else if(url.contains("%64%72%6F%70")){
			result = true;
		}

		return result;
	}
}
