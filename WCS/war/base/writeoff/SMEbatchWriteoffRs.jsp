<%@page contentType="text/html;charset=GBK" %>
<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>

<script>
 	var TABLE_NAME = "批量核销申请";
</script>
<BR>
<c:if test="${checkResult=='Y'}">
<form id="form1" value='form1' action='SMEbatchWriteoffApplyRs.jsp?objectName=SMEBatchWriteoff&objectEvent=BatchWriteoff' method="post">
<table class="dataTable table-striped table-hover table-border">
	<thead>
		<th>合同号</th>
		<th>客户姓名</th>
		<th>本金</th>
		<th>利息</th>
		<th>罚息</th>
		<th>费用</th>
		<th>收车标识</th>
		<th>五级分类</th>
		<th>五级分类逾期天数</th>
		<th>核销不在追偿标识</th>
		<th>核销原因</th>
		<th>备注</th>
	</thead>
	<tbody>
		<c:forEach var="rs" items="${rsList}"  varStatus="vs">
			<tr>
				<td><c:out value="${rs['contract_no']}"/></td>
				<td><c:out value="${rs['business_partner_nme']}"/></td>
				<td><c:out value="${rs['reside_due_principal_amt']}"/></td>
				<td><c:out value="${rs['residue_interest_amt']}"/></td>
				<td><c:out value="${rs['od_penalty_amt']}"/></td>
				<td><c:out value="${rs['charge_amt']}"/></td>
				<td><c:out value="${rs['reposs_status']}"/></td>
				<td><c:out value="${rs['loan_Classification_Dsc']}"/></td>
				<td><c:out value="${rs['lncls_overdue_dd']}"/></td>
				<td><c:out value="${rs['nca_writeoff_flag']}"/></td>
				<td><c:out value="${rs['writeoff_reason']}"/></td>
				<td><c:out value="${rs['remark']}"/></td>
			</tr>
		</c:forEach>
	</tbody>
</table>
<button id="batchWriteoff" type="submit" class="btn default"> 批量发起核销申请 </button>
</form>
</c:if>
<c:if test="${checkResult=='N'}">
<table class="dataTable table-striped table-hover table-border">
	<thead>
		<th>合同号</th>
		<th>核销后不在追偿标识</th>
		<th>核销原因</th>
		<th>备注</th>
		<th>校验结果</th>
	</thead>
	<tbody>
		<c:forEach var="rs" items="${rsList}"  varStatus="vs">
			<c:if test="${rs.checkResult=='校验通过'}">
			<tr>
				<td><c:out value="${rs.contractNo}"/></td>
				<td><c:out value="${rs.ncaWriteoffFlag}"/></td>
				<td><c:out value="${rs.writeOffReason}"/></td>
				<td><c:out value="${rs.remark}"/></td>
				<td><c:out value="${rs.checkResult}"/></td>
			</tr>
			</c:if>
			<c:if test="${rs.checkResult!='校验通过'}">
			<tr style="background-color: red; ">
				<td><c:out value="${rs.contractNo}"/></td>
				<td><c:out value="${rs.ncaWriteoffFlag}"/></td>
				<td><c:out value="${rs.writeOffReason}"/></td>
				<td><c:out value="${rs.remark}"/></td>
				<td><c:out value="${rs.checkResult}"/></td>
			</tr>
			</c:if>
		</c:forEach>
	</tbody>
</table>
</c:if>
<c:if test="${checkResult=='E'}">
<table class="dataTable table-striped table-hover table-border">

<c:forEach var="rs" items="${rsList}"  varStatus="vs">
	<tr style="background-color: red; ">
		<td><c:out value="${rs.errorStr}"/></td>
	</tr>
</c:forEach>
</table>

</c:if>
<BR>
<p><a href="<%=basePath %>base/writeoff/SMEbatchWriteoff.jsp?objectName=SMEBatchWriteoff&objectEvent=PreImport"><fmt:message key='Back'/></a></p>


<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>