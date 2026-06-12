package workbench.utils;

import net.sf.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLConnection;
import java.security.SecureRandom;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.util.Map;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.KeyManager;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSession;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;

/**
 * http相关的一些方法
 */
public class HttpUtilByUrl {
	public final static String TYPE_FORM  = "application/x-www-form-urlencoded";  //键值对数据格式
	public final static String TYPE_JSON  = "application/json";		//json数据格式
	public final static String TYPE_XML  = "application/xml";   // XML数据格式
	public final static String TYPE_HTML  = "text/html";   // HTML数据格式
	public final static String TYPE_OCTET  = "application/octet-stream";   // 二进制流数据格式
	
	public static int httpReqTimeOut = 5;  //发送http、get请求的超时时间，默认5s，单位秒； cc-base InitLister里可以进行修改
	
	private static final SSLSocketFactory sslSocketFactory = initSSLSocketFactory();
	private static final TrustAnyHostnameVerifier trustAnyHostnameVerifier = new TrustAnyHostnameVerifier();
	private final static Logger logger = LoggerFactory.getLogger(HttpUtilByUrl.class);

	private static SSLSocketFactory initSSLSocketFactory() {
		try {
			TrustManager[] e = new TrustManager[] {new TrustAnyTrustManager( ) };
			SSLContext sslContext = SSLContext.getInstance("TLS");
			sslContext.init((KeyManager[]) null, e, new SecureRandom());
			return sslContext.getSocketFactory();
		} catch (Exception arg1) {
			logger.error("创建https连接工厂异常:"+arg1.getMessage(),arg1);
			throw new RuntimeException(arg1);
		}
	}
	
	private static class TrustAnyHostnameVerifier implements HostnameVerifier {
		private TrustAnyHostnameVerifier() {
		}

		public boolean verify(String hostname, SSLSession session) {
			return true;
		}
	}

	private static class TrustAnyTrustManager implements X509TrustManager {
		private TrustAnyTrustManager() {
		}

		public X509Certificate[] getAcceptedIssuers() {
			return null;
		}

		public void checkClientTrusted(X509Certificate[] chain, String authType) throws CertificateException {
		}

		public void checkServerTrusted(X509Certificate[] chain, String authType) throws CertificateException {
		}
	}

	/**
	 * 向指定URL发送GET方法的请求
	 * 
	 * @param url
	 *            发送请求的URL
	 * @param param
	 *            请求参数，请求参数应该是 name1=value1&name2=value2 的形式。
	 * @return URL 所代表远程资源的响应结果
	 */
	public static HttpResp sendGet(String url, String param, String charset) {
		if (StringUtils.isNullOrEmpty(charset)) {
			charset = "UTF-8";
		}

		HttpResp resp = new HttpResp();
		if (StringUtils.isNullOrEmpty(url)) {
			resp.setResult("请求URL不能为空!");
			return resp;
		}

		HttpURLConnection connection = null;
				
		String result = "";
		try {
			String urlNameString = joinGetUrl(url, param);

			// 打开和URL之间的连接
			connection = createConnection(urlNameString,"text/html;charset=" + charset,null);
			
			// 建立实际的连接
			connection.connect();
			// 获取所有响应头字段
			/**
			 * 
			 * Map<String, List<String>> map = connection.getHeaderFields(); //
			 * 遍历所有的响应头字段 for (String key : map.keySet()) {
			 * System.out.println(key + "--->" + map.get(key)); }
			 */
			resp.setCode(connection.getResponseCode());
			//获取响应
			result = readStrByCode(connection.getInputStream(), charset);
			resp.setResult(result);
		} catch (Exception e) {
			resp.setCode(500);
			resp.setResult("发送http请求异常:"+e.getMessage());
			logger.error("[HttpUtilByUrl.sendGet] 发送GET请求["+url+"]出错:"+e.getMessage(),e);
			return resp;
		}finally {
			if(connection!=null){
				connection.disconnect();
			}
		}
		return resp;
	}

