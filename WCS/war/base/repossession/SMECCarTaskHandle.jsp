<%@include file="/base/web_engine.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>
<%@page contentType="text/html;charset=GBK" %>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
	<title>Workbench Collection System Home</title>
	<%@ include file="/basepage/header.jsp" %>
	<script language="JavaScript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>
<script>

var params = "&caseId=<c:out value="${caseId}"/>&contractNo=<c:out value="${contractNo}"/>&yy="+Math.random();
function goPage(caseId,contractNo)
{
 
 parent.parent.showDialog(window,600,300,"<fmt:message key="ThirdPartEstimate"/>","<%=basePath%>base/repossession/SMEAddAssess.jsp?objectName=SMEReposs&objectEvent=PreAddEstimate&caseId="+caseId+"&contractNo="+contractNo);
}

function goBuyerPage(caseId,contractNo)
{
 
 parent.parent.showDialog(window,600,300,"<fmt:message key="CarBuyerQutoedPrice"/>","<%=basePath%>base/repossession/SMEAddBuyerPrice.jsp?objectName=SMEReposs&objectEvent=PreAddBuyerPrice&caseId="+caseId+"&contractNo="+contractNo);
}

function goMemoPage(caseId,contractNo)
{
 
 parent.parent.showDialog(window,600,300,"<fmt:message key="AddRepossessionMemo"/>","<%=basePath%>base/repossession/SMEAddMemo.jsp?objectName=SMEReposs&objectEvent=PreAddMemo&caseId="+caseId+"&contractNo="+contractNo);
}

function goUploadPage(caseId,contractNo)
{
 
 parent.parent.showDialog(window,800,480,"<fmt:message key="uploadDeliveryReceitp"/>","<%=basePath%>collection/cases/actions/AttachmentInfo.jsp?objectName=Attachment&objectEvent=PreUpload&caseId="+caseId+"&contractNo="+contractNo);
}

function goUpdatePage(estimateId)
{
 
 parent.parent.showDialog(window,600,300,"<fmt:message key="ThirdPartEstimate"/>","<%=basePath%>base/repossession/SMEUpdateAssess.jsp?objectName=SMEReposs&objectEvent=PreUpdateEstimate&estimateId="+estimateId );
}

function goUpdate(buyerPriceId)
{
 
 parent.parent.showDialog(window,600,300,"<fmt:message key="CarBuyerQutoedPrice"/>","<%=basePath%>base/repossession/SMEUpdateBuyerPrice.jsp?objectName=SMEReposs&objectEvent=PreUpdateBuyerPrice&buyerPriceId="+buyerPriceId);
}

function del(){
if (!confirm("Are you sure delete?")) {
            window.event.returnValue = false;
        }
  
}

function getReturnData1(){
var carPrice=$("#carPrice").val();
var parkingFees=$("#parkingFees").val();
var keyManagerPhone=$("#keyManagerPhone").val();
    if (carPrice>99999999.99||parkingFees>99999999.99){
        alert("<fmt:message key="AmountSoBig"/>");
    	return false;
    }
 var re=/[^\x00-\xff]/g;
 if(re.test(keyManagerPhone)==true){
 alert("<fmt:message key="keyCustoPhone"/><fmt:message key="FormatIsIncorrect"/>");
  return false;
 } 
    

	var rules = {
 				  formName:'form1',
				  vehicleRegNbr:{minLength: 0,maxLength:20,type:"string"},
				  carStyle:{minLength:0,maxLength: 500,type:"string"},
				  color:{minLength:0,maxLength: 10,type:"string"},
				  carEngineNbr:{minLength:0,maxLength: 10,type:"string"},
				  keliometer:{minLength:0,maxLength: 7,type:"int"},
				  carPrice:{minLength:0,maxLength: 10,type:"money"},
				  quantityKey:{minLength:0,maxLength: 2,type:"int"},
				  keyManager:{minLength:0,maxLength: 10,type:"string"},
				  keyManagerPhone:{minLength:0,maxLength: 20,type:"string"},
				  parkingFees:{minLength:0,maxLength: 10,type:"money"},
				  repossPerson:{minLength:0,maxLength: 50,type:"string"},
				  parkingCity:{minLength:0,maxLength: 50,type:"string"},
				  parkingLocation:{minLength:0,maxLength: 50,type:"string"},
				  parkingStationInfo:{minLength:0,maxLength: 500,type:"string"},
				  repossDays:{minLength:0,maxLength: 3,type:"int"},
				  carSituation:{minLength:0,maxLength: 500,type:"string"},
				  custRemainGoods:{minLength:0,maxLength: 500,type:"string"}
				 
			  };	
		validateForm(rules);
	
}

