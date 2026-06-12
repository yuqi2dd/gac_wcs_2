package net.atos.wcs.interfac.gl;
import net.atos.wcs.interfac.gl.IProcGL;


import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
import java.util.Date;

public class testGLMain {

	public static void main(String[] args) {
		
	
		IProcGL procGL=new IProcGL();
		System.out.println(procGL.generateHeaderString());		
		IGLBody iGLBody=new IGLBody();
		Date date=new Date();
		iGLBody.setTransDate(date);
		iGLBody.setAmount(120000);
		iGLBody.setAmountCodeString("amountCodeString");
		iGLBody.setBankAccountNumString("bankAccountNumString");
		iGLBody.setBrandString("brandString");
		iGLBody.setContractNumString("contractNumString");
		iGLBody.setContractStartDate(date);
		iGLBody.setContractStatus("contractStatus");
		iGLBody.setCurrencysString("currencysString");
		iGLBody.setDealerCodeString("dealerCodeString");
		iGLBody.setDurationString("durationString");
		iGLBody.setLoanClass(1);
		iGLBody.setMainEventTypeString("mainEventTypeString");
		
		IpayMode payMode=IpayMode.CASH;
		iGLBody.setPayMode(payMode);
		iGLBody.setProductCodeString("productCodeString");
		iGLBody.setSubEventTypeString("subEventTypeString");
		iGLBody.setTransDate(date);
		iGLBody.setTransSequence(1111);
		iGLBody.setVehicleTypeCodeString("vehicleTypeCodeString");
		
		
		
		
		procGL.addGLmsgBool(iGLBody);
	}
	
/*	 public static void main(String[] args) throws Exception
	 {  
	        // TODO Auto-generated method stub  
	        URL sina = new URL("http://www.baidu.com");  
	        System.out.println(sina.getFile());  
	        System.out.println(sina.getHost());  
	        System.out.println(sina.getPath());  
	        System.out.println(sina.getPort());  
	        System.out.println(sina.getContent());  
	          
	        InputStream is = sina.openStream();  
	        BufferedReader br = new BufferedReader(new InputStreamReader(is));  
	        String s;  
	          
	        while((s = br.readLine()) != null)
	        {  
	            System.out.println(s);  
	        }  
	 }*/
}
