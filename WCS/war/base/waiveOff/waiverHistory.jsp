<%@include file="/base/web_engine.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>
<%@page contentType="text/html;charset=GBK" %>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
	<title>Workbench Collection System Home</title>
	<%@ include file="/basepage/header.jsp" %>
</head>

<body>

<div class="page-content" style="padding:0px;width:100%;height:95%;line-height:100px;overflow:auto;overflow-x:hidden;">
   
  <!-- BEGIN int waive off list.-->
  <div class="portlet colors">
  	<!-- BEGIN Category Title-->
	<div class="portlet-title">
         <div class="caption"><i class="fa-home"></i><span id="table_title"> <fmt:message key="waiveOffList" /></span></div>
    </div>
    <!-- END Category Title-->
	<div class="portlet-row">
                        
	<table class="dataTable table-striped table-hover table-border">
	<thead>
			<tr>
				<th><fmt:message key="waiveType" /></th>
				<th><fmt:message key="waiveAmt" /></th>
				<th><fmt:message key="waivePercent" /></th>
				<th><fmt:message key="applyMan" /></th>
				<th>申请时间</th>
				<%--<th><fmt:message key="writeoffStatus" /></th>
				--%><th><fmt:message key="waiveRental" /></th>
				<th><fmt:message key="chargeTypeName" /></th>
				<th><fmt:message key="isApprove" /></th>
				<th><fmt:message key="synStatus" /></th>
				<th>CMS反馈信息</th>				
			</tr>
		</thead>
		<tbody>
			<c:forEach items="${waiveOffList}" var="record2">
				<tr>
				<td align="center"  width="10%">
				<c:if test="${record2.waiveType =='1'}"><fmt:message key="feeWaiveOff" /></c:if>
				<c:if test="${record2.waiveType =='2'}"><fmt:message key="rentalOverInst" /></c:if>
				<c:if test="${record2.waiveType =='3'}"><fmt:message key="rentalInst" /></c:if>
				<c:if test="${record2.waiveType =='4'}"><fmt:message key="packagePrincipal" /></c:if>
				<c:if test="${record2.waiveType =='5'}"><fmt:message key="packageInterest" /></c:if>
				<c:if test="${record2.waiveType =='6'}"><fmt:message key="packageCharge" /></c:if>
				<c:if test="${record2.waiveType =='7'}"><fmt:message key="wcsInterest" /></c:if>
				<c:if test="${record2.waiveType =='8'}"><fmt:message key="wcsCharge" /></c:if>
				</td>
				<td align="center"><c:out value="${record2.waiveAmt}"/></td>
				<td align="center"><c:out value="${record2.waivePercent}"/>%</td>
				<td align="center"><c:out value="${record2.proposer}"/></td>
				<td align="center"><fmt:formatDate value="${record2.createDt}" pattern="yyyy-MM-dd" /></td>
				<%--<td align="center"><c:out value="${record2.writeoffStatus}"/></td>
				--%><td align="center"><c:out value="${record2.waiveRental}"/></td>
				<td align="center"><c:out value="${record2.chargeCode}"/></td>
				<td align="center"><c:if test="${record2.isApprove =='0'}"><fmt:message key="Approved" /></c:if>
					<c:if test="${record2.isApprove =='1'}"><fmt:message key="Reject" /></c:if>
					<c:if test="${record2.isApprove =='2'}"><fmt:message key="notApproved" /></c:if>
					<c:if test="${record2.isApprove =='3'}"><fmt:message key="waitApprove" /></c:if></td>
				<td align="center"><c:if test="${record2.isSyn =='Y'}"><fmt:message key="hasSyn" /></c:if><c:if test="${record2.isSyn =='N'}"><fmt:message key="noSyn" /></c:if></td>
				
				<td align="center" width="5%"><c:out value="${record2.synMsg}"/></td>				
				</tr>
			</c:forEach>
	</tbody>
	</table>
	</div>
   </div>
   <!-- end int waive off. list-->
   <div style="height:25%">
   </div>
</div>

</body>

</html>