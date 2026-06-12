package workbench.utils;

import java.io.*;
import java.net.URI;
import java.net.URL;
import java.net.UnknownHostException;
import java.util.List;
import java.util.concurrent.TimeUnit;

import javax.net.ssl.SSLException;

import net.atos.wcs.task.TaskConstant;
import org.apache.commons.lang.StringUtils;
import org.apache.http.HttpEntity;
import org.apache.http.HttpEntityEnclosingRequest;
import org.apache.http.HttpRequest;
import org.apache.http.NameValuePair;
import org.apache.http.client.HttpRequestRetryHandler;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.protocol.HttpClientContext;
import org.apache.http.conn.ConnectTimeoutException;
import org.apache.http.entity.ByteArrayEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.impl.client.LaxRedirectStrategy;
import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;
import org.apache.http.protocol.HttpContext;
import org.apache.http.util.EntityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public class HttpUtils {
	private static PoolingHttpClientConnectionManager httpClientConnectionManager=null;
	private static HttpUtils _inst = null;
	private static Object _obj = new Object();
	private final static Logger logger = LoggerFactory.getLogger(HttpUtils.class);
	
	public static HttpUtils getInstance(){
		if(_inst == null){
			synchronized (_obj) {
				if(_inst == null)
					_inst = new HttpUtils();
			}
		}
		return _inst;
	}
	public HttpUtils(){
		initHttpClient();
	}
	private int HTTPCLIENT_CONNECTION_COUNT = 300;
	private int HTTPCLIENT_MAXPERROUTE_COUNT =300;
	private int HTTPCLIENT_CONNECT_TIMEOUT = 15000;
	private int HTTPCLIENT_SOCKET_TIMEOUT = 15000;
	private String DEFAULT_CHARSET = "UTF-8";
	public void initHttpClient(){  
		//创建httpclient连接池  
        httpClientConnectionManager = new PoolingHttpClientConnectionManager();  
        //设置连接池最大数量  
        httpClientConnectionManager.setMaxTotal(HTTPCLIENT_CONNECTION_COUNT);  
        //设置单个路由最大连接数量  
        httpClientConnectionManager.setDefaultMaxPerRoute(HTTPCLIENT_MAXPERROUTE_COUNT);  
    }  
	//请求重试机制  
    HttpRequestRetryHandler myRetryHandler = new HttpRequestRetryHandler() {  
        public boolean retryRequest(IOException exception, int executionCount, HttpContext context) {  
        	if (executionCount >= 3) {  
        		// 超过三次则不再重试请求  
        		return false;  
        	}  
        	if (exception instanceof InterruptedIOException) {  
        		// Timeout  
        		return false;  
        	}  
        	if (exception instanceof UnknownHostException) {  
                  // Unknown host  
        		return false;  
        	}  
        	if (exception instanceof ConnectTimeoutException) {  
                  // Connection refused  
        		return false;             
        	} 
            if (exception instanceof SSLException) {  
                // SSL handshake exception  
                return false;  
            }    
            HttpClientContext clientContext = HttpClientContext.adapt(context);  
            HttpRequest request = clientContext.getRequest();  
            boolean idempotent = !(request instanceof HttpEntityEnclosingRequest);  
            if (idempotent) {  
                // Retry if the request is considered idempotent  
                return true;  
            }  
            return false;  
        }  
    };  
    
    public CloseableHttpClient getHttpClient(){       
    	// 创建全局的requestConfig
        RequestConfig requestConfig = RequestConfig.custom()  
                .setConnectTimeout(HTTPCLIENT_CONNECT_TIMEOUT)  
                .setSocketTimeout(HTTPCLIENT_SOCKET_TIMEOUT).build();   
           //     .setCookieSpec(BEST_MATCH).
     // 声明重定向策略对象 
        LaxRedirectStrategy redirectStrategy = new LaxRedirectStrategy();

        CloseableHttpClient httpClient = HttpClients.custom().setConnectionManager(httpClientConnectionManager)  
                                                    .setDefaultRequestConfig(requestConfig)  
                                                    .setRedirectStrategy(redirectStrategy)  
                                                    .setRetryHandler(myRetryHandler)  
                                                    .build();     
        return httpClient;   
    }  
    public String getString(String urlString)throws Exception{
    	return getString(urlString,DEFAULT_CHARSET);
    }
    public String postJSONString(String urlString,List param)throws Exception{
    	return postJSONString(urlString,param,DEFAULT_CHARSET);
    }
    public String postJSONString(String urlString,List param ,String charSet)throws Exception{
    	String src = ""; 
    	if(null==urlString || urlString.isEmpty() || !urlString.startsWith("http")){
    		return null;  
        }
    	CloseableHttpResponse response = null;  
        HttpPost httpPost = null;
        urlString = urlString.trim();
        CloseableHttpClient c = null ;
        try{
            URL url = new URL(urlString); 
            URI uri = new URI(url.getProtocol(),url.getAuthority(), url.getPath(), url.getQuery(), null);  
            httpPost = new HttpPost(uri);
            //调用短信验证码接口需要用Request Body方式，并额外添加请求头信息 by wusj 2020-8
            if(urlString.equals(TaskConstant.props.getProperty("SEND_VALIDCODE_URL"))||urlString.equals(TaskConstant.props.getProperty("CHECK_VALIDCODE_URL"))) {
                httpPost.addHeader("originKey", TaskConstant.props.getProperty("ORIGIN_KEY"));
                httpPost.addHeader("originSecret", TaskConstant.props.getProperty("ORIGIN_SECRET"));
                ByteArrayEntity entity = null;
                try {
                    entity = new ByteArrayEntity(param.get(0).toString().getBytes(charSet));
                    entity.setContentType("application/json");
                } catch (UnsupportedEncodingException e) {
                    logger.error("调用短信验证码接口发起http请求,封装请求body时出现异常。", e);
                    throw new RuntimeException("调用短信验证码接口发起http请求,封装请求body时出现异常。", e);
                }
                httpPost.setEntity(entity);
            }else if(urlString.equals(TaskConstant.props.getProperty("WAIVE_SYN_URL"))) {
                ByteArrayEntity entity = null;
                try {
                    entity = new ByteArrayEntity(param.get(0).toString().getBytes(charSet));
                    entity.setContentType("application/json");
                } catch (UnsupportedEncodingException e) {
                    logger.error("调用息费减免同步接口发起http请求,封装请求body时出现异常。", e);
                    throw new RuntimeException("调用息费减免同步接口发起http请求,封装请求body时出现异常。", e);
                }
                httpPost.setEntity(entity);
            }else if(urlString.equals(TaskConstant.props.getProperty("WRITEOFF_TOKEN_URL")) || urlString.equals(TaskConstant.props.getProperty("WRITEOFF_SYN_URL"))) {
                if(urlString.equals(TaskConstant.props.getProperty("WRITEOFF_SYN_URL"))){
                    httpPost.addHeader("token", param.get(1).toString());
                }
                ByteArrayEntity entity = null;
                try {
                    entity = new ByteArrayEntity(param.get(0).toString().getBytes(charSet));
                    entity.setContentType("application/json");
                } catch (UnsupportedEncodingException e) {
                    logger.error("调用核销后还款同步接口发起http请求,封装请求body时出现异常。", e);
                    throw new RuntimeException("调用核销后还款同步接口发起http请求,封装请求body时出现异常。", e);
                }
                httpPost.setEntity(entity);
            }else if(urlString.equals(TaskConstant.props.getProperty("CORE_BATCH_IMPORT_POST_URL"))) {
                ByteArrayEntity entity = null;
                try {
                    entity = new ByteArrayEntity(param.get(0).toString().getBytes(charSet));
                    entity.setContentType("application/json");
                } catch (UnsupportedEncodingException e) {
                    logger.error("调用核心批量入账接口发起http请求,封装请求body时出现异常。", e);
                    throw new RuntimeException("调用核心批量入账接口发起http请求,封装请求body时出现异常。", e);
                }
                httpPost.setEntity(entity);
            }else if(urlString.equals(TaskConstant.props.getProperty("CORE_BATCH_IMPORT_GET_URL"))) {
                ByteArrayEntity entity = null;
                try {
                    entity = new ByteArrayEntity(param.get(0).toString().getBytes(charSet));
                    entity.setContentType("application/json");
                } catch (UnsupportedEncodingException e) {
                    logger.error("调用核心批量入账查询接口发起http请求,封装请求body时出现异常。", e);
                    throw new RuntimeException("调用核心批量入账查询接口发起http请求,封装请求body时出现异常。", e);
                }
                httpPost.setEntity(entity);
            }else if(urlString.equals(TaskConstant.props.getProperty("VIRTUAL_ACCOUNT_URL"))) {
                ByteArrayEntity entity = null;
                try {
                    httpPost.addHeader("traceid", param.get(1).toString());
                    httpPost.addHeader("signature", param.get(2).toString());
                    entity = new ByteArrayEntity(param.get(0).toString().getBytes(charSet));
                    entity.setContentType("application/json");
                } catch (UnsupportedEncodingException e) {
                    logger.error("虚拟账号查询接口发起http请求,封装请求body时出现异常。", e);
                    throw new RuntimeException("虚拟账号查询接口发起http请求,封装请求body时出现异常。", e);
                }
                httpPost.setEntity(entity);
            }else if(StringUtils.isNotBlank(TaskConstant.props.getProperty("HOST")) && urlString.indexOf(TaskConstant.props.getProperty("HOST"))>-1) {
                ByteArrayEntity entity = null;
                try {
                    entity = new ByteArrayEntity(param.get(0).toString().getBytes(charSet));
                    entity.setContentType("application/json");
                } catch (UnsupportedEncodingException e) {
                    logger.error("调用CC接口,封装请求body时出现异常。url=" + urlString, e);
                    throw new RuntimeException("调用CC接口,封装请求body时出现异常。url=" + urlString, e);
                }
                httpPost.setEntity(entity);
            }else{
                UrlEncodedFormEntity e =  new UrlEncodedFormEntity(param);
                httpPost.setEntity(e);
            }
//            httpPost.addHeader("Accept", "application/json");  
//            httpPost.addHeader("Content-type", "application/x-www-form-urledncoded");  
//            httpPost.addHeader("Connection","keep-alive");  
//            httpPost.addHeader("Accept-Encoding", "gzip, deflate");  
            c = getHttpClient();

            response = c.execute(httpPost);  
            if(response.getStatusLine().getStatusCode()==200){
            	HttpEntity entity = response.getEntity();
            	src = EntityUtils.toString(entity,charSet);
                EntityUtils.consume(entity);
            }else{
            	logger.error("请求响应异常，StatusCode："+response.getStatusLine().getStatusCode());
            	throw new Exception("httpStatusEorr:"+response.getStatusLine().getStatusCode());
            }
        } catch(Exception e){
        	logger.error("httpUtil exception "+e.getMessage()+",url="+urlString,e);
            throw e;
        }finally{  
        	
            if(httpPost!=null){
            	httpPost.abort();
            }
            if(response != null){  
                try {  
                    response.close();  
                } catch (IOException e) {  
                    logger.error("连接关闭异常："+e.getMessage(),e);
                }
            }
       
        }  
        return src;  
    }
    
    public String postString(String urlString,List<NameValuePair> param)throws Exception{
    	return postString(urlString,param,DEFAULT_CHARSET);
    }
    public String postString(String urlString,List<NameValuePair> param ,String charSet)throws Exception{
    	String src = ""; 
    	if(null==urlString || urlString.isEmpty() || !urlString.startsWith("http")){
    		return null;  
        }
    	CloseableHttpResponse response = null;  
        HttpPost httpPost = null;
        urlString = urlString.trim();
        CloseableHttpClient c = null ;
        try{
            URL url = new URL(urlString); 
            URI uri = new URI(url.getProtocol(),url.getAuthority(), url.getPath(), url.getQuery(), null);  
            httpPost = new HttpPost(uri);
            UrlEncodedFormEntity e =  new UrlEncodedFormEntity(param,charSet);
            httpPost.setEntity(e);  
            c = getHttpClient();
            response = c.execute(httpPost);  
            if(response.getStatusLine().getStatusCode()==200){
            	HttpEntity entity = response.getEntity();
            	src = EntityUtils.toString(entity,charSet);
                EntityUtils.consume(entity);
            }else{
            	logger.error("请求响应异常，StatusCode："+response.getStatusLine().getStatusCode());
            	throw new Exception("httpStatusEorr:"+response.getStatusLine().getStatusCode());
            }
        } catch(Exception e){
        	logger.error("httpUtil exception "+e.getMessage(),e);
            throw e;
        }finally{  
        	
            if(httpPost!=null){
            	httpPost.abort();
            }
            if(response != null){  
                try {  
                    response.close();  
                } catch (IOException e) {  
                    logger.error("连接关闭异常："+e.getMessage(),e);
                }
            }
       
        }  
        return src;  
    }
    public String getString(String urlString,String charSet)throws Exception{
    	String src = ""; 
    	if(null==urlString || urlString.isEmpty() || !urlString.startsWith("http")){//濡傛灉urlString涓簄ull鎴栬?urlString涓虹┖锛屾垨urlString闈瀐ttp寮?ご锛岃繑鍥瀞rc绌哄?  
            return null;  
        }
    	 //鍒涘缓response  
        CloseableHttpResponse response = null;  
        HttpGet httpGet = null;  
        urlString = urlString.trim();  
        CloseableHttpClient c = null ;
        try{
            URL url = new URL(urlString); 
            URI uri = new URI(url.getProtocol(),url.getAuthority(), url.getPath(), url.getQuery(), null);  
            httpGet = new HttpGet(uri);
            c = getHttpClient();
            response = c.execute(httpGet);  
            if(response.getStatusLine().getStatusCode()==200){;  
           		HttpEntity entity = response.getEntity();
            	src = EntityUtils.toString(entity,charSet);
                EntityUtils.consume(entity);
            }else{
            	logger.error("请求响应异常，StatusCode："+response.getStatusLine().getStatusCode());
            	throw new Exception("httpStatusEorr:"+response.getStatusLine().getStatusCode());
            }
        } catch(Exception e){
        	logger.error("httpUtil exception "+e.getMessage(),e);
            throw e;
        }finally{  
        	
            if(httpGet!=null){
            	httpGet.abort();
            }
            if(response != null){  
                try {  
                    response.close();  
                } catch (IOException e) {  
                    logger.error("连接关闭异常："+e.getMessage(),e);
                }
            }
       
        }  
          
        return src;  
    }
    public String getJSONString(String urlString)throws Exception{  
    	return getJSONString(urlString,DEFAULT_CHARSET);
    }
    public String getJSONString(String urlString,String charSet)throws Exception{  
        String src = "";  
        if(null==urlString || urlString.isEmpty() || !urlString.startsWith("http")){//濡傛灉urlString涓簄ull鎴栬?urlString涓虹┖锛屾垨urlString闈瀐ttp寮?ご锛岃繑鍥瀞rc绌哄?  
            return null;  
        }
        CloseableHttpResponse response = null;  
        HttpGet httpGet = null;  
        urlString = urlString.trim();
        CloseableHttpClient c = null ;
        try{
            URL url = new URL(urlString); 
            URI uri = new URI(url.getProtocol(),url.getAuthority(), url.getPath(), url.getQuery(), null);  
            httpGet = new HttpGet(uri);  
            //璁剧疆璇锋眰澶? 
            httpGet.addHeader("Accept", "application/json");  
            httpGet.addHeader("Content-type", "application/x-java-serialized-object");  
            httpGet.addHeader("Connection","keep-alive");  
            httpGet.addHeader("Accept-Encoding", "gzip, deflate");  
            c = getHttpClient();
            response = c.execute(httpGet);  
            
            if(response.getStatusLine().getStatusCode()==200){;  
            	HttpEntity entity = response.getEntity();
            	src = EntityUtils.toString(entity, charSet);
                EntityUtils.consume(entity);
            }else{
            	logger.error("请求响应异常，StatusCode："+response.getStatusLine().getStatusCode());
            	throw new Exception("httpStatusEorr:"+response.getStatusLine().getStatusCode());
            }
        } catch(Exception e){
        	logger.error("httpUtil exception "+e.getMessage(),e);
            throw e;
        }finally{  
        	
            if(httpGet!=null){
            	httpGet.abort();
            }
            if(response != null){  
                try {  
                    response.close();  
                } catch (IOException e) {  
                    logger.error("连接关闭异常："+e.getMessage(),e);
                }
            }
       
        }  
          
        return src;  
    }  

    public void IdleConnection(){
    	if(httpClientConnectionManager!=null){
    		httpClientConnectionManager.closeExpiredConnections();
    		// Optionally, close connections
    		// that have been idle longer than 30 sec
    		httpClientConnectionManager.closeIdleConnections(30, TimeUnit.SECONDS);
    	}
    }
    public File downFile(String urlString,String path ,String filename) throws Exception{
    	return downFile(urlString, path, filename, DEFAULT_CHARSET);
    }
    public File downFile(String urlString,String path ,String filename,String charSet) throws Exception{
    	 if(null==urlString || urlString.isEmpty() || !urlString.startsWith("http")){  
             return null;  
         }
    	 CloseableHttpResponse response = null;  
         HttpGet httpGet = null;  
         urlString = urlString.trim(); 
         CloseableHttpClient c = null ;
         InputStream is  = null;
         FileOutputStream fos = null;
         File file =null;
         try{
             URL url = new URL(urlString); 
             URI uri = new URI(url.getProtocol(),url.getAuthority(), url.getPath(), url.getQuery(), null);  
             httpGet = new HttpGet(uri);
             c = getHttpClient();
             response = c.execute(httpGet);  
             if(response.getStatusLine().getStatusCode()==200){;  
            		HttpEntity entity = response.getEntity();
            		is =entity.getContent();
            		file = new File(path,filename);
            		fos = new FileOutputStream(file); 
            		byte[] buffer = new byte[4096];
                    int len = -1;
                    while((len = is.read(buffer) )!= -1){
                        fos.write(buffer, 0, len);
                    }
            		EntityUtils.consume(entity);
             }else{
             	logger.error("请求响应异常，StatusCode："+response.getStatusLine().getStatusCode());
             	throw new Exception("httpStatusEorr:"+response.getStatusLine().getStatusCode());
             }
         } catch(Exception e){
         	logger.error("httpUtil exception "+e.getMessage(),e);
         	if(file!=null){
         		org.apache.commons.io.FileUtils.deleteQuietly(file);
         	}
            throw e;
         }finally{  
         	
        	 if(fos!=null){
        		 try {  
        			 fos.close();  
                 } catch (IOException e) {  
                     logger.error("关闭文件流异常："+e.getMessage(),e);
                 }
        	 }
        	 if(is!=null){
        		 try {  
        			 is.close();  
                 } catch (IOException e) {  
                     logger.error("关闭输入流异常："+e.getMessage(),e);
                 }
        	 }
             if(httpGet!=null){
             	httpGet.abort();
             }
             if(response != null){  
                 try {  
                     response.close();  
                 } catch (IOException e) {  
                     logger.error("连接关闭异常："+e.getMessage(),e);
                 }
             }
         }  
         return file;
    }
}
