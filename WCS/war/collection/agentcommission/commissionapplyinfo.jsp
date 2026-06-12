<%@ include file="/basepage/module/datalist_header.jsp" %>
<script language="JavaScript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>
<%@page contentType="text/html;charset=GBK" %>
<script>
 	var TABLE_NAME =  "<fmt:message key="commissionSettlement"/>";;
 	
</script>	
<script type="text/javascript">
function getReturnData(rDiag){
	parent.closeDialog();
}
</script>

<form name="form1" action="commissionfeelist.jsp?objectName=AgentCommissionFee&objectEvent=QueryCommission" method="post">

<table class="dataTable table-border">
   <tbody>
      <tr>
		<td class="tdTitle" align="right" width="25%"><fmt:message key="AgentName"/>:</td>
		<td width="25%">
		    <c:out value="${apply.agentName}"/>
		</td>
	 	<td class="tdTitle" align="right" width="25%"><fmt:message key="AgemtCommissionFee.settlementCount"/>:</td>
		<td width="25%">
		<c:out value='${apply.settlementCount}' />
			
		</td>
		
	</tr>
	<tr>
	<td class="tdTitle" align="right"><fmt:message key="AgemtCommissionFee.settlementMonth"/>:</td>
		<td>
		<c:out value="${apply.settlementMonth}"/>	
		</td>
		<td class="tdTitle" align="right"><fmt:message key="applyDd"/>:</td>
		<td colspan="1">
		<fmt:formatDate value="${apply.applyDate}"/>
		</td>
	</tr>
	<tr>
		<td class="tdTitle" align="right"><fmt:message key="settleAmt"/>:</td>
		<td>
			<c:out value="${apply.commission}"/>
		</td>
		<td class="tdTitle" align="right"><fmt:message key="AgemtCommissionFee.applyState"/>:</td>
		<td colspan="1">
			<c:if test="${apply.applyState eq 'P'}">待复核</c:if>
			<c:if test="${apply.applyState eq 'C'}">已复核</c:if>
        	<c:if test="${apply.applyState eq 'Y'}">已归档</c:if>
		 	<c:if test="${apply.applyState eq 'N'}">拒绝</c:if>
		</td>
	</tr>
	<tr>
		<td class="tdTitle" align="right"><fmt:message key="ApprovalMemo"/>:</td>
		<td colspan="3">
		<c:out value="${apply.approvalMemo}"/>
			
		</td>
	</tr>
   </tbody>
</table>
<table class="dataTable table-striped table-hover table-border">
	<thead>
	<!-- <th style="width:1.5%" align="center"><input type="checkbox" class="noBorder" value="1" onclick="checkAll(this,'feeIdList');" /></th>
		 -->
	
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
	 <th width ="5%">
	 <fmt:message key="checkUser" />
	 </th>
	 <th width ="5%">
	 <fmt:message key="Status" />
	</th>
	 
	</thead>	
	<c:forEach var="commissionFee" items="${commissionFees}" varStatus="vt" >
    <tr  >
    <!-- 
       <td align="center">
		  <input type='checkbox' name='feeIdList' title="<c:out value="${commissionFee.id}"/>" alt="<c:out value="${commissionFee.settle_state}"/>" value="<c:out value="${commissionFee.id}" />">
		</td>
		 -->
      
        <td>
        <c:out value="${commissionFee.contract_no}" />
       </td>
       <td>
         <c:if test="${commissionFee.plac_Type eq 'A'}">外包收全款</c:if>
         <c:if test="${commissionFee.plac_Type eq 'C'}">外包收车</c:if>
		 <c:if test="${commissionFee.plac_Type eq 'O'}">外包收逾期款</c:if>
	   </td>
	   <td>
        <c:out value="${commissionFee.assign_overdue_dd}" />
       </td>
       <td>
        <c:out value="${commissionFee.plac_date}" />
       </td>
       <td>
        <c:out value="${commissionFee.payment_date}" />
       </td>
       <td>
        <c:out value="${commissionFee.settle_date}" />
       </td>
       <td>
        <c:out value="${commissionFee.payment_amt}" />
       </td>
       <td>
        <c:out value="${commissionFee.settle_days}" />
       </td>
        <td>
        <c:out value="${commissionFee.commission_rate}" />%
       </td>
        <td>
        <c:out value="${commissionFee.commission}" />
       </td>
       <td>
        <c:out value="${commissionFee.curr_user}" />
       </td>
       <td>
        <c:if test="${commissionFee.settle_state eq 'N'}">未结算</c:if>
        <c:if test="${commissionFee.settle_state eq 'P' and commissionFee.adjust_state eq 'P' }">  
       	  <fmt:message key="Apply" /><fmt:message key="Adjust" />
		   
		 </c:if>
         <c:if test="${commissionFee.settle_state eq 'P' and commissionFee.adjust_state eq 'N'}">  
       	   <fmt:message key="commissionSettlementApply" />
		 </c:if>
		 <c:if test="${commissionFee.adjust_state eq 'Y' }">调整作废</c:if>
         <c:if test="${commissionFee.settle_state eq 'C'}">已复核</c:if>
		 <c:if test="${commissionFee.settle_state eq 'Y'}">已归档</c:if>
	   </td>
      </tr>
	</c:forEach>			
</table>		
</form>			
<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>
