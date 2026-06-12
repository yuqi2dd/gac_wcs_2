<%@ page language="java" import="java.util.*" pageEncoding="GBK"%>
<%
String path = request.getContextPath();
String basePath = request.getScheme()+"://"+request.getServerName()+":"+request.getServerPort()+path+"/";
%>

<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN">
<html>
  <head>
    <base href="<%=basePath%>">
    
    <title>安装CFV App</title>
    
    <meta http-equiv="pragma" content="no-cache">
    <meta http-equiv="cache-control" content="no-cache">
    <link type="text/css" rel="stylesheet" href="<%=basePath%>ui/css/login/css/login.css"></link>
	
<script type="text/javascript">
function clickDown(){
	location.href = "itms-services://?action=download-manifest&url=https://wcs.gsafc.com/workbench/apps/manifest.plist";
}
</script>	 
<body  >
  <div class="welcome">
	<table class="logintable" align="center">
 	<tr>
 	   <td>
 	    	安装CFV App，请点击（需要在ipad中Safari浏览器中点击安装）
 	   </td>
 	</tr>
	 <tr>
	 	<td colspan="2" >
	 	<img  src="<%=basePath%>apps/banner_download.png" onclick="clickDown()">		 	
	 	</td>
	 </tr>
	 <tr>
	 	<td>
	 	 最新版：V1.0.2
	 	</td>
	 </tr>
	</table>
  </div>
	
</body>
</html>