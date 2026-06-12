<%@page contentType="text/html;charset=GBK" %>
<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>
var TABLE_NAME = "<fmt:message key="commissionSettlementApply"/>";

</script>
<script type="text/javascript">
function getReturnData(rDiag){
    
	form1.submit();
	rDiag.type="SUBMIT";
}
function closeMyForm(s,settleDate){
	 if(confirm(s)){
		 var page = "commissionfeelist.jsp?objectName=AgentCommissionFee&objectEvent=QueryCommission&settleDate="+settleDate;
	    parent.closeDialogRefresh(page);
	 }else{
		var page = "commissionfeelist.jsp?objectName=AgentCommissionFee&objectEvent=QueryCommission&settleDate="+settleDate;
	    parent.closeDialogRefresh(page);
	 }
}
</script>

<form name="form1" id="form1"   action="<%=basePath%>collection/agentcommission/commissionapply.jsp?objectName=AgentCommissionFee&objectEvent=Apply" method="post">

<table class="dataTable table-border">
   <tbody>
      <tr>
		<td class="tdTitle" align="right"><fmt:message key="AgentName"/>:</td>
		<td>
		    <input type="hidden" name="agentCode" value="<c:out value="${apply.agentCode}"/>">
			<input type="hidden" name="applyState" value="<c:out value="${apply.applyState}"/>">
            <input type="hidden"   name="agentName" id="agentName" value="<c:out value="${apply.agentName}"/>" >
		    <input type="hidden"   name="settlementMonth" id="settlementMonth" value="<c:out value="${apply.settlementMonth}"/>" >
		    <input type="hidden"  name="settlementCount" id="settlementCount" value="<c:out value='${apply.settlementCount}' />">
			<input type="hidden"   name="commission" id="commission" value="<c:out value="${apply.commission}"/>">
			<input type="hidden"    name="applyDate" id="applyDate" value="<fmt:formatDate value="${apply.applyDate}" type="time"/>">
		    <c:out value="${apply.agentName}"/>
		</td>
	</tr>
	   <tr>
		<td class="tdTitle" align="right"><fmt:message key="AgemtCommissionFee.settlementMonth"/>:</td>
		<td>
		<c:out value="${apply.settlementMonth}"/>	
		</td>
	</tr>
	<tr>
		<td class="tdTitle" align="right"><fmt:message key="AgemtCommissionFee.settlementCount"/>:</td>
		<td>
		<c:out value='${apply.settlementCount}' />
			
		</td>
	</tr>
	<tr>
		<td class="tdTitle" align="right"><fmt:message key="settleAmt"/>:</td>
		<td>
			<c:out value="${apply.commission}"/>
		</td>
	</tr>
	<tr>
		<td class="tdTitle" align="right"><fmt:message key="applyDd"/>:</td>
		<td>
		<fmt:formatDate value="${apply.applyDate}"/>
			
		</td>
	</tr>
   </tbody>
</table>
</form>

<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>
<script>
jQuery(document).ready(function() {    
    var t = "<c:out value="${type}"/>";
    var settleDate ="<c:out value="${settleDate}"/>";
    if(t=="applySave"){
    	var page = "commissionfeelist.jsp?objectName=AgentCommissionFee&objectEvent=QueryCommission&settleDate="+settleDate;
    	parent.closeDialogRefresh(page);
    }else if(t =="O"){
    	closeMyForm("<fmt:message key='AgemtCommissionFee.applyFlagO'/>",settleDate);
	}else if(t =="A"){
		closeMyForm("<fmt:message key='AgemtCommissionFee.applyFlagA'/>",settleDate);
	}else if(t =="F"){
		closeMyForm("<fmt:message key='AgemtCommissionFee.applyFlag'/>",settleDate);
	}else if(t=="N"){
		closeMyForm("<fmt:message key='AgemtCommissionFee.applyFlagN'/>",settleDate);
	}
 });

</script>