function getReturnData2(){
var clinchPrice=$("#clinchPrice").val();
var reduceFees=$("#reduceFees").val();
var reduceInt=$("#reduceInt").val();
var writeOffInt=$("#writeOffInt").val();
var writeOffBalance=$("#writeOffBalance").val();
var sellDebtAgio=$("#sellDebtAgio").val();
var buyerPhone=$("#buyerPhone").val();
var buyerId=$("#buyerId").val();

 var re=/[^\x00-\xff]/g;
 if(re.test(buyerPhone)==true){
 alert("<fmt:message key="BuyerPhone"/><fmt:message key="FormatIsIncorrect"/>");
  return false;
 } 
 
  if(re.test(buyerId)==true){
 alert("<fmt:message key="BuyerId"/><fmt:message key="FormatIsIncorrect"/>");
  return false;
 } 
 
    if (clinchPrice>99999999.99||reduceFees>99999999.99|| reduceInt>99999999.99||writeOffInt >99999999.99||writeOffBalance>99999999.99|| sellDebtAgio>99999999.99){
        alert("<fmt:message key="AmountSoBig"/>");
    	return false;
    }
	var rules = {
 				  formName:'form2',
 				  collectionPartInfo:{minLength:0,maxLength:500,type:"string"}, 
				  clinchPrice:{minLength:0,maxLength: 11,type:"money"}, 
				  dischargeMode:{minLength:0,maxLength: 300,type:"string"},
				  buyerName:{minLength:0,maxLength: 20,type:"string"},
				  buyerPhone:{minLength:0,maxLength: 20,type:"string"},
				  buyerId:{minLength:0,maxLength: 18,type:"string"},
				  buyerWorkUnit:{minLength:0,maxLength: 20,type:"string"},
				  reduceFees:{minLength:0,maxLength:10,type:"money"},
				  reduceInt:{minLength:0,maxLength: 10,type:"money"},
				  writeOffInt:{minLength:0,maxLength: 10,type:"money"},
				  writeOffBalance:{minLength:0,maxLength: 10,type:"money"},
				  sellDebtAgio:{minLength:0,maxLength: 10,type:"money"},
				  sealPartInfo:{minLength:0,maxLength: 500,type:"string"},
				  violateRegulationInfo:{minLength:0,maxLength: 500,type:"string"}
				 
			  };	
		validateForm(rules);
	
}

function getReturnData3(){

var takerId=$("#takerId").val();
var takerPhone=$("#takerPhone").val();

 var re=/[^\x00-\xff]/g;
 if(re.test(takerId)==true){
 alert("<fmt:message key="TakerId"/><fmt:message key="FormatIsIncorrect"/>");
  return false;
 } 
 
  if(re.test(takerPhone)==true){
 alert("<fmt:message key="TakerPhone"/><fmt:message key="FormatIsIncorrect"/>");
  return false;
 } 
	var rules = {
 				  formName:'form3',
				  takerName:{minLength: 0,maxLength:20,type:"string"},
				  takerId:{minLength:0,maxLength: 18,type:"string"},
				  takerPhone:{minLength:0,maxLength: 20,type:"string"},
				  approver:{minLength:0,maxLength: 10,type:"string"},
				  stopStation:{minLength:0,maxLength: 20,type:"string"},
				  vehicleKeyQuantity:{minLength:0,maxLength: 3,type:"int"},
				  keyStation:{minLength:0,maxLength: 20,type:"string"},
				  vehicleColor:{minLength:0,maxLength:5,type:"string"},
				  kilometer:{minLength:0,maxLength: 7,type:"int"},
				  vehicleSituation:{minLength:0,maxLength: 100,type:"string"}
				 
				 
			  };	
		validateForm(rules);
	
}

function handleReturnData(rtv){

	if(rtv=="Refresh"){
	/* alert("caseId ="+params); */
		/* window.location.href = window.location.href; */
		 window.location = "SMECCarTaskHandle.jsp?objectName=SMEReposs&objectEvent=TaskHandle"+ params;
		 
	}
}

</script>		
</head>
<!-- END HEAD -->
<!-- BEGIN BODY -->
<body>

<style type="text/css"> 
.AutoNewline 
{ 
  Word-break: break-all;/*必须*/ 
  width :950px;/*这里是设置多宽就进行换行 */ 
} 
</style> 
<!-- customer basic info -->
<div class="portlet colors">
	<div class="portlet-title">
         <div class="caption"><span><fmt:message key="CustBasicInfo"/></span></div>
    </div>
</div>
	<table class="dataTable table-striped table-hover table-border">
			<tr>
				<td><div ><fmt:message key="customerName"/></div></td>
				<td><div ><c:out value="${caseSum.businessPartnerName}"/></div></td>
				<td><div ><fmt:message key="CaseSumNew.contractNo"/></div></td>
				<td><div ><c:out value="${caseSum.contractNo}"/></div></td>
				<td><div ><fmt:message key="FinancedAmt"/></div></td>
				<td><div ><c:out value="${caseSum.financedAmt}"/></div></td>
				<td><div ><fmt:message key="cashDepositAmt"/></div></td>
				<td><div ><c:out value="${caseSum.financedAmt*caseSum.cashDepositPct/100}"/></div></td>
				<td><div ><fmt:message key="CashDepositPct"/></div></td>
				<td><div ><c:out value="${caseSum.cashDepositPct}"/></div></td>
				<%--<td><div >车辆价格</div></td>
				<td><div ><c:out value="${realCarPrice}"/></div></td>--%>
			</tr>
			
			<tr>
				<td><div ><fmt:message key="CaseSum.rentalTerms"/></div></td>
				<td><div ><c:out value="${caseSum.rentalTerms}"/></div></td>
				<td><div ><fmt:message key="paymentedTerms"/></div></td>
				<td><div ><c:out value="${caseSum.paidRentals}"/></div></td>
				<td><div ><fmt:message key="TotalPrincipalOut"/></div></td>
				<td><div ><c:out value="${caseSum.residuePrincipalAmt}"/></div></td>
				<td><div ><fmt:message key="debtInt"/></div></td>
				<td><div ><c:out value="${caseSum.odInterestAmt}"/></div></td>
				<td><div ><fmt:message key="etPenaltyET"/></div></td>
				<td><div ><c:out value="${caseSum.odPenaltyAmt}"/></div></td>
			</tr>
			
			<tr>
				<td><div ><fmt:message key="earlyPayoutCharges"/></div></td>
				<td><div ><c:out value="${etFee}" default="无"/></div></td>
				<td><div ><fmt:message key="ChargeAmt"/></div></td>
				<td><div ><c:out value="${collectionFee}" default="无"/></div></td>
				<td><div ><fmt:message key="LitigationFee"/></div></td>
				<td><div ><c:out value="${litiFee}" default="无"/></div></td>
				<td><div ><fmt:message key="residueTotalAmt"/></div></td>
				<td><div ><c:out value="${caseSum.residueTotalAmt}"/></div></td>
				<td><div ><fmt:message key="occupation"/></div></td>
				<td><div ><c:out value="${caseSum.occupationDsc}"/></div></td>
				
			</tr>
			
		</table>
		
