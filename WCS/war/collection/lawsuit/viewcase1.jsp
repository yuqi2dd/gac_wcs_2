<%@ include file="/basepage/module/datalist_header.jsp"%>
<style>
	.dataTable {margin-bottom:5px;}
</style>
<!-- 客户基本信息 -->
<table class="dataTable table-striped table-hover table-border">
	<thead>
	<tr>
		<th colspan="6"><fmt:message key="custBasicInfo"/></th>
	</tr>
	</thead>
	<tr>
		<td width="10%"><fmt:message key="customName"/></td>
		<td width="15%"><c:out value="${caseSum.bpMain.businessPartnerNme}"/></td>
		<td width="15%"><fmt:message key="contractNo"/></td>
		<td width="20%"><c:out value="${caseSum.contractNo}"/></td>
		<td width="10%"><fmt:message key="lawsuit.lawsuitSn"/></td>
		<td><c:out value="${lawsuit.lawsuitSn}"/></td>
	</tr>
	<tr>
		<td><fmt:message key="CustomerIdNbr"/></td>
		<td><c:out value="${caseSum.bpMain.businessPartnerNbr}"/></td>
		<td><fmt:message key="Contract.coborrowerName"/></td>
		<td><c:out value="${coborrowerName}"/></td>
		<td><fmt:message key="lawsuit.lawstep"/></td>
		<td>
			<c:forEach var="ft" items="${lawStepMap}">
				<c:if test="${lawsuit.lawStep==ft.key}"><c:out value="${ft.value}"/></c:if>
			</c:forEach>
		</td>
	</tr>
	<tr>
		<td><fmt:message key="Contract.internalContractNbr"/></td>
		<td><c:out value="${internalContractNbr}"/></td>
		<td><fmt:message key="Contract.coborrowerIdNbr"/></td>
		<td><c:out value="${coborrowerIdNbr}"/></td>
		<td><fmt:message key="Contract.guarantee"/></td>
		<td><c:out value="${guarantee}"/></td>
	</tr>
	<tr>
		<td><fmt:message key="Contract.guaranteeIdNbr"/></td>
		<td><c:out value="${guaranteeIdNbr}"/></td>
		<td><fmt:message key="stateCde"/></td>
		<td><c:out value="${caseSum.stateNme}"/></td>
		<td><fmt:message key="regionName"/></td>
		<td><c:out value="${regionName}"/></td>
	</tr>
	<tr>
		<td><fmt:message key="CaseSumNew.vehicleRegNbr"/></td>
		<td><c:out value="${vehicleRegNbr}"/></td>
		<td><fmt:message key="agent.agentStartDate"/></td>
		<td><c:out value="${agentStartDate}"/></td>
		<td><fmt:message key="lawsuit.outsourcingevent"/></td>
		<td><fmt:message key="${outsourcingEventMap[lawsuit.outsourcingEvent]}"/></td>
	</tr>
	<tr>
		<td><fmt:message key="lawsuit.customterHouseInfo"/></td>
		<td colspan="5"><c:out value="${property_type_dsc}"/></td>
	</tr>
</table>


<!-- 债权主张 -->
<table class="dataTable table-striped table-hover table-border">
	<thead>
	<tr>
		<th colspan="6"><fmt:message key="lawsuit.advocate"/></th>
	</tr>
	</thead>
	<tbody>
	<tr>
		<td width="17%"><fmt:message key="lawsuit.advocateTime"/></td>
		<td width="17%"><c:out value="${lawsuit.advocateTime}"/></td>
		<td width="17%"><fmt:message key="lawsuit.advocateResultTime"/></td>
		<td width="17%"><c:out value="${lawsuit.advocateResultTime}"/></td>
		<td width="17%"><fmt:message key="lawsuit.collDocTime"/></td>
		<td><c:out value="${lawsuit.collDocTime}"/></td>
	</tr>
	<tr>
		<td><fmt:message key="lawsuit.fee2MyAccountTime"/></td>
		<td><c:out value="${lawsuit.fee2MyAccountTime}"/></td>
		<td><fmt:message key="lawsuit.fee2SystemTime"/></td>
		<td colspan="3"><c:out value="${lawsuit.fee2SystemTime}"/></td>
	</tr>
	<tr>
		<td><fmt:message key="lawsuit.advocateResult"/></td>
		<td colspan="5"><c:out value="${lawsuit.advocateResult}"/></td>
	</tr>
	</tbody>
