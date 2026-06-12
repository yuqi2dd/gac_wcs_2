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
	var noHandlerFlag = '<c:out value="${noHandFlag}"/>';
	function getReturnData(){
		var oldAmt = $("#chargeAmt").val();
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
 		if(parseFloat(waiveAmt) > parseFloat(oldAmt)){
 			alert('<fmt:message key="waiveAmtLargeOld" />');
 			return false;
 		}
 		/* if(noHandlerFlag == 'Y'){
 			alert('<fmt:message key="havaNoHandler" />');
 			return false;
 		} */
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
 		var oldAmt = $("#chargeAmt").val();
 		var wpercent = $("#waivePercent").val();
 		if(wpercent > 100){
 			alert('<fmt:message key="waivePercentlarge" />%');
 			return;
 		}
 		var amt = oldAmt * wpercent * 0.01;
 		var newAmt = $("#waiveAmt").val(parseFloat(amt).toFixed(3));
 	}
 	
 	function waiveOffAmt(){
 		var oldAmt = $("#chargeAmt").val();
 		var waiveAmt = $("#waiveAmt").val();
 		if(isNaN(parseFloat(waiveAmt))){
 			alert('<fmt:message key="waiveAmt" /><fmt:message key="MustIsDigit" />');
 			return;
 		}
 		if(parseFloat(waiveAmt) > parseFloat(oldAmt)){
 			alert('<fmt:message key="waiveAmtLargeOld" />');
 			return;
 		}
 		var percent = waiveAmt/oldAmt * 100;
 		$("#waivePercent").val(parseFloat(percent).toFixed(3));
 		$("#waiveAmt").val(parseFloat(waiveAmt).toFixed(3));
 	}
</script>
<body>
<form name="form1" action="<%=basePath%>base/waiveOff/rentalInstApply.jsp?objectName=FeeWaiveoff&objectEvent=FeeWaiveOffApp" method="post">
<input type="hidden"  name="caseId" value="<c:out value="${caseId}"/>"/>
<input type="hidden"  name="taskId" value="<c:out value="${taskId}"/>"/>
<input type="hidden"  name="contractId" value="<c:out value="${contractId}"/>"/>
<input type="hidden"  name="waiveType" value="2"/>
<input type="hidden"  name="chargeSeq" value="<c:out value="${rentalOverAmt.RENTAL_OVERDUE_SEQ}"/>"/>
<input type="hidden"  name="waiveRental" value="<c:out value="${rentalOverAmt.RENTAL_ID}"/>"/>
<input type="hidden"  name="odiFromdte" value="<c:out value="${rentalOverAmt.FROM_OVERDUE_DTE}"/>"/>
<input type="hidden"  name="odiTodte" value="<c:out value="${rentalOverAmt.TO_OVERDUE_DTE}"/>"/>
<!-- BEGIN Category Title-->
<div class="portlet-row">

<table class="dataTable table-striped table-hover table-border">
	<tbody>
		<tr>
			<td><fmt:message key="waiveRental" /></td>
			<td><c:out value="${rentalOverAmt.RENTAL_ID}"/></td>
		</tr>
		<tr>
			<td><fmt:message key="ODInterestAmt" /></td>
			<td><c:out value="${rentalOverAmt.NET_OVERDUE_AMT}"/></td>
			<input type="hidden"  name="chargeAmt" id="chargeAmt" value="<c:out value="${rentalOverAmt.NET_OVERDUE_AMT}"/>"/>
		</tr>
		<tr>
			<td><fmt:message key="StartDate" /></td>
			<td><fmt:formatDate value="${rentalOverAmt.FROM_OVERDUE_DTE}" pattern="yyyy-MM-dd"/></td>
		</tr>
		<tr>
			<td><fmt:message key="EndDate" /></td>
			<td><fmt:formatDate value="${rentalOverAmt.TO_OVERDUE_DTE}" pattern="yyyy-MM-dd"/></td>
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