<form id="form1"  name="form1"  action="<%=basePath%>base/repossession/SMECCarTaskHandle.jsp?objectName=SMEReposs&objectEvent=Update" method="post">	
<input type="hidden"  name="caseId" value="<c:out value="${caseId}"/>"/>
<input type="hidden"  name="contractId" value="<c:out value="${contractId}"/>"/>
	
<!-- Collection car info -->
<div class="portlet colors">
	<div class="portlet-title">
         <div class="caption"><span><fmt:message key="repossInfo"/></span></div>
    </div>
</div>
	<table class="dataTable table-striped table-hover table-border">
			<tr>
				<td><div ><fmt:message key="VehicleRegistNbr"/></div></td>
				<td><div ><input type="text" id="vehicleRegNbr" name="vehicleRegNbr" value="<c:out value="${caseSum.vehicleRegNbr}"/>"/></div></td>
				<td><div ><fmt:message key="AssetStyle"/></div></td>
				<td><div ><input type="text" id="carStyle" name="carStyle" value="<c:out value='${caseSum.assetModelDsc}'/>"/></div></td>
				<td><div ><fmt:message key="VinNbr"/></div></td>
				<td><div ><input type="text" id="VinNbr" name="VinNbr" value="<c:out value='${caseSum.vinNbr}'/>"/></div></td>
				<td><div ><fmt:message key="carColor"/></div></td>
				<td><div ><input type="text" id="color" name="color" value="<c:out value='${carInfoMain.carColor}'/>"/>
				  <input type="hidden" name="carInfoMainId"  value="<c:out value='${carInfoMain.id}'/>" />
				  <input type="hidden" name="contractNo"  value="<c:out value='${contractNo}'/>" />
				</div></td>
				<td><div >发动机号</div></td>
				<td><div ><input type="text" id="carEngineNbr" name="carEngineNbr" value="<c:out value='${caseSum.engineNo}'/>"/></div></td>
				
			</tr>
			<tr>
				<td><div ><fmt:message key="carSource"/></div></td>
				<td><div >
				<select name="carSrc">
					<c:if test="${not empty repossinfo.carSource}">
					<c:set var="carSource" value="${repossinfo.carSource}" />
				    </c:if>
				    <c:if test="${empty repossinfo.carSource}">
					<c:set var="carSource" value="" />
				    </c:if>			   
				     <option value="善意还车" <c:if test="${carSource == '善意还车'}">selected</c:if> ><fmt:message key="InitiativeCar"/></option>
					 <option value="委外收车" <c:if test="${carSource == '委外收车'}">selected</c:if> ><fmt:message key="AgentCar"/></option>
					 <option value="" <c:if test="${carSource == ''}">selected</c:if>></option>
				</select>
				</div></td>
				<td><div ><fmt:message key="CarRegisterDate"/></div></td>
				<td><div ><input id="signDate" name="signDate" type="text" size="10" onfocus="WdatePicker({dateFmt:'yyyy-MM-dd'})" class="Wdate" value="<fmt:formatDate  value="${repossinfo.signDate}" pattern="yyyy-MM-dd"/>"  readonly></div></td>
				<td><div ><fmt:message key="carKilometer"/></div></td>
				<td><div ><input type="text" id="keliometer" name="keliometer" value="<c:out value='${repossinfo.keliometer}'/>"/></div></td>
				<td><div ><fmt:message key="vehiclePrice"/></div></td>
				<td><div ><input type="text" id="carPrice" name="carPrice" value="<c:out value='${repossinfo.carPrice}'/>"/></div></td>
				<td><div ><fmt:message key="IDType"/></div></td>
				<td><div >
				<select name="idType">
					<c:if test="${not empty repossinfo.licenceType}">
					<c:set var="idType" value="${repossinfo.licenceType}" />
				    </c:if>
				    <c:if test="${empty repossinfo.licenceType}">
					<c:set var="idType" value="" />
				    </c:if>			   
				     <option value="车辆行驶证" <c:if test="${idType == '车辆行驶证'}">selected</c:if> ><fmt:message key="VehiclId"/></option>
					 <option value="车辆购置税完税证明" <c:if test="${idType == '车辆购置税完税证明'}">selected</c:if> ><fmt:message key="TaxProv"/></option>
					 <option value="车辆发票" <c:if test="${idType == '车辆发票'}">selected</c:if> ><fmt:message key="VehiclInvoice"/></option>
					 <option value="驾驶证" <c:if test="${idType == '驾驶证'}">selected</c:if> ><fmt:message key="DriverLicense"/></option>
					 <option value="保险单" <c:if test="${idType == '保险单'}">selected</c:if> ><fmt:message key="Insurance"/></option>
					 <option value="其他" <c:if test="${idType == '其他'}">selected</c:if> ><fmt:message key="Other"/></option>
					 <option value="" <c:if test="${idType == ''}">selected</c:if>></option>
				</select>
				</div></td>
			
			</tr>
			<tr>
				<td><div ><fmt:message key="carKeyQuan"/></div></td>
				<td><div ><input type="text" id="quantityKey" name="quantityKey" value="<c:out value='${repossinfo.quantityKey}'/>"/></div></td>
				<td><div ><fmt:message key="keyCusto"/></div></td>
				<td><div ><input type="text" id="keyManager" name="keyManager" value="<c:out value='${repossinfo.keyManager}'/>"/></div></td>
				<td><div ><fmt:message key="keyCustoPhone"/></div></td>
				<td><div ><input type="text" id="keyManagerPhone" name="keyManagerPhone" value="<c:out value='${repossinfo.keyManagerPhone}'/>"/></div></td>
				<td><div ><fmt:message key="RepossFee"/></div></td>
				<td><div ><input type="text" id="parkingFees" name="parkingFees" value="<c:out value='${repossinfo.parkingFee}'/>"/></div></td>
				<td><div ><fmt:message key="Collectioner"/></div></td>
				<td><div ><input type="text" id="repossPerson" name="repossPerson" value="<c:out value='${repossinfo.repossPerson}'/>"/></div></td>
			</tr>
			<tr>
				<td><div ><fmt:message key="stopStation"/></div> </td> 
				<td><div ><input type="text" id="parkingLocation" name="parkingLocation" value="<c:out value='${repossinfo.parkingLocation}'/>"/></div></td>
				<td><div >停放城市</div> </td> 
				<td><div ><input type="text" id="parkingCity" name="parkingCity" value="<c:out value='${repossinfo.parkingCity}'/>"/></div></td>
				<td><div >停放地点性质</div></td> 
				<td><div >
				<select name="parkingStationPro">
					<c:if test="${not empty repossinfo.parkingStationPro}">
					<c:set var="parkingStationPro" value="${repossinfo.parkingStationPro}" />
				    </c:if>
				    <c:if test="${empty repossinfo.carSource}">
					<c:set var="parkingStationPro" value="" />
				    </c:if>
					<option value=""  <c:if test="${parkingStationPro == ''}">selected</c:if>></option>
				    <option value="D" <c:if test="${parkingStationPro == 'D'}">selected</c:if>>经销商</option>
					<option value="S"  <c:if test="${parkingStationPro == 'S'}">selected</c:if>>签约停放点</option>
				</select>
				</div></td> 
				<td><div >停放地点信息</div> </td> 
				<td colspan="3"><div ><textarea name="parkingStationInfo" id="parkingStationInfo" rows="5" cols="40"  ><c:out value="${repossinfo.parkingStationInfo}"/></textarea></div></td>
				<td><div ></div> </td> 
				<td><div ></div></td>
			</tr>
			<tr>
				<td><div ><fmt:message key="repossDate"/></div></td>
				<td><div ><input id="repossDate" name="repossDate" type="text" size="10" onfocus="WdatePicker({dateFmt:'yyyy-MM-dd'})" class="Wdate" value="<fmt:formatDate  value="${repossinfo.repossDate}" pattern="yyyy-MM-dd"/>" readonly></div></td>
				<td><div ><fmt:message key="repossDays"/></div></td>
				<td><div ><input type="text" id="repossDays" name="repossDays" value="<c:out value='${repossinfo.repossDays}'/>"/></div></td>
				<td><div ><fmt:message key="vehicleStatus"/></div></td>
				<td><div ><textarea name="carSituation" rows="4" cols="20" id="carSituation" ><c:out value="${repossinfo.carSituation}"/></textarea></div></td>
				<td><div ><fmt:message key="CustomerRemainGoods"/></div></td>
				<td colspan="3"><div ><textarea name="custRemainGoods" rows="5" cols="40" id="custRemainGoods"  ><c:out value="${repossinfo.custRemainGoods}"/></textarea></div></td>
				
			</tr>
			<c:if test="${editPower=='Y'}">
			<tr><td colspan="10"><div align="right"><input type="button" onclick="getReturnData1()"    value="<fmt:message key="OK"/>"/></div></td></tr>
			</c:if>
		</table>