</table>

<!-- 仲裁/一审信息 -->
<table class="dataTable table-striped table-hover table-border">
	<thead>
	<tr>
		<th colspan="6"><fmt:message key="lawsuit.arbitrationFst"/></th>
	</tr>
	</thead>
	<tbody>
	<tr>
		<td><fmt:message key="lawsuit.appointArbitration"/></td>
		<td colspan="2">
			<c:if test="${lawsuit.appointArbitration == 'Y'}"><fmt:message key="Yes"/></c:if>
			<c:if test="${lawsuit.appointArbitration == 'N'}"> <fmt:message key="No"/></c:if>
		</td>
		<td><fmt:message key="lawsuit.caseNbrFst"/></td>
		<td colspan="2"><c:out value="${lawsuit.caseNbrFst}"/></td>
	</tr>
	<tr>
		<td colspan="2"><fmt:message key="lawsuit.docs2CourtTime"/></td>
		<td><c:out value="${lawsuit.docs2CourtTime}"/></td>
		<td><fmt:message key="lawsuit.arbitrationMoney"/></td>
		<td colspan="2"><c:out value="${lawsuit.arbitrationMoney}"/></td>
	</tr>
	<tr>
		<td width="13%"><fmt:message key="lawsuit.arbitrationPrincipal"/></td>
		<td width="20%"><c:out value="${lawsuit.arbitrationPrincipal}"/></td>
		<td width="13%"><fmt:message key="lawsuit.arbitrationInterest"/></td>
		<td width="20%"><c:out value="${lawsuit.arbitrationInterest}"/></td>
		<td width="13%"><fmt:message key="lawsuit.arbitrationPenalty"/></td>
		<td><c:out value="${lawsuit.arbitrationPenalty}"/></td>
	</tr>
	<tr>
		<td><fmt:message key="lawsuit.arbitrationFee"/></td>
		<td><c:out value="${lawsuit.arbitrationFee}"/></td>
		<td><fmt:message key="lawsuit.caseDataTime"/></td>
		<td><c:out value="${lawsuit.caseDataTime}"/></td>
		<td><fmt:message key="lawsuit.caseAcceptedTime"/></td>
		<td><c:out value="${lawsuit.caseAcceptedTime}"/></td>
	</tr>
	<tr>
		<td><fmt:message key="lawsuit.courtOpentimeFst"/></td>
		<td><fmt:formatDate value="${lawsuit.courtOpentimeFst}" pattern="yyyy-MM-dd"/></td>
		<td><fmt:message key="lawsuit.courtOpenAddressFst"/></td>
		<td colspan="3"><c:out value="${lawsuit.courtOpenAddressFst}"/></td>
	</tr>
	<tr>
		<td><fmt:message key="lawsuit.courtOpentimeFst2"/></td>
		<td><fmt:formatDate value="${lawsuit.courtOpentimeFst2}" pattern="yyyy-MM-dd"/></td>
		<td><fmt:message key="lawsuit.courtOpenAddressFst2"/></td>
		<td colspan="3"><c:out value="${lawsuit.courtOpenAddressFst2}"/></td>
	</tr>
	<tr>
		<td><fmt:message key="lawsuit.judgmentTime"/></td>
		<td><c:out value="${lawsuit.judgmentTime}"/></td>
		<td><fmt:message key="lawsuit.adjustTime"/></td>
		<td><c:out value="${lawsuit.adjustTime}"/></td>
		<td><fmt:message key="lawsuit.otherArbitrationTime"/></td>
		<td><c:out value="${lawsuit.otherArbitrationTime}"/></td>
	</tr>
	<tr>
		<td><fmt:message key="lawsuit.judgmentResult"/></td>
		<td><c:out value="${lawsuit.judgmentResult}"/></td>
		<td><fmt:message key="lawsuit.adjustResult"/></td>
		<td><c:out value="${lawsuit.adjustResult}"/></td>
		<td><fmt:message key="lawsuit.otherArbitrationResult"/></td>
		<td><c:out value="${lawsuit.otherArbitrationResult}"/></td>
	</tr>
	<tr>
		<td><fmt:message key="lawsuit.adjustFinalPaymentTime"/></td>
		<td><c:out value="${lawsuit.adjustFinalPaymentTime}"/></td>
		<td><fmt:message key="lawsuit.adjustFirstPaymentTime"/></td>
		<td colspan="3"><c:out value="${lawsuit.adjustFirstPaymentTime}"/></td>
	</tr>
	<tr>
		<td><fmt:message key="lawsuit.fileEffectTime"/></td>
		<td><c:out value="${lawsuit.fileEffectTime}"/></td>
		<td><fmt:message key="lawsuit.fileSignedTime"/></td>
		<td colspan="3"><c:out value="${lawsuit.fileSignedTime}"/></td>
	</tr>
	<tr>
		<td><fmt:message key="lawsuit.arbitrationResultFst"/></td>
		<td colspan="5"><c:out value="${lawsuit.arbitrationResultFst}"/></td>
	</tr>
	</tbody>