	/**
	 * 从输入流里按指定字符集获取响应内容
	 * @param is
	 * @param charset
	 * @return
	 */
	public static String readStrByCode(InputStream is, String charset) {
		StringBuilder builder = new StringBuilder();
		BufferedReader reader = null;
		String line = "";
		try {
			reader = new BufferedReader(new InputStreamReader(is, charset));
			while ((line = reader.readLine()) != null) {
				builder.append(line);
			}
		} catch (Exception e) {
			logger.error("[HttpUtilByUrl.readStrByCode] 读取请求响应数据异常:"+e.getMessage(),e);
			try {
				reader.close();
			} catch (IOException e1) {
				logger.error("[HttpUtilByUrl.readStrByCode] 读取请求响应数据出错:"+e.getMessage(),e);
			}
		} finally {
			try {
				if(reader!=null){
					reader.close();
				}
			} catch (IOException e) {
				logger.error("[HttpUtilByUrl.readStrByCode] 关闭流异常:"+e.getMessage(),e);
			}
		}
		return builder.toString();
	}

	/**
	 * 将get请求的url和param拼接起来
	 * 
	 * @param url
	 * @param param
	 * @return
	 */
	private static String joinGetUrl(String url, String param) {

		String urlNameString = url;

		if (!StringUtils.isNullOrEmpty(param)) {
			if (url.indexOf("?") == -1 && !param.startsWith("&")) {
				urlNameString = url + "?" + param;
			} else if (url.indexOf("?") != -1 && !param.startsWith("&")) {
				urlNameString = url + "&" + param;
			}
		}

		return urlNameString;
	}
	
	
	/**
	 * 向指定URL发送GET方法的请求
	 * 
	 * @param url
	 *            发送请求的URL
	 * @param param
	 *            请求参数，请求参数应该是 name1=value1&name2=value2 的形式。
	 * @return URL 所代表远程资源的响应结果
	 */
	public static HttpResp sendGetStream(String url, String param, String charset,String dirPath,String fileName) {
		if (StringUtils.isNullOrEmpty(charset)) {
			charset = "UTF-8";
		}

		HttpResp resp = new HttpResp();
		if (StringUtils.isNullOrEmpty(url)) {
			resp.setResult("请求URL不能为空!");
			return resp;
		}

		HttpURLConnection connection = null;
				
		try {
			String urlNameString = joinGetUrl(url, param);

			// 打开和URL之间的连接
			connection = createConnection(urlNameString, "text/html;charset=" + charset, null);
			
			// 建立实际的连接
			connection.connect();
			// 获取所有响应头字段
			/**
			 * 
			 * Map<String, List<String>> map = connection.getHeaderFields(); //
			 * 遍历所有的响应头字段 for (String key : map.keySet()) {
			 * System.out.println(key + "--->" + map.get(key)); }
			 */
			resp.setCode(connection.getResponseCode());
			
			//得到输入流
	        InputStream inputStream = connection.getInputStream();  
	        //获取自己数组
	        byte[] getData = readInputStream(inputStream);    

	        //文件保存位置
	        File saveDir = new File(dirPath);
	        if(!saveDir.exists()){
	            saveDir.mkdir();
	        }
	        File file = new File(saveDir+File.separator+fileName);    
	        FileOutputStream fos = new FileOutputStream(file);     
	        fos.write(getData); 
	        if(fos!=null){
	            fos.close();  
	        }
	        if(inputStream!=null){
	            inputStream.close();
	        }
			resp.setResult(saveDir+File.separator+fileName);
		} catch (Exception e) {
			resp.setCode(500);
			resp.setResult("发送http请求异常:"+e.getMessage());
			logger.error("[HttpUtilByUrl.sendGet] 发送GET请求["+url+"]出错:"+e.getMessage(),e);
		}finally {
			if(connection!=null){
				connection.disconnect();
			}
		}
		return resp;
	}
	
