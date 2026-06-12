package net.atos.wcs.webservice.callETWebService;

import java.io.BufferedReader;

import org.apache.commons.httpclient.HostConfiguration;  
import org.apache.commons.httpclient.HttpClient;  
import org.apache.commons.httpclient.HttpStatus;  
import org.apache.commons.httpclient.methods.PostMethod;  
//import org.apache.commons.httpclient.methods.StringRequestEntity;  
//import org.apache.commons.httpclient.params.HttpConnectionManagerParams; 
import org.apache.axis.client.Call;
import org.apache.axis.client.Service;
public class CallETWebService {
	public static void main(String args[]) {
		

		//HttpClient httpClient = new HttpClient();

		
		HttpClient httpClient = new HttpClient();  


		BufferedReader br = null;
	/*	String data = "<?xml version=\"1.0\" encoding=\"utf-8\"?> "
		+ "<soap12:Envelope xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" xmlns:xsd=\"http://www.w3.org/2001/XMLSchema\" xmlns:soap12=\"http://www.w3.org/2003/05/soap-envelope\">   "
		+ "<soap12:Body>     "
		+ "<GetQuote xmlns=\"http://www.webserviceX.NET/\">       "
		+ "<symbol>INFY</symbol>     " + "</GetQuote>   "
		+ "</soap12:Body> </soap12:Envelope>";*/
		  	      
		 
		String data = "<?xml version=\"1.0\" encoding=\"utf-8\"?>"
				+ "<soap:Envelope xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" xmlns:xsd=\"http://www.w3.org/2001/XMLSchema\" xmlns:soap=\"http://schemas.xmlsoap.org/soap/envelope/\"> "
				+ "<soap:Body>"
				+ "<getName xmlns=\"http://localhost:8081/testDemo/\">"
			    + "<id>12</id>"
			    + "<name>123</name>"
			    + "</getName> "
				+ "</soap:Body></soap:Envelope>";
		//PostMethod methodPost = new PostMethod("http://www.webservicex.net/stockquote.asmx?op=GetQuote");
	PostMethod methodPost = new PostMethod("http://localhost:8081/testDemo/services/MyService?wsdl");
		methodPost.setRequestBody(data);
		//methodPost.setRequestHeader("Content-Type", "text/xml");
	//	methodPost.setRequestHeader("SOAPAction", "http://localhost:8081/testDemo");
		methodPost.addRequestHeader("SOAPAction", "http://localhost:8081/testDemo");
		methodPost.addRequestHeader("Content-Type", "text/xml");
		  // 使用系统提供的默认的恢复策略   
		httpClient.setConnectionTimeout(300000);
		httpClient.setTimeout(300000);
		try {
		int returnCode = httpClient.executeMethod(methodPost);
		System.out.println(HttpStatus.SC_OK);
	     if(returnCode == HttpStatus.SC_OK) {
	    	           System.out.println("调用成功！");
	    	            String soapResponseData = methodPost.getResponseBodyAsString();
	    	           System.out.println(soapResponseData);
	     }else {
	    	            System.out.println("调用失败！错误码：" + returnCode);
	     }

		} catch (Exception e) {
		e.printStackTrace();
		} finally {
		methodPost.releaseConnection();
		if (br != null)
		try {
		br.close();
		} catch (Exception fe) {
		fe.printStackTrace();
		}
		}

		}
	
	

	
/*
	

			public static void main(String[] args) throws Exception {

				// 指出service所在URL

				String endpoint = "http://localhost:8081/testDemo/services/MyService";

				// 创建一个服务(service)调用(call)

				Service service = new Service();

				Call call = (Call) service.createCall();// 通过service创建call对象

				// 设置service所在URL

				call.setTargetEndpointAddress(new java.net.URL(endpoint));

				// 方法名(processService)与MyService.java方法名保持一致

				call.setOperationName("getName");
				call.setTimeout(1000);
				call.getMessageContext();
				// Object 数组封装了参数，参数为"This is Test!",调用processService(String arg)

				String ret = (String) call.invoke(new Object[] { "123", "456" });

				System.out.println(ret);

			}
*/
		


		
		
		
	

}
