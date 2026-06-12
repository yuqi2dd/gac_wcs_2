package workbench.core.web.struts;

import java.io.IOException;  
  


import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Properties;

import javax.servlet.Filter;  
import javax.servlet.FilterChain;  
import javax.servlet.FilterConfig;  
import javax.servlet.ServletException;  
import javax.servlet.ServletRequest;  
import javax.servlet.ServletResponse;  
import javax.servlet.http.HttpServletRequest;  
import javax.servlet.http.HttpServletResponse;

import net.atos.wcs.task.TaskConstant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import workbench.utils.PropertiesFileUtil;

public class XssAndSqlFilter implements Filter {  
	 
	private static final Logger LOG = LoggerFactory.getLogger(XssAndSqlFilter.class);	
	private static List<String> whiteList = null;;


	static {
		try {
			Properties props = PropertiesFileUtil.loadProperties("Interface.properties", 5);
			String list = props.getProperty("WHITE_LIST");
			if(list!=null){
			// 读取白名单列表
				
			whiteList = Arrays.asList(list.split(","));
			}else{
				LOG.error("未加载到白名单");
			}
		} catch (Exception e) {
			LOG.error("加载失败",e);
		}
	}
	
    @Override  
    public void destroy() {  
        // TODO Auto-generated method stub  
  
    }  
    boolean isWhite(String host) {
		if (whiteList == null || whiteList.size() == 0) {
			return true;
		}
		for (String str : whiteList) {
			if (str != null && str.equals(host)) {
				return true;
			}
		}
		return false;
	}

    @Override  
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain) throws IOException, ServletException {  
    	HttpServletRequest request = (HttpServletRequest) req;
		HttpServletResponse response = (HttpServletResponse) res;

		// 头攻击检测
		String requestHost = request.getHeader("host");
		String ipAddress = request.getHeader("X-Forwarded-For");
		String referer = request.getHeader("Referer");
		String userAgent = request.getHeader("user-agent");
//		LOG.info("-----------------X-Forwarded-For:"+ipAddress);
		if (ipAddress == null || ipAddress.isEmpty()) {
			// 如果X-Forwarded-For不存在，尝试获取远程地址
			ipAddress = request.getRemoteAddr();
		} else {
			// X-Forwarded-For可能包含多个IP地址，通常是客户端IP和第一个代理的IP
			// 这里我们取第一个IP地址作为客户端的真实IP
			ipAddress = ipAddress.split(",")[0];
		}
		if (requestHost != null && !isWhite(requestHost)) {
			LOG.error("host error:"+requestHost);
			response.sendError(403);
			return;
		}
		LOG.info("-----------------requestHost="+requestHost + ",ipAddress=" + ipAddress + ",referer=" + referer + ",userAgent=" + userAgent);

		//修复漏洞：跨站点伪造请求（CSRF）
		String uri = request.getRequestURI();
		if(uri.indexOf("index.jsp")==-1){

			String mcpIp = TaskConstant.props.getProperty("MCP_IP");
			if(userAgent.indexOf("workBenchWCS")==-1 && mcpIp.indexOf(ipAddress)==-1){//浏览器进来的请求才做以下校验，app进来的 和 mcp进来的则跳过
				if(referer!=null){
					int hostIndex = referer.indexOf("//"+ requestHost +"/");
					if (hostIndex<0 || hostIndex>10){
						LOG.error("referer error:"+referer);
						response.sendError(403);
						return;
					}
				}else{
					LOG.error("referer error:"+referer);
					response.sendError(403);
					return;
				}
			}
		}

		//修复漏洞：缺少“X-XSS-Protection”头
		response.setHeader("X-XSS-Protection","1; mode=block");
		//修复漏洞：X-Frame-Options Header未配置
		response.setHeader("X-Frame-Options","SAMEORIGIN");
		//修复漏洞：X-Content-Type-Options Header未配置
		response.setHeader("X-Content-Type-Options","nosniff");
    	XssAndSqlHttpServletRequestWrapper xssRequest = new XssAndSqlHttpServletRequestWrapper(request);  
        chain.doFilter(xssRequest, response);  
    }  
  
    @Override  
    public void init(FilterConfig arg0) throws ServletException {  
        // TODO Auto-generated method stub  
  
    }
}