	/**
     * 从输入流中获取字节数组
     * @param inputStream
     * @return
     * @throws IOException
     */
    public static  byte[] readInputStream(InputStream inputStream) throws IOException {  
        byte[] buffer = new byte[1024];  
        int len = 0;  
        ByteArrayOutputStream bos = new ByteArrayOutputStream();  
        while((len = inputStream.read(buffer)) != -1) {  
            bos.write(buffer, 0, len);  
        }  
        bos.close();  
        return bos.toByteArray();  
    }  
	
	
	/**
	 * 向指定 URL 发送POST方法的请求
	 * 
	 * @param url
	 *            发送请求的 URL
	 * @param param
	 *            请求参数，请求参数应该是 name1=value1&name2=value2 的形式。
	 * @return 所代表远程资源的响应结果
	 */
	public static HttpResp sendPost(String url, String param, String contentType) throws Exception {
		return sendPost(url, param, contentType,"UTF-8");
	}
	
	/**
	 * 向指定 URL 发送POST方法的请求
	 * 
	 * @param url 发送请求的 URL
	 * @param param 请求参数，请求参数应该是 name1=value1&name2=value2 的形式。
	 * @param contentType 发送请求内容。
	 * @return 所代表远程资源的响应结果
	 */
	public static HttpResp sendPost(String url, String param, String contentType,String charset) throws Exception {
		return sendPost(url,param,contentType,charset,charset);
	}

	/**
	 * 向指定 URL 发送POST方法的请求
	 * @param url 发送请求的 URL
	 * @param param 请求参数，请求参数应该是 name1=value1&name2=value2 的形式。
	 * @param contentType 发送请求内容。
	 * @param sendCharset 发送消息编码方式。
	 * @param receiveChartsent 接收消息编码方式。
	 * @return 所代表远程资源的响应结果
	 * 
	 */
	public static HttpResp sendPost(String url, String param, String contentType,String sendCharset,String receiveChartsent) throws Exception {
		return sendPost(url, null, param, contentType, sendCharset,receiveChartsent);
	}
	
	public static HttpResp sendPost(String url, Map<String, String> headers, String param, String contentType,String charset) throws Exception {
		return sendPost(url,headers,param,contentType,charset,charset);
	}
	
	public static HttpResp sendPost(String url, Map<String, String> headers, String param, String contentType,String sendCharset,String receiveChartsent) throws Exception {
		HttpResp resp = new HttpResp();
		PrintWriter out = null;
		BufferedReader in = null;
		InputStream inputStream = null;
		String result = "";
		HttpURLConnection conn = null;
		try {
			
			conn = createConnection(url,contentType,sendCharset);
			
			// 设置请求头信息
			if (headers!=null && !headers.isEmpty()) {
				for (Map.Entry<String, String> entry:headers.entrySet()) {
					conn.setRequestProperty(entry.getKey(), entry.getValue());
				}
			}
			
			conn.setRequestMethod("POST");
			
			conn.setConnectTimeout(httpReqTimeOut * 1000);
			conn.setReadTimeout(httpReqTimeOut * 1000);
			
			// 发送POST请求必须设置如下两行
			conn.setDoOutput(true);
			conn.setDoInput(true);
			// 获取URLConnection对象对应的输出流
			out = new PrintWriter(new OutputStreamWriter(conn.getOutputStream(), sendCharset)); 
			out.print(param);
			out.flush();

			int responseCode = conn.getResponseCode();  
			resp.setCode(responseCode);

			// 定义BufferedReader输入流来读取URL的响应
	    	if (responseCode == 200) {  
	    		inputStream = new BufferedInputStream(conn.getInputStream());
		   	} else {  
		   		inputStream = new BufferedInputStream(conn.getErrorStream()); 
		    }  
	    	in = new BufferedReader(new InputStreamReader(inputStream, receiveChartsent));
			String line;
			while ((line = in.readLine()) != null) {
				result += line;
			}
			
			resp.setResult(result);
		} catch (Exception e) {
			resp.setCode(500);
			resp.setResult("发送http请求异常:"+e.getMessage());
			logger.error("[HttpUtilByUrl.sendPost] 发送POST请求["+url+"]出错:"+e.getMessage(),e);
			throw e;
		}
		// 使用finally块来关闭输出流、输入流
		finally {
			try {
				if (out != null) {
					out.close();
				}
				if (inputStream != null) {
					in.close();
				}
				if (in != null) {
					in.close();
				}
				if (conn!=null){
					conn.disconnect();
				}
			} catch (IOException ex) {
				logger.error("[HttpUtilByUrl.sendPost] 发送POST关闭连接出错:"+ex.getMessage(),ex);
			}
		}
		return resp;
	}

