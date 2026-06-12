package net.atos.wcs.app.common.utils;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;

import org.json.JSONException;
import org.json.JSONObject;

public class BaiduHttpApiUtil {

	/**
	 * 通过URL 返回 String 类型json
	 * 
	 * @param jsonObject
	 *            json对象
	 * @return Map对象
	 * @throws JSONException
	 */
	public static String loadJson(String urlStr) throws Exception {

		StringBuffer  json = new StringBuffer();
		BufferedReader in=null;
		HttpURLConnection conn = null;
		InputStream input  =null;
		InputStreamReader inputReader = null;
		try{
		
			URL url = new URL(urlStr);
			// 打开HttpURLConnection
			conn = (HttpURLConnection) url.openConnection();
			// 设置 HttpURLConnection的断开时间
			conn.setConnectTimeout(5000);
			// 设置 HttpURLConnection的请求方式
			conn.setRequestMethod("GET");
			// 设置 HttpURLConnection的接收的文件类型
			conn.setRequestProperty(
					"Accept",
					"image/gif, image/jpeg, image/pjpeg, image/pjpeg, "
							+ "application/x-shockwave-flash, application/xaml+xml, "
							+ "application/vnd.ms-xpsdocument, application/x-ms-xbap, application/x-ms-application, "
							+ "application/vnd.ms-excel, application/vnd.ms-powerpoint, application/msword, */*");
			// 设置 HttpURLConnection的接收语音
			conn.setRequestProperty("Accept-Language", Locale.getDefault()
					.toString());
			// 指定请求uri的源资源地址
			conn.setRequestProperty("Referer", urlStr);
			// 设置 HttpURLConnection的字符编码
			conn.setRequestProperty("Accept-Charset", "GBK");
			// 检查浏览页面的访问者在用什么操作系统（包括版本号）浏览器（包括版本号）和用户个人偏好
			// conn.setRequestProperty(
			// "User-Agent",
			// "Mozilla/4.0 (compatible; MSIE 8.0; Windows NT 5.2;"
			// + " Trident/4.0; .NET CLR 1.1.4322; .NET CLR 2.0.50727; "
			// + ".NET CLR 3.0.04506.30; .NET CLR 3.0.4506.2152;"
			// + " .NET CLR 3.5.30729)");
			conn.setRequestProperty(
					"User-Agent",
					"Mozilla/5.0 (Windows NT 5.1) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/30.0.1599.101 Safari/537.36");
			conn.setRequestProperty("Connection", "Keep-Alive");

			conn.connect();
			input = conn.getInputStream();
			inputReader = new InputStreamReader(input,"UTF-8");
		
			in = new BufferedReader(inputReader);
			String inputLine =null;
			while ((inputLine = in.readLine()) != null) {
				json.append(inputLine);
			}
		}catch(Exception e){
			throw e;
		}finally{
			if(input!=null){
				input.close();
			}
			if(inputReader!=null){
				inputReader.close();
			}
			if(in!=null){
				in.close();
			}
			if(conn!=null){
				conn.disconnect();
			}
		}
		return json.toString();
	}

	/**
	 * 将Json对象转换成Map
	 * 
	 * @param jsonObject
	 *            json对象
	 * @return Map对象
	 * @throws JSONException
	 */
	public static Map toMap(String jsonString) throws JSONException {

		JSONObject jsonObject = new JSONObject(jsonString);

		Map result = new HashMap();
		Iterator<String> iterator = jsonObject.keys();
		String key = null;
		String value = null;

		while (iterator.hasNext()) {

			key = (String) iterator.next();
			value = jsonObject.getString(key);
			result.put(key, value);

		}
		return result;
	}

}