</table>

<!-- 二审 -->
<table class="dataTable table-striped table-hover table-border">
	<thead>
	<tr>
		<th colspan="6"><fmt:message key="lawsuit.arbitrationSec"/></th>
	</tr>
	</thead>
	<tbody>
	<tr>
		<td width="12%"><fmt:message key="lawsuit.caseNbrSec"/></td>
		<td width="20%"><c:out value="${lawsuit.caseNbrSec}"/></td>
		<td width="12%"><fmt:message key="lawsuit.appellor"/></td>
		<td colspan="3"><c:out value="${lawsuit.appellor}"/></td>
	</tr>
	<tr>
		<td><fmt:message key="lawsuit.appellatePetitionSubmitedTime"/></td>
		<td><c:out value="${lawsuit.appellatePetitionSubmitedTime}"/></td>
		<td><fmt:message key="lawsuit.appellatePetitionReceivedTime"/></td>
		<td colspan="3"><c:out value="${lawsuit.appellatePetitionReceivedTime}"/></td>
	</tr>
	<tr>
		<td><fmt:message key="lawsuit.courtOpentimeSec"/></td>
		<td><fmt:formatDate value="${lawsuit.courtOpentimeSec}" pattern="yyyy-MM-dd" /></td>
		<td><fmt:message key="lawsuit.courtOpenAddressSec"/></td>
		<td colspan="3"><c:out value="${lawsuit.courtOpenAddressSec}"/></td>
	</tr>
	<tr>
		<td><fmt:message key="lawsuit.courtOpentimeSec2"/></td>
		<td><fmt:formatDate value="${lawsuit.courtOpentimeSec2}" pattern="yyyy-MM-dd" /></td>
		<td><fmt:message key="lawsuit.courtOpenAddressSec2"/></td>
		<td colspan="3"><c:out value="${lawsuit.courtOpenAddressSec2}"/></td>
	</tr>
	<tr>
		<td><fmt:message key="lawsuit.fileEffectTimeSec"/></td>
		<td><c:out value="${lawsuit.fileEffectTimeSec}"/></td>
		<td><fmt:message key="lawsuit.fileSignedTimeSec"/></td>
		<td colspan="3"><c:out value="${lawsuit.fileSignedTimeSec}"/></td>
	</tr>
	<tr>
		<td><fmt:message key="lawsuit.arbitrationResultSec"/></td>
		<td colspan="5"><c:out value="${lawsuit.arbitrationResultSec}"/></td>
	</tr>
	</tbody>
</table>

