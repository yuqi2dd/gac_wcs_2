<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model Type";
 	
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>
 	var TABLE_NAME = '<fmt:message key="approvalList"/>';
 	function reject(){
 		if(window.confirm('<fmt:message key="Reject"/>?')){
 		    form1.action="<%=basePath%>process.jsp?objectName=CfvFeeManager&objectEvent=Reject";
 			form1.submit();
 		}
 	}
 	
 	function approve(){
 		if(window.confirm('<fmt:message key="Approve"/>?')){

 			form1.action="<%=basePath%>process.jsp?objectName=CfvFeeManager&objectEvent=Approve";
 			form1.submit();
 		}
 	}
 	
</script>
<form name="form1" action="" method="post">
<input type="hidden" name="procInstId" value="<c:out value="${procInst.procInstId}"/>"/>
<!-- <input tyle="hidden" -->
<table class="dataTable table-striped table-hover table-border">
	<tbody>
		<tr>
			<td width="200" align="right"><fmt:message key="UserID"/>:</td>
			<td>&nbsp;<c:out value="${apply.userId}"/></td>
		</tr>
		<tr>
			<td width="200" align="right"><fmt:message key="cfvFee.feeDate"/>:</td>
			<td>&nbsp;<c:out value="${feeDate}"/></td>
		</tr>
		<tr>
			<td width="200" align="right"><fmt:message key="Approver"/>:</td>
			<td>&nbsp;<c:out value="${procInst.currentUser}"/></td>
		</tr>
		<tr>
			<td width="200" align="right"><fmt:message key="ApprovalMemo"/>:</td>
			<td>&nbsp;<textarea name="ApprovalMemo" rows="10" cols="45" id="ApprovalMemo"></textarea> </td>
		</tr>
		
</tbody>
</table>
</form>
<table class="dataTable table-striped table-hover table-border">
	
<thead>
	
  	<tr>
   	    <th><fmt:message key='cfvFee.feeType'/></th>
		<th><fmt:message key='cfvFee.parkingFee'/></th>
		<th><fmt:message key='cfvFee.tollFee'/></th>
		<th><fmt:message key='cfvFee.refuelingFee'/></th>
		<th><fmt:message key='cfvFee.hotelFee'/></th>
		<th><fmt:message key='cfvFee.otherFee'/></th>
  </tr>
  </thead>
  <tr>
		<td><fmt:message key='cfvFee.oldFee'/></td>
		<td><c:out value="${apply.oldParkingFee}"/> </td>
		<td><c:out value="${apply.oldTollFee}"/></td>
		<td><c:out value="${apply.oldRefuelingFee}" /></td>
		<td><c:out value="${apply.oldHotelFee}" /></td>
		<td><c:out value="${apply.oldOtherFee}" /></td>
	</tr>
	<tr>
		<td><fmt:message key='cfvFee.newFee'/></td>
		<td><c:out value="${apply.parkingFee}"/></td>
		<td><c:out value="${apply.tollFee}"/></td>
		<td><c:out value="${apply.refuelingFee}" /></td>
		<td><c:out value="${apply.hotelFee}" /></td>
		<td><c:out value="${apply.otherFee}" /></td>
	</tr>
</table>

<div class="form-actions">
   <%-- <button type="button" class="btn colors" onclick="window.location.href='orgnew.jsp?objectName=Org&objectEvent=PreAdd&parentOrgId=<c:out value="${record.orgId}"/>'"><fmt:message key="Add"/></button>   --%> 
  <button type="submit" onclick="approve();" class="btn colors"><fmt:message key="Approve"/></button>
  <button type="button" onclick="reject();" class="btn colors"><fmt:message key="Reject"/></button>
  <a class="btn colors" href="<%=basePath %>base/wf/procinstlist.jsp?objectName=ProcessInst&objectEvent=Query"><fmt:message key="Back"/></a>                                      
</div>
<table class="dataTable table-striped table-hover table-border">
	<thead>
		<tr>
			<th><fmt:message key="NodeName"/></th>
			<th><fmt:message key="UserID"/></th>
			<th><fmt:message key="ApproveDate"/></th>
			<th><fmt:message key="memo"/></th>
		</tr>
	</thead>
	<tbody>
	<c:forEach var="trace" items="${traceList}" varStatus="vt">
		<tr>
			<td><c:out value="${trace.nodeDefName }"/></td>
			<td><c:out value="${trace.handleUser}"/></td>
			<td><c:out value="${trace.handleTime}"/></td>
			<td><c:out value="${trace.comments}"/></td>
		</tr>
	</c:forEach>
</tbody>
</table>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>