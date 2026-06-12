<%@include file="/base/web_engine.jsp" %>

<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
	<title>Login</title>
</head>
<!-- BEGIN BODY -->
<body class="login">
<%
String path = request.getContextPath();
String basePath = request.getScheme()+"://"+request.getServerName()+":"+request.getServerPort()+path+"/";
%>
<script src="<%=basePath%>ui/scripts/jquery-min.js" type="text/javascript"></script>
   <!-- END CONTAINER -->
      <script>
      jQuery(document).ready(function() {
		 var actionResult = "<c:out value='${actionResult}'/>";
		 var actionType = "<c:out value='${actionType}'/>";
		 var actionMessage = "<c:out value='${actionMessage}'/>";
		 
		 if(actionResult == "success"){
		 	window.location.href = "home.jsp?objectName=Home&objectEvent=Home";
		 }
		 else if(actionResult == "noticePsd"){
		 	window.location.href = "changePwd.jsp?objectName=Home&objectEvent=Home";
		 }
		 else {
		 	alert("<fmt:message key="${actionMessage}"/>");
		 	window.location.href = "index.jsp";
		 }
      });
   </script>
</body>
<!-- END BODY -->
</html>