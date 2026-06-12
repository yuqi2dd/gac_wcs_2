<%@include file="/base/web_engine.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>
<%@page contentType="text/html;charset=GBK" %>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
	<title>Workbench Collection System Home</title>
	<%@ include file="/basepage/header.jsp" %>
			<script type="text/javascript"
			src="<%=basePath%>base/js/callcenter.js"></script>
</head>
  
<body>
	<h1 style="font-size:18px;text-align:center">广汽汇理汽车金融有限公司还款计划书</h1>
	<p style="font-size:14px;text-align:right"> 截止日期：<fmt:formatDate value="${Crdate}" pattern="yyyy-MM-dd"/></p>
	<br />
	<table align="center"  width=100% border: 1px solid #000 >
		<tbody>
			<tr style="font-size: 14px;color: black;">
				<td >CMS合同号：</td>
			    <td ><c:out value="${caseSum.contractNo}"/></td>
				<td >申请合同号：</td>
				<td><c:out value="${proposalNbr}"/> </td>
				<td >借款人姓名：</td>
				<td ><c:out value="${businessPartnerNme}"/>  </td>
				<td >身份证号码：</td>
				<td ><c:out value="${nidNbr}"/> </td>
			</tr>
			<tr style="font-size: 14px;color: black;">
				<td >贷款金额：</td>
			    <td ><fmt:formatNumber type="number" value="${caseSum.financedAmt}" maxFractionDigits="2" /></td>
				<td >贷款日期：</td>
				<td><fmt:formatDate value="${caseSum.contractStartDate}" pattern="yyyy-MM-dd"/></td>
				<td >贷款合同期数：</td>
				<td ><c:out value="${caseSum.rentalTerms}"/> </td>
			</tr>
		</tbody>
	</table>
	<br> 
	<table align="center"  style="border-collapse:collapse" width=100%  border="1"  cellpadding="0" cellspacing="0" bordercolor=black  >
		<thead>
			<tr  style="font-size: 14px;color: black; height: 25px"  >
					<th align="center">还款期数</th>
				    <th align="center">到期日</th>
					<th align="center">月度应还款本金</th>
					<th align="center"> 月度应还款利息</th>
					<th align="center">月息</th>
					<th align="center"> 复合利息金额</th>
					<th align="center">分期付款金额</th>
					<th align="center">已还金额</th>
					<th align="center">未结清本金金额</th> 
					<th align="center">实际还款日</th>
					<th align="center">逾期天数</th>
			</tr>
		</thead>

		<tbody>
		<c:forEach var="repaymentplan" items="${repaymentplan}" varStatus="vt">
		
		<tr style="font-size: 12px;color: black;">
			<td align="center" ><c:out value="${repaymentplan.RENTAL_ID}"/></td>
		    <td align="center" ><fmt:formatDate value="${repaymentplan.DUE_DTE}" pattern="yyyy-MM-dd" /></td>
			<td align="right" ><fmt:formatNumber type="number" value="${repaymentplan.PRINCIPAL_AMT}" minFractionDigits="2" /></td>
			<td align="right" ><fmt:formatNumber type="number" value="${repaymentplan.INTEREST_AMT}" minFractionDigits="2" /> </td>
			<td align="right" ><fmt:formatNumber type="number" value="${repaymentplan.monthly_interest_amt}" minFractionDigits="2" /></td>
			<td align="right" ><fmt:formatNumber type="number" value="${repaymentplan.compound_interest_amt}" minFractionDigits="2" /></td>
			<td align="right" ><fmt:formatNumber type="number" value="${repaymentplan.RENTAL_AMT}" minFractionDigits="2" /></td>
			<td align="right" ><fmt:formatNumber type="number" value="${repaymentplan.SETTLE_AMT}" minFractionDigits="2" /></td>
			<td align="right" ><fmt:formatNumber type="number" value="${repaymentplan.principal_outstanding_amt}" minFractionDigits="2" /></td> 
			<td align="center" ><fmt:formatDate value="${repaymentplan.payDate}" pattern="yyyy-MM-dd" /></td>
			<td align="center" ><c:out value="${repaymentplan.OVERDUE_DD}" /></td>
		</tr>
		</c:forEach>
		<tr style="font-size: 12px;color: black;">
			<td align="center">合计 ：</td>
		    <td ></td>
			<td align="right"><fmt:formatNumber type="number" value="${pri_sum}" minFractionDigits="2" /></td>
			<td align="right"><fmt:formatNumber type="number" value="${int_sum}" minFractionDigits="2" /> </td>
			<td > </td>
			<td > </td>
			<td align="right"><fmt:formatNumber type="number" value="${rental_sum}" minFractionDigits="2" /></td>
			<td > </td>
			<td></td> 
			<td ></td>
			<td></td>
		</tr>
		</tbody>
	</table>
			
			
 
  </body>
</html>
