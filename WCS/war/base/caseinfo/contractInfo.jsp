<%@include file="/base/web_engine.jsp"%>
<fmt:setLocale value='${sessionScope.language }' />
<%@page contentType="text/html;charset=GBK"%>

<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">

	<head>
		<title>Workbench Collection System Home</title>
		<%@ include file="/basepage/header.jsp"%>
		<script type="text/javascript"
			src="<%=basePath%>base/js/callcenter.js"></script>
	</head>

	<body>
		<div class="page-content">

			<!-- 合同信息 -->
			<div class="portlet colors">
				<div class="portlet-title">
					<div class="caption">
						<i class="fa-home"></i><span><fmt:message
								key="contractDetail" />
						</span>
					</div>
				</div>
				<div class="portlet-row">
					<table class="dataTable table-striped table-hover table-border">
						<tbody>
							<tr>
								<td class="tdTitle">
									<fmt:message key="CaseSumNew.contractNo" />
								</td>
								<td>
									<c:out value="${caseSum.contractNo}" />
								</td>
								<td class="tdTitle">
									<fmt:message key="GacContract.liveSts" />
								</td>
								<td>
									<c:out value="${caseSum.requestStatusDsc}" />
								</td>
								<td class="tdTitle">
									<fmt:message key="financialProductNme" />
								</td>
								<td colspan="3">
									<c:out value="${caseSum.financialProductNme}" />
								</td>
							</tr>
							<tr>
								<td class="tdTitle">
									<fmt:message key="ContrStart" />
								</td>
								<td>
									<fmt:formatDate value="${caseSum.contract.contractStartDte}"
										pattern="yyyy-MM-dd" />
								</td>
								<td class="tdTitle">
									<fmt:message key="ContrEnd" />
								</td>
								<td>
									<fmt:formatDate value="${caseSum.contract.contractEndDte}"
										pattern="yyyy-MM-dd" />
								</td>
								<td class="tdTitle">
									<fmt:message key="contractCreationDte" />
								</td>
								<td>
									<fmt:formatDate value="${caseSum.contract.contractCreationDte}"
										pattern="yyyy-MM-dd" />
								</td>
								<%--<td class="tdTitle">
									<fmt:message key="contractSignDte" />
								</td>
								<td>
									<fmt:formatDate value="${caseSum.contract.contractSignDte}"
										pattern="yyyy-MM-dd" />
								</td>--%>
							</tr>
							<tr>
								<td class="tdTitle">
									<fmt:message key="CaseSumNew.financedAmt" />
								</td>
								<td>
									<c:out value="${caseSum.financedAmt}" />
								</td>
								<td class="tdTitle">
									<fmt:message key="CaseSumNew.rentalTerms" />
								</td>
								<td>
									<c:out value="${caseSum.rentalTerms}" />
								</td>
								<td class="tdTitle">
									<fmt:message key="CashDepositPct" />
								</td>
								<td>
									<c:out value="${caseSum.cashDepositPct}" />
								</td>
								<td class="tdTitle">
									<fmt:message key="CreditRate" />
								</td>
								<td>
									<c:out value="${creditRate}" />
								</td>
							</tr>
							<tr>
								<td class="tdTitle">
									<fmt:message key="residueTotalAmt" />
								</td>
								<td>
									<c:out value="${caseSum.residueTotalAmt}" />
								</td>
								<td class="tdTitle">
									<fmt:message key="totalPaidPrincipal" />
								</td>
								<td>
									<c:out value="${caseSum.totalPaidPrincipal}" />
								</td>
								<td class="tdTitle">
									<fmt:message key="TotalPrincipalOut" />
								</td>
								<td>
									<c:if test="${caseSum.writeOffFlag == 'Y'}">
										<c:out value="${caseSum.residuePrincipalAmt}" />(<fmt:message key="hasWriteOff"/>)
									</c:if>
									<c:if test="${caseSum.writeOffFlag != 'Y'}">
									<c:if test="${caseSum.requestStatusCde == '24'||caseSum.requestStatusCde == '25'}">
										0
									</c:if>
									</c:if>
									<c:if test="${caseSum.writeOffFlag != 'Y'&&caseSum.requestStatusCde != '25'&&caseSum.requestStatusCde != '24'}">
										<c:out value="${caseSum.residuePrincipalAmt}" />
									</c:if>
								</td>
								<td class="tdTitle">
									<fmt:message key="PrincipalOut" />
								</td>
								<td>
									<c:if test="${caseSum.writeOffFlag == 'Y'}">
										<c:out value="${caseSum.unduePrincipalAmt}" />(<fmt:message key="hasWriteOff"/>)
									</c:if>
									<c:if test="${caseSum.writeOffFlag != 'Y'}">
									<c:if test="${caseSum.requestStatusCde == '24'||caseSum.requestStatusCde == '25'}">
										0
									</c:if>
									</c:if>
									<c:if test="${caseSum.writeOffFlag != 'Y'&&caseSum.requestStatusCde != '25'&&caseSum.requestStatusCde != '24'}">
										<c:out value="${caseSum.unduePrincipalAmt}" />
									</c:if>
								</td>
							</tr>
							<tr>
								<td class="tdTitle">
									<fmt:message key="ODInterestAmt" />
								</td>
								<td>
									<c:if test="${caseSum.writeOffFlag == 'Y'}">
									<c:out value="${caseSum.odInterestAmt}" />(<fmt:message key="hasWriteOff"/>)
									</c:if>
									<c:if test="${caseSum.writeOffFlag != 'Y'}">
									<c:if test="${caseSum.requestStatusCde == '24'||caseSum.requestStatusCde == '25'}">
										0
									</c:if>
									</c:if>
									<c:if test="${caseSum.writeOffFlag != 'Y'&&caseSum.requestStatusCde != '25'&&caseSum.requestStatusCde != '24'}">
										<c:out value="${caseSum.odInterestAmt}" />
									</c:if>
								</td>
								<td class="tdTitle">
									<fmt:message key="etPenaltyET" />
								</td>
								<td>
									<c:if test="${caseSum.writeOffFlag == 'Y'}">
										<c:out value="${caseSum.odPenaltyAmt}" />(<fmt:message key="hasWriteOff"/>)
									</c:if>
									<c:if test="${caseSum.writeOffFlag != 'Y'}">
									<c:if test="${caseSum.requestStatusCde == '24'||caseSum.requestStatusCde == '25'}">
										0
									</c:if>
									</c:if>
									<c:if test="${caseSum.writeOffFlag != 'Y'&&caseSum.requestStatusCde != '25'&&caseSum.requestStatusCde != '24'}">
										<c:out value="${caseSum.odPenaltyAmt}" />
									</c:if>
								</td>
								<td class="tdTitle">
									<fmt:message key="LitigationFee" />
								</td>
								<td>
									<c:if test="${caseSum.writeOffFlag == 'Y'}">
										<c:out value="${litiFee}" />(<fmt:message key="hasWriteOff" />)
									</c:if>
									<c:if test="${caseSum.writeOffFlag != 'Y'}">
										<c:out value="${litiFee}" />
									</c:if>
								</td>
								<td class="tdTitle">
									<fmt:message key="RepossFee" />
								</td>
								<td>
									<c:if test="${caseSum.writeOffFlag == 'Y'}">
										<c:out value="${caseSum.respossFeeAmt}" />(<fmt:message key="hasWriteOff" />)
									</c:if>
									<c:if test="${caseSum.writeOffFlag != 'Y'}">
										<c:out value="${caseSum.respossFeeAmt}" />
									</c:if>
								</td>
							</tr>
							<tr>
								<td class="tdTitle">
									<fmt:message key="ODChargeAmt" />
								</td>
								<td>
									<c:if test="${caseSum.writeOffFlag == 'Y'}">
										<c:out value="${caseSum.odCollFeeAmt}" />(<fmt:message key="hasWriteOff"/>)
									</c:if>
									<c:if test="${caseSum.writeOffFlag != 'Y'}">
									<c:if test="${caseSum.requestStatusCde == '24'||caseSum.requestStatusCde == '25'}">
										0
									</c:if>
									</c:if>
									<c:if test="${caseSum.writeOffFlag != 'Y'&&caseSum.requestStatusCde != '25'&&caseSum.requestStatusCde != '24'}">
										<c:out value="${caseSum.odCollFeeAmt}" />
									</c:if>
								</td>
								<td class="tdTitle">
									<fmt:message key="PayDate" />
								</td>
								<td>
									<c:out value="${caseSum.paymentDD}" />
								</td>
								<td class="tdTitle">
									<fmt:message key="LastPayment" />
								</td>
								<td>
									<c:out value="${caseSum.lastPaidAmt}" />
								</td>
								<td class="tdTitle">
									<fmt:message key="LastPayDate" />
								</td>
								<td>
									<fmt:formatDate value="${caseSum.lastPaidDate}"
										pattern="yyyy-MM-dd" />
								</td>
							</tr>
							<tr>
								<td class="tdTitle">
									<fmt:message key="CaseSumNew.balloonRestructureStatus" />
								</td>
								<td>
									<c:out value="${caseSum.balloonRestructureStatus}" />
								</td>
								<td class="tdTitle">
									<fmt:message key="OverdueDd" />
								</td>
								<td>
									<c:if test="${caseSum.displayFlag=='Y' }"><c:out value="${caseSum.overdueDD}" /></c:if>
									<c:if test="${caseSum.displayFlag!='Y' }">0</c:if>
								</td>
								<td class="tdTitle">
									<fmt:message key="CurTrmODDay" />
								</td>
								<td>
									<c:if test="${caseSum.displayFlag=='Y' }"><c:out value="${days}"/></c:if>
									<c:if test="${caseSum.displayFlag!='Y' }">0</c:if>
								</td>
								<td class="tdTitle">
									<fmt:message key="TotalODAmt" />
								</td>
								<td>
									<c:out value="${caseSum.totalOdAmt}" />
								</td>
							</tr>
							<tr>
								<td class="tdTitle">
									<fmt:message key="WriteoffStatus" />
								</td>
								<td>
									<c:if test="${caseSum.writeOffFlag=='Y'}">已核销</c:if>
									<c:if test="${caseSum.writeOffFlag=='B'}">正在申请核销</c:if>
									<c:if test="${caseSum.writeOffFlag=='W'}">待核销</c:if>
									<c:if test="${caseSum.writeOffFlag==null}">未核销</c:if>
								</td>
								<td class="tdTitle">
									<fmt:message key="CaseSum.stateNme" />
								</td>
								<td>
									<c:out value="${caseSum.stateNme}" />
								</td>
								<td class="tdTitle">
									<fmt:message key="CaseSum.cityNme" />
								</td>
								<td colspan="3">
									<c:out value="${caseSum.cityNme}" />
								</td>
							</tr>
						</tbody>
					</table>
				</div>
			</div>
			
			<!-- 还款账号信息 -->
			<div class="portlet colors">
				<div class="portlet-title">
					<div class="caption">
						<i class="fa-home"></i><span><fmt:message
								key="paymentAccountList" />
						</span>
					</div>
				</div>
				<div class="portlet-row">
					<table class="dataTable table-striped table-hover table-border">
						<thead>
							<tr>
								<%--<th style="text-align: center;">
									<fmt:message key="updateDate" />
								</th>--%>
								<th style="text-align: center;">
									<fmt:message key="repaymentPerson" />
								</th>
								<th style="text-align: center;">
									<fmt:message key="accountNo" />
								</th>
								<th style="text-align: center;">
									<fmt:message key="bankName" />
								</th>
								<th style="text-align: center;">
									<fmt:message key="branchName" />
								</th>
							</tr>
						</thead>
						<tbody>
							<c:forEach var="row" items="${account}">
								<tr>
									<%--<td style="text-align: center;">
									<fmt:formatDate value="${row['executeDte']}"
										pattern="yyyy-MM-dd" />
									</td>--%>
									<td style="text-align: center;">
										<c:out value="${row['pname']}" />
									</td>
									<td style="text-align: center;">
										<c:out value="${row['accountNbr']}" />
									</td>
									<td style="text-align: center;">
										<c:out value="${row['bank']}" />
									</td>
									<td style="text-align: center;">
										<c:out value="${row['branch']}" />
									</td>
								</tr>
							</c:forEach>
						</tbody>
					</table>
				</div>
			</div>
		
		<!-- 其他合同相关人员信息 -->
			<div class="portlet colors">
				<div class="portlet-title">
					<div class="caption">
						<i class="fa-home"></i><span><fmt:message key="Other" /><fmt:message key="ContactPhone" /></span>
					</div>
				</div>
				<div class="portlet-row">
					<table class="dataTable table-striped table-hover table-border">
						<thead>
							<tr>
								<th style="text-align: center;">
									<fmt:message key="Role" />/<fmt:message key="relationship" />
								</th>
								</th>
								<th style="text-align: center;">
									<fmt:message key="name" />
								</th>
								<!--  <th style="text-align: center;">
									<fmt:message key="relationship" />
								</th>-->
								<th style="text-align: center;">
									<fmt:message key="phoneType" />
								</th>
								<th style="text-align: center;">
									<fmt:message key="areaNo" />
								</th>
								<th style="text-align: center;">
									<fmt:message key="telphoneNo"/>
								</th>
							</tr>
						</thead>
						<tbody>
							<c:forEach var="row" items="${salesContact}">
								<tr>
									<td style="text-align: center;">
										<c:out value="${row['role']}" />
									</td>
									<td style="text-align: center;">
										<c:out value="${row['name']}" />
									</td>
									<!-- <td style="text-align: center;">
										<c:out value="${row['relationship']}" />
									</td> -->
									<td style="text-align: center;">
										<c:out value="${row['type']}" />
									</td>
									<td style="text-align: center;">
										<c:out value="${row['areaCode']}" />
									</td>
									<td style="text-align: center;">
										<c:out value="${row['phone']}" />
									</td>
								</tr>
							</c:forEach>
						</tbody>
					</table>
				</div>
			</div>
		</div>
		<div class="form-actions">
	    <button type="button" class="btn blue" onclick="javascript:history.go(-1);"><fmt:message key="Back"/></button>                              
	</div>
		<br/><br/><br/><br/><br/><br/><br/><br/><br/>
	</body>
</html>
