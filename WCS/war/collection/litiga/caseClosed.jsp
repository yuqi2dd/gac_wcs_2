<%@include file="/base/web_engine.jsp" %>

<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
</head>
<%
String path = request.getContextPath();
String basePath = request.getScheme()+"://"+request.getServerName()+":"+request.getServerPort()+path+"/";
//response.sendRedirect("task/tasklist.jsp?objectName=TaskManager&objectEvent=QueryTaskList");
//http://localhost/workbench/base/task/tasklist.jsp?objectName=TaskManager&objectEvent=QueryTaskList
%>
<!-- BEGIN BODY -->
<body class="login">
success! redirecting.......
<script src="<%=basePath%>ui/scripts/jquery-min.js" type="text/javascript"></script>
   <script>
   window.location = "<%=basePath%>base/task/tasklist.jsp?objectName=TaskManager&objectEvent=QueryTaskList&taskCategoryId=<c:out value="${categoryCode}"/>&type=GROUP";
   </script>

</body>
<!-- END BODY -->
</html>