<%@include file="/base/web_engine.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>

<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
	<title>Workbench Collection System Home</title>
	<%@ include file="/basepage/header.jsp" %>
		<link href="<%=basePath%>ui/scripts/easyui/easyui.css" rel="stylesheet" type="text/css"/>
	<script src="<%=basePath%>ui/scripts/easyui/jquery.easyui.min.js" type="text/javascript"></script>

<script language="JavaScript">
function goPage(caseId,contractNo)
{

 parent.parent.showDialog(window,600,310,"<fmt:message key="EntryAwriteoff"/>","<%=basePath%>base/writeoff/SMErepayAddAwf.jsp?objectName=SMERepayEntryWriteOff&objectEvent=PreAdd&caseId="+caseId+"&contractNo="+contractNo);
}

function del(){
if (!confirm("<fmt:message key="isDelete"/>")) {
            window.event.returnValue = false;
    }  
}
</script>
</head>
<!-- END HEAD -->
<!-- BEGIN BODY -->
<body>
<div class="page-content">
  
			<div class="portlet colors">
		  	<!-- BEGIN Category Title-->
			<div class="portlet-title">
		         <div class="caption"><i class="fa-home"></i><span><fmt:message key="WriteOffBasicInfo"/></span></div>
		    </div>
		    <!-- END Category Title-->
			<div class="portlet-row">
		                        
<table class="dataTable table-striped table-hover table-border">
<tbody>
		<tr>
		    <td width=10%><fmt:message key="CaseSum.contractNo"/></td>
		    <td width=10%><c:out value="${writeoffs.contractno}"/></td>
			<td width=10%><fmt:message key="customerName"/></td>
			<td width=10%><c:out value="${writeoffs.customername}"/></td>
		    <td width=10%><fmt:message key="WriteOffFlag"/></td>
			<td width=10%><c:out value="${writeoffs.writeOffFlag}"/></td>
			<td width=12%><fmt:message key="ncaWriteoffFlag"/></td>
			<td width=8%><c:out value="${writeoffs.ncaWriteoffFlag}"/></td>
			<td width=8%><fmt:message key="ToWriteoffTime"/></td>
		    <td width=12%><div style="width:85px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;" title="<fmt:formatDate pattern="yyyy-MM-dd HH:mm" value="${writeoffs.applyDate}"/>"><fmt:formatDate pattern="yyyy-MM-dd HH:mm" value="${writeoffs.applyDate}"/></div></td>
		</tr>
		<tr>
			<td><fmt:message key="CMSWriteoffTime"/></td>
		    <td><div style="width:85px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;" title="<c:out value="${writeoffs.cmswriteoffdate}"/>"><c:out value="${writeoffs.cmswriteoffdate}"/></div></td>
		    <td><fmt:message key="cmsPackagePrincipal"/></td>
		    <td><c:out value="${writeoffs.cmsPackagePrincipal}"/></td>
			<td><fmt:message key="cmsPackageInterest"/></td>		
			<td><c:out value="${writeoffs.cmsPackageInterest}"/></td>	
			<td><fmt:message key="cmsPackageCharge"/></td>
			<td><c:out value="${writeoffs.cmsPackageCharge}"/></td>
		    <td><fmt:message key="packagePrincipal"/></td>
			<td><c:out value="${writeoffs.packagePrincipal}"/></td>
		</tr>
		<tr>
			<td><fmt:message key="packageInterest"/></td>
			<td><c:out value="${writeoffs.packageInterest}"/></td>
			<td><fmt:message key="packageCharge"/></td>
		    <td><c:out value="${writeoffs.packageCharge}"/></td>
		    <td><fmt:message key="wcsInterest"/></td>
		    <td><c:out value="${writeoffs.wcsInterest}"/></td>
			<td><fmt:message key="wcsCharge"/></td>		
			<td><c:out value="${writeoffs.wcsCharge}"/></td>	
			<td></td>
			<td></td>
		</tr>
</tbody>
</table>
</div>
</div>
  <!-- BEGIN portlet Customer contact info-->
  <div class="portlet colors">
  	<!-- BEGIN Category Title-->
	<div class="portlet-title">
         <div class="caption"><i class="fa-home"></i>
        <span style="width:95%; display:block; float:left; "><fmt:message key="repaymentRecord"/></span>
        <span style="width:5%"><a href="javascript:goPage('<c:out value="${caseId}" />','<c:out value="${contractNo}" />')">
						<fmt:message key="Add"/>
					</a>&nbsp;&nbsp;</span>
         </div>
    </div>
    <!-- END Category Title-->
	<div class="portlet-row">
                        
	<table class="dataTable table-striped table-hover table-border">
		<thead>
			<tr>
				<th width=15% ><fmt:message key="repaymentAmt"/></th>
				<th width=15%><fmt:message key="repaymentPerson"/></th>
				<th width=15%><fmt:message key="entryTime"/></th>
				<th width=15%><fmt:message key="entryPerson"/></th>
				<th width=10%><fmt:message key="postedFlag"/></th>
				<th width=20%><fmt:message key="memo"/></th>
				<th width=10%><fmt:message key="Operation"/></th>
			</tr>
		</thead>
		<tbody>
		
	<c:forEach var="repayList" items="${repayList}" varStatus="vt">
		<tr <c:if test="${writeoffsHisMap[repayList.entryId]!='N' }">style="background-color:red;"</c:if>>
			<td><c:out value="${repayList.repaymentAmt}"/></td>
			<td><c:out value="${repayList.repaymentPnme}"/></td>
			<td><fmt:formatDate value="${repayList.entryTime}" pattern="yyyy-MM-dd HH:MM:SS"/></td>
			<td><c:out value="${repayList.userId}"/></td>
			<td><c:set var="entryFlag" value="${repayList.entryFlag}" />
			    <c:if test="${entryFlag == 'N'}">
					<fmt:message key="NoCheck"/>
				</c:if>
				<c:if test="${entryFlag == 'P'}">
					<fmt:message key="HasCheck"/>
				</c:if>
				<c:if test="${entryFlag == 'Y'}">
					<fmt:message key="HasEntry"/>
				</c:if>
			</td>
			<td>
				<c:if test="${not empty repayList.remark}">
					<script>
						var cmsRemark =  "<c:out value="${repayList.remark}"/>" ;
						if(cmsRemark.length>15){
							document.write("<div title=\""+ cmsRemark +"\">"+ cmsRemark.substring(0,15)+"..." +"</div>");
						}else{
							document.write("<div title=\""+ cmsRemark +"\">"+ cmsRemark +"</div>");
						}
					</script>
				</c:if>
			</td>
			<td><c:if test="${entryFlag == 'N'}"><a onclick="del();" href="SMErepayEntryList.jsp?objectName=SMECase&objectEvent=DeleteWriteoffinfo&caseId=<c:out value="${repayList.caseId}"/>&contractNo=<c:out value="${contractNo}"/>&entryId=<c:out value="${repayList.entryId}"/>&isCaseView=1"><fmt:message key="delete"/></a></c:if></td>
		</tr> 
	</c:forEach>


	</tbody>
	</table>
	<button type="button" onclick="window.location.href='SMEaccountexportlist.jsp?objectName=SMEWriteOff&objectEvent=PreExportAccount'" class="btn default"><fmt:message key="Back"/></button>
	</div>
   </div>

			
		    
		   

</div>
<div style="height:160px;"></div>
</body>
<!-- END BODY -->
</html>