<%@include file="/base/web_engine.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>
<%@page contentType="text/html;charset=GBK" %>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
	<title></title>
	<style>
		h1{
			text-align:center;
			font-size:20px;
		}
		table{
			width:100%;
			border-collapse:collapse;
			font-size:13px;
		}
		th,td{
			border:1px solid black;
			text-align:center;
		}
		caption{
			text-align:left
		}
		.right{
			float:right;
			font-size:13px;
		}
		.basic tr,thead tr{
			height:30px;
		}
		
	</style>
</head>
  
  <body>
	<h1>广汽汇理汽车金融有限公司</h1>
	<h1><c:out value="${caseSum.businessPartnerName}"/>未还款明细</h1>
	
	<table class="basic">  
		<span class="right" >截止日期：<fmt:formatDate value="${Crdate}" pattern="yyyy-MM-dd"/></span>
		<tbody>
			<tr>
				<td>CMS合同号</td>
			    <td ><c:out value="${caseSum.contractNo}"/></td>
				<td >申请合同号</td>
				<td><c:out value="${proposalNbr}"/> </td>
				<td >借款人姓名</td>
				<td ><c:out value="${businessPartnerNme}"/>  </td>
			</tr>
			<tr>
				<td >身份证号码</td>
				<td ><c:out value="${nidNbr}"/></td>
				<td >贷款合同期数</td>
				<td ><c:out value="${caseSum.rentalTerms}"/> </td>
				<td >每月应还款日</td>
				<td ><c:out value="${caseSum.paymentDD}"/></td>
			</tr>
			<tr >
				<td >贷款金额</td>
			    <td ><fmt:formatNumber type="number" value="${caseSum.financedAmt}" minFractionDigits="2" /></td>
				<td >贷款发放日期</td>
				<td><fmt:formatDate value="${caseSum.contractStartDate}" pattern="yyyy-MM-dd"/></td>
				<td></td>
				<td></td>
			</tr>
		</tbody>
	</table>
	<br/>
	<table class="basic">
		<caption>欠款金额明细<span class="right">币种：人民币&nbsp&nbsp&nbsp单位：元</span></caption>
		<tbody>
			<tr>
			<td width=20%>剩余本金</td>
		    <td width=20%><fmt:formatNumber type="number" value="${caseSum.residuePrincipalAmt}" minFractionDigits="2" /></td>
		    <td width=30%>催收、控制车辆违约金</td>
		    <td><fmt:formatNumber type="number" value="${cvCharge}" minFractionDigits="2" /></td>
		    <td width=15%>合计</td>
			</tr>
			<tr>
				<td>到期利息</td>
			    <td><fmt:formatNumber type="number" value="${caseSum.odInterestAmt}" minFractionDigits="2" /></td>
			    <td>提前还款手续费</td>
			    <td><fmt:formatNumber type="number" value="${etFee}" minFractionDigits="2" /></td>
			    <td></td>
			</tr>
			<tr>
				<td>应收利息</td>
			    <td><fmt:formatNumber type="number" value="${receInt}" minFractionDigits="2" /></td>
			    <td>其他费用</td>
			    <td>0.00</td>
			    <td></td>
			</tr>
			<tr>
				<td>逾期利息</td>
			    <td><fmt:formatNumber type="number" value="${caseSum.odPenaltyAmt}" minFractionDigits="2" /></td>
			    <td></td>
			    <td></td>
			    <td></td>
			</tr>
			    <td>合计</td>
			    <td><fmt:formatNumber type="number" value="${totalPriInt}" minFractionDigits="2"/></td>
			    <td></td>
			    <td><fmt:formatNumber type="number" value="${totalCharge}" minFractionDigits="2" /></td>
			    <td><fmt:formatNumber type="number" value="${totalAmt}" minFractionDigits="2"/></td>
			</tr>
		</tbody>
	</table>
	<br/>
	<table>
		<caption>逾期月供款</caption>
		<thead>
			<tr>
				<th>到期月供期数</th>
			    <th>到期日</th>
			    <th>到期本金</th>
			    <th>到期利息</th>
			    <th>逾期月供总金额</th>
			</tr>
		</thead>
		<tbody>
			<c:set var="totalExpirePriAmt" value="0.0"/>
			<c:set var="totalExpireIntAmt" value="0.0"/>
			<c:forEach var="repaymentplan" items="${repaymentplan}" varStatus="vt">
				<c:set var="rentalId" value="${repaymentplan.RENTAL_ID}"/>
				<c:set var="currentRentalId" value="${caseSum.currRentalId}"/>
				<c:if test="${empty currentRentalId}">
					<c:set var="currentRentalId" value="999"/>
				</c:if>
				<c:if test="${rentalId < currentRentalId}"> 
				<c:if test="${repaymentplan.rental_amt!=repaymentplan.settle_amt}">
					<tr>
						<td><c:out value="${repaymentplan.RENTAL_ID}"/></td>
						<td><fmt:formatDate value="${repaymentplan.DUE_DTE}" pattern="yyyy-MM-dd" /></td>
						<td><fmt:formatNumber type="number" value="${repaymentplan.PRINCIPAL_AMT}" minFractionDigits="2" /></td>
						<td><fmt:formatNumber type="number" value="${repaymentplan.INTEREST_AMT}" minFractionDigits="2" /></td>
						<td><fmt:formatNumber type="number" value="${repaymentplan.RENTAL_AMT}" minFractionDigits="2" /></td>
					</tr>
					<c:set var="totalExpirePriAmt" value="${totalExpirePriAmt+ repaymentplan.PRINCIPAL_AMT}"/>
					<c:set var="totalExpireIntAmt" value="${totalExpireIntAmt+ repaymentplan.INTEREST_AMT}"/>
				</c:if>
				</c:if>
			</c:forEach>
			<tr>
				<td>合计</td>
				<td></td>
				<td><fmt:formatNumber type="number" value="${totalExpirePriAmt}" minFractionDigits="2" /></td>
				<td><fmt:formatNumber type="number" value="${totalExpireIntAmt}" minFractionDigits="2" /></td>
				<td><fmt:formatNumber type="number" value="${totalExpirePriAmt+totalExpireIntAmt}" minFractionDigits="2" /></td>
			</tr>
		</tbody>
    </table> 
	<br/>
	<table>
		<caption>催收工本费</caption>
		<thead>
			<tr>
			    <th>到期日</th>
			    <th>收费金额</th>
			    <th>未收金额</th>
		    </tr>
	    </thead>
	    <tfoot>
	    	<tr>
				<td>合计</td>
				<td></td>
				<td><fmt:formatNumber type="number" value="${caseSum.odCollFeeAmt}" minFractionDigits="2" /></td>
			</tr>
		</tfoot>
	    <tbody>
	    	
			<c:forEach var="feeList" items="${feeList}" varStatus="vt">
				<c:if test="${feeList.finalFee==0}">
				<c:set var="UN_PAYCHARGE" value="${UN_PAYCHARGE+(feeList.CHARGE_AMT-feeList.SETTLE_AMT)}" />
				<c:if test="${feeList.charge_cde==121}">
				<tr>
				    <td><fmt:formatDate value="${feeList.DUE_DTE}" pattern="yyyy-MM-dd" /></td>
				    <td><fmt:formatNumber type="number" value="${feeList.CHARGE_AMT}" minFractionDigits="2" /></td>
				    <td colspan="2"><fmt:formatNumber type="number" value="${feeList.finalFee}" minFractionDigits="2" /></td>
				</tr>
				</c:if>
				</c:if>
    		</c:forEach>
   		</tbody>
	</table> 
	<br/>
	<c:if test="${caseSum.respossFeeAmt!=0}">
	<table>
		<caption>控制车辆违约金</caption>
		<thead>
			<tr>
			    <th>日期</th>
			    <th>收费金额</th>
		    </tr>
	    </thead>
	    <tbody>
	    	<tr>
			    <c:forEach var="feeList" items="${feeList}" varStatus="vt">
				<c:if test="${feeList.charge_cde==63}">
				<tr>
				    <td><fmt:formatDate value="${feeList.DUE_DTE}" pattern="yyyy-MM-dd" /></td>
				    <td><fmt:formatNumber type="number" value="${feeList.CHARGE_AMT}" minFractionDigits="2" /></td>
				</tr>
				</c:if>
    		</c:forEach>
			</tr>
   		</tbody>
	</table> 
	</c:if>
	<br/> 
	<table>
		<caption>逾期利息</caption>
		<thead>
			<tr>
				<th>起始日期</th>
			    <th>截止日期</th>
			    <th>逾期天数</th>
			    <th>费率</th>
			    <th>逾期利息</th>
			</tr>
		</thead>
		<tfoot>
			<tr>
				<td>合计</td>
				<td></td>
				<td><fmt:formatNumber type="number" value="${OD_D}" minFractionDigits="2" /></td>
				<td></td>
				<td><fmt:formatNumber type="number" value="${caseSum.odPenaltyAmt}" minFractionDigits="2" /></td>
			</tr>
		</tfoot>
		<tbody>
			<c:forEach var="odList" items="${odList}" varStatus="vt">
			    <c:set var="OD_D" value="${OD_D+ odList.OVERDUE_DD}" />
			    <c:set var="TOTAL_OD_AMT" value="${TOTAL_OD_AMT+ odList.RENTAL_OVERDUE_AMT}" />
				<tr>
					<td><fmt:formatDate value="${odList.FROM_OVERDUE_DTE}" pattern="yyyy-MM-dd" /></td>
					<td><fmt:formatDate value="${odList.TO_OVERDUE_DTE}" pattern="yyyy-MM-dd" /></td>
					<td><c:out value="${odList.OVERDUE_DD}"/></td>
					<td><fmt:formatNumber type="number" value="${odList.OVERDUE_RTE}" minFractionDigits="2" /></td>
					<td><fmt:formatNumber type="number" value="${odList.NET_OVERDUE_AMT}" minFractionDigits="2" /></td>
				</tr>
			</c:forEach>
		</tbody>
	</table> 
</body>
</html>