<!-- 再审 -->
<table class="dataTable table-striped table-hover table-border">
	<thead>
	<tr>
		<th colspan="6"><fmt:message key="lawsuit.arbitrationRetrial"/></th>
	</tr>
	</thead>
	<tbody>
	<tr>
		<td width="13%"><fmt:message key="lawsuit.caseNbrRetrial"/></td>
		<td width="20%"><c:out value="${lawsuit.caseNbrRetrial}"/></td>
		<td width="13%"><fmt:message key="lawsuit.retrialAppellor"/></td>
		<td width="18%"><c:out value="${lawsuit.retrialAppellor}"/></td>
		<td width="16%"><fmt:message key="lawsuit.retrialAppellatePetitionSubmitedTime"/></td>
		<td><c:out value="${lawsuit.retrialAppellatePetitionSubmitedTime}"/></td>
	</tr>
	<tr>
		<td><fmt:message key="lawsuit.feeReturnedAfterJudgment"/></td>
		<td><c:out value="${lawsuit.feeReturnedAfterJudgment}"/></td>
		<td><fmt:message key="lawsuit.feeReturnedDoc2CourtTime"/></td>
		<td><c:out value="${lawsuit.feeReturnedDoc2CourtTime}"/></td>
		<td><fmt:message key="lawsuit.fee2AccountTime"/></td>
		<td><c:out value="${lawsuit.fee2AccountTime}"/></td>
	</tr>
	<tr>
		<td><fmt:message key="lawsuit.courtOpentimeRetrial"/></td>
		<td><fmt:formatDate value="${lawsuit.courtOpentimeRetrial}" pattern="yyyy-MM-dd" /></td>
		<td><fmt:message key="lawsuit.courtOpenAddressRetrial"/></td>
		<td colspan="3"><c:out value="${lawsuit.courtOpenAddressRetrial}"/></td>
	</tr>
	<tr>
		<td><fmt:message key="lawsuit.courtOpentimeRetrial2"/></td>
		<td><fmt:formatDate value="${lawsuit.courtOpentimeRetrial2}" pattern="yyyy-MM-dd"/></td>
		<td><fmt:message key="lawsuit.courtOpenAddressRetrial2"/></td>
		<td colspan="3"><c:out value="${lawsuit.courtOpenAddressRetrial2}"/></td>
	</tr>
	<tr>
		<td><fmt:message key="lawsuit.fileEffectTimeRetrial"/></td>
		<td><c:out value="${lawsuit.fileEffectTimeRetrial}"/></td>
		<td><fmt:message key="lawsuit.fileSignedTimeRetrial"/></td>
		<td colspan="3"><c:out value="${lawsuit.fileSignedTimeRetrial}"/></td>
	</tr>
	<tr>
		<td><fmt:message key="lawsuit.arbitrationResultRetrial"/></td>
		<td colspan="5"><c:out value="${lawsuit.arbitrationResultRetrial}"/></td>
	</tr>
	</tbody>
</table>

<!-- 裁决结果 -->
<table class="dataTable table-striped table-hover table-border">
	<thead>
	<tr>
		<th colspan="6"><fmt:message key="lawsuit.arbitramentResult"/></th>
	</tr>
	</thead>
	<tbody>
	<tr>
		<td width="20%"><fmt:message key="lawsuit.abamMyNoteFee"/></td>
		<td width="13%"><c:out value="${lawsuit.abamMyNoteFee}"/></td>
		<td width="20%"><fmt:message key="lawsuit.abamMyEvaluateFee"/></td>
		<td width="13%"><c:out value="${lawsuit.abamMyEvaluateFee}"/></td>
		<td width="20%"><fmt:message key="lawsuit.abamMyJudgementFee"/></td>
		<td width="13%"><c:out value="${lawsuit.abamMyJudgementFee}"/></td>
	</tr>
	<tr>
		<td><fmt:message key="lawsuit.abamMyAPF"/></td>
		<td><c:out value="${lawsuit.abamMyAPF}"/></td>
		<td><fmt:message key="lawsuit.abamMyHoldFee"/></td>
		<td><c:out value="${lawsuit.abamMyHoldFee}"/></td>
		<td><fmt:message key="lawsuit.abamMyOtherFee"/></td>
		<td><c:out value="${lawsuit.abamMyOtherFee}"/></td>
	</tr>
	<tr>
		<td><fmt:message key="lawsuit.abamMyExecuteFee"/></td>
		<td><c:out value="${lawsuit.abamMyExecuteFee}"/></td>
		<td><fmt:message key="lawsuit.abamMyWinFee"/></td>
		<td colspn="3"><c:out value="${lawsuit.abamMyWinFee}"/></td>
	</tr>
	</tbody>
