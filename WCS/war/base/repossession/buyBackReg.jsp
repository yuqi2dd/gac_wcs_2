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

var params = "&caseId=<c:out value="${caseId}"/>&yy="+Math.random();
function goPage(caseId)
{
 
 parent.parent.showDialog(window,600,300,"<fmt:message key="ThirdPartEstimate"/>","<%=basePath%>base/repossession/addAssess.jsp?objectName=Reposs&objectEvent=PreAddEstimate&caseId="+caseId);
}

function goBuyerPage(caseId)
{
 
 parent.parent.showDialog(window,600,300,"<fmt:message key="CarBuyerQutoedPrice"/>","<%=basePath%>base/repossession/addBuyerPrice.jsp?objectName=Reposs&objectEvent=PreAddBuyerPrice&caseId="+caseId);
}

function goMemoPage(caseId)
{
 
 parent.parent.showDialog(window,600,300,"<fmt:message key="AddRepossessionMemo"/>","<%=basePath%>base/repossession/addMemo.jsp?objectName=Reposs&objectEvent=PreAddMemo&caseId="+caseId);
}

function goUploadPage(caseId)
{
 
 parent.parent.showDialog(window,800,480,"<fmt:message key="uploadDeliveryReceitp"/>","<%=basePath%>collection/cases/actions/AttachmentInfo.jsp?objectName=Attachment&objectEvent=PreUpload&caseId="+caseId);
}

function goUpdatePage(estimateId)
{
 
 parent.parent.showDialog(window,600,300,"<fmt:message key="ThirdPartEstimate"/>","<%=basePath%>base/repossession/updateAssess.jsp?objectName=Reposs&objectEvent=PreUpdateEstimate&estimateId="+estimateId);
}

function goUpdate(buyerPriceId)
{
 
 parent.parent.showDialog(window,600,300,"<fmt:message key="CarBuyerQutoedPrice"/>","<%=basePath%>base/repossession/updateBuyerPrice.jsp?objectName=Reposs&objectEvent=PreUpdateBuyerPrice&buyerPriceId="+buyerPriceId);
}

function del(){
if (!confirm("Are you sure delete?")) {
            window.event.returnValue = false;
        }
  
}

function getReturnData2(){
	var param = "&caseId="+$("#caseId").val()+"&contractNo="+$("#contractNo").val();
	
	var carHandleMode =   $("#carHandleMode").find("option:selected").text();
	if(carHandleMode ==  ''){
		alert('<fmt:message key="CarHandleMode" /><fmt:message key="NotNull" />');
		return;
	}else{
		param = param + "&carHandleMode="+carHandleMode;
	}
	var carPutTime =  $("#carPutTime").val();
	if(carPutTime == ''){
		alert('<fmt:message key="carPutTime" /><fmt:message key="NotNull" />');
		return;
	}else{
		param = param + "&carPutTime="+carPutTime;
	}
	
	var transactionPrice = $("#transactionPrice").val();
	if(isNaN(parseFloat(transactionPrice))){
		alert('<fmt:message key="buybackAmt"/><fmt:message key="MustIsDigit" />');
		return;
	}else{
		param = param + "&transactionPrice="+transactionPrice+"&random="+Math.random();;
	}
	//添加验证
    //form2.submit();
    var url = "<%=basePath%>base/ajaxpage.jsp?objectName=Reposs&objectEvent=BuybackReg"+param;
	showWait(true);
	$.get(url, function(result){
		if(result = 'Y'){
			alert('<fmt:message key="Operation_Success" />');
		}else{
			alert('<fmt:message key="Failed" />');
		}
		showWait(false);
	 });
	
}

function showWait(show)
{
		if(show)
		{
			//alert(show);
			document.getElementById("wait").style.visibility ="visible";
			document.getElementById("wait").style.cursor = "wait";
		}
		else
		{
			document.getElementById("wait").style.visibility = "hidden";
		}
}

function handleReturnData(rtv){

	if(rtv=="Refresh"){
	/* alert("caseId ="+params); */
		/* window.location.href = window.location.href; */
		 window.location = "CCarTaskHandle.jsp?objectName=Reposs&objectEvent=TaskHandle"+ params;
		 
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
<%-- <form action="queryCCarTaskResult.jsp?objectName=CollectionCarTask&objectEvent=TaskHandle&cctId=<c:out value="${cctId }"></c:out>" method="post"> --%>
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
		
<form id="form1"  name="form1"  action="<%=basePath%>base/repossession/CCarTaskHandle.jsp?objectName=Reposs&objectEvent=Update" method="post">	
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
				<td><div ><input type="text" id="color" name="color" value="<c:out value='${repossinfo.color}'/>"/></div></td>
				<td><div >发动机号</div></td>
				<td><div ><input type="text" id="carEngineNbr" name="carEngineNbr" value="<c:out value='${engineNbr}'/>"/></div></td>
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
			<%--<c:if test="${editPower=='Y'}">
			<tr><td colspan="10"><div align="right"><input type="button" onclick="getReturnData1()"    value="<fmt:message key="OK"/>"/></div></td></tr>
			</c:if>
		--%></table>
</form>

<form id="form2" name="form2"  action="<%=basePath%>base/repossession/buyBackReg.jsp?objectName=Reposs&objectEvent=BuybackReg" method="post">	
<input type="hidden" id="caseId"  name="caseId" value="<c:out value="${caseSum.caseId}"/>"/>
<input type="hidden" id="contractNo"  name="contractNo" value="<c:out value="${caseSum.contractNo}"/>"/>
<!-- Car handle -->
<div class="portlet colors">
	<div class="portlet-title">
         <div class="caption"><span><fmt:message key="carHandler"/></span></div>
    </div>
</div>
	<table class="dataTable table-striped table-hover table-border">
			<tr>
				<td><div ><fmt:message key="CarHandleMode"/></div></td>
				<td><div >
				<select name="carHandleMode" id="carHandleMode">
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
				<td><div ><input name="carPutTime" id="carPutTime" type="text" size="20" onfocus="WdatePicker({dateFmt:'yyyy-MM-dd'})" class="Wdate" value="<fmt:formatDate  value="${rpinfo.carPutTime}" pattern="yyyy-MM-dd"/>" readonly></div></td>
				<td><div ><fmt:message key="buybackAmt"/></div></td>
				<td><div ><input name="transactionPrice" id="transactionPrice" type="text" size="10"  value="<c:out value='${rpinfo.clinchPrice}'/>" /> </div></td>
			</tr>
			<%--<c:if test="${editPower=='Y'}">
			--%><tr><td colspan="10"><div align="right"><input type="button" onclick="getReturnData2()"    value="<fmt:message key="OK"/>"/></div></td></tr>
		</table>
</form>


<div id="wait" style="visibility:hidden;z-index:9;left:0px;width:100%;cursor:wait;position:absolute;top:0px;height:100%"> 
<table width="100%" height="100%"> 
 <tr align="center" valign="middle"> 
   <td> 
     <table width="169" height="62" bgcolor="#ffff80" style="FILTER: Alpha(Opacity=75);width: 169px; height: 62px"> 
       <tr align="center" valign="middle"> 
         <td><fmt:message key="PleaseWaiting"/></td> 
       </tr> 
     </table> 
    </td> 
 </tr> 
</table> 
<br/><br/>
</div>		
</body>

</html>