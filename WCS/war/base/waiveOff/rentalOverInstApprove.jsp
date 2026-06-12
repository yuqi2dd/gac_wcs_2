<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model Type";
 	
 %>
   <%@page contentType="text/html;charset=GBK" %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script type="text/javascript">
 	var TABLE_NAME = "Case stage transfering application";
 	
 	var action = '<%=basePath%>base/waiveOff/approveFinish.jsp?objectName=FeeWaiveoff&objectEvent=';
 	function approve(){
 		var isOverMaxAmt='<c:out value="${overMaxWaiveAmt}"/>';
 		//alert(isOverMaxAmt);
 		var approver=document.getElementById("approver").value;
 		if((approver==null||""==approver)&&"N"!=isOverMaxAmt){
 			alert('下一级别审批人，不可为空。如无法选择审批人，请联系系统管理员！');
			return;
 		}
 		var url = "<%=basePath%>base/ajaxpage.jsp?objectName=FeeWaiveoff&objectEvent=CheckIsCancel&procInstId=<c:out value="${waiveOff.procInstId}"/>";
		$.get(url,function(isCancel) {
		isCancel = isCancel.replace(/\r\n/g, '');
				if (isCancel == 'Y') {
					
					alert('该费用减免已取消申请，无法再发起审批');
					return;
				} else {
				 		if('<c:out value="${waiveOff.approveStage}"/>' != '1'){
				 			if(document.getElementById("approver").value == ''){
					 			alert('<fmt:message key="Approver" /><fmt:message key="NotNull" />');
					 			return;
				 			}
				 		}
				 		action = action+'FeeWaiveOffApprove';
				 		document.form1.action = action;
				 		document.form1.submit();
				}
	
			});
 	}
 	
 	function reject(){
 		var url = "<%=basePath%>base/ajaxpage.jsp?objectName=FeeWaiveoff&objectEvent=CheckIsCancel&procInstId=<c:out value="${waiveOff.procInstId}"/>";
 		$.get(url,function(isCancel) {
 		isCancel = isCancel.replace(/\r\n/g, '');
				if (isCancel =='Y') {
					alert('该费用减免已取消申请，无法再发起拒绝');
					return;
				} else {
			 		action = action+'FeeWaiveOffReject';
			 		document.form1.action = action;
			 		document.form1.submit();
			 		}
	
			});
 	}
 	
 	function back(){
 		window.location = '<%=basePath%>base/wf/procinstlist.jsp?objectName=ProcessInst&objectEvent=Query';
 	}
</script>
<body>
<form name="form1" action="" method="post">
<input type="hidden"  name="procInstId" value="<c:out value="${waiveOff.procInstId}"/>"/>
<input type="hidden"  name="id" value="<c:out value="${waiveOff.id}"/>"/>
<input type="hidden"  name="overMaxWaiveAmt" value="<c:out value="${overMaxWaiveAmt}"/>"/>
<input type="hidden"  name="waiveType" value="2"/>
<!-- BEGIN Category Title-->
<div class="portlet-row">

<table class="dataTable table-striped table-hover table-border">
	<tbody>
		<tr>
			<td><fmt:message key="CaseSum.contractNo" /></td>
			<td><c:out value="${contractNo}"/></td>
		</tr>
		<tr>
			<td><fmt:message key="CaseSum.bpMain.businessPartnerNme" /></td>
			<td><c:out value="${customerName}"/></td>
		</tr>
		<tr>
			<td><fmt:message key="waiveRental" /></td>
			<td><c:out value="${rentalOverAmt.RENTAL_ID}"/></td>
		</tr>
		<tr>
			<td><fmt:message key="ODInterestAmt" /></td>
			<input type="hidden" id="overdueAmtNet" name="overdueAmtNet" value="<c:out value="${rentalOverAmt.NET_OVERDUE_AMT}"/>"/>
			<td><c:out value="${rentalOverAmt.NET_OVERDUE_AMT}"/></td>
		</tr>
		<tr>
			<td><fmt:message key="StartDate" /></td>
			<td><fmt:formatDate value="${rentalOverAmt.FROM_OVERDUE_DTE}" pattern="yyyy-MM-dd"/></td>
		</tr>
		<tr>
			<td><fmt:message key="EndDate" /></td>
			<input type="hidden" id="odiTodte" name="odiTodte" value="<c:out value="${rentalOverAmt.TO_OVERDUE_DTE}"/>"/>
			<td><fmt:formatDate value="${rentalOverAmt.TO_OVERDUE_DTE}" pattern="yyyy-MM-dd"/></td>
		</tr>
		<tr>
			<td><fmt:message key="waivePercent" /></td>
			<td><c:out value="${waiveOff.waivePercent}"/>%</td>
		</tr>
		<tr>
			<td><fmt:message key="waiveAmt" /></td>
			<input type="hidden" id="waiveAmt" name="waiveAmt" value="<fmt:formatNumber value="${rentalOverAmt.NET_OVERDUE_AMT * waiveOff.waivePercent / 100}" pattern="#0.00#"/>"/>
			<td><fmt:formatNumber value="${rentalOverAmt.NET_OVERDUE_AMT * waiveOff.waivePercent / 100}" pattern="#0.00#"/>&nbsp; <font color="red"> <fmt:message key="feewaiveInfo" /></font></td>
		</tr>
		<tr>
			<td><fmt:message key="waiveReason" /></td>
			<td><c:out value="${waiveOff.waiveReason}"/></td>
		</tr>
		
		<tr>
			<td><fmt:message key="Approver" /></td>
			<td>
				<select name="approver" id="approver">
				<c:if test="${overMaxWaiveAmt != 'N'}">
			    <c:forEach items="${userList}" var="user">
			    	<option value="<c:out value="${user[0].userId}"/>:<c:out value="${user[1]}"/>"><c:out value="${user[0].userNameI18N}"/></option>
			    </c:forEach>
			    </c:if>
			    </select>
			</td>
		</tr>
		
		<tr>
			<td><fmt:message key="memo" /></td>
			<td><textarea name="waiveReason" rows="4" cols="40" id="waiveReason"></textarea></td>
		</tr>
	</tbody>
	</table>
</div>
</form>
<div class="form-actions">
   <%-- <button type="button" class="btn colors" onclick="window.location.href='orgnew.jsp?objectName=Org&objectEvent=PreAdd&parentOrgId=<c:out value="${record.orgId}"/>'"><fmt:message key="Add"/></button>   --%> 
  <button type="button" onclick="approve()" class="btn <%=TABLE_COLOR%>"><fmt:message key="Approve"/></button>
  <button type="button" onclick="reject()" class="btn <%=TABLE_COLOR%>"><fmt:message key="Reject"/></button>
   <button type="button" onclick="back()" class="btn default"><fmt:message key="Back"/></button>
   <c:if test="${overMaxWaiveAmt == 'Y'&&isCheck=='N'}">
			<font color="red"><fmt:message key="overmaxWaiveAmt" />
			</font>
	</c:if>
	   <c:if test="${overMaxWaiveAmt == 'B'}">
		   <font color="red"><fmt:message key="transToBank" />
		   </font>
	   </c:if>
</div>
