<%@page contentType="text/html;charset=GBK" %>
<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script language="JavaScript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>
<script>
var TABLE_NAME = "";

</script>
<script type="text/javascript">
function getReturnData(rDiag){
	var rate =$("#adjustRate").val();
	if(isNaN(rate)){
		alert("<fmt:message key="COMMISSION_RATE"/><fmt:message key="MustIsDigit"/>");
		return false;
	}
	var amt =$("#adjustAmt").val();
	if(isNaN(amt)){
		alert("<fmt:message key="AgemtCommissionFee.paymentAmt"/><fmt:message key="MustIsDigit"/>");
		return false;
	}
	var commission=$("#adjustCommission").val();
	if(isNaN(commission)){
		alert("<fmt:message key="Adjust"/><fmt:message key="Result"/><fmt:message key="MustIsDigit"/>");
		return false;
	}
	var adjustMemo=$("#adjustMemo").val();
	if(adjustMemo == ""){
		alert("<fmt:message key="Adjust"/><fmt:message key="memo"/><fmt:message key="NotNull"/>");
		return false;
	}
	form1.submit();
	
}
function chageAmt(amt){
	var value = amt.value;
	if(isNaN(value)){
		alert("<fmt:message key="AgemtCommissionFee.paymentAmt"/><fmt:message key="MustIsDigit"/>");
	}else{
		var rate =$("#adjustRate").val();
		if(isNaN(rate)){
			alert("<fmt:message key="COMMISSION_RATE"/><fmt:message key="MustIsDigit"/>");
		}else{
			var commission = ( value*rate/100).toFixed(2)
			$("#adjustCommissionDiv").html(commission);
			$("#adjustCommission").val(commission);
		}
	}
}
function chageRate(adjustRate){
	var value = adjustRate.value;
	if(isNaN(value)){
		alert("<fmt:message key="COMMISSION_RATE"/><fmt:message key="MustIsDigit"/>");
	}else{
		var amt =$("#adjustAmt").val();
		if(isNaN(amt)){
			alert("<fmt:message key="AgemtCommissionFee.paymentAmt"/><fmt:message key="MustIsDigit"/>");
		}else{
			var commission = ( value*amt/100).toFixed(2)
			$("#adjustCommissionDiv").html(commission);
			$("#adjustCommission").val(commission);
		}
		
	}
}
</script>

<form name="form1" id="form1"   action="<%=basePath%>collection/agentcommission/adjust.jsp?objectName=AgentCommissionFee&objectEvent=Adjust" method="post">

<table class="dataTable table-border">
   <tbody>
      <tr>
		<td class="tdTitle" align="right"><fmt:message key="AgentName"/>:</td>
		<td>
		  <select id="adjustAgentCode" name="adjustAgentCode">
		  <c:forEach var="p" items="${angentList}" varStatus="vt">
			<option value="<c:out value="${p.agentCode}"/>"   <c:if test="${p.agentCode ==  adjust.adjustAgentCode}">selected="selected"</c:if> /><c:out value="${p.agentName}"/></option>
		  </c:forEach>
		  </select>
		</td>
	</tr>
	   <tr>
		<td class="tdTitle" align="right"><fmt:message key="AgemtCommissionFee.paymentAmt"/>:</td>
		<td>
		<input type="hidden" name="adjustType" id="adjustType" value="<c:out value="${adjust.adjustType}"/>" >
		<input type="hidden" name="applyId" id="applyId" value="<c:out value="${adjust.applyId}"/>" >
		    
		<input type="text" name="adjustAmt" id="adjustAmt" value="<c:out value="${adjust.adjustAmt}"/>" onchange="chageAmt(this)">
	
		</td>
	</tr>
	<tr>
		<td class="tdTitle" align="right"><fmt:message key="COMMISSION_RATE"/>:</td>
		<td>
		<input type="text" name="adjustRate" id="adjustRate" value="<c:out value="${adjust.adjustRate}"/>" onchange="chageRate(this)">%
			
		</td>
	</tr>
	<tr>
		<td class="tdTitle" align="right"><fmt:message key="AgemtCommissionFee.paymentDate"/>:</td>
		<td>
		<c:if test="${adjust.adjustType eq 'A'}">
		<input type="text" name="adjustPaymentDate" id="adjustPaymentDate"  style="width:100px;" value="<c:out value='${adjust.adjustPaymentDate }'/>" class="Wdate" onfocus="WdatePicker({startDate:'%y-%M-%d',dateFmt:'yyyy-MM-dd HH:mm:ss'})"/>
		</c:if>
			
		<c:if test="${adjust.adjustType eq 'T'}">
		<c:out value="${adjust.adjustPaymentDate}"/>
		<input type="hidden" name="adjustPaymentDate" id="adjustPaymentDate"  value="<c:out value="${adjust.adjustPaymentDate}"/>" >
		
		</c:if>
		</td>
	</tr>
	<tr>
		<td class="tdTitle" align="right"><fmt:message key="Adjust"/><fmt:message key="Result"/>:</td>
		<td>
		<input type="hidden" name="adjustCommission" id="adjustCommission" value="<c:out value="${adjust.adjustCommission}"/>">
		 <div id="adjustCommissionDiv">
			<c:out value="${adjust.adjustCommission}"/>
		
		 </div>
		</td>
	</tr>
	<tr>
		<td class="tdTitle" align="right"><fmt:message key="memo"/>:</td>
		<td>
			 <textarea rows="4" cols="40" name="adjustMemo" id="adjustMemo" value="<c:out value="${adjust.adjustMemo}"/>"></textarea>
			
		</td>
	</tr>
	
   </tbody>
</table>
</form>

<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>
<script>
jQuery(document).ready(function() {    
    var t = "<c:out value="${type}"/>";
    if(t=="applySave"){
    	var page = "adjustlist.jsp?objectName=AgentCommissionFee&objectEvent=QueryAdjust";
   		parent.closeDialogRefresh(page);
    }
 });

</script>