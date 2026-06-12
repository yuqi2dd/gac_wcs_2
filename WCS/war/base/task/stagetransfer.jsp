<%@include file="/base/web_engine.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>
<%@page contentType="text/html;charset=GBK" %>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
	<title>Workbench Collection System Home</title>
	<%@ include file="/basepage/header.jsp" %>
<script language="javascript">
function getReturnData(){
	var stage = document.getElementsByName("expectedTo");
	var absFlag=document.getElementsByName("absFlag")[0].value;
	var stageto =$('input:radio[name="expectedTo"]:checked').val();
	var selStage = false;
	for(var i=0;i<stage.length;i++){
		if(stage[i].checked){
			selStage = true;
			break;
		}
	} 
	if(!selStage){
		alert("<fmt:message key="selelctStage"/>");
		return false;
	}
	var selApprover = $("#approver").val();
	if(selApprover == null || selApprover == ""){
		alert("<fmt:message key="selelctApprover"/>");
		return false;
	}
	
	var rules = {
 				  formName:'form1',
 				  comment:{minLength: 0,maxLength:500,type:"string"}
			  };
	if(!validateField(rules)){
		 return false;
	}
	if(stageto=="PRE-WRTOFF"&&absFlag=="Y"){
		alert("ABS标识为“Y”,该案件不能申请转核销");
		return false;
	}
		
	var u = "<%=basePath%>base/ajaxpage.jsp?objectName=StageTransfer&objectEvent=Check";
	var caseId = $("#caseId").val();
	var url = u + "&caseId=" +caseId + "&r="+Math.random();
	return $.get(url, function(result){
		result = result.replace(/\r\n/g,'');
		if(result.indexOf("OK")>-1){
			submitform();
		}else{
			alert('<fmt:message key="ApplicationHasBeenSubmited"/>');
			return false;
		}
	 });
}

 function submitform()
{		
		$("#form1").submit();	
}
</script>
</head>
  
<body>
<form name="form1" id="form1" action="<%=basePath%>base/task/stagetransfer.jsp?objectName=StageTransfer&objectEvent=StageTransfer" method="post">
<input type="hidden" id="caseId"  name="caseId" value="<c:out value="${caseId}"/>"/>
<input type="hidden"  name="taskId" value="<c:out value="${taskId}"/>"/>
<input type="hidden"  name="currStage" value="<c:out value="${caseType.caseTypeNameCn}"/>"/>
<input type="hidden"  name="parentPositionId" value="<c:out value="${parentPositionId}"/>"/>
<input type="hidden"  name="absFlag" value="<c:out value="${absFlag}"/>"/>
<!-- BEGIN Category Title-->
<div class="portlet-row">
	
<table class="dataTable table-striped table-hover table-border">
	<tbody>
		<tr>
			<td><fmt:message key="CurrCollectionStage"/></td>
			<td><c:out value="${caseType.caseTypeNameCn}"/>/<c:out value="${taskCategory.taskCategoryNameCn}"/></td>
		</tr>
		<tr>
			<td><fmt:message key="CurrentUser"/></td>
			<td><c:out value="${taskAssignee}"/></td>
		</tr>
		<tr>
			<td><fmt:message key="ExpectedTransTo"/></td>
			<td>
				<input type="radio" name="expectedTo" id="exp_Field" value="FIELD_COLL"/><label for="exp_Field"><fmt:message key="field"/></label>
				<input type="radio" name="expectedTo" id="exp_Outsourcing" value="OUTSR_COLL"/><label for="exp_Outsourcing"><fmt:message key="outsourcing"/></label>
				<input type="radio" name="expectedTo" id="exp_Litigation" value="LITIG_COLL"/><label for="exp_Litigation"><fmt:message key="pendingLitigation"/></label>
				<input type="radio" name="expectedTo" id="exp_writeoff" value="PRE-WRTOFF"/><label for="exp_writeoff"><fmt:message key="pendingwriteOff"/></label>
				<input type="radio" name="expectedTo" id="exp_skip" value="INF_REPAIR"/><label for="exp_skip"><fmt:message key="infoRepair"/></label>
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
			<td><textarea name="comment" rows="8" cols="20" id="comment"></textarea></td>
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
         }
      });
    </script>
</body>
</html>
