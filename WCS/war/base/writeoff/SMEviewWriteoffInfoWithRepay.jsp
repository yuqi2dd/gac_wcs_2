<%@include file="/base/web_engine.jsp"%>
<fmt:setLocale value='${sessionScope.language }' />

<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
<title>Workbench Collection System Home</title>
<%@ include file="/basepage/header.jsp"%>
<link href="<%=basePath%>ui/scripts/easyui/easyui.css" rel="stylesheet"
	type="text/css" />
<script src="<%=basePath%>ui/scripts/easyui/jquery.easyui.min.js"
	type="text/javascript"></script>

<script language="JavaScript">
var TABLE_NAME = "";
function goPage(caseId){
 	parent.parent.showDialog(window,600,300,"<fmt:message key="EntryAwriteoff"/>","<%=basePath%>base/writeoff/repayAddAwf.jsp?objectName=RepayEntryWriteOff&objectEvent=PreAdd&caseId="
								+ caseId);
	}
function reloadInfo(contract){
	var url = "<%=basePath%>base/writeoff/SMEajaxviewWriteoffInfoWithRepay.jsp?objectName=SMECase&objectEvent=ViewWriteoffinfo&caseId=<c:out value="${caseId}"/>";
	var data = {contractId:contract.CONTRACT_ID,contractNo:contract.CONTRACT_NO};
	$.ajax({
		  type: 'get',
		  url: url,
		  data: data,
		  async:false,
		  timeout:1000,
		  success: function(result){
			  //alert(result);
			  $("#formContent").hide().html(result).slideDown("slow");
	      }
	});
}
function SetCwinHeight(iframeid){
	try{
		var iframe = document.getElementById(iframeid);
		var bHeight = iframe.contentWindow.document.body.clientHeight;
		var dHeight = iframe.contentWindow.document.documentElement.scrollHeight;
		var height = 0;
		if(iframeid != "cdmsFrm"){
			height = Math.min(bHeight,dHeight);
		}else{
			height = Math.max(bHeight,dHeight);
		}
		iframe.height = height;
	}catch(e){
	}
}
</script>
</head>
<!-- END HEAD -->
<!-- BEGIN BODY -->
<body>
	<div class="page-content">

		<!-- BEGIN CONTRACT list info-->
		<div style="width:100%">
			<IFRAME id="ContractListWin" name="ContractListWin" FRAMEBORDER=0
				SCROLLING=AUTO width=100% height="100%" onload="Javascript:SetCwinHeight('ContractListWin')"
				SRC='<%=basePath%>base/contractquery/SMEContractList.jsp?objectName=SMEContractQuery&objectEvent=QueryContractList&caseId=<c:out value="${caseId}"/>&query_obj=writeOffFlag'>
			</IFRAME>
		</div>
		<!-- END CONTRACT list info-->