</form>

<form id="form2" name="form2"  action="<%=basePath%>base/repossession/SMECCarTaskHandle.jsp?objectName=SMEReposs&objectEvent=UpdateHandle" method="post">	
<input type="hidden"  name="caseId" value="<c:out value="${caseId}"/>"/>
<input type="hidden"  name="contractId" value="<c:out value="${contractId}"/>"/>
 <input type="hidden" name="contractNo"  value="<c:out value='${contractNo}'/>" />
<!-- Car handle -->
<div class="portlet colors">
	<div class="portlet-title">
         <div class="caption"><span><fmt:message key="carHandler"/></span></div>
    </div>
</div>
	<table class="dataTable table-striped table-hover table-border">
			<tr>
				<td><div ><fmt:message key="CollectionPart"/></div></td>
				<td><div >
				<select name="collectionPart">
					<c:if test="${not empty repossinfo.collectionPart}">
					<c:set var="collectionPart" value="${repossinfo.collectionPart}" />
				    </c:if>
				    <c:if test="${empty repossinfo.collectionPart}">
					<c:set var="collectionPart" value="" />
				    </c:if>
					<option value=""  <c:if test="${collectionPart == ''}">selected</c:if>></option>
					<option value="ORA" <c:if test="${collectionPart == 'ORA'}">selected</c:if>>ORA</option>
				    <option value="CFV" <c:if test="${collectionPart == 'CFV'}">selected</c:if>>CFV</option>
					<option value="PS"  <c:if test="${collectionPart == 'PS'}">selected</c:if>>PS</option>
					<option value="PC"  <c:if test="${collectionPart == 'PC'}">selected</c:if>>PC</option>
					<option value="other"  <c:if test="${collectionPart == 'other'}">selected</c:if>>其他</option>
				</select>
				</div></td>
				<td><div >收车方信息</div></td>
				<td><div ><input type="text" id="collectionPartInfo" name="collectionPartInfo" value="<c:out value='${rpinfo.collectionPartInfo}'/>"/></div></td>
				<td><div ><fmt:message key="CVehiclByPerson"/></div></td>
				<td><div >
				<input type="text" id="repossinfooperator" name="repossinfooperator" value="<c:out value='${repossinfo.operator}'/>"/>
				</td>
				<td><div ><fmt:message key="ClinchPrice"/></div></td>
				<td><div ><input type="text" id="clinchPrice" name="clinchPrice" value="<c:out value='${rpinfo.clinchPrice}'/>"/></div></td>
				<td><div ><fmt:message key="HightestQuot"/></div></td>
				<td><div ><c:out value="${highestPrice}" default="无"/></div></td>
				
			</tr>
			<tr>
				<td><div ><fmt:message key="carSellTime"/></div></td>
				<td><div ><input name="carSellTime" type="text" size="10" onfocus="WdatePicker({dateFmt:'yyyy-MM-dd'})" class="Wdate" value="<fmt:formatDate  value="${rpinfo.carSellTime}" pattern="yyyy-MM-dd"/>" readonly></div></td>
			    <td><div ><fmt:message key="SellVehicleDays"/></div></td>
				<td><div ><c:out value="${sellCardays}" default="无"/></div></td>
				<td><div ><fmt:message key="DaysFromStandardSell"/></div></td>
				<td><div ><c:out value="${DaysFromStandardSellDays}" default="无"/></div></td>
				<td><div ><fmt:message key="CarHandleMode"/></div></td>
				<td><div >
				<select name="carHandleMode">
					<c:if test="${not empty rpinfo.carHandleMode}">
					<c:set var="carHandleMode" value="${rpinfo.carHandleMode}" />
				    </c:if>
				    <c:if test="${empty rpinfo.carHandleMode}">
					<c:set var="carHandleMode" value="" />
				    </c:if>			   
				     <option value="转卖" <c:if test="${carHandleMode == '转卖'}">selected</c:if> ><fmt:message key="Resale"/></option>
					 <option value="客户全额还清" <c:if test="${carHandleMode == '客户全额还清'}">selected</c:if> ><fmt:message key="AllRepayment"/></option>
					 <option value="客户分期付款" <c:if test="${carHandleMode == '客户分期付款'}">selected</c:if> ><fmt:message key="Installment"/></option>
					 <option value="客户还部分款项后核销"<c:if test="${carHandleMode == '客户还部分款项后核销'}">selected</c:if> ><fmt:message key="WriteOff"/></option>
					 <option value="法院拍卖" <c:if test="${carHandleMode == '法院拍卖'}">selected</c:if> ><fmt:message key="Auction"/></option>
					 <option value="其他" <c:if test="${carHandleMode == '其他'}">selected</c:if> ><fmt:message key="Other"/></option>
					 <option value="" <c:if test="${carHandleMode == ''}">selected</c:if>></option>
				</select>

				</div></td>
				<td><div ><fmt:message key="carPutTime"/></div></td>
				<td><div ><input name="carPutTime" type="text" size="10" onfocus="WdatePicker({dateFmt:'yyyy-MM-dd'})" class="Wdate" value="<fmt:formatDate  value="${rpinfo.carPutTime}" pattern="yyyy-MM-dd"/>" readonly></div></td>
				
				
				
				
				
			</tr>
			<tr>
				<td><div ><fmt:message key="DischargeMode"/></div></td>
				<td><div ><textarea  name="dischargeMode" rows="4" cols="20" id="dischargeMode"><c:out value="${rpinfo.dischargeMode}"/></textarea></div></td>
				<td><div ><fmt:message key="BuyerName"/></div></td>
				<td><div ><input type="text" id="buyerName" name="buyerName" value="<c:out value='${rpinfo.buyerName}'/>"/></div></td>
				<td><div ><fmt:message key="BuyerPhone"/></div></td>
				<td><div ><input type="text" id="buyerPhone" name="buyerPhone" value="<c:out value='${rpinfo.buyerPhone}'/>"/></div></td>
				<td><div ><fmt:message key="BuyerId"/></div></td>
				<td><div ><input type="text" id="buyerId" name="buyerId" value="<c:out value='${rpinfo.buyerId}'/>"/></div></td>
				<td><div ><fmt:message key="BuyerWorkUnit"/></div></td>
				<td ><div ><input type="text" id="buyerWorkUnit" name="buyerWorkUnit"  size="20" value="<c:out value='${rpinfo.buyerWorkUnit}'/>"/></div></td>
				

			</tr>
			<tr>
			    <td><div ><fmt:message key="ReduceFees"/></div></td>
				<td><div ><input type="text" id="reduceFees" name="reduceFees" value="<c:out value='${rpinfo.reduceFees}'/>"/></div></td>
				<td><div ><fmt:message key="ReduceInt"/></div></td>
				<td><div ><input type="text" id="reduceInt" name="reduceInt" value="<c:out value='${rpinfo.reduceInt}'/>"/></div></td>
				<td><div ><fmt:message key="WriteOffInt" /></div></td>
				<td><div ><input type="text" id="writeOffInt" name="writeOffInt" value="<c:out value='${rpinfo.writeOffInt}'/>"/></div></td>
				<td><div ><fmt:message key="writeOffBalance"/></div></td>
				<td><div ><input type="text" id="writeOffBalance"  name="writeOffBalance" value="<c:out value='${rpinfo.writeOffBalance}'/>"/></div></td>
				<td><div ><fmt:message key="Agio"/></div></td>
				<td><div ><c:out value="${distanceAmt}" default="无"/></div></td>

				



				
			</tr>
			<tr>
		    	<td><div ><fmt:message key="carSealSatus"/></div></td>
				<td><div >
				<c:if test="${repossinfo.isSeal=='Y'}">
				    <input type="radio" checked="checked" value='Y' name="isSeal"/><fmt:message key="Yes"/>       
				    <input type="radio" value='N' name="isSeal"/><fmt:message key="No"/>
				</c:if> 
				<c:if test="${repossinfo.isSeal=='N'}">      
				    <input type="radio"  value='Y' name="isSeal"/><fmt:message key="Yes"/>     
				    <input type="radio"  checked="checked" value='N' name="isSeal"/><fmt:message key="No"/>
				</c:if>
				<c:if test="${empty repossinfo.isSeal}">
				    <input type="radio" name="isSeal" value="Y"/><fmt:message key="Yes"/>
					<input type="radio" name="isSeal" value="N"/><fmt:message key="No"/>
				</c:if>
				</div></td>
					<td><div ><fmt:message key="CustomerTransferExpect"/></div></td>
				<td><div >
				<c:if test="${repossinfo.handoverWish=='Y'}">
				    <input type="radio" checked="checked" value='Y' name="handoverWish"/><fmt:message key="Yes"/>       
				    <input type="radio" value='N' name="handoverWish"/><fmt:message key="No"/>
				</c:if> 
				<c:if test="${repossinfo.handoverWish=='N'}">      
				    <input type="radio"  value='Y' name="handoverWish"/><fmt:message key="Yes"/>     
				    <input type="radio"  checked="checked" value='N' name="handoverWish"/><fmt:message key="No"/>
				</c:if>
				<c:if test="${empty repossinfo.handoverWish}">
				    <input type="radio" name="handoverWish" value="Y"/><fmt:message key="Yes"/>
					<input type="radio" name="handoverWish" value="N"/><fmt:message key="No"/>
				</c:if>

				</div></td>
				
				<td><div ><fmt:message key="SignContract"/></div></td>
				<td><div >
				<c:if test="${rpinfo.signContract=='Y'}">
				    <input type="radio" checked="checked" value='Y' name="signContract"/><fmt:message key="Yes"/>       
				    <input type="radio" value='N' name="signContract"/><fmt:message key="No"/>
				</c:if> 
				<c:if test="${rpinfo.signContract=='N'}">      
				    <input type="radio"  value='Y' name="signContract"/><fmt:message key="Yes"/>     
				    <input type="radio"  checked="checked" value='N' name="signContract"/><fmt:message key="No"/>
				</c:if>
				<c:if test="${empty rpinfo.signContract}">
				    <input type="radio" name="signContract" value="Y"/><fmt:message key="Yes"/>
					<input type="radio" name="signContract" value="N"/><fmt:message key="No"/>
				</c:if>
				</div></td>
				
				<td><div ><fmt:message key="DebtExpect"/></div></td>
				<td><div >
				<c:if test="${rpinfo.debtExpect=='Y'}">
				    <input type="radio" checked="checked" value='Y' name="debtExpect"/><fmt:message key="Yes"/>       
				    <input type="radio" value='N' name="debtExpect"/><fmt:message key="No"/>
				</c:if> 
				<c:if test="${rpinfo.debtExpect=='N'}">      
				    <input type="radio"  value='Y' name="debtExpect"/><fmt:message key="Yes"/>     
				    <input type="radio"  checked="checked" value='N' name="debtExpect"/><fmt:message key="No"/>
				</c:if>
				<c:if test="${empty rpinfo.debtExpect}">
				    <input type="radio" name="debtExpect" value="Y"/><fmt:message key="Yes"/>
					<input type="radio" name="debtExpect" value="N"/><fmt:message key="No"/>
				</c:if>
			    </div></td>
			    <td><div ><fmt:message key="SellDebtAgio"/></div></td>
				<td><div ><input type="text" id="sellDebtAgio" name="sellDebtAgio" value="<c:out value='${rpinfo.sellDebtAgio}'/>"/></div></td>
				

			</tr>
			<tr>
				<td><div ><fmt:message key="SealPartInfo"/></div></td>
				<td colspan="4"><div ><textarea name="sealPartInfo" rows="3" cols="50" id="sealPartInfo" ><c:out value="${repossinfo.sealPartInfo}"/></textarea></div></td>
                <td><div ><fmt:message key="ViolateRegulationInfo"/></div></td>
				<td colspan="4"><div ><textarea name="violateRegulationInfo" rows="3" cols="50" id="violateRegulationInfo" ><c:out value="${rpinfo.violateRegulationInfo}"/></textarea></div></td>
			</tr>
			<c:if test="${editPower=='Y'}">
			<tr><td colspan="10"><div align="right"><input type="button" onclick="getReturnData2()"    value="<fmt:message key="OK"/>"/></div></td></tr>
			</c:if>
		</table>