</table>

<!-- 财产保全相关信息 -->
<table class="dataTable table-striped table-hover table-border">
	<thead>
	<tr>
		<th colspan="6"><fmt:message key="lawsuit.propertyProtect"/></th>
	</tr>
	</thead>
	<tbody>
	<tr>
		<td width="13%"><fmt:message key="lawsuit.applyPropertyProtectTime"/></td>
		<td width="20%"><c:out value="${lawsuit.applyPropertyProtectTime}"/></td>
		<td width="20%"><fmt:message key="lawsuit.propertyProtectType"/></td>
		<td width="13%">
			<c:if test="${lawsuit.propertyProtectType == 1}"><fmt:message key="lawsuit.ppLitPre"/></c:if>
			<c:if test="${lawsuit.propertyProtectType == 2}"><fmt:message key="lawsuit.ppLitDoing"/></c:if>
		</td>
		<td width="13%"><fmt:message key="lawsuit.takePropertyProtectTime"/></td>
		<td><c:out value="${lawsuit.takePropertyProtectTime}"/></td>
	</tr>
	<tr>
		<td><fmt:message key="lawsuit.applyPropertyProtectStatus"/></td>
		<td><c:out value="${lawsuit.applyPropertyProtectStatus}"/></td>
		<td><fmt:message key="lawsuit.propertyProtectCarUnderControl"/></td>
		<td>
			<c:if test="${lawsuit.propertyProtectCarUnderControl == 'Y'}"><fmt:message key="Yes"/></c:if>
			<c:if test="${lawsuit.propertyProtectCarUnderControl == 'N'}"><fmt:message key="No"/></c:if>
		</td>
		<td><fmt:message key="lawsuit.propertyProtectStartTime"/></td>
		<td><c:out value="${lawsuit.propertyProtectStartTime}"/></td>
	</tr>
	<tr>
		<td><fmt:message key="lawsuit.propertyProtectEndTime"/></td>
		<td colspan="5"><c:out value="${lawsuit.propertyProtectEndTime}"/></td>
	</tr>
	</tbody>
</table>

<!-- 执行相关信息 --> 
<table class="dataTable table-striped table-hover table-border">
	<thead>
	<tr>
		<th colspan="6"><fmt:message key="lawsuit.caseExecute"/></th>
	</tr>
	</thead>
	<tbody>
	<tr>
		<td width="10%"><fmt:message key="lawsuit.executeCaseNbr"/></td>
		<td><c:out value="${lawsuit.executeCaseNbr}"/></td>
		<td width="20%"><fmt:message key="lawsuit.executeMoney2AccountTime"/></td>
		<td><c:out value="${lawsuit.executeMoney2AccountTime}"/></td>
		<td width="20%"><fmt:message key="lawsuit.executeArbitrationForceTime"/></td>
		<td><c:out value="${lawsuit.executeArbitrationForceTime}"/></td>
	</tr>
	<tr>
		<td><fmt:message key="lawsuit.executeJudgementTime"/></td>
		<td><c:out value="${lawsuit.executeJudgementTime}"/></td>
		<td><fmt:message key="lawsuit.executeAdjustPaymentTime"/></td>
		<td><c:out value="${lawsuit.executeAdjustPaymentTime}"/></td>
		<td><fmt:message key="lawsuit.executePayment2BorrowerAccountTime"/></td>
		<td><c:out value="${lawsuit.executePayment2BorrowerAccountTime}"/></td>
	</tr>
	<tr>
		<td><fmt:message key="lawsuit.executeAdjustContent"/></td>
		<td colspan="5"><c:out value="${lawsuit.executeAdjustContent}"/></td>
	</tr>
	<tr>
		<td><fmt:message key="lawsuit.executeResult"/></td>
		<td colspan="5"><c:out value="${lawsuit.executeResult}"/></td>
	</tr>
	</tbody>
