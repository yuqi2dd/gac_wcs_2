<%@include file="/base/web_engine.jsp"%>
<%@page contentType="text/html;charset=GBK"%>
<!-- ajax html strat -->
	<!-- 逾期基本信息 -->
	<!-- BEGIN portlet Overdue info-->
	<div class="portlet colors">
		<!-- BEGIN Category Title-->
		<div class="portlet-title">
			<div class="caption">
				<i class="fa-home"></i><span id="table_title"><fmt:message
						key="OverdueInfo" /> </span>
			</div>
		</div>
		<!-- END Category Title-->
		<div class="portlet-row">

			<table class="dataTable table-striped table-hover table-border">
				<tbody>
					<tr>
						<td width=10%><fmt:message key="OverdueDate" />
						</td>
						<td width=10% name="overdueDate"><c:if
								test="${caseSum.displayFlag=='Y' }">
								<c:out value="${overdueDate}" />
							</c:if>
						</td>
						<td width=10%><fmt:message key="OverdueDd" />
						</td>

						<td width=10% name="overdueDD"><c:if
								test="${caseSum.displayFlag=='Y' }">
								<c:out value="${caseSum.overdueDD}" />
							</c:if> <c:if test="${caseSum.displayFlag!='Y' }">0</c:if>
						</td>
						<td width=10%><fmt:message key="CurTrmODDay" />
						</td>
						<td width=10% name="days"><c:if
								test="${caseSum.displayFlag=='Y' }">
								<c:out value="${days}" />
							</c:if> <c:if test="${caseSum.displayFlag!='Y' }">0</c:if>
						</td>
						<td width=10%><fmt:message key="LastPayDate" />
						</td>
						<td width=10% name="lastPaidDate"><fmt:formatDate
								value="${caseSum.lastPaidDate}" pattern="yyyy-MM-dd" />
						</td>
						<td><fmt:message key="LastPayment" />
						</td>
						<td name="lastPaidAmt"><c:out value="${caseSum.lastPaidAmt}" />
						</td>
					</tr>
					<tr>
						<!-- 逾期应收款 -->
						<td><fmt:message key="TotalODAmt" />
						</td>
						<td class="tdRed" name="totalOdAmt"><c:if
								test="${caseSum.writeOffFlag == 'Y'}">
								<c:out value="${caseSum.totalOdAmt}" />（<fmt:message
									key="hasWriteOff" />）
					</c:if> <c:if test="${caseSum.writeOffFlag != 'Y'}">
								<c:if
									test="${caseSum.requestStatusCde == '24'||caseSum.requestStatusCde == '25'}">
					0
					</c:if>
							</c:if> <c:if
								test="${caseSum.writeOffFlag != 'Y'&&caseSum.requestStatusCde != '25'&&caseSum.requestStatusCde != '24'}">
								<c:out value="${caseSum.totalOdAmt}" />
							</c:if>
						</td>
						<!-- 到期本金 -->
						<td><fmt:message key="ODPricipalAmt" />
						</td>
						<td name="odPricipalAmt"><c:if
								test="${caseSum.writeOffFlag == 'Y'}">
								<c:out value="${caseSum.odPricipalAmt}" />（<fmt:message
									key="hasWriteOff" />）
					</c:if> <c:if test="${caseSum.writeOffFlag != 'Y'}">
								<c:if
									test="${caseSum.requestStatusCde == '24'||caseSum.requestStatusCde == '25'}">
					0
					</c:if>
							</c:if> <c:if
								test="${caseSum.writeOffFlag != 'Y'&&caseSum.requestStatusCde != '25'&&caseSum.requestStatusCde != '24'}">
								<c:out value="${caseSum.odPricipalAmt}" />
							</c:if>
						</td>
						<!-- 到期利息 -->
						<td><fmt:message key="ODInterestAmt" />
						</td>
						<td name="odInterestAmt"><c:if
								test="${caseSum.writeOffFlag == 'Y'}">
								<c:out value="${caseSum.odInterestAmt}" />（<fmt:message
									key="hasWriteOff" />）
					</c:if> <c:if test="${caseSum.writeOffFlag != 'Y'}">
								<c:if
									test="${caseSum.requestStatusCde == '24'||caseSum.requestStatusCde == '25'}">
					0
					</c:if>
							</c:if> <c:if
								test="${caseSum.writeOffFlag != 'Y'&&caseSum.requestStatusCde != '25'&&caseSum.requestStatusCde != '24'}">
								<c:out value="${caseSum.odInterestAmt}" />
							</c:if>
						</td>
						<!-- 未偿工本费 -->
						<td><fmt:message key="ODChargeAmt" />
						</td>
						<td name="odCollFeeAmt"><c:if
								test="${caseSum.writeOffFlag == 'Y'}">
								<c:out value="${caseSum.odCollFeeAmt}" />（<fmt:message
									key="hasWriteOff" />）
					</c:if> <c:if test="${caseSum.writeOffFlag != 'Y'}">
								<c:if
									test="${caseSum.requestStatusCde == '24'||caseSum.requestStatusCde == '25'}">
					0
					</c:if>
							</c:if> <c:if
								test="${caseSum.writeOffFlag != 'Y'&&caseSum.requestStatusCde != '25'&&caseSum.requestStatusCde != '24'}">
								<c:out value="${caseSum.odCollFeeAmt}" />
							</c:if>
						</td>
						<td><fmt:message key="ODPenaltyAmt" />
						</td>
						<td name="odPenaltyAmt"><c:if
								test="${caseSum.writeOffFlag == 'Y'}">
								<c:out value="${caseSum.odPenaltyAmt}" />（<fmt:message
									key="hasWriteOff" />）
					</c:if> <c:if test="${caseSum.writeOffFlag != 'Y'}">
								<c:if
									test="${caseSum.requestStatusCde == '24'||caseSum.requestStatusCde == '25'}">
					0
					</c:if>
							</c:if> <c:if
								test="${caseSum.writeOffFlag != 'Y'&&caseSum.requestStatusCde != '25'&&caseSum.requestStatusCde != '24'}">
								<c:out value="${caseSum.odPenaltyAmt}" />
							</c:if>
						</td>





					</tr>
					<tr>
						<td width=10%><fmt:message key="RentalAmt" />
						</td>
						<td name="RentalAmt"><c:out value="${Mapcurr.RENTAL_AMT}" />
						</td>





						<!-- 逾期月还款总额 -->
						<td><fmt:message key="TotalRentalPay" />
						</td>
						<td name="rentalTotalOdAmt"><c:if
								test="${caseSum.writeOffFlag == 'Y'}">
								<c:out value="${caseSum.rentalTotalOdAmt}" />（<fmt:message
									key="hasWriteOff" />）
					</c:if> <c:if test="${caseSum.writeOffFlag != 'Y'}">
								<c:if
									test="${caseSum.requestStatusCde == '24'||caseSum.requestStatusCde == '25'}">
					0
					</c:if>
							</c:if> <c:if
								test="${caseSum.writeOffFlag != 'Y'&&caseSum.requestStatusCde != '25'&&caseSum.requestStatusCde != '24'}">
								<c:out value="${caseSum.rentalTotalOdAmt}" />
							</c:if>
						</td>





						<!-- 未到期本金 -->
						<td><fmt:message key="PrincipalOut" />
						</td>
						<td name="unduePrincipalAmt"><c:if
								test="${caseSum.writeOffFlag == 'Y'}">
								<c:out value="${caseSum.unduePrincipalAmt}" />（<fmt:message
									key="hasWriteOff" />）
					</c:if> <c:if test="${caseSum.writeOffFlag != 'Y'}">
								<c:if
									test="${caseSum.requestStatusCde == '24'||caseSum.requestStatusCde == '25'}">
					0
					</c:if>
							</c:if> <c:if
								test="${caseSum.writeOffFlag != 'Y'&&caseSum.requestStatusCde != '25'&&caseSum.requestStatusCde != '24'}">
								<c:out value="${caseSum.unduePrincipalAmt}" />
							</c:if>
						</td>
						<td><fmt:message key="TotalPrincipalOut" />
						</td>
						<td name="residuePrincipalAmt"><c:if
								test="${caseSum.writeOffFlag == 'Y'}">
								<c:out value="${caseSum.residuePrincipalAmt}" />（<fmt:message
									key="hasWriteOff" />）
					</c:if> <c:if test="${caseSum.writeOffFlag != 'Y'}">
								<c:if
									test="${caseSum.requestStatusCde == '24'||caseSum.requestStatusCde == '25'}">
					0
					</c:if>
							</c:if> <c:if
								test="${caseSum.writeOffFlag != 'Y'&&caseSum.requestStatusCde != '25'&&caseSum.requestStatusCde != '24'}">
								<c:out value="${caseSum.residuePrincipalAmt}" />
							</c:if>
						</td>

						<td><fmt:message key="preInterest" />
						</td>
						<td name="preInterest"><c:if
								test="${caseSum.writeOffFlag == 'Y'}">
								<c:out value="${preInterest}" />（<fmt:message key="hasWriteOff" />）
					</c:if> <c:if test="${caseSum.writeOffFlag != 'Y'}">
								<c:if
									test="${caseSum.requestStatusCde == '24'||caseSum.requestStatusCde == '25'}">
					0
					</c:if>
							</c:if> <c:if
								test="${caseSum.writeOffFlag != 'Y'&&caseSum.requestStatusCde != '25'&&caseSum.requestStatusCde != '24'}">
								<c:out value="${preInterest}" />
							</c:if>
						</td>





					</tr>

					<tr>
						<!-- 收车费用 -->
						<td><fmt:message key="RepossFee" />
						</td>
						<td name="respossFeeAmt"><c:if
								test="${caseSum.writeOffFlag == 'Y'}">
								<c:out value="${caseSum.respossFeeAmt}" default="无" />（<fmt:message
									key="hasWriteOff" />）
					</c:if> <c:if test="${caseSum.writeOffFlag != 'Y'}">
								<c:out value="${caseSum.respossFeeAmt}" default="无" />
							</c:if>
						</td>
						<!-- 诉讼费 -->
						<td width=10%><fmt:message key="LitigationFee" />
						</td>
						<td width=10% name="litiFee"><c:if
								test="${caseSum.writeOffFlag == 'Y'}">
								<c:out value="${litiFee}" default="无" />（<fmt:message
									key="hasWriteOff" />）
					</c:if> <c:if test="${caseSum.writeOffFlag != 'Y'}">
								<c:out value="${litiFee}" default="无" />
							</c:if>
						</td>
						<td><fmt:message key="eTCharge" />
						</td>
						<td name="eTCharge"><c:if
								test="${caseSum.writeOffFlag == 'Y'}">
								<c:out value="${eTCharge}" />（<fmt:message key="hasWriteOff" />）
					</c:if> <c:if test="${caseSum.writeOffFlag != 'Y'}">
								<c:if
									test="${caseSum.requestStatusCde == '24'||caseSum.requestStatusCde == '25'}">
					0
					</c:if>
							</c:if> <c:if
								test="${caseSum.writeOffFlag != 'Y'&&caseSum.requestStatusCde != '25'&&caseSum.requestStatusCde != '24'}">
								<c:out value="${eTCharge}" />
							</c:if>
						</td>
						<td><fmt:message key="otherFee" />
						</td>
						<td name="otherFee"><c:if
								test="${caseSum.writeOffFlag == 'Y'}">
								<c:out value="${otherFee}" />（<fmt:message key="hasWriteOff" />）
					</c:if> <c:if test="${caseSum.writeOffFlag != 'Y'}">
								<c:if
									test="${caseSum.requestStatusCde == '24'||caseSum.requestStatusCde == '25'}">
					0
					</c:if>
							</c:if> <c:if
								test="${caseSum.writeOffFlag != 'Y'&&caseSum.requestStatusCde != '25'&&caseSum.requestStatusCde != '24'}">
								<c:out value="${otherFee}" />
							</c:if>
						</td>
						<td><fmt:message key="ETAmt" />
						</td>
						<td name="ETAmt"><c:if test="${caseSum.writeOffFlag == 'Y'}">
								<c:out value="${ETAmt}" />（<fmt:message key="hasWriteOff" />）
					</c:if> <c:if test="${caseSum.writeOffFlag != 'Y'}">
								<c:if
									test="${caseSum.requestStatusCde == '24'||caseSum.requestStatusCde == '25'}">
					0
					</c:if>
							</c:if> <c:if
								test="${caseSum.writeOffFlag != 'Y'&&caseSum.requestStatusCde != '25'&&caseSum.requestStatusCde != '24'}">
								<c:out value="${ETAmt}" />
							</c:if>
						</td>
					</tr>
					<tr>
						<td><fmt:message key="unallocatedAmt" />
						</td>
						<td name="unallocatedAmt"><c:if
								test="${caseSum.writeOffFlag == 'Y'}">
								<c:out value="${unallocatedAmt}" />（<fmt:message
									key="hasWriteOff" />）
					</c:if> <c:if test="${caseSum.writeOffFlag != 'Y'}">
								<c:if
									test="${caseSum.requestStatusCde == '24'||caseSum.requestStatusCde == '25'}">
					0
					</c:if>
							</c:if> <c:if
								test="${caseSum.writeOffFlag != 'Y'&&caseSum.requestStatusCde != '25'&&caseSum.requestStatusCde != '24'}">
								<c:out value="${unallocatedAmt}" />
							</c:if>
						</td>


					</tr>
				</tbody>
			</table>
		</div>
	</div>
	<!-- end portlet Overdue info -->

	<!-- 合同详细信息-->
	<div class="portlet colors">
		<div class="portlet-title">
			<div class="caption">
				<i class="fa-home"></i><span><fmt:message
						key="contractDetail" /> </span>
			</div>
		</div>
		<div class="portlet-row">
			<table class="dataTable table-striped table-hover table-border">
				<tbody>
					<tr>

						<td class="tdTitle"><fmt:message key="GacContract.liveSts" />
						</td>
						<td name="requestStatusDsc"><c:out
								value="${caseSum.requestStatusDsc}" />
						</td>
						<td class="tdTitle"><fmt:message key="financialProductNme" />
						</td>
						<td name="financialProductNme"><c:out
								value="${caseSum.financialProductNme}" />
						</td>
						<td class="tdTitle">产品组</td>
						<td><c:out value="${caseSum.fpGroupNme}" /></td>
						<td class="tdTitle"><fmt:message key="contractCreationDte" />
						</td>
						<td name="contractCreationDte"><fmt:formatDate
								value="${caseMain.contract.contractCreationDte}"
								pattern="yyyy-MM-dd" />
						</td>
					</tr>
					<tr>
						<td class="tdTitle"><fmt:message key="ContrStart" />
						</td>
						<td name="contractStartDte"><fmt:formatDate
								value="${caseMain.contract.contractStartDte}"
								pattern="yyyy-MM-dd" />
						</td>
						<td class="tdTitle"><fmt:message key="ContrEnd" />
						</td>
						<td name="contractEndDte"><fmt:formatDate
								value="${caseMain.contract.contractEndDte}" pattern="yyyy-MM-dd" />
						</td>
						<td class="tdTitle"><fmt:message key="stateNme" />
						</td>
						<td name="stateNme"><c:out value="${caseSum.stateNme}" /></td>
						<td class="tdTitle"><fmt:message key="cityNme" />
						</td>
						<td colspan="3" name="cityNme"><c:out
								value="${caseSum.cityNme}" />
						</td>
					</tr>
					<tr>
						<td class="tdTitle"><fmt:message key="FinancedAmt" /></td>
						<td name="financedAmt"><c:out value="${caseSum.financedAmt}" />
						</td>
						<td class="tdTitle"><fmt:message key="rentalTerms" /></td>
						<td name="rentalTerms"><c:out value="${caseSum.rentalTerms}" />
						</td>
						<td class="tdTitle"><fmt:message key="CashDepositPct" />
						</td>
						<td name="cashDepositPct"><c:out
								value="${caseSum.cashDepositPct}" />
						</td>
						<td class="tdTitle"><fmt:message key="CreditRate" />
						</td>
						<td name="creditRate"><c:out value="${creditRate}" />
						</td>
					</tr>
					<tr>
						<td class="tdTitle"><fmt:message key="residueTotalAmt" /></td>
						<td name="residueTotalAmt"><c:out
								value="${caseSum.residueTotalAmt}" />
						</td>
						<td class="tdTitle"><fmt:message key="totalPaidPrincipal" />
						</td>
						<td name="totalPaidPrincipal"><c:out
								value="${caseSum.totalPaidPrincipal}" />
						</td>
						<td class="tdTitle"><fmt:message key="PayDate" />
						</td>
						<td name="paymentDD"><c:out value="${caseSum.paymentDD}" />
						</td>
						<td class="tdTitle"><fmt:message
								key="balloonRestructureStatus" />
						</td>
						<td name="balloonRestructureStatus"><c:out
								value="${caseSum.balloonRestructureStatus}" />
						</td>
					</tr>



					<tr>
						<td class="tdTitle"><fmt:message key="WriteoffStatus" />
						</td>
						<td name="WriteoffStatus"><c:if
								test="${caseSum.writeOffFlag=='Y'}">已核销</c:if> <c:if
								test="${caseSum.writeOffFlag=='B'}">正在申请核销</c:if> <c:if
								test="${caseSum.writeOffFlag=='W'}">待核销</c:if> <c:if
								test="${caseSum.writeOffFlag==null}">未核销</c:if>
						</td>
						<td class="tdTitle"><fmt:message key="ResidualAmt" />
						</td>
						<td name="residualAmt"><c:out value="${caseSum.residualAmt}" />
						</td>
					</tr>
				</tbody>
			</table>
		</div>
	</div>

	<!-- 车辆基本信息-->
	<!-- BEGIN portlet Asset basic info-->
	<div class="portlet colors">
		<!-- BEGIN Category Title-->
		<div class="portlet-title">
			<div class="caption">
				<i class="fa-home"></i><span id="table_title"><fmt:message
						key="AssetBasicInfo" /> </span>
			</div>
		</div>
		<!-- END Category Title-->
		<div class="portlet-row">

			<table class="dataTable table-striped table-hover table-border">
				<tbody>
					<tr>
						<td width=5%><fmt:message key="AssetStyle" />
						</td>
						<td width=20% name="assetModelDsc"><div class="omitView" title="<c:out value="${caseSum.assetModelDsc}" />"><c:out
										value="${caseSum.assetModelDsc}" /></div>
						</td>
						<td width=10%><fmt:message key="VinNbr" />
						</td>
						<td width=12% name="vinNbr"><c:out value="${caseSum.vinNbr}" />
						</td>
						<td width=5%><fmt:message key="VehicleRegistNbr" />
						</td>
						<td width=10% name="vehicleRegNbr"><c:out
								value="${caseSum.vehicleRegNbr}" />
						</td>
						<td width=5%><div>
								<fmt:message key="CollectionPart" />
							</div>
						</td>
						<td width=15% name="collectionPart"><c:out
								value="${reposs.collectionPart}" />
						</td>
						<td width=5%><fmt:message key="repossDate" />
						</td>
						<td width=18% name="repossDate"><fmt:formatDate
								value="${caseSum.repossDate}" pattern="yyyy-MM-dd" />
						</td>

					</tr>
					<tr>
						<td>发动机号</td>
						<td name="engineNo"><c:out value="${caseSum.engineNo}" /></td>
						<td>车辆处置状态</td>
						<td name="repossStatus"><c:out
								value="${MAP_REPOSSESSION_FLAG_2_DSC[caseSum.repossStatus]}" />
						</td>

					</tr>
				</tbody>
			</table>
		</div>
	</div>
	<!-- end portlet Asset basic info-->

	<!-- 经销商信息-->
	<!-- BEGIN portlet Dealer info-->
	<div class="portlet colors">
		<!-- BEGIN Category Title-->
		<div class="portlet-title">
			<div class="caption">
				<i class="fa-home"></i><span id="table_title">经销商信息</span>
			</div>
		</div>
		<!-- END Category Title-->
		<div class="portlet-row">

			<table class="dataTable table-striped table-hover table-border">
				<tbody>
					<tr>
						<td width=6%>经销商名称</td>
						<td width=15%><c:out value="${dealerName}" />
						</td>
						<td width=6%>经销商地址</td>
						<td width=25%><c:out value="${dealerAddr}" />
						</td>
						<td width=5%>联系电话</td>
						<td width=7%><c:out value="${dealerPhone}" />
						</td>
						<td width=5%><div>联系人</div>
						</td>
						<td width=7%><c:out value="${dealerContractName}" />
						</td>
						<td width=6%><div>联系人电话</div>
						</td>
						<td width=7%><c:out value="${dealerContractPhone}" />
						</td>
						<td width=9%>是否提供停放车辆</td>
						<td width=5%><c:out value="${isHelpCollection}" />
						</td>

					</tr>

				</tbody>
			</table>
		</div>
	</div>
	<!-- end portlet Dealer info-->

	<!-- 案件标识-->
	<!-- BEGIN portlet  Case flag-->
	<div class="portlet colors">
		<!-- BEGIN Category Title-->
		<div class="portlet-title">
			<div class="caption">
				<i class="fa-home"></i><span id="table_title"><fmt:message
						key="CaseFlag" /> </span>
			</div>
		</div>
		<!-- END Category Title-->
		<div class="portlet-row">
			<table class="dataTable table-striped table-hover table-border">
				<tbody>
					<tr>
						<td width=20%><fmt:message key="fraudCode" />: <c:if
								test="${fraudmap.FRAUD_NAME!=''&&fraudmap.FRAUD_NAME!=null}">
								<span style="background-color: red"
									title=" <c:out value="${fraudmap.FRAUD_NAME}" default="无" />">
							</c:if> <c:out value="${fraudmap.FRAUD_NAME}" default="无" /> <c:if
								test="${fraudmap.FRAUD_NAME!=''&&fraudmap.FRAUD_NAME!=null}">
								</span>
							</c:if>
						</td>
						<td><fmt:message key="LitigationFlag" />: <c:if
								test="${caseSum.odLBFlag=='W'}">等待回传</c:if> <c:if
								test="${caseSum.odLBFlag=='Y'}">
								<span style="background-color: red">Y</span>
							</c:if> <c:if test="${caseSum.odLBFlag=='N'}"></c:if>
						</td>
						<td width=15%><fmt:message key="WriteOffFlag" />: <c:if
								test="${caseSum.writeOffFlag=='Y'}">
								<span style="background-color: red">
							</c:if> <c:out value="${MAP_WRITE_OFF_FLAG_2_DSC[caseSum.writeOffFlag]}"
								default="无" /> <c:if test="${caseSum.writeOffFlag=='Y'}">
								</span>
							</c:if>
						</td>
						<td width=15%><fmt:message key="OutsourcingFlag" />: <c:if
								test="${outsourceFlag=='A' }">
								<span style="background-color: red">Y</span>
							</c:if> <c:if test="${outsourceFlag!='A' }">N</c:if>
						</td>
						<td><fmt:message key="ABSFlag" />: <c:if
								test="${caseSum.absFlag!= null && caseSum.absFlag!= '' }">
								<span style="background-color: red"> <c:out
										value="${caseSum.absFlag }" /> </span>
							</c:if>
						</td>
						<td width=16%><fmt:message key="VPSFlag" />: <c:if
								test="${caseSum.vpsFlag=='T'}">
								<span style="background-color: red">
							</c:if> <c:out value="${caseSum.vpsFlag}" default="无" /> <c:if
								test="${caseSum.vpsFlag=='T'}">
								</span>
							</c:if>
						</td>
					</tr>
					<tr>
						<td width=20%><fmt:message key="SensitiveCustomerFlag" /> :
							<c:if test="${fraudmap.CLIENT_GROUP_NAME!=null}">
								<span style="background-color: red">
							</c:if> <c:out value="${fraudmap.CLIENT_GROUP_NAME}" default="无" /> <c:if
								test="${fraudmap.CLIENT_GROUP_NAME!=null}">
								</span>
							</c:if>
						</td>
						<td width=16%><fmt:message key="NonCollectionFlag" />: <c:if
								test="${caseSum.collectionPauseFlag=='Y'}">
								<span style="background-color: red">
							</c:if> <c:out value="${caseSum.collectionPauseFlag}" default="无" /> <c:if
								test="${caseSum.collectionPauseFlag=='Y'}">
								</span>
							</c:if>
						</td>
						<td width=16%><fmt:message key="RepossessionFlag" />: <c:if
								test="${MAP_REPOSSESSION_FLAG_2_DSC[caseSum.repossStatus]=='已收车'}">
								<span style="background-color: red">
							</c:if> <c:out
								value="${MAP_REPOSSESSION_FLAG_2_DSC[caseSum.repossStatus]}"
								default="无" /> <c:if
								test="${MAP_REPOSSESSION_FLAG_2_DSC[caseSum.repossStatus]=='已收车'}">
								</span>
							</c:if>
						</td>
						<td width=16%><fmt:message
								key="NoCollectionAfterWriteoffFlag" />: <c:if
								test="${caseSum.ncaWriteoffFlag=='Y'}">
								<span style="background-color: red">
							</c:if> <c:out value="${caseSum.ncaWriteoffFlag}" default="无" /> <c:if
								test="${caseSum.ncaWriteoffFlag=='Y'}">
								</span>
							</c:if>
						</td>
						<td width=16%><fmt:message key="GAPInsuranceFlag" />: <c:if
								test="${caseSum.gapInsuranceFlag=='Y'}">
								<span style="background-color: red">
							</c:if> <c:out value="${caseSum.gapInsuranceFlag}" default="无" /> <c:if
								test="${caseSum.gapInsuranceFlag=='Y'}">
								</span>
							</c:if>
						</td>
						<td width=15%><fmt:message key="riskCode" />:  
								<c:out value="${caseSum.riskLevel}" default="无" /> 
							</td>
							<td width=15%><fmt:message key="CaseSumNew.scoreCard" />:  
								<c:out value="${caseSum.scoreCard}" default="无" /> 
							</td>
					</tr>
					<tr>
						<td width=15%><fmt:message key="reasonCode" />: <%-- <c:if
										test="${caseSum.reasonCode=='00'}">
										<span style="background-color: red">Y</span>
									</c:if>--%></td>
						<td width=15%><fmt:message key="mortageFlag" />: <c:if
								test="${caseSum.mortageFlag=='Y'}">
								<span style="background-color: red">
							</c:if> <c:out value="${caseSum.mortageFlag}" default="无" /> <c:if
								test="${caseSum.mortageFlag=='Y'}">
								</span>
							</c:if></td>
					</tr>
				</tbody>
			</table>
		</div>
	</div>
	<!-- end portlet Case flag-->

	<!-- 催收状态 -->
	<div class="portlet colors">
		<div class="portlet-title">
			<div class="caption">
				<i class="fa-home"></i><span id="table_title"><fmt:message
						key="collectionStatus" /> </span>
			</div>
		</div>
		<div class="portlet-row">
			<table class="dataTable table-striped table-hover table-border">
				<tr>
					<td><fmt:message key="collectionStatus_${caseSum.displayFlag}" />
					</td>
				</tr>
			</table>
		</div>
	</div>
<!-- ajax html end -->