</form>

<form id="form3" name="form3"  action="<%=basePath%>base/repossession/CCarTaskHandle.jsp?objectName=SMEReposs&objectEvent=UpdatePut" method="post">	
<input type="hidden"  name="caseId" value="<c:out value="${caseId}"/>"/>
<input type="hidden"  name="contractId" value="<c:out value="${contractId}"/>"/>	
<input type="hidden"  name="contractNo" value="<c:out value="${contractNo}"/>"/>		
<!-- Parking info -->
<div class="portlet colors">
	<div class="portlet-title">
         <div class="caption"><span><fmt:message key="ParkingInfo"/></span></div>
    </div>
</div>
	<table class="dataTable table-striped table-hover table-border">
			<tr>
				<td><div ><fmt:message key="TakerName"/></div></td>
				<td><div ><input type="text" id="takerName" name="takerName" value="<c:out value='${putinfo.takerName}'/>"/></div></td>
				<td><div ><fmt:message key="TakerId"/></div></td>
				<td><div ><input type="text" id="takerId" name="takerId" value="<c:out value='${putinfo.takerId}'/>"/></div></td>
				<td><div ><fmt:message key="TakerPhone"/></div></td>
				<td><div ><input type="text" id="takerPhone" name="takerPhone" value="<c:out value='${putinfo.takerPhone}'/>"/></div></td>
				<td><div ><fmt:message key="Approver"/></div></td>
				<td><div ><input type="text" id="approver" name="approver" value="<c:out value='${putinfo.approver}'/>"/></div></td>
				<td><div ><fmt:message key="stopStation"/></div></td>
				<td><div ><input type="text" id="stopStation" name="stopStation" value="<c:out value='${putinfo.stopStation}'/>"/></div></td>
			</tr>
			<tr>
				<td><div ><fmt:message key="carKeyQuan"/></div></td>
				<td><div ><input type="text" id="vehicleKeyQuantity" name="vehicleKeyQuantity" value="<c:out value='${putinfo.vehicleKeyQuantity}'/>"/></div></td>
				<td><div ><fmt:message key="KeyStation"/></div></td>
				<td><div ><input type="text" id="keyStation" name="keyStation" value="<c:out value='${putinfo.keyStation}'/>"/></div></td>
				<td><div ><fmt:message key="carColor"/></div></td>
				<td><div ><input type="text" id="vehicleColor" name="vehicleColor" value="<c:out value='${putinfo.vehicleColor}'/>"/></div></td>
				<td><div ><fmt:message key="carKilometer"/></div></td>
				<td><div ><input type="text" id="kilometer" name="kilometer" value="<c:out value='${putinfo.kilometer}'/>"/></div></td>
				<td><div ><fmt:message key="vehicleStatus"/></div></td>
				<td><div ><input type="text" id="vehicleSituation" name="vehicleSituation" value="<c:out value='${putinfo.vehicleSituation}'/>"/></div></td>
			</tr>
			<tr>

				<td><div ><fmt:message key="SignContract"/></div></td>
				<td><div >
				<c:if test="${rpinfo.signContract=='Y'}">
				    <input type="radio" checked="checked" value='Y' name="pSignContract" disabled/><fmt:message key="Yes"/>       
				    <input type="radio" value='N' name="pSignContract" disabled/><fmt:message key="No"/>
				</c:if> 
				<c:if test="${rpinfo.signContract=='N'}">      
				    <input type="radio"  value='Y' name="pSignContract" disabled/><fmt:message key="Yes"/>     
				    <input type="radio"  checked="checked" value='N' name="pSignContract" disabled/><fmt:message key="No"/>
				</c:if>
				<c:if test="${empty rpinfo.signContract}">
				    <input type="radio" name="pSignContract" value="Y" disabled/><fmt:message key="Yes"/>
					<input type="radio" name="pSignContract" value="N" disabled/><fmt:message key="No"/>
				</c:if>

				</div></td>
				<td ><div ><fmt:message key="ViolateRegulationInfo"/></div></td>
				<td class="AutoNewline" colspan="7"><div ><c:out value="${rpinfo.violateRegulationInfo}"/></div></td>
		
				
			</tr>
			<c:if test="${editPower=='Y'}">
			<tr><td colspan="10"><div align="right"><input type="button" onclick="getReturnData3()"   value="<fmt:message key="OK"/>"/></div></td></tr>
			</c:if>
		</table>
	</form>	