</table>

<!-- 还款情况 -->
<table class="dataTable table-striped table-hover table-border">
	<thead>
	<tr>
		<th colspan="6"><fmt:message key="lawsuit.paymentStatus"/></th>
	</tr>
	</thead>
	<tbody>
	<tr>
		<td width="10%"><fmt:message key="lawsuit.paymentTime"/></td>
		<td width="20%"><c:out value="${lawsuit.paymentTime}"/></td>
		<td width="10%"><fmt:message key="lawsuit.paymentAmount"/></td>
		<td width="20%"><c:out value="${lawsuit.paymentAmount}"/></td>
		<td width="10%"><fmt:message key="lawsuit.paymentReturnDays"/></td>
		<td><c:out value="${lawsuit.paymentReturnDays}"/></td>
	</tr>
	</tbody>
</table>

<!-- 经办人员信息 -->
<table class="dataTable table-striped table-hover table-border">
	<thead>
	<tr>
		<th colspan="6"><fmt:message key="lawsuit.operatorInfo"/></th>
	</tr>
	</thead>
	<tbody>
	<tr>
		<td width="13%"><fmt:message key="lawsuit.operatorLawyerName"/></td>
		<td width="20%"><c:out value="${lawsuit.operatorLawyerName}"/></td>
		<td width="13%"><fmt:message key="lawsuit.operatorLawyerTel"/></td>
		<td width="20%"><c:out value="${lawsuit.operatorLawyerTel}"/></td>
		<td width="20%"><fmt:message key="lawsuit.operatorLawyerAssistantName"/></td>
		<td><c:out value="${lawsuit.operatorLawyerAssistantName}"/></td>
	</tr>
	<tr>
		<td><fmt:message key="lawsuit.operatorLawyerAssistantTel"/></td>
		<td><c:out value="${lawsuit.operatorLawyerAssistantTel}"/></td>
		<td><fmt:message key="lawsuit.operatorSpecialistName"/></td>
		<td>value="<c:out value="${lawsuit.operatorSpecialistName}"/></td>
		<td><fmt:message key="lawsuit.operatorSpecialistTel"/></td>
		<td><c:out value="${lawsuit.operatorSpecialistTel}"/></td>
	</tr>
	<tr>
		<td><fmt:message key="memo"/></td>
		<td colspan="5"><c:out value="${lawsuit.operatorNote}"/></td>
	</tr>
	</tbody>
</table>


<input type="hidden" id="txtContentCount" name="txtContentCount" value="<c:out value="${contentCount}"/>"/>

<!-- Fee list -->
<table class="dataTable table-striped table-hover table-border">
	<thead>
	<tr>
		<th colspan="7">
			<fmt:message key="lawsuit.feeList"/>
		</th>
	</tr>
	</thead>
	<tr style="background-color:#F0F5FC;">
		<td style="text-align:center;"><fmt:message key="lawsuit.feetype"/></td>
		<td style="text-align:center;"><fmt:message key="amount"/></td>
		<td style="text-align:center;"><fmt:message key="lawsuit.feedate"/></td>
		<td style="text-align:center;"><fmt:message key="lawsuit.paymentUser"/></td>
		<td style="text-align:center;"><fmt:message key="lawsuit.invoiceReimbursementStatus"/></td>
		<td style="width:130px;text-align:center;"><fmt:message key="EnterUser"/></td>
	</tr>
<c:forEach var="fee" items="${lawsuit.lawFees}">
	<tr>
		<td style="text-align:center;"><fmt:message key="${feeMap[fee.feeType]}"/></td>
		<td style="text-align:center;"><c:out value="${fee.feeAmount}"/></td>
		<td style="text-align:center;"><c:out value="${fee.feeDate}"/></td>
		<td style="text-align:center;"><c:out value="${fee.paymentUser}"/></td>
		<td style="text-align:center;"><c:out value="${fee.invoiceReimbursementStatus}"/></td>
		<td style="text-align:center;"><c:out value="${fee.enterUserId}"/></td>
	</tr>
</c:forEach>
</table>

