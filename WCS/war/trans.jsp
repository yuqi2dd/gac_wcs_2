<%@include file="/base/web_engine.jsp" %>

<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
	<title>Login</title>
</head>
<%
String path = request.getContextPath();
String basePath = request.getScheme()+"://"+request.getServerName()+":"+request.getServerPort()+path+"/";
%>
<!-- BEGIN BODY -->
<body class="login">
<script src="<%=basePath%>ui/scripts/jquery-min.js" type="text/javascript"></script>
   <script>
      jQuery(document).ready(function() {
		 window.location.href = "index.jsp";
      });
   </script>

</body>
<!-- END BODY -->
</html>