<!-- Estimate info -->
<div class="portlet colors">
	<div class="portlet-title">
         <div class="caption"><span><fmt:message key="EstimateInfo"/></span></div>
    </div>
</div>
	<table class="dataTable table-striped table-hover table-border">
			<tr>
				<td><div ><fmt:message key="RedBookAssessPrice"/></div></td>
				<td><div ><c:out value="${redBookPrice}" default="无"/></div></td>
				<td><div ><fmt:message key="RedBookAverage"/></div></td>
				<td><div ><c:out value="${averageEstimate}" default="无"/></div></td>
				<td><div ><fmt:message key="Agio"/></div></td>
				<td><div ><c:out value="${distanceAmt}" default="无"/></div></td>
				<td><div ><fmt:message key="AgioPersent"/></div></td>
				<td><div ><c:out value="${distancePers}" default="无"/></div></td>
			</tr>
		</table>

<!-- Third part estimate -->
<div class="portlet colors">
	<div class="portlet-title">
         <div class="caption"><span><fmt:message key="ThirdPartEstimate"/></span><c:if test="${editPower=='Y'}">|<span><a href="javascript:goPage('<c:out value="${caseId}" />','<c:out value="${contractNo}" />')"><fmt:message key="Add"/></a></span></c:if></div>
    </div>