	/**
	 * 根据URL创建Connection
	 * @param url
	 * @return
	 * @throws Exception 
	 */
	private static HttpURLConnection createConnection(String url,String contentType,String acceptCharset) throws Exception {
		try {
			HttpURLConnection conn = null;
			URL realUrl = new URL(url);
			// 打开和URL之间的连接
			URLConnection conn1 = realUrl.openConnection();
			if (conn1 instanceof HttpsURLConnection) {
//				((HttpsURLConnection)conn1).setSSLSocketFactory(sslSocketFactory);
				((HttpsURLConnection)conn1).setSSLSocketFactory(new TLSSocketConnectionFactory());
				((HttpsURLConnection)conn1).setHostnameVerifier(trustAnyHostnameVerifier);
			}
			conn = (HttpURLConnection) conn1;
			
			// 设置通用的请求属性
			conn.setRequestProperty("accept", "*/*");
			conn.setRequestProperty("connection", "Keep-Alive");
			conn.setRequestProperty("user-agent", "Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1;SV1)");
			conn.setRequestProperty("Cache-Control", "no-cache");
			if(!StringUtils.isNullOrEmpty(acceptCharset)){
				conn.setRequestProperty("Accept-Charset", acceptCharset);
			}
			if(!StringUtils.isNullOrEmpty(contentType)){
				conn.setRequestProperty("Content-Type", contentType);
			}
			
			conn.setConnectTimeout(httpReqTimeOut * 1000);
			conn.setReadTimeout(httpReqTimeOut * 1000);			
			
			return conn;
			
		} catch (Exception e) {
			logger.error("[HttpUtilByUrl.createConnection] 创建http连接["+url+"]出错:"+e.getMessage(),e);
			throw new Exception("创建http请求连接异常:"+e.getMessage());
		}
		
	}

	public static HttpResp sendPost(String url, String param ) throws Exception  {
		return sendPost(url,param,TYPE_FORM);
	}
	
	/**
	 * 解析出get请求的url中的参数
	 * @param url
	 * @return
	 */
	public static JSONObject parseGetUrlParams(String url) {
		JSONObject json = new JSONObject();
		if (url == null) {
			return json;
		}
		url = url.trim();
		if (url.equals("")) {
			return json;
		}
		String[] urlParts = url.split("\\?");
		json.put("baseUrl", urlParts[0]);
		//没有参数
		if (urlParts.length == 1) {
			return json;
		}
		//有参数
		String[] params = urlParts[1].split("&");
		for (String param : params) {
			String[] keyValue = param.split("=");
			json.put(keyValue[0], keyValue[1]);
		}
		return json;
	}
	
	public static void main(String[] args) {
		HttpResp resp = HttpUtilByUrl.sendGet(
				"https://cc-robot-api.dbeta.me/smartbox/search",
				"op=smartbox&pubkey=216bea0d5c00ff27f3f5faf480111d98&question=%E6%B5%8B%E8%AF%95&size=5&sign=90f751543e60913e725d744baa0d43b8", "UTF-8");
		System.out.println(resp.getResult());
		// HttpUtilByUrl.post("http://10.16.27.47/dmp/businessinfo/get_business_info?appkey=033af83f-6ef2-485a-922e-37025099516d&mobilePhone=18210798349&modelId=buyInfo",
		// "", "UTF-8");
	}
}
