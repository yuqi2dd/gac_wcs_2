<%@ include file="/basepage/module/datalist_header.jsp" %>
<script language="JavaScript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>
<%@page contentType="text/html;charset=GBK" %>
<%
	String TABLE_COLOR = "blue"; //green red blue yellow purple 
%>
<script>
 	var TABLE_NAME =  "<fmt:message key="commissionSettlement"/>";;
 	function getReturnData(rDiag){
 		parent.closeDialog();
 	}
</script>	


<form name="form1" action="commissionadjustapprove.jsp?objectName=AgentCommissionFee&objectEvent=AdjustApprove"  method="post">

<table class="dataTable table-border">
   <tbody>
      <tr>
		<td class="tdTitle" align="right" width="25%"><fmt:message key="applyMan"/>:</td>
		<td width="25%">
		    <input type="hidden" name="id" value="<c:out value="${adjustApply.id}"/>">
		   
		    <c:out value="${adjustApply.adjuster}"/>
		</td>
	 	<td class="tdTitle" align="right" width="25%"><fmt:message key="applyDd"/>:</td>
		<td width="25%">
		<c:out value='${adjustApply.adjustDate}' />
			
		</td>
		
	</tr>
	<tr>
	<td class="tdTitle" align="right"><fmt:message key="Type"/>:</td>
		<td>
		 <c:if test="${adjustApply.adjustType eq 'T'}">调整</c:if>
         <c:if test="${adjustApply.adjustType eq 'A'}">增加</c:if>
		</td>
		<td class="tdTitle" align="right"><fmt:message key="AgemtCommissionFee.applyState"/>:</td>
		<td colspan="1">
		 <c:if test="${adjustApply.adjustState eq 'P'}">待复核</c:if>
         <c:if test="${adjustApply.adjustState eq 'T'}">已复核</c:if>
		 <c:if test="${adjustApply.adjustState eq 'N'}">拒绝</c:if>
		</td>
	</tr>
	<tr>
		<td class="tdTitle" align="right"><fmt:message key="memo"/>:</td>
		<td colspan="3">
              <c:out value="${adjustApply.adjustMemo}"/>
		</td>
	</tr>
   </tbody>
</table>
<table class="dataTable table-striped table-hover table-border">
	<thead>
	<th width="16%">
		<fmt:message key="AgentName" />
	</th>
    <th width="6%">
   		<fmt:message key="casesumnew.contract_no" />
    </th>
    <th width="7%">
    	<fmt:message key="AgentType" />
    </th>
    <th width="8%">
    	<fmt:message key="AssignOverdueDD" />
    </th>
    <th width ="6%">
      <fmt:message key="OutsourceCase.placDate" />
	</th>
	<th width ="6%">
	<fmt:message key="AgemtCommissionFee.paymentDate" />
	</th>
	 <th width ="6%">
	 <fmt:message key="AgemtCommissionFee.settlementDate" />
	</th>
	 <th width ="5%">
	 <fmt:message key="AgemtCommissionFee.paymentAmt" />
	</th>
	 <th width ="5%">
	 <fmt:message key="AgemtCommissionFee.settlementDays" />
	</th>
	 <th width ="4%">
	 <fmt:message key="COMMISSION_RATE" />
	</th>
	 <th width ="5%">
	 <fmt:message key="COMMISSION_PAID" />
	</th>
	</thead>
	<tr>
	<td colspan="11">调整/增加前</td>
	</tr>
	 <tr  >
    <td>
        <c:out value="${applyFee.agent_name}" />
       </td>
        <td>
        <c:out value="${applyFee.contract_no}" />
       </td>
       <td>
         <c:if test="${applyFee.plac_Type eq 'A'}">外包收全款</c:if>
         <c:if test="${applyFee.plac_Type eq 'C'}">外包收车</c:if>
		 <c:if test="${applyFee.plac_Type eq 'O'}">外包收逾期款</c:if>
	   </td>
	   <td>
        <c:out value="${applyFee.assign_overdue_dd}" />
       </td>
       <td>
        <c:out value="${applyFee.plac_date}" />
       </td>
       <td>
        <c:out value="${applyFee.payment_date}" />
       </td>
       <td>
        <c:out value="${applyFee.settle_date}" />
       </td>
       <td>
        <c:out value="${applyFee.payment_amt}" />
       </td>
       <td>
        <c:out value="${applyFee.settle_days}" />
       </td>
        <td>
        <c:out value="${applyFee.commission_rate}" />%
       </td>
        <td>
        <c:out value="${applyFee.commission}" />
       </td>
       
      </tr>
	
	<tr>
	<td colspan="11">调整/增加后</td>
	</tr>
	 <tr >
       <td  <c:if test="${adjustFee.agent_name ne applyFee.agent_name }" >bgcolor="red"</c:if> >
        <c:out value="${adjustFee.agent_name}" />
       </td>
        <td>
        <c:out value="${adjustFee.contract_no}" />
       </td>
       <td>
         <c:if test="${adjustFee.plac_Type eq 'A'}">外包收全款</c:if>
         <c:if test="${adjustFee.plac_Type eq 'C'}">外包收车</c:if>
		 <c:if test="${adjustFee.plac_Type eq 'O'}">外包收逾期款</c:if>
	   </td>
	   <td>
        <c:out value="${adjustFee.assign_overdue_dd}" />
       </td>
       <td>
        <c:out value="${adjustFee.plac_date}" />
       </td>
       <td <c:if test="${adjustFee.payment_date ne applyFee.payment_date }" >bgcolor="red"</c:if> >
        <c:out value="${adjustFee.payment_date}" />
       </td>
       <td>
        <c:out value="${adjustFee.settle_date}" />
       </td>
       <td  <c:if test="${adjustFee.payment_amt ne applyFee.payment_amt }" >bgcolor="red"</c:if> >
        <c:out value="${adjustFee.payment_amt}" />
       </td>
       <td>
        <c:out value="${adjustFee.settle_days}" />
       </td>
        <td  <c:if test="${adjustFee.commission_rate ne applyFee.commission_rate }" >bgcolor="red"</c:if> >
        <c:out value="${adjustFee.commission_rate}" />%
       </td>
        <td  <c:if test="${adjustFee.commission ne applyFee.commission }" >bgcolor="red"</c:if> >
        <c:out value="${adjustFee.commission}" />
       </td>
       
      </tr>	
</table>		
</form>			
<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>