<!-- Estimate org list -->
<table class="dataTable table-striped table-hover table-border">
	<thead>
	<tr>
		<th colspan="10">
			<fmt:message key="lawsuit.estimateList"/>
		</th>
	</tr>
	</thead>
	<tr style="background-color:#F0F5FC;">
		<td style="text-align:center;"><fmt:message key="lawsuit.estimate"/></td>
		<td style="text-align:center;"><fmt:message key="lawsuit.agencyProperty"/></td>
		<td style="text-align:center;"><fmt:message key="lawsuit.Address"/></td>
		<td style="text-align:center;"><fmt:message key="contactPerson"/></td>
		<td style="text-align:center;"><fmt:message key="telphoneNo"/></td>
		<td style="text-align:center;"><fmt:message key="lawsuit.estimateDate"/></td>
		<td style="text-align:center;"><fmt:message key="lawsuit.estimateAmount"/></td>
		<td style="text-align:center;"><fmt:message key="EnterUser"/></td>
		<td style="text-align:center;"><fmt:message key="EnterDate"/></td>
	</tr>
<c:forEach var="es" items="${lawsuit.lawEstimates}">
	<tr>
		<td style="text-align:center;"><c:out value="${es.orgName}"/></td>
		<td style="text-align:center;"><c:out value="${agencyPropertyMap[es.agencyProperty]}"/></td>
		<td style="text-align:center;"><c:out value="${es.orgAddress}"/></td>
		<td style="text-align:center;"><c:out value="${es.linkman}"/></td>
		<td style="text-align:center;"><c:out value="${es.phone}"/></td>
		<td style="text-align:center;"><fmt:formatDate value="${es.estimateTime}" pattern="yyyy-MM-dd" /></td>
		<td style="text-align:center;"><c:out value="${es.estimateAmount}"/></td>
		<td style="text-align:center;"><c:out value="${es.enterUserId}"/></td>
		<td style="text-align:center;"><fmt:formatDate value="${es.enterTime}" pattern="yyyy-MM-dd HH:mm:ss" /></td>
	</tr>
</c:forEach>
</table>

<!-- courts list -->
<table class="dataTable table-striped table-hover table-border">
	<thead>
	<tr>
		<th colspan="10">
			<fmt:message key="lawsuit.courtlist"/>
		</th>
	</tr>
	</thead>
	<tr style="background-color:#F0F5FC;">
		<td style="text-align:center;"><fmt:message key="lawsuit.courtName"/></td>
		<td style="text-align:center;"><fmt:message key="lawsuit.courtType"/></td>
		<td style="text-align:center;"><fmt:message key="lawsuit.justice"/></td>
		<td style="text-align:center;"><fmt:message key="telphoneNo"/></td>
		<td style="text-align:center;"><fmt:message key="Address"/></td>
		<td style="text-align:center;"><fmt:message key="cityName"/></td>
		<td style="text-align:center;"><fmt:message key="regionName"/></td>
		<td style="text-align:center;"><fmt:message key="EnterUser"/></td>
		<td style="text-align:center;"><fmt:message key="EnterDate"/></td>
	</tr>
<c:forEach var="cr" items="${lawsuit.lawCourts}">
	<tr>
		<td style="text-align:center;"><c:out value="${cr.courtName}"/></td>
		<td style="text-align:center;"><c:out value="${courtMap[cr.courtType]}"/></td>
		<td style="text-align:center;"><c:out value="${cr.justice}"/></td>
		<td style="text-align:center;"><c:out value="${cr.phone}"/></td>
		<td style="text-align:center;"><c:out value="${cr.courtAddress}"/></td>
		<td style="text-align:center;"><c:out value="${cr.city}"/></td>
		<td style="text-align:center;"><c:out value="${cr.district}"/></td>
		<td style="text-align:center;"><c:out value="${cr.enterUserId}"/></td>
		<td style="text-align:center;"><fmt:formatDate value="${cr.enterTime}" pattern="yyyy-MM-dd HH:mm:ss" /></td>
	</tr>
</c:forEach>
</table>

<%@ include file="/basepage/module/datalist_footer_nopage.jsp"%>