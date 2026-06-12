<%
	String TABLE_COLOR = "blue"; //green red blue yellow purple 
	String PAGE_TITLE = "Model";
%>
<%@ include file="/basepage/module/datalist_header.jsp"%>
<!-- ÒýÈëË®Ó¡¹¦ÄÜ -->
<%@include file="/basepage/module/watermark.jsp" %>
<!-- ÒýÈëÍÑÃôÐ¡ÑÛ¾¦Ðü¸¡×é¼þ -->
<%@include file="/basepage/module/desensitization_eye.jsp" %>
<script>
	var TABLE_NAME = "<fmt:message key="contractDetail"/>";
</script>
<div class="portlet-row">
<table class="dataTable table-striped table-hover table-border">
	<tbody>
		<tr>
			
			<td class="tdTitle"><fmt:message key="GacContract.externalContractNbr" /></td>
			<td><c:out value="${contract.externalContractNbr}"/></td>
			<td class="tdTitle"><fmt:message key="GacContract.liveSts"/></td>
			<td><c:out value="${contractStatus}"/></td>
			<td class="tdTitle"><fmt:message key="FinancialProduct.financialProductNme" /></td>
			<td colspan="3"><c:out value="${financialProduct}"/>
			</td>
		</tr>
		<tr>
			<td class="tdTitle"><fmt:message key="ContrStart" /></td>
			<td><c:out value="${contract.contractStartDte}"/></td>
			<td class="tdTitle"><fmt:message key="ContrEnd" /></td>
			<td><c:out value="${contract.contractEndDte}"/></td>
			<td class="tdTitle"><fmt:message key="contractCreationDte"/></td>
			<td><c:out value="${contract.contractCreationDte}"/></td>
			<%--<td class="tdTitle"><fmt:message key="contractSignDte" /></td>
			<td><c:out value="${contract.contractSignDte}"/></td>--%>
		</tr>
		<tr>
			<td class="tdTitle"><fmt:message key="CaseSumNew.financedAmt" />
			</td>
			<td><c:out value="${financedAmt}"/></td>
			<td class="tdTitle"><fmt:message key="CaseSumNew.rentalTerms" />
			</td>
			<td><c:out value="${contract.contractTrm}"/></td>
			<td class="tdTitle"><fmt:message key="CashDepositPct" /></td>
			<td><c:out value="${cashDepositPct}"/></td>
			<td class="tdTitle"><fmt:message key="CreditRate" /></td>
			<td><c:out value="${interestRte}"/></td>
		</tr>
		<tr>
			<td class="tdTitle"><fmt:message key="residueTotalAmt" /></td>
			<td><c:out value="${residualTotalAmt}"/></td>
			<td class="tdTitle"><fmt:message key="totalPaidPrincipal" /></td>
			<td><c:out value="${settledAmt}"/></td>
			<td class="tdTitle"><fmt:message key="TotalPrincipalOut" /></td>
			<td><c:out value="${overdueAmt}"/></td>
			<td class="tdTitle"><fmt:message key="PrincipalOut" /></td>
			<td><c:out value="${rentalAmt}"/></td>
		</tr>
		<tr>
			<td class="tdTitle"><fmt:message key="ODInterestAmt" /></td>
			<td><c:out value="${overdueInterest}"/></td>
			<td class="tdTitle"><fmt:message key="etPenaltyET" /></td>
			<td><c:out value="${ODpenalty}"/></td>
			<td class="tdTitle"><fmt:message key="PayDate" /></td>
			<td><c:out value="${paymentDD}"/></td>
			<td class="tdTitle"><fmt:message key="TotalODAmt" /></td>
			<td><c:out value="${ToalODAmt}"/></td>
		</tr>
		<tr>
			
			<td class="tdTitle"><fmt:message key="LastPayment" /></td>
			<td><c:out value="${LastPayment}"/></td>
			<td class="tdTitle"><fmt:message key="LastPayDate" /></td>
			<td><fmt:formatDate value="${lastPayDate}" pattern="yyyy-MM-dd"/></td>
			<td class="tdTitle"><fmt:message key="OverdueDd" /></td>
			<td><c:out value="${contract.overdueDd}"/></td>
			<td class="tdTitle"><fmt:message key="CurTrmODDay" /></td>
			<td><c:out value="${CurTrmODDay}"/></td>
		</tr>
		<tr>
			<td class="tdTitle"><fmt:message key="CaseSum.stateNme" /></td>
			<td colspan="2"><c:out value="${stateName}"/></td>
			<td class="tdTitle"><fmt:message key="CaseSum.cityNme" /></td>
			<td colspan="2"><c:out value="${cityName}"/></td>
		</tr>
		<tr>
		</tr>
	</tbody>
</table>
<div class="portlet colors">
		<div class="portlet-title">
	         <div class="caption"><i class="fa-home"></i><span><fmt:message key="paymentAccountList"/></span></div>
	    </div>
		<div class="portlet-row">
			<table class="dataTable table-striped table-hover table-border">
				<thead>
					<tr>
						<%--<th style="text-align:center;"><fmt:message key="updateDate"/></th>--%>
						<th style="text-align:center;"><fmt:message key="repaymentPerson"/></th>
						<th style="text-align:center;"><fmt:message key="accountNo"/></th>
						<th style="text-align:center;"><fmt:message key="bankName"/></th>
						<th style="text-align:center;"><fmt:message key="branchName"/></th>
					</tr>
				</thead>
				<tbody>
				<c:forEach var="row" items="${account}">
					<tr>
						<%--<td style="text-align: center;"><fmt:formatDate value="${row['executeDte']}" pattern="yyyy-MM-dd" /></td>--%>
						<td style="text-align:center;">
							<!--ÍÑÃô×Ö¶Î-->
							<span class="desensitized-field"
								  data-field-type="name"
								  data-enable-toggle="true">
                                    <c:out value="${row['pname']}"/>
                            </span>
						</td>
						<td style="text-align:center;">
							<!--ÍÑÃô×Ö¶Î-->
							<span class="desensitized-field"
								  data-field-type="bankAccount"
								  data-enable-toggle="true">
                                    <c:out value="${row['accountNbr']}"/>
                            </span>
						</td>
						<td style="text-align:center;">
							<!--ÍÑÃô×Ö¶Î-->
							<span class="desensitized-field"
								  data-field-type="name"
								  data-enable-toggle="true">
                                    <c:out value="${row['bank']}"/>
                            </span>
						</td>
						<td style="text-align:center;"><c:out value="${row['branch']}"/></td>
					</tr>
				</c:forEach>
				</tbody>
			</table>
		</div>
</div>
</div>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>