</div>
	<table class="dataTable table-striped table-hover table-border">
			<tr>
				<td><div ><fmt:message key="assessCompany"/></div></td>
				<td><div ><fmt:message key="AssessPrice"/></div></td>
				<td><div ><fmt:message key="lawsuit.estimateDate"/></div></td>
				<td><div ><fmt:message key="AssessRecord"/></div></td>
				<td><div ><fmt:message key="AssessMode"/></div></td>
				<td><div ><fmt:message key="Operation"/></div></td>
			</tr>
			
			<c:forEach var="assess" items="${companyAssess}" varStatus="vt">
		
			<tr>
				<td><div ><c:out value="${assess.assessCompany}"></c:out></div></td>
				<td><div ><c:out value="${assess.assessPrice}"></c:out></div></td>
				<td><div ><fmt:formatDate value="${assess.estimateDate}" pattern="yyyy-MM-dd"/></div></td>
				<td><div >
				<c:if test="${assess.assessRecord == 'Y' }" >
					<fmt:message key="Yes"/>
				</c:if>
				<c:if test="${assess.assessRecord == 'N' }" >
					<fmt:message key="No"/>
				</c:if>
				</div></td>
				<td>
					<div >
					<c:out value="${assess.assessMode}"/>
					</div>
				</td>
				<c:if test="${editPower=='Y'}">
				<td><div ><a href="javascript:goUpdatePage('<c:out value="${assess.estimateId}" />')"><fmt:message key="Edit"/></a>|<a onclick="del();"  href="CCarTaskHandle.jsp?objectName=Reposs&objectEvent=RemoveEstimate&estimateId=<c:out value="${assess.estimateId}"/>&caseId=<c:out value="${caseId}"/>"><fmt:message key="delete"/></a></div></td>
				</c:if>
			</tr>
			</c:forEach>
		</table>
		
