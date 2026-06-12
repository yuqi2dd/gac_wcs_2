<%@include file="/base/web_engine.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>
<%@page contentType="text/html;charset=GBK" %>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
	<title>Workbench Collection System Home</title>
	<%@ include file="/basepage/header.jsp" %>
</head>
<script type="text/javascript">
	
	function getReturnData(){
	    var totalSelAmt = <c:out value="${totalSelAmt}" default="0"/>;
 		
 		var wpercent = $("#waivePercent").val();
 		var waiveAmt = $("#waiveAmt").val();
 		
 		if(wpercent > 100){
 			alert('<fmt:message key="waivePercentlarge" />%');
 			return false;
 		}
 		if(isNaN(parseFloat(waiveAmt))){
 			alert('<fmt:message key="waiveAmt" /><fmt:message key="MustIsDigit" />');
 			return false;
 		}
 		if(parseFloat(waiveAmt) > parseFloat(totalSelAmt)){
 			alert('<fmt:message key="waiveAmtLargeOld" />');
 			return false;
 		}
 		
 		if(waiveAmt == ''){
 			alert('<fmt:message key="waiveAmt" /><fmt:message key="NotNull" />');
 			return false;
 		}
 		if(document.getElementById("approver").value == ''){
 			alert('<fmt:message key="checkUser" /><fmt:message key="NotNull" />');
 			return false;
 		}
 		
 		var rules = {
 				  formName:'form1',
 				  waiveReason:{minLength: 0,maxLength:500,type:"string"}
			  };
		if(!validateField(rules)){
			 return false;
		}
		form1.submit();
	}

 	function waiveOffPercent(){
 		var totalSelAmt = <c:out value="${totalSelAmt}" default="0"/>;
 		var wpercent = $("#waivePercent").val();
 		if(wpercent > 100){
 			alert('<fmt:message key="waivePercentlarge" />%');
 			return;
 		}
 		var amt = totalSelAmt * wpercent * 0.01;
 		$("#waiveAmt").val(parseFloat(amt).toFixed(2));
 	}
 	
 	function waiveOffAmt(){
 		var totalSelAmt = <c:out value="${totalSelAmt}" default="0"/>;
 		var waiveAmt = $("#waiveAmt").val();
 		if(isNaN(parseFloat(waiveAmt))){
 			alert('<fmt:message key="waiveAmt" /><fmt:message key="MustIsDigit" />');
 			return;
 		}
 		if(parseFloat(waiveAmt) > parseFloat(totalSelAmt)){
 			alert('<fmt:message key="waiveAmtLargeOld" />');
 			return;
 		}
 		var percent = waiveAmt/totalSelAmt * 100;
 		$("#waivePercent").val(parseFloat(percent).toFixed(2));
 		$("#waiveAmt").val(parseFloat(waiveAmt).toFixed(2));
 	}
</script>
<body>
<form name="form1" action="<%=basePath%>base/waiveOff/smeWoBatchWaiverApply.jsp?objectName=SMEFeeWaiveoff&objectEvent=BatchWaiverApply" method="post">
<input type="hidden"  name="caseId" value="<c:out value="${caseId}"/>"/>
<input type="hidden"  name="taskId" value="<c:out value="${taskId}"/>"/>
<input type="hidden"  name="packagePrincipal" value="<c:out value="${packagePrincipal}"/>"/>
<input type="hidden"  name="packageInterest" value="<c:out value="${packageInterest}"/>"/>
<input type="hidden"  name="packageCharge" value="<c:out value="${packageCharge}"/>"/>
<input type="hidden"  name="wcsInterest" value="<c:out value="${wcsInterest}"/>"/>
<input type="hidden"  name="wcsCharge" value="<c:out value="${wcsCharge}"/>"/>
<input type="hidden"  name="writeOffFlag" value="<c:out value="${writeOffFlag}"/>"/>
<!-- BEGIN Category Title-->
<div class="portlet-row">

<table class="dataTable table-striped table-hover table-border">
	<tbody>
		<tr>
			<td>已选总金额</td>
			<td><c:out value="${totalSelAmt}"/></td>
		</tr>
		
		<tr>
			<td><fmt:message key="waivePercent" /></td>
			<td><input type="text" name="waivePercent" id="waivePercent" onchange="waiveOffPercent()"/>%</td>
		</tr>
		<tr>
			<td><fmt:message key="waiveAmt" /></td>
			<td><input type="text" name="waiveAmt" id="waiveAmt" onblur="waiveOffAmt()"/></td>
		</tr>
		<tr>
			<td><fmt:message key="checkUser" /></td>
			<td>
				<select name="approver" id="approver">
			    <c:forEach items="${userList}" var="user">
			    	<option value="<c:out value="${user[0].userId}"/>:<c:out value="${user[1]}"/>"><c:out value="${user[0].userNameI18N}"/></option>
			    </c:forEach>
			    </select>
			</td>
		</tr>
		<tr>
			<td><fmt:message key="waiveReason" /></td>
			<td><textarea name="waiveReason" rows="4" cols="40" id="waiveReason"></textarea></td>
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
         	parent.parent.handleReturn("Refresh");
         }
      });
    </script>
</body>
</html>