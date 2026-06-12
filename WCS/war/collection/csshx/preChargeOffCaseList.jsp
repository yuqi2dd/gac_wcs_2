<%@include file="/base/IncludeTop.jsp" %>
<link href="/workbench/base/css/styles/style.css" rel="stylesheet" type="text/css">
<script language="JavaScript" src="/workbench/collection/dialog/lhgdialog.js"></script>
<script language="javascript">
function NextPage(totalpage,curpage){
    if(totalpage==0||curpage==-1||totalpage==curpage)
      {
        //alert("It is already the last page!");
        alert(Message.getMessage('LastPage'));
        return false;
      }
   return true;
}
function PreviousPage(totalpage,curpage){
   if(totalpage==0||curpage==-1||curpage==1)
     {
      //alert("It is already the first page!");
      alert(Message.getMessage('FirstPage'));
      return false;
      }
 
   return true;
}
function deleteRow(url){
  if(confirm(Message.getMessage('DeleteConfirm')))
     window.location.replace(url);
}
function GotoPage(totalpase,curpage){
   var cp=document.getElementById('moveToPage').value;
   var cmp=/^[-\+]?\d+(\.\d+)?$/;
   if(!cmp.test(cp))
   {
    alert(Message.getMessage("pageNumError")) ;
    return false;
    }
   if(totalpase<cp||cp<1)
      {
       alert(Message.getMessage("pageNumError")) ;
       return false;
      }
    else if(curpage==cp)
    {
      return false;
    }
    else
     return true;
}
function startChargeOff()
{
	var url = "/workbench/base/blank.jsp?objectName=ChargeOff&objectEvent=StartChargeOff";
	var chk = document.getElementsByName("checkbox");
	var caseId = "";
	var isCheck = "false";
	for(var i=0;i<chk.length;i++){
		if(chk[i].checked){
			isCheck="true";
			break;
		}
	}
	if(isCheck=="false"){
		alert('<fmt:message key="PlsSelectedOne"/>');
		return;
	}
	else{
		window.open(url);
	}
}
function exportList(){
	var url = "/workbench/base/blank.jsp?objectName=ChargeOff&objectEvent=ExportPreChargeOffCase";
	window.open(url);
}
function exportDoc(){
	var url = "/workbench/base/blank.jsp?objectName=ChargeOff&objectEvent=ExportDoc&caseId=";
	var chk = document.getElementsByName("checkbox");
	var caseId = "";
	var isCheck = "false";
	for(var i=0;i<chk.length;i++){
		if(chk[i].checked){
			caseId = chk[i].value;
			isCheck="true";
			break;
		}
	}
	if(isCheck=="false"){
		alert('<fmt:message key="PlsSelectedOne"/>');
		return;
	}
	if(caseId !=""){
		window.open(url + caseId);
	}
}
function exportRecords(){
	var url = "/workbench/base/blank.jsp?objectName=ChargeOff&objectEvent=ExportRecords&caseId=";
	var chk = document.getElementsByName("checkbox");
	var caseId = "";
	var isCheck = "false";
	for(var i=0;i<chk.length;i++){
		if(chk[i].checked){
			caseId = chk[i].value;
			isCheck="true";
			break;
		}
	}
	if(isCheck=="false"){
		alert('<fmt:message key="PlsSelectedOne"/>');
		return;
	}
	if(caseId !=""){
		window.open(url + caseId);
	}
}
</script>
<body leftmargin="0" topmargin="0">
<table width="100%" border="0" cellpadding="0" cellspacing="0" >
	<tr>
		<td colspan="2" width="100%">
			<table width="100%" border="0" cellpadding="2" cellspacing="1" class="tableBoder">
				<thead>
					<tr class="tableTitle1 ">
						<td>&nbsp;</td>
						<td><fmt:message key="caseId"/></td>
						<td><fmt:message key="FieldAssistTask.Status"/></td>
						<td><fmt:message key="contractNbr"/></td>
						<td><fmt:message key="CCMainCustomerName"/></td>
						<td><fmt:message key="assetModelDsc"/></td>
						<td><fmt:message key="CityRegion"/></td>
						<td><fmt:message key="city"/></td>
						<td><fmt:message key="financedAmt"/></td>
						<td><fmt:message key="chargeoff.principalLeft"/></td>
						<td><fmt:message key="CaseSum.totalOdAmt"/></td>
						<td><fmt:message key="od1DueDate"/></td>
						<td><fmt:message key="CaseSum.od1DueDays"/></td>
					</tr>
				</thead>
				
				<tbody>
					<c:forEach var="_row" items="${thisObj.pager.pageData}" varStatus="vt">
					<tr class="tableContent">
						<td width=50 height=25 align="center">
							<input id="c_<c:out value="${_row['caseId']}"/>" name="checkbox" type="radio" value="<c:out value="${_row['caseId']}"/>"/>
						</td>
						<td><c:out value="${_row['caseId'] }"/></td>
						<td><fmt:message key="chargeoff.preChargeoff"/></td>
						<td><c:out value="${_row['contractNo'] }"/></td>
						<td><c:out value="${_row['custName'] }"/></td>
						<td><c:out value="${_row['assetGroupDesc'] }"/></td>
						<td><c:out value="${_row['regionName'] }"/></td>
						<td><c:out value="${_row['cityName'] }"/></td>
						<td><c:out value="${_row['financedAmt'] }"/></td>
						<td><c:out value="${_row['principalOsAmt'] }"/></td>
						<td><c:out value="${_row['totalOdAmt'] }"/></td>
						<td><fmt:formatDate value="${_row['odDueDate']}" pattern="yyyy-MM-dd HH:mm:ss" /></td>
						<td><c:out value="${_row['odDueDays'] }"/></td>
					</tr>
					</c:forEach>
				</tbody>
				
			</table>
			
		</td>
		<td width="11" background="/workbench/base/images/common/titledot01.gif">
			<img src="/workbench/base/images/common/titledot01.gif" width="11" height="4">
		</td>
	</tr>
	<tr>
		<td colspan="2">
			<table width="100%" border="0" cellspacing="0" cellpadding="0">
				<tr>
					<td width="14" background="/workbench/base/images/common/titledot04.gif"><img src="/workbench/base/images/common/titledot05.gif" width="14"	height="26"></td>
					<td align="right" background="/workbench/base/images/common/titledot04.gif"><c:out value="${limitInfo}"/></td>
					<td align="right" background="/workbench/base/images/common/titledot04.gif">
					<%@ include	file="/base/std/pager_bar.inc"%>
					</td>
					<td width="16" align="right" background="/workbench/base/images/common/titledot04.gif"><img	src="/workbench/base/images/common/titledot03.gif" width="16" height="26"></td>
				</tr>
			</table>
		</td>
		<td width="11"><img src="/workbench/base/images/common/titledot02.gif" width="11" height="26"></td>
	</tr>
</table>
<div style="text-align:right;margin:10px;">
	<input type="button" onclick="exportRecords()" class="button" value='<fmt:message key="chargeoff.exportRecords"/>'/>
	<input type="button" class="button10" onclick="exportList()" value="<fmt:message key="chargeoff.exportAllPreCase"/>""/>&nbsp;
	<input type="button" onclick="exportDoc()" class="button" value="<fmt:message key="chargeoff.exportDoc"/>"/>&nbsp;
	<input type="button" onclick="startChargeOff()" class="button" value='<fmt:message key="chargeoff.startChargeOff"/>'/>
</div>
</body>
</html>