<div id="formContent">
		<div class="portlet colors">
			<!-- BEGIN Category Title-->
			<div class="portlet-title">
				<div class="caption">
					<i class="fa-home"></i><span><fmt:message
							key="WriteOffBasicInfo" />
					</span>
				</div>
			</div>
			<!-- END Category Title-->
			<div class="portlet-row">

				<table class="dataTable table-striped table-hover table-border">
					<tbody>
						<tr>
							<td width=10%><fmt:message key="CaseSum.contractNo" />
							</td>
							<td width=10%><c:out value="${writeoffs.contractno}" />
							</td>
							<td width=10%><fmt:message key="PrincipalBWriteOff" />
							</td>
							<td width=10%><c:out value="${writeoffs.applyPricipal}" />
							</td>
							<td width=10%><fmt:message key="InteretBWriteOff" />
							</td>
							<td width=10%><c:out value="${writeoffs.applyInterest}" />
							</td>
							<td width=10%><fmt:message key="ChargeBWriteOff" />
							</td>
							<td width=10%><c:out value="${writeoffs.applyCharge}" />
							</td>
							<td width=10%><fmt:message key="ODIBWriteOff" />
							</td>
							<td width=10%><c:out value="${writeoffs.applyPenalty}" />
							</td>
						</tr>
						<tr>
							<td width=10%><fmt:message key="TotalWriteOffAmt" />
							</td>
							<td width=10%><c:out value="${writeoffs.totalWriteOffAmt}" />
							</td>
							<td><fmt:message key="CurrSettlementAmt" />
							</td>
							<td><fmt:formatNumber
									value="${writeoffs.packagePrincipal + writeoffs.packageInterest + writeoffs.packageCharge + writeoffs.wcsInterest + writeoffs.wcsCharge}"
									pattern="#00.00" />
							</td>
							<td><fmt:message key="CMSWriteoffTime" />
							</td>
							<td><div
									title="<fmt:formatDate pattern="yyyy-MM-dd HH:mm" value="${writeoffs.cmswriteoffdate}"/>">
									<fmt:formatDate pattern="yyyy-MM-dd"
										value="${writeoffs.cmswriteoffdate}" />
								</div>
							</td>
							<td><fmt:message key="cmsPackagePrincipal" />
							</td>
							<td><c:out value="${writeoffs.cmsPackagePrincipal}" />
							</td>
							<td><fmt:message key="cmsPackageInterest" />
							</td>
							<td><c:out value="${writeoffs.cmsPackageInterest}" />
							</td>
						</tr>
						<tr>
							<td><fmt:message key="cmsPackageCharge" />
							</td>
							<td><c:out value="${writeoffs.cmsPackageCharge}" />
							</td>
							<td><fmt:message key="packagePrincipal" />
							</td>
							<td><c:out value="${writeoffs.packagePrincipal}" />
							</td>
							<td><fmt:message key="packageInterest" />
							</td>
							<td><c:out value="${writeoffs.packageInterest}" />
							</td>
							<td><fmt:message key="packageCharge" />
							</td>
							<td><c:out value="${writeoffs.packageCharge}" />
							</td>
							<td><fmt:message key="wcsInterest" />
							</td>
							<td><c:out value="${writeoffs.wcsInterest}" />
							</td>
						</tr>
						<tr>
							<td><fmt:message key="wcsCharge" />
							</td>
							<td><c:out value="${writeoffs.wcsCharge}" />
							</td>
							<td><fmt:message key="NoCollectionAfterWriteoffFlag" />
							</td>
							<td><c:out value="${writeoffs.ncaWriteoffFlag}" />
							</td>
							<td><fmt:message key="ToWriteoffTime" />
							</td>
							<td><div
									title="<fmt:formatDate pattern="yyyy-MM-dd HH:mm" value="${writeoffs.applyDate}"/>">
									<fmt:formatDate pattern="yyyy-MM-dd"
										value="${writeoffs.applyDate}" />
								</div>
							</td>
							<td><fmt:message key="ApproveCMSwfTime" />
							</td>
							<td><div
									title="<fmt:formatDate pattern="yyyy-MM-dd HH:mm" value="${writeoffs.approvedDate}"/>">
									<fmt:formatDate pattern="yyyy-MM-dd"
										value="${writeoffs.approvedDate}" />
								</div>
							</td>
							<td><fmt:message key="odInterestRate" />
							</td>
							<td><c:out value="${interest_rte.INTEREST_RTE}" />
							</td>
						</tr>
						<tr>
							<td><fmt:message key="WriteoffStatus" />
							</td>
							<td colspan="9"><c:choose>
									<c:when test="${writeoffs.status==1}">
										<fmt:message key="writeoff.status1" />
									</c:when>
									<c:when test="${writeoffs.status==2}">
										<fmt:message key="writeoff.status2" />
									</c:when>
									<c:when test="${writeoffs.status==3}">
										<fmt:message key="writeoff.status3" />
									</c:when>
									<c:when test="${writeoffs.status==4}">
										<fmt:message key="writeoff.status4" />
									</c:when>
								</c:choose></td>
						</tr>
						<tr>
							<td><fmt:message key="WCSwfApproveDemo" />
							</td>
							<td colspan="9"><c:out value="${writeoffs.remark}" />
							</td>
						</tr>
						<tr>
							<td><fmt:message key="CMSWriteOffMemo" />
							</td>
							<td colspan="9"><c:out value="${writeoffs.cmsremark}" />
							</td>
						</tr>
						<tr>
							<td><fmt:message key="LitigationFee" />
							</td>
							<td><c:out value="${litiFee}" /></td>
							<td><fmt:message key="AfterWFRepossessionFees" />
							</td>
							<td><c:out value="${writeoffs.parkingFee}" />
							</td>
						</tr>
					</tbody>
				</table>
			</div>
		</div>
		<!-- BEGIN portlet Customer contact info-->
		<div class="portlet colors">
			<!-- BEGIN Category Title-->
			<div class="portlet-title">
				<div class="caption">
					<i class="fa-home"></i><span><fmt:message
							key="repaymentRecord" />
					</span> <span style="float:right"> </span>
				</div>
			</div>
			<div class="portlet-row">

				<table class="dataTable table-striped table-hover table-border">
					<thead>
						<tr>
							<th width=10%><fmt:message key="repaymentAmt" />
							</th>
							<th width=10%><fmt:message key="repaymentPerson" />
							</th>
							<th width=15%><fmt:message key="entryTime" />
							</th>
							<th width=15%><fmt:message key="entryPerson" />
							</th>
							<th width=15%><fmt:message key="postedFlag" />
							</th>
							<th width=10%><fmt:message key="gobackUser" />
							</th>
							<th width=15%><fmt:message key="gobackTime" />
							</th>
							<th width=5%><fmt:message key="gobackStatus" />
							</th>
						</tr>
					</thead>
					<tbody>

						<c:forEach var="repayList" items="${repayList}" varStatus="vt">
							<tr
								<c:if test="${writeoffsHisMap[repayList.entryId]!='N' }">style="background-color:red;"</c:if>>
								<td><c:out value="${repayList.repaymentAmt}" />
								</td>
								<td><c:out value="${repayList.repaymentPnme}" />
								</td>
								<td><fmt:formatDate value="${repayList.entryTime}"
										pattern="yyyy-MM-dd HH:MM:SS" />
								</td>
								<td><c:out value="${repayList.userId}" />
								</td>
								<td><c:set var="entryFlag" value="${repayList.entryFlag}" />
									<c:if test="${entryFlag == 'N'}">
										<fmt:message key="NoCheck" />
									</c:if> <c:if test="${entryFlag == 'P'}">
										<fmt:message key="HasCheck" />
									</c:if> <c:if test="${entryFlag == 'Y'}">
										<fmt:message key="HasEntry" />
									</c:if></td>
								<c:if test="${writeoffsHisMap[repayList.entryId]!='N' }">
									<c:set var="wh" value="${writeoffsHisMap[repayList.entryId]}"></c:set>
									<td><c:out value="${wh.gobackUser}" />
									</td>
									<td><fmt:formatDate value="${wh.gobackTime}"
											pattern="yyyy-MM-dd HH:mm:ss" />
									</td>
									<td><c:out value="${wh.status}" />
									</td>
								</c:if>
								<c:if test="${writeoffsHisMap[repayList.entryId]=='N' }">
									<td>&nbsp;</td>
									<td>&nbsp;</td>
									<td>N</td>
								</c:if>
							</tr>
						</c:forEach>


					</tbody>
				</table>
			</div>
		</div>
		<!-- BEGIN portlet Customer contact info-->
		<div class="portlet colors">
			<!-- BEGIN Category Title-->
			<div class="portlet-title">
				<div class="caption">
					<i class="fa-home"></i><span><fmt:message
							key="InterestCalculaView" />
					</span> <span style="float:right"> </span>
				</div>
			</div>
			<!-- END Category Title-->
			<div class="portlet-row">

				<table class="dataTable table-striped table-hover table-border">
					<thead>
						<tr>
							<th width=20%><fmt:message key="packagePrincipal" />
							</th>
							<th width=20%><fmt:message key="packageInterest" />
							</th>
							<th width=20%><fmt:message key="packageCharge" />
							</th>
							<th width=20%><fmt:message key="wcsInterest" />
							</th>
							<th width=20%><fmt:message key="Date" />
							</th>
						</tr>
					</thead>
					<tbody>

						<c:forEach var="_row" items="${thisObj.pager.pageData}"
							varStatus="vt">
							<tr>
								<td><c:out value="${_row['packagePrincipal']}" />
								</td>
								<td><c:out value="${_row['packageInterest']}" />
								</td>
								<td><c:out value="${_row['packageCharge']}" />
								</td>
								<td><c:out value="${_row['wcsInterest']}" />
								</td>
								<td><fmt:formatDate pattern="yyyy-MM-dd HH:mm"
										value="${_row['wcsDate']}" />
								</td>
							</tr>
						</c:forEach>

					</tbody>
				</table>
			</div>
		</div>
</div>
	</div>
	<%@ include file="/basepage/module/datalist_footer.jsp"%>

	<div style="height:160px;"></div>
</body>
<!-- END BODY -->
</html>