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
	var noHandlerFlag = '<c:out value="${noHandlerFlag}"/>';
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
 		if('<c:out value="${isFirstCIF}"/>' != 'Y'){
	 		if(document.getElementById("approver").value == ''){
	 			alert('<fmt:message key="checkUser" /><fmt:message key="NotNull" />');
	 			return false;
	 		}
 		}
		form1.submit();
		
		
	}
	
 	function waiveOffPercent(){
 		var oldAmt = $("#chargeAmt").val();
 		var wpercent = $("#waivePercent").val();
 		if(wpercent > 100){
 			alert('<fmt:message key="waivePercentlarge" />%');
 			return false;
 		}
 		var amt = oldAmt * wpercent * 0.01;
 		var newAmt = $("#waiveAmt").val(parseFloat(amt).toFixed(3));
 	}
 	
 	function waiveOffAmt(){
 		var oldAmt = $("#chargeAmt").val();
 		var waiveAmt = $("#waiveAmt").val();
 		if(isNaN(parseFloat(waiveAmt))){
 			alert('<fmt:message key="waiveAmt" /><fmt:message key="MustIsDigit" />');
 			return false;
 		}
 		if(parseFloat(waiveAmt) > parseFloat(oldAmt)){
 			alert('<fmt:message key="waiveAmtLargeOld" />');
 			return false;
 		}
 		var percent = waiveAmt/oldAmt * 100;
 		$("#waivePercent").val(parseFloat(percent).toFixed(3));
 		$("#waiveAmt").val(parseFloat(waiveAmt).toFixed(3));
 	}
 	
 	 
 	 
			

</script>
<body>

<c:if test="${type == 'exsits'}">
该费用已经发起减免，请重试!
</c:if>
<c:if test="${type != 'exsits'}">
<c:if test="${isFirstCIF != 'Y'}">
<form name="form1" action="<%=basePath%>base/waiveOff/waiveOffApply.jsp?objectName=FeeWaiveoff&objectEvent=FeeWaiveOffApp" method="post">
</c:if>
<c:if test="${isFirstCIF == 'Y'}">
<form name="form1" action="<%=basePath%>base/waiveOff/waiveOffApply.jsp?objectName=FeeWaiveoff&objectEvent=FeeWaiveOffFirst" method="post">
</c:if>
<input type="hidden"  name="caseId" value="<c:out value="${caseId}"/>"/>
<input type="hidden"  name="taskId" value="<c:out value="${taskId}"/>"/>
<input type="hidden"  name="contractId" value="<c:out value="${chargeFee.CONTRACT_ID}"/>"/>
<input type="hidden"  name="waiveType" value="1"/>
<input type="hidden"  name="chargeCde" value="<c:out value="${chargeFee.CHARGE_CDE}"/>"/>
<input type="hidden"  name="chargeSeq" value="<c:out value="${chargeFee.CHARGE_SEQ}"/>"/>
<input type="hidden" name="isFirstCIF" value="<c:out value="${isFirstCIF}"/>">
<!-- BEGIN Category Title-->
<div class="portlet-row">

<table class="dataTable table-striped table-hover table-border">
	<tbody>
		<tr>
			<td><fmt:message key="chargeTypeName" /></td>
			<td><c:out value="${chargeFee.CHARGE_DSC}"/></td>
		</tr>
		<tr>
			<td><fmt:message key="feeAmt" /></td>
			<td id="chargeAmt_td">
			</td>
			
			<input type="hidden"  name="chargeAmt" id="chargeAmt" value=""/>
		</tr>
		<tr>
			<td><fmt:message key="chargeSeq" /></td>
			<td><c:out value="${chargeFee.CHARGE_SEQ}"/></td>
		</tr>
		<tr>
			<td><fmt:message key="waivePercent" /></td>
			<td><input type="text" name="waivePercent" id="waivePercent" onchange="waiveOffPercent()"/>%</td>
		</tr>
		<tr>
			<td><fmt:message key="waiveAmt" /></td>
			<td><input type="text" name="waiveAmt" id="waiveAmt" onblur="waiveOffAmt()"/></td>
		</tr>
		<c:if test="${isFirstCIF != 'Y'}">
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
		</c:if>
		<tr>
			<td><fmt:message key="waiveReason" /></td>
			<td><textarea name="waiveReason" rows="4" cols="40" id="waiveReason"></textarea></td>
		</tr>
	</tbody>
	</table>
</div>
</form>
</c:if>
<script>
      jQuery(document).ready(function() {    
    	 
    	
         var t = "<c:out value="${type}"/>";
         if(t=="saved"){
         	parent.closeDialog();
         	parent.parent.handleReturn("Refresh");
         }else if(t=="exsits"){
        	 parent.parent.handleReturn("Refresh");
         }else{
        	 var levamt = parseFloat('<c:out value="${chargeFee.CHARGE_AMT}" default="0"/>') -  parseFloat('<c:out value="${chargeFee.SETTLE_AMT}" default="0"/>') - parseFloat('<c:out value="${chargeFee.WAIVEOFFED_AMT}" default="0"/>') - parseFloat('<c:out value="${chargeFee.ADJUSTED_AMT}" default="0"/>');
        	 $("#chargeAmt").val(levamt); 
        	 $("table tr").eq(1).find("td").eq(1).html(levamt);
         }
      });
    </script>
</body>
</html>