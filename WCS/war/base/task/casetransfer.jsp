<%@include file="/base/web_engine.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>
<%@page contentType="text/html;charset=GBK" %>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
	<title>Workbench Collection System Home</title>
	<%@ include file="/basepage/header.jsp" %>
	<link rel="StyleSheet" href="<%=basePath%>ui/scripts/ctree/tree.css" type="text/css" />
  <script type="text/javascript" src="<%=basePath%>ui/scripts/ctree/cTree.js"></script>
<script language="javascript">
function getReturnData(){
	if($("#taskCategory").val() == null || $("#taskCategory").val() == ""){
		alert("<fmt:message key="selectCategory"/>");
		return false;
	}
	var p = $("#selPosition").val();
	if(p==null || p == ""){
		alert("<fmt:message key="selPosition"/>");
		return false;
	}
	var t = $("#taskCategory").find("option:selected").attr("assign");
	if(t == "USER"){
		var selU = $("#selUser").val();
		if( selU == null || selU== "--"){
			alert("<fmt:message key="selUser"/>");
			return false;
		}
	}
	
	form1.submit();
	return null;
}
function refreshPosition(){
	var u = "<%=basePath%>base/ajaxpage.jsp?objectName=BatchTransfer&objectEvent=QueryPosition";
	var categoryId = $("#taskCategory").val();
	var url = u + "&targetCategoryId=" +categoryId + "&r="+Math.random();
	$.get(url, function(result){
		result = result.replace(/\r\n/g,'');
		var poss = result.split(",");
		var html = "";
		//var selUser = document.getElementById("selUser");
		$("#selPosition").empty();
		for(var i=0;i<poss.length;i++){
			var p = poss[i].split(":");
			$("#selPosition").append("<option value='"+p[0]+"'>" + p[1] + "</option>");
		}
		//$("#selUser").html(html);
	 });
}
function refreshUser(){
	var t = $("#taskCategory").find("option:selected").attr("assign");
	if(t == "GROUP")
		return;
	var u = "<%=basePath%>base/ajaxpage.jsp?objectName=ReassignTask&objectEvent=QueryUser";
	var positionId = $("#selPosition").val();
	var url = u + "&positionId=" +positionId + "&r="+Math.random();
	$.get(url, function(result){
		result = result.replace(/\r\n/g,'');
		var users = result.split(",");
		var html = "";
		//var selUser = document.getElementById("selUser");
		$("#selUser").empty();
		for(var i=0;i<users.length;i++){
			$("#selUser").append("<option value='"+users[i]+"'>" + users[i] + "</option>");
		}
		//$("#selUser").html(html);
	 });
}

</script>
</head>
  
<body>
<form name="form1" action="<%=basePath%>popresult.jsp?objectName=TaskManager&objectEvent=Transfer" method="post">
<input type="hidden" id="caseId" name="caseId" value="<c:out value="${caseId}"/>"/>
<input type="hidden" id="taskId" name="taskId" value="<c:out value="${taskId}"/>"/>

  <div class="portlet blue">
<!-- BEGIN Category Title-->
<div class="portlet-row">
	
<table class="dataTable">
	<thead>
		<tr>
		    <th style="width:230px;"><fmt:message key="TaskCategory" /></th>
			<th><fmt:message key="User1" /></th>
		</tr>
	</thead>
	<tbody>
		<tr>
		<td style="vertical-align:top;">
			<select name="taskCategory" onchange="refreshPosition()" id="taskCategory">
		    	<option disable="disable">--<fmt:message key="selectOp" />--</option>
		    <c:forEach items="${categoryList}" var="cat">
		    	<option value="<c:out value="${cat.taskCategoryId}"/>" assign="<c:out value="${cat.assignMethod}"/>"><c:out value="${cat.taskCategoryNameCn}"/>/<c:out value="${cat.taskCategoryNameEn}"/></option>
		    </c:forEach>
		    </select>
		</td>
		<td style="border-left:solid 1px #ccc;">
			<select name="selPosition" id="selPosition" onchange="refreshUser()">
			</select>
	   	    <select name="selUser" id="selUser">
	   	    </select>
		</td>
		</tr>
		
	</tbody>
	</table>

</div>
</div>
</form>  
</body>
</html>