<!-- Car buyer qutoed price -->
<div class="portlet colors">
	<div class="portlet-title">
         <div class="caption"><span><fmt:message key="CarBuyerQutoedPrice"/></span><c:if test="${editPower=='Y'}">|<span><a href="javascript:goBuyerPage('<c:out value="${caseId}" />','<c:out value="${contractNo}" />')"><fmt:message key="Add"/></a></span></c:if></div>
    </div>
</div>
	<table class="dataTable table-striped table-hover table-border" id="car_buyer_qutoed">
			<tr>
				<td><div ><fmt:message key="QuoterName"/></div></td>
				<td><div ><fmt:message key="Price"/></div></td>
				<td><div ><fmt:message key="QuoterPhone"/></div></td>
				<td><div ><fmt:message key="QuotDate"/></div></td>
				<td><div ><fmt:message key="QuotType"/></div></td>
				<td><div ><fmt:message key="Operation"/></div></td>
			</tr>
			<tr>
			<c:forEach var="BuyerPrice" items="${BuyerPrice }" >
			<tr>
				<td><div ><c:out value="${BuyerPrice.buyerName }"></c:out></div></td>
				<td><div ><c:out value="${BuyerPrice.buyerPrice }"></c:out></div></td>
				<td><div ><c:out value="${BuyerPrice.buyerPhone }"></c:out></div></td>
				<td><div ><fmt:formatDate value="${BuyerPrice.buyerPriceDate}" pattern="yyyy-MM-dd"/></div></td>
				<td><div >
					<c:if test="${BuyerPrice.buyerPriceMode=='过户价' }"><fmt:message key="transferPrice"/></c:if> 
					<c:if test="${BuyerPrice.buyerPriceMode=='不过户价' }"><fmt:message key="nonTransferPrice"/></c:if>  
				</div></td>
				<c:if test="${editPower=='Y'}">
				<td><div ><a href="javascript:goUpdate('<c:out value="${BuyerPrice.buyerPriceId}" />')"><fmt:message key="Edit"/></a>|<a onclick="del();"  href="CCarTaskHandle.jsp?objectName=Reposs&objectEvent=RemoveBuyerPrice&buyerPriceId=<c:out value="${BuyerPrice.buyerPriceId}"/>&caseId=<c:out value="${caseId}"/>"><fmt:message key="delete"/></a></div></td>
				</c:if>
			</tr>
			</c:forEach>
		</table>
		
</form>
<!-- 上传交接单 -->
<div class="portlet colors">
	<div class="portlet-title">
         <div class="caption"><span><fmt:message key="uploadDeliveryReceitp"/></span><c:if test="${editPower=='Y'}">|<span><a href="javascript:goUploadPage('<c:out value="${caseId}" />','<c:out value="${contractNo}" />')"><fmt:message key="Attachment"/></a></span></c:if></div>
    </div>
</div>

<!-- 车辆处置备注 -->
<div class="portlet colors">
	<div class="portlet-title">
         <div class="caption"><span><fmt:message key='RepossessionMemo'/></span><c:if test="${editPower=='Y'}">|<span><a href="javascript:goMemoPage('<c:out value="${caseId}" />','<c:out value="${contractNo}" />')"><fmt:message key="Add"/></a></span></c:if></div>
    </div>
</div>
<table class="dataTable table-striped table-hover table-border" >
			<tr>
				<td><div ><fmt:message key="MemoContent"/></div></td>
				<td><div ><fmt:message key="createTime"/></div></td>
				<td><div ><fmt:message key="UserID"/></div></td>
			</tr>
			<tr>
			<c:forEach var="repossMemo" items="${repossMemo }" >
			<tr>
				<td class="AutoNewline"><c:out value="${repossMemo.REPOSS_MEMO }"></c:out></td>
				<td ><fmt:formatDate value="${repossMemo.ADD_TIME}" pattern="yyyy-MM-dd HH:mm"/></td>
                <td ><c:out value="${repossMemo.OPERATOR }"></c:out></td>
				
			</tr>
			</c:forEach>
		</table>
<br>
<br>
<br>
<br>		
</body>

</html>