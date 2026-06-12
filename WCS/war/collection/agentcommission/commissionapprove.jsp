<%@ include file="/basepage/module/datalist_header.jsp" %>
<script language="JavaScript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>
<%@page contentType="text/html;charset=GBK" %>
<%
	String TABLE_COLOR = "blue"; //green red blue yellow purple 
%>
<script>
 	var TABLE_NAME =  "<fmt:message key="commissionSettlement"/>";;
 	
</script>	
<script type="text/javascript">

	function back(){
		window.location = '<%=basePath%>collection/agentcommission/commissionapprovelist.jsp?objectName=AgentCommissionFee&objectEvent=QueryApplyCommission';
	}
	
	function approve(){
 		//document.form1.action = action;
		var approvalMemo =$("#approvalMemo").val();
		//if(approvalMemo==""){
		//	alert("<fmt:message key='ApprovalMemo'/>"+"<fmt:message key='NotNull'/>");
		//	return;
		//}
 		showLoading();
 		document.form1.submit();
 		showLoading();
 	}
	function reject(){
		var approvalMemo =$("#approvalMemo").val();
		if(approvalMemo==""){
			alert("<fmt:message key='ApprovalMemo'/>"+"<fmt:message key='NotNull'/>");
			return;
		}
		
 		document.form1.action = "<%=basePath%>collection/agentcommission/commissionapprove.jsp?objectName=AgentCommissionFee&objectEvent=Reject";
 		showLoading();
 		document.form1.submit();
 		showLoading();
 	}
	//采用jquery easyui loading css效果 
 	function showLoading(){
 	   	$("<div class=\"datagrid-mask\"></div>").css({ display: "block", width: "100%", height: $(document).height() }).appendTo("body");  
 	   	$("<div class=\"datagrid-mask-msg\"></div>").html("正在同步，请稍候。。。").appendTo("body").css({ display: "block", left: ($(document).outerWidth(true) - 190) / 2, top: ($(document).height() - 45) / 2 });
 	    $("<div class=\"datagrid-mask-msg\"></div>").css({zIndex:"99999999999"});
 	 } 
</script>

<form name="form1" action="commissionapprove.jsp?objectName=AgentCommissionFee&objectEvent=Approve"  method="post">

<table class="dataTable table-border">
   <tbody>
      <tr>
		<td class="tdTitle" align="right" width="25%"><fmt:message key="AgentName"/>:</td>
		<td width="25%">
		    <input type="hidden" name="id" value="<c:out value="${apply.id}"/>">
		    <input type="hidden" name="agentCode" value="<c:out value="${apply.agentCode}"/>">
			<input type="hidden" name="applyState" value="<c:out value="${apply.applyState}"/>">
            <input type="hidden"   name="agentName" id="agentName" value="<c:out value="${apply.agentName}"/>" >
		    <input type="hidden"   name="settlementMonth" id="settlementMonth" value="<c:out value="${apply.settlementMonth}"/>" >
		    <input type="hidden"  name="settlementCount" id="settlementCount" value="<c:out value='${apply.settlementCount}' />">
			<input type="hidden"   name="commission" id="commission" value="<c:out value="${apply.commission}"/>">
			<input type="hidden"    name="applyDate" id="applyDate" value="<c:out value="${apply.applyDate}" />">
		    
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
		   <c:if test="${applyState =='C' }">
			 <textarea rows="4" cols="40" id="approvalMemo" name="approvalMemo" value="<c:out value="${apply.approvalMemo}"/>"></textarea>
			</c:if>
			<c:if test="${applyState !='C' }">
              <c:out value="${apply.approvalMemo}"/>
			</c:if>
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
         <c:if test="${commissionFee.settle_state eq 'C'}">已复核</c:if>
		 <c:if test="${commissionFee.settle_state eq 'Y'}">已归档</c:if>
		 </td>
      </tr>
	</c:forEach>			
</table>		
</form>			
<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>
<div class="form-actions">
   <%-- <button type="button" class="btn colors" onclick="window.location.href='orgnew.jsp?objectName=Org&objectEvent=PreAdd&parentOrgId=<c:out value="${record.orgId}"/>'"><fmt:message key="Add"/></button>   --%> 
  <c:if test="${applyState =='C' }">
  <button type="button" onclick="approve()" class="btn <%=TABLE_COLOR%>" id="btnApprove"><fmt:message key="Archive"/></button>
  <button type="button" onclick="reject()" class="btn <%=TABLE_COLOR%>" id="btnReject"><fmt:message  key="Reject"/></button>
   </c:if>
   <button type="button" onclick="back()" class="btn default"><fmt:message key="Back"/></button>      
<script>
jQuery(document).ready(function() {    
    var t = "<c:out value="${type}"/>";
    if(t=="NoCheck"){
    	alert('<fmt:message key="NoCheck"/>')
	}
 });

</script>                                
</div>