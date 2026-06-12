<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model";
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<%@page contentType="text/html;charset=GBK" %>
<style type="text/css">
	td{
		text-align:center;
	}
	td.currency{
		text-align:right;
	}
	thead{
		text-align:center;
	}
</style>

<script>

	var CATEGORY_T = "<c:out value="${thisObj.dsMeta.showName}" />";
 	var TABLE_NAME = "";
 	
 	$(document).ready(function () {
 		$("#postion").change(function(){ 
 			var postion = $("#postion").val();
 			if(postion=="" || postion==null){
 				$("#user").empty();
 				return;
 			}
 			var url = "<%=basePath%>base/ajaxpage.jsp?objectName=TaskMonitor&objectEvent=PostionUser&postion="+postion+"&rdm="+Math.random();
 	 		$.get(url, function(data){
 	 			if(data!=null){
 	 				var testJson = eval("(" + data + ")");
 	 	 			if(testJson.length>0){
 	 	 				$("#user").empty();
 	 	 				$("#user").append("<option values=\"1\"></option>");
 	 	 				$("#user").append("<option values=\"全部\">全部</option>");
 	 	 				for ( var i = 0; i < testJson.length; i++) {
 	 	 					$("#user").append("<option values=\""+ testJson[i].userId +"\">"+testJson[i].userId+"</option>");
 						}
 	 	 			}
 	 			}
 	 	 	});
 		})
 	});
 	
</script>
<form action="<%=basePath%>base/task/stat/userTaskMonitor.jsp?objectName=TaskMonitor&objectEvent=UserQuery" method="post" name="form1" id="form1">

<fmt:message key="Position"/>:
<select name="postion" id="postion">
	<option value="">&nbsp;&nbsp;&nbsp;&nbsp;</option>
	<c:forEach var="postionList" items="${postionList}">
		<option value="<c:out value="${postionList.positionId}"/>"><c:out value="${postionList.positionName}"/></option>
	</c:forEach>
</select>

<fmt:message key="User1"/>:			
<select name="user" id="user">
	<option value="">&nbsp;&nbsp;&nbsp;&nbsp;</option>
	<c:forEach var="userList" items="${userList}">
		<option value="<c:out value="${userList.userId}"/>"><c:out value="${userList.userNameCn}"/></option>
	</c:forEach>
</select>

<input type="submit" value="查询">
</form>
<table class="dataTable table-striped table-hover">
	<thead>
		<tr>
			<td width="25%"><fmt:message key="CategoryName"/></td>
			<td width="15%"><fmt:message key="PositionName"/></td>
			<c:if test="${not empty user}">
				<td><fmt:message key="User1"/></td>
			</c:if>
			<td width="20%"  class="currency"><fmt:message key="TotalODAmt"/></td>
			<td width="20%"  class="currency"><fmt:message key="ResidueAmount"/></td>
			<td width="10%"><fmt:message key="HasHandle"/></td>
			<td width="10%"><fmt:message key="NotHandle"/></td>
		</tr>
	</thead>
	<tbody>    	
	<c:forEach var="listTask" items="${listTask}">
		<tr>
			<td>
				<c:out value="${listTask.taskCategoryName}"/>
			</td>
			<td>
				<c:out value="${listTask.positionName}"/>
			</td>
			<c:if test="${not empty user}">
			<td>
				<c:out value="${listTask.user_id}"/>
			</td>
			</c:if>
			<td class="currency">
				<fmt:formatNumber value="${listTask.totalOdAmt}" type="currency" />
			</td>
			<td class="currency">
				<fmt:formatNumber value="${listTask.residueTotalAmt}" type="currency" />
			</td>
			<td>
				<c:out value="${listTask.processed}"/>
			</td>
			<td>
				<c:out value="${listTask.untreated}"/>
			</td>
		</tr>
	</c:forEach>
</tbody>
</table>