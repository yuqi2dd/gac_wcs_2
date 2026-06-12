<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model Type";
 	
 %>
 <%@page contentType="text/html;charset=GBK" %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script type="text/javascript">
 	var TABLE_NAME = "<fmt:message key="feeWaiveOff" />";
 	
 	function back(){
 		window.location = '<%=basePath%>base/wf/procinstlist.jsp?objectName=ProcessInst&objectEvent=Query';
 	}
</script>
<body>

<form name="form1" action="" method="post">
<!-- BEGIN Category Title-->
<div class="portlet-row">

<table class="dataTable table-striped table-hover table-border">
	  
	<tbody>	  
		<tr>
			<td><fmt:message key="CaseSum.bpMain.businessPartnerNme" /></td>
			<td><c:out value="${customerName}"/></td>
		</tr>
		<tr>
			<td colspan="2" align="center">申请减免列表
			</td>
		</tr>
		<tr>
			<td colspan="2">
			   <%--减免项列表 --%>
			   <table class="dataTable table-striped table-hover table-border">
				  <thead>
					  <tr>
					  		<th><fmt:message key="CaseSum.contractNo" /></th>
						    <th align="center">金额类型</th>
						    <th>金额</th>
							<th>减免百分比</th>				
							<th>减免金额</th>
							
							<%-- 审批通过后，显示同步信息 --%>
							<c:if test="${isApprove =='0'}">
								<td><fmt:message key="synStatus" /></td>
								<td>同步信息</td>		
							</c:if>		
					  </tr>
				  </thead>
				  <tbody>
				    <c:forEach items="${waiverlist}" var="waiver">
					     <tr>
					      	<td>
					        <c:out value="${waiver[1]}"/>
					        </td>
							<td>
								<c:if test="${waiver[0].waiveType =='1'}"><fmt:message key="feeWaiveOff" /></c:if>
								<c:if test="${waiver[0].waiveType =='2'}"><fmt:message key="rentalOverInst" /></c:if>
								<c:if test="${waiver[0].waiveType =='3'}"><fmt:message key="rentalInst" /></c:if>
								<c:if test="${waiver[0].waiveType =='4'}"><fmt:message key="packagePrincipal" /></c:if>
								<c:if test="${waiver[0].waiveType =='5'}"><fmt:message key="packageInterest" /></c:if>
								<c:if test="${waiver[0].waiveType =='6'}"><fmt:message key="packageCharge" /></c:if>
								<c:if test="${waiver[0].waiveType =='7'}"><fmt:message key="wcsInterest" /></c:if>
								<c:if test="${waiver[0].waiveType =='8'}"><fmt:message key="wcsCharge" /></c:if>
							</td>
							
							<td><c:out value="${waiver[0].amtWhenWaive}"/></td>
							<td><c:out value="${waiver[0].waivePercent}"/></td>
							<td><c:out value="${waiver[0].waiveAmt}"/></td>
							
							<%-- 审批通过后，显示同步信息 --%>
							<c:if test="${isApprove =='0'}">						
				                <td><c:if test="${waiver[0].isSyn =='Y'}"><fmt:message key="hasSyn" /></c:if><c:if test="${waiver[0].isSyn =='N'}"><fmt:message key="noSyn" /></c:if></td>
				                <td width="5%"><c:out value="${waiver[0].synMsg}"/></td>		                
			                </c:if>	
						 </tr>
				    </c:forEach>
				  </tbody>
				</table> 
			</td>
		</tr>
		
		<tr>
			<td width="20%">总<fmt:message key="waiveAmt" /></td>
			<td><fmt:formatNumber value="${totalWaiveAmt}" pattern="#0.00"/></td>
		</tr>
		<tr>
			<td><fmt:message key="waiveReason" /></td>
			<td><c:out value="${waiveReason}"/></td>
		</tr>
		
		<tr>
			<td><fmt:message key="isApprove" /></td>
			<td><c:if test="${isApprove =='0'}"><fmt:message key="Approved" /></c:if>
					<c:if test="${isApprove =='1'}"><fmt:message key="Reject" /></c:if>
					<c:if test="${isApprove =='2'}"><fmt:message key="notApproved" /></c:if>
					<c:if test="${isApprove =='3'}"><fmt:message key="waitApprove" /></c:if></td>
		</tr>
	</tbody>
	</table>
</div>
</form>

<div class="form-actions">
   <button type="button" onclick="back()" class="btn default"><fmt:message key="Back"/></button>                                      
</div>