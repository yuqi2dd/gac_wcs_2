<%@page contentType="text/html;charset=GBK" %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script language="JavaScript" src="<%=basePath%>ui/scripts/validation/validateInput.js"></script>
<script>
 	var TABLE_NAME = "SME-<fmt:message key="AfterCMSwfProcess" />";
</script>
<script>
jQuery(function(){
		$("#actionAccount").click(function() {
			var chk = document.getElementsByName("caseIdList"); 
			var chkStatus=false;
			for(var i=0;i<chk.length;i++){
	    		if(chk[i].checked ==true){
	    			chkStatus=true;
	    		}
	    	}
			if(chkStatus==true){
				var url = "<%=basePath%>base/blank.jsp?objectName=SMEWriteOff&objectEvent=ExportAccount";
				form2.action = url;
				form2.submit();
			}
			else{
				openWin("导出核销台帐","base/writeoff/SMEAccountexport.jsp?objectName=SMEWriteOff&objectEvent=PreSelectAccount");
			}
		});
})		

function openWin(name,url){
	parent.showDialog(window,600,300,name,url);
}

function exportExcel(){
	var url = "<%=basePath%>base/blank.jsp?objectName=SMEWriteOff&objectEvent=ExportRecords&caseId=";
	var caseid = document.getElementsByName("caseid");
	var caseId = "";
	var isCheck = "false";
	for(var i=0;i<caseid.length;i++){
		if(caseid[i].checked){
			caseId = caseid[i].value;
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
		//document.form1.target="_blank";
	//	document.form1.action=url+caseId;
		//form1.submit();
	}
}

function checkAll(obj,target){
	var val = obj.checked;
	var selIndex = document.getElementsByName(target);
    var sel = false;
    for(var i=0;i<selIndex.length;i++){
    	selIndex[i].checked = val;
    }
}

function handleReturnData(rtv){

	if(rtv=="Refresh"){
		window.location.href = window.location.href;
	}
}

function goPage(caseId,contractNo){
	var url = "<%=basePath%>base/collectionCaseQuery/caseview.jsp?objectName=SMECase&objectEvent=CaseView";
    window.location = url + "&caseId="+caseId +"&contractNo="+contractNo;
}
</script>

<form name="form1" action="SMEaccountexportlist.jsp?objectName=SMEWriteOff&objectEvent=PreExportAccount" method="post">
<table class="dataTable table-striped table-hover">
	<tr>
		<td><fmt:message key="CaseSum.contractNo"/></td><td><input type="text" name="contractNo" id="contractNo" value="<c:out value="${param.contractNo}"/>" maxlength="10" onblur="validInput_CharAndNum(this)"/></td>
		<td><fmt:message key="customName"/></td><td><input type="text" name="customName" id="customName" value="<c:out value="${param.customName}"/>" maxlength="20" onblur="validInput_GbkAndChar(this)"/></td>
		<td >&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;
		&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;<input type="submit" value="<fmt:message key="Search"/>"></td>
	</tr>
</table>
</form>
<form id='form2' name='form2' action="SMEaccountexportlist.jsp?objectName=SMEWriteOff&objectEvent=PreExportAccount" method="post">
<table class="dataTable table-striped table-hover">
	<thead>
		<tr>
		<th style="width:30px;"><input type="checkbox" class="noBorder" value="1" onclick="checkAll(this,'caseIdList');" /></th>
		<th><fmt:message key="Operation"/></th>
		<c:set var="_fields" value="${thisObj.dsMeta.visibleListableFields}" />
	    <c:forEach var="_hdr" items="${_fields}">
	    	<c:if test="${_hdr.name!='caseId' && _hdr.name!='writeOffFlag' && _hdr.name != 'loanClassificationDsc' && _hdr.name != 'residuePrincipalAmt' && _hdr.name != 'cmsPackagePrincipal' && _hdr.name != 'cmsPackageInterest' && _hdr.name != 'cmsPackageCharge' && _hdr.name != 'packagePrincipal' && _hdr.name != 'packageInterest' && _hdr.name !='packageCharge' && _hdr.name !='wcsInterest' && _hdr.name !='wcsCharge'&& _hdr.name !='rejectReason'}">
	    		<th><c:out value="${_hdr.showName}" /></th>
	    	</c:if>
		</c:forEach>
		</tr>
	</thead>
	<tbody>
	<c:forEach var="_row" items="${thisObj.pager.pageData}" varStatus="vt">
		<tr>
			<td><input type="checkbox" id="checkcaseId" name="caseIdList" value="<c:out value="${_row['caseId']}"/>"></td>
			<td>
			<a href='<%=basePath%>base/writeoff/viewWriteoffInfo.jsp?objectName=SMEWriteOff&objectEvent=QueryDetail&caseId=<c:out value="${_row['caseId']}"/>'><fmt:message key="View" /></a> |
			<a href="javascript:void(0)" onclick="parent.showDialog(window,400,200,'<fmt:message key="Edit" />','<%=basePath%>base/writeoff/SMEupdateStatus.jsp?objectName=SMEWriteOff&objectEvent=PreUpdateStatus&writeoffId=<c:out value="${_row['writeoffId']}"/>')"><fmt:message key="Edit"/></a> |
			<a href="SMErepayEntryList.jsp?objectName=SMECase&objectEvent=ViewWriteoffinfo&caseId=<c:out value="${_row['caseId']}"/>&contractNo=<c:out value="${_row['contractNo']}"/>&isCaseView=1" ><fmt:message key="Repayment" /></a>
			</td>
		<c:forEach var="_hdr" items="${_fields}">
			<c:if test="${_hdr.name != 'CMSREMARK' && _hdr.name!='writeOffFlag' && _hdr.name!='status' && _hdr.name!='caseId' && _hdr.name!='contractNo' && _hdr.name != 'loanClassificationDsc' && _hdr.name != 'residuePrincipalAmt' && _hdr.name != 'cmsPackagePrincipal' && _hdr.name != 'cmsPackageInterest' && _hdr.name != 'cmsPackageCharge' && _hdr.name != 'packagePrincipal' && _hdr.name != 'packageInterest' && _hdr.name !='packageCharge' && _hdr.name !='wcsInterest' && _hdr.name !='wcsCharge' && _hdr.name !='collectionStatus'}">
				<td NOWRAP="true">
					<c:out value="${_row[_hdr.name]}" />
				</td>
			</c:if>
			<c:if test="${_hdr.name=='contractNo'}">
			    <td NOWRAP="true">
			    	<a href="javascript:goPage('<c:out value="${_row['caseId']}" />','<c:out value="${_row[_hdr.name]}" />')">
					<c:out value="${_row[_hdr.name]}"/>
					</a>
				</td>
			</c:if>
			<c:if test="${_hdr.name=='status'}">
			    <td NOWRAP="true">
			    	<c:choose>
				    	<c:when test="${_row[_hdr.name]==1}"><fmt:message key="writeoff.status1" /></c:when>
				    	<c:when test="${_row[_hdr.name]==2}"><fmt:message key="writeoff.status2" /></c:when>
				    	<c:when test="${_row[_hdr.name]==3}"><fmt:message key="writeoff.status3" /></c:when>
				    	<c:when test="${_row[_hdr.name]==4}"><fmt:message key="writeoff.status4" /></c:when>
				    </c:choose>
				</td>
			</c:if>
			<c:if test="${_hdr.name == 'CMSREMARK'}">
				<td NOWRAP="true">
					<c:if test="${not empty _row[_hdr.name] }">
						<script>
							var cmsRemark =  "<c:out value="${_row[_hdr.name]}" />" ;
							document.write("<div title=\""+ cmsRemark +"\">"+ cmsRemark.substring(0,15)+"..." +"</div>");
						</script>
					</c:if>
				</td>
			</c:if>
			<c:if test="${_hdr.name=='collectionStatus'}">
			    <td NOWRAP="true">
			    	<fmt:message key="collectionStatus_${_row[_hdr.name]}"/>
				</td>
			</c:if>
		</c:forEach>
		</tr>
	</c:forEach>
</tbody>
</table>
	    
<%@ include file="/basepage/module/datalist_footer.jsp" %>

<button id="actionAccount" type="button" class="btn default"><fmt:message key="exportWriteoffAccount"/></button>
</form>
<script>
	      jQuery(document).ready(function() {    
	         var t = "<c:out value="${type}"/>";
	         if(t=="save"){
	         	parent.closeDialog();
	         }
	      });
</script>
