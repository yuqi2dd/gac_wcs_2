<%@include file="/base/web_engine.jsp" %>
<%@page contentType="text/html;charset=GBK" %>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
</head>
<%
String path = request.getContextPath();
String basePath = request.getScheme()+"://"+request.getServerName()+":"+request.getServerPort()+path+"/";
%>
<!-- BEGIN BODY -->
<body class="login">
success! redirecting.......
<script src="<%=basePath%>ui/scripts/jquery-min.js" type="text/javascript"></script>
   <script>
		var url = "<c:out value="${redirect}" escapeXml="false"/>";
		var result = "<c:out value="${result}"/>";
	   	jQuery(document).ready(function() {
	   		try{
	   			parent.showWait(false);
	   		}catch(err){}
	   		if(result == "getNextTask"){
	   			var catId = "<c:out value="${taskCategoryId}"/>";
	   			var taskId = "<c:out value="${taskId}"/>";
	   			var taskQueue = "<c:out value="${taskQueue}"/>";
	   			var rownum = "<c:out value="${rownum}"/>";
	   			var caseType = "<c:out value="${caseType}"/>";
	   			var url2 = "<%=basePath%>base/ajaxpage.jsp?objectName=TaskManager&objectEvent=GetNextTask&taskCategoryId=" + catId
	   				+ "&taskId="+taskId
	   				+ "&taskQueue="+taskQueue
	   				+ "&rownum="+rownum
					+ "&r="+Math.random();
				$.get(url2, function(result){
					result = result.replace(/\r\n/g,'');
					if(result == "NONE"){
						if(taskQueue==''&&caseType == 'PHONE_COLL'){//如果电催阶段任务处理完了,就会跳转到代管任务处理页
							alert("当前队列任务已处理完，跳转到代管任务列表!");
							window.location.href = "<%=basePath%>base/entrustment/entrustmentUserList.jsp?objectName=TaskEntrustment&objectEvent=UserEntrustment";
						}
						else if(taskQueue==''&&caseType != 'PHONE_COLL'){//如果非电催阶段任务处理完了,就会不会
							alert("<fmt:message key="AllTasksIsOver"/>!");
							window.location.href = "<%=basePath%>base/reassignTask/reassignTaskList.jsp?objectName=ReassignTask&objectEvent=QueryPSTasksForUser";
						}
						else{//如果当前是代管任务已处理完，则跳转任务处理列表，
							alert("代管任务已处理完，跳转到任务处理列表!");
							window.location.href = "<%=basePath%>base/task/tasklist.jsp?objectName=TaskManager&objectEvent=QueryTaskList";
						}
					}else{
						var p = result.split(",");
						window.location.href = "<%=basePath%>base/task/taskview.jsp?objectName=TaskManager&objectEvent=QueryTask&taskQueue=" + taskQueue +"&taskId="
							+ p[0] + "&caseId="+p[1] + "&categoryId="+p[4]
							+ "&contractNo="+p[2] +"&contractId="+p[3]+"&rownum="+p[5];
					}
				 });
	   		}else if(url!=null && url !=""){
	   			if(url.toUpperCase().indexOf("HTTP://")<0 && url.toUpperCase().indexOf("HTTPS://")<0){
					url = "<%=basePath%>" + url;
				}
				window.location.href = url;
			}
	   	});
   </script>

</body>
<!-- END BODY -->
</html>