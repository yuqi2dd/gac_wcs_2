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
	var parallel = document.getElementsByName("parallel");
	var seleP = false;
	for(var i =0;i<parallel.length;i++){
		if(parallel[i].checked){
			seleP = true;
			break;
		}
	}
	if(!seleP){
		alert("<fmt:message key="selectParallelStage"/>");
		return false;
	}
	
	if($("#selCategory").val() == null || $("#selCategory").val() == ""){
		alert("<fmt:message key="selectCategory"/>");
		return false;
	}
	var p = $("#selPosition").val();
	if(p==null || p == ""){
		alert("<fmt:message key="selPosition"/>");
		return false;
	}
	var t = $("#selCategory").find("option:selected").attr("assign");
	if(t == "USER"){
		var selU = $("#selUser").val();
		if( selU == null || selU== "--"){
			alert("<fmt:message key="selUser"/>");
			return false;
		}
	}
	
		if($("#comment").val().length>800){
		   alert("备注最大长度为800字符!");
		   return false;
		}
		var currentCaseTypes="<c:out value="${caseTypes}"/>";
		var targetCasetype=  $('input:radio[name="parallel"]:checked').val();
		var confirmMessage="当前案件所在催收阶段："+currentCaseTypes+"确认是否发起并行"+targetCasetype+"?";
		if(window.confirm(confirmMessage)){
			form1.submit();
		}else{
			parent.closeDialog();
			
		}
	
}
function refreshCategory(stage){
	var url = "<%=basePath%>base/ajaxpage.jsp?objectName=TaskManager&objectEvent=RefreshParallelData&type=CAT&stage="+stage
		+ "&r="+Math.random()+"&caseId="+caseId();
	//var categoryId = $("#targetCategoryId").val();
	//var url = u + "&targetCategoryId=" +categoryId + "&r="+Math.random();
	$.get(url, function(result){
		result = result.replace(/\r\n/g,'');
		var poss = result.split(",");
		var html = "";
		//var selUser = document.getElementById("selUser");
		$("#selCategory").empty();
		for(var i=0;i<poss.length;i++){
			var p = poss[i].split(":");
			$("#selCategory").append("<option value='"+p[0]+"' assign='"+p[1]+"'>" + p[2] + "</option>");
		}
	 });
}
function refreshPosition(){
	var u = "<%=basePath%>base/ajaxpage.jsp?objectName=BatchTransfer&objectEvent=QueryPosition";
	var categoryId = $("#selCategory").val();
	var url = u + "&targetCategoryId=" +categoryId + "&r="+Math.random() + "&caseId="+caseId();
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
	var t = $("#targetCategoryId").find("option:selected").attr("assign");
	if(t == "GROUP")
		return;
	var u = "<%=basePath%>base/ajaxpage.jsp?objectName=ReassignTask&objectEvent=QueryUser";
	var positionId = $("#selPosition").val();
	var url = u + "&positionId=" +positionId + "&r="+Math.random() + "&caseId="+caseId();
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
var caseId = function() {
	return document.getElementById("caseId").value;
}
</script>
</head>
  
<body>
<form name="form1" action="<%=basePath%>base/task/SMEnewparallel.jsp?objectName=TaskManager&objectEvent=SMEParallelTask" method="post">
<input type="hidden" id="caseId"  name="caseId" value="<c:out value="${caseId}"/>"/>
<input type="hidden" id="contractNo"  name="contractNo" value="<c:out value="${contractNo}"/>"/>
<input type="hidden"  name="taskId" value="<c:out value="${taskId}"/>"/>
<input type="hidden"  name="currStage" value="<c:out value="${caseTypes}"/>"/>
<input type="hidden"  name="parentPositionId" value="<c:out value="${parentPositionId}"/>"/>
<!-- BEGIN Category Title-->
<div class="portlet-row">
	
<table class="dataTable table-striped table-hover table-border">
	<tbody>
		<tr>
			<td><fmt:message key="CurrCollectionStage"/></td>
			<td><c:out value="${caseTypes}"/></td>
		</tr>
		<tr>
			<td><fmt:message key="CurrentUser"/></td>
			<td><c:out value="${taskAssignee}"/></td>
		</tr>
		<tr>
			<td><fmt:message key="TargetStage"/></td>
			<td>
				<c:if test="${phonecoll!='Y'}">
				<input type="radio" name="parallel" onclick="refreshCategory('PHONE_COLL')" id="to_Phone" value="电催阶段"/><label for="to_Phone"><fmt:message key="tfscollectiongroups.TC"/></label>
				</c:if>
				<c:if test="${fieldcoll!='Y'}">
				<input type="radio" name="parallel" onclick="refreshCategory('FIELD_COLL')" id="to_Field" value="实地阶段"/><label for="to_Field"><fmt:message key="tfscollectiongroups.FC"/></label>
				</c:if>
				<c:if test="${outsrcoll!='Y'}">
				<input type="radio" name="parallel" onclick="refreshCategory('OUTSR_COLL')" id="to_Outsourcing" value="外包阶段"/><label for="to_Outsourcing"><fmt:message key="tfscollectiongroups.OC"/></label>
				</c:if>
				<c:if test="${litigcoll!='Y'}">
				<input type="radio" name="parallel" onclick="refreshCategory('LITIG_COLL')" id="to_Litigation" value="诉讼阶段"/><label for="to_Litigation"><fmt:message key="tfscollectiongroups.LC"/></label>
				</c:if>
				<c:if test="${repaircoll!='Y'}">
				<input type="radio" name="parallel" onclick="refreshCategory('INF_REPAIR')" id="to_inforepair" value="信息修复阶段"/><label for="to_inforepair"><fmt:message key="infoRepair"/></label>
				</c:if>
			</td>
		</tr>
		<tr>
			<td><fmt:message key="TaskCategory"/></td>
			<td>
				<select name="selCategory" id="selCategory" onchange="refreshPosition()"></select>
			</td>
		</tr>
		<tr>
			<td><fmt:message key="handler"/></td>
			<td>
				<select name="selPosition" id="selPosition" onchange="refreshUser()">
				</select>
		   	    <select name="selUser" id="selUser">
		   	    </select>
			</td>
		</tr>
		<tr>
			<td><fmt:message key="Approver"/></td>
			<td>
				<select name="approver" id="approver">
			    <c:forEach items="${userList}" var="user">
			    	<option value="<c:out value="${user.userId}"/>"><c:out value="${user.userNameI18N}"/></option>
			    </c:forEach>
			    </select>
			</td>
		</tr>
		<tr>
			<td><fmt:message key="memo"/></td>
			<td><textarea name="comment" rows="8" style="width:98%;" id="comment"></textarea></td>
		</tr>
	</tbody>
	</table>

</div>
</form>
<script>
      jQuery(document).ready(function() {    
         var t = "<c:out value="${type}"/>";
         if(t=="saved"){
        	 parent.closeDialog();
        	 alert('<fmt:message key="applicationSubmited"/>');
         }else if(t=="hasApplied"){
        	 parent.closeDialog();
        	 alert('<fmt:message key="ApplicationHasBeenSubmited"/>');
         }
      });
    </script>
</body>
</html>
