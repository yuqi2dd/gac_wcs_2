<%@include file="/base/web_engine.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>

<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
	<title>Workbench Collection System Home</title>
	<%@ include file="/basepage/header.jsp" %>
		<link href="<%=basePath%>ui/scripts/easyui/easyui.css" rel="stylesheet" type="text/css"/>
	<script src="<%=basePath%>ui/scripts/easyui/jquery.easyui.min.js" type="text/javascript"></script>

<script>



function selRecord(){
	var flag = false;
	for(var i=0;i<document.getElementsByName('repayAndBreak').length;i++){
	
		if(document.getElementsByName('repayAndBreak')[i].checked){
			flag = true;
		}
		if(flag){
			var arrStr = document.getElementsByName('repayAndBreak')[i].value.split("--");
			if(arrStr[3]!='Y'){
				if(document.all.arrTypeEn.value==""){
					document.all.arrTypeEn.value = arrStr[0];
				}else{
					document.all.arrTypeEn.value = document.all.arrTypeEn.value+";"+arrStr[0];
				}
				if(document.all.arrId.value==""){
					document.all.arrId.value = arrStr[1];
				}else{
					document.all.arrId.value = document.all.arrId.value+";"+arrStr[1];
				}
				if(document.all.arrHisId.value==""){
					document.all.arrHisId.value = arrStr[2];
				}else{
					document.all.arrHisId.value = document.all.arrHisId.value+";"+arrStr[2];
				}
			}
		}
		
	}
	if(!flag){
		alert("<fmt:message key="plsChangeRecord"/>");
		return;
	}
	
	url="SMErepayAndBreakList.jsp?objectName=SMEWriteOff&objectEvent=Goback";
	document.all.form2.action = url;
	
	if(confirm("<fmt:message key="confirmGoback"/>")){
		document.all.form2.submit();
	}
}
</script>
</head>
<!-- END HEAD -->
<!-- BEGIN BODY -->
<body>
<form action="" id='form2' name='form2'  method="post">
<div class="page-content">
  
			<div class="portlet colors">
		  	<!-- BEGIN Category Title-->
			<div class="portlet-title">
		         <div class="caption"><i class="fa-home"></i><span><fmt:message key="WriteOffBasicInfo"/></span></div>
		    </div>
		    <!-- END Category Title-->
			<div class="portlet-row">
<input type="hidden" name="arrTypeEn" value=""/>
<input type="hidden" name="arrId" value=""/>
<input type="hidden" name="arrHisId" value=""/>	
<input type="hidden" name="caseId" value="<c:out value="${caseId }"/>"/>	                        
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
        <span style="width:5%"><a href="javascript:selRecord()">
						<fmt:message key="goback"/>
					</a>&nbsp;&nbsp;</span>
         </div>
    </div>
    <!-- END Category Title-->
	<div class="portlet-row">
                        
	<table class="dataTable table-striped table-hover table-border">
		<thead>
			<tr>
				<th width=3%></th>
				<th width=10% ><fmt:message key="repayAndBreakAmt"/></th>
				<th width=7%><fmt:message key="repaymentPerson"/></th>
				<th width=20%><fmt:message key="time"/></th>
				<th width=5%><fmt:message key="operator"/></th>
				<th width=10%><fmt:message key="repayAndBreakFlag"/></th>
				<th width=10%><fmt:message key="operateType"/></th>
				
				<th width=5%><fmt:message key="gobackUser"/></th>
				<th width=20%><fmt:message key="gobackTime"/></th>
				<th width=10%><fmt:message key="gobackStatus"/></th>
			</tr>
		</thead>
		<tbody>
		
	<c:forEach var="repayList" items="${repayList}" varStatus="vt">
		<tr <c:if test="${repayList.status=='Y' }">style="background-color:red;"</c:if>>
			<td><input name="repayAndBreak" type="radio" 
			value="<c:out value="${repayList.typeEN}"/>--<c:out value="${repayList.id}"/>--<c:out value="${repayList.hisId}"/>--<c:out value="${repayList.status}"/>" 
			id="<c:out value="${repayList.rownum}"/>" <c:if test="${repayList.status=='Y' }">disabled</c:if>
			/></td>
			<td><c:out value="${repayList.amt}"/></td>
			<td><c:out value="${repayList.nme}"/></td>
			<td><c:out value="${repayList.tme}"/></td>
			<td><c:out value="${repayList.user_id}"/></td>
			<td><c:set var="entryFlag" value="${repayList.flag}" />
			    <c:if test="${entryFlag == 'N'||entryFlag=='0'}">
					<fmt:message key="NoCheck"/>
				</c:if>
				<c:if test="${entryFlag == 'P'}">
					<fmt:message key="HasCheck"/>
				</c:if>
				<c:if test="${entryFlag == 'Y'}">
					<fmt:message key="HasEntry"/>
				</c:if>
				<c:if test="${entryFlag == '1'}">
					<fmt:message key="HasWaiveoff"/>
				</c:if>
			</td>
			<td>
				<c:out value="${repayList.type}"/>
			</td>
			<td>
				<c:out value="${repayList.goback_User}"/>
			</td>
			<td>
				<c:out value="${repayList.goback_Time}"/>
			</td>
			<td>
			<c:if test="${repayList.status=='Y' }"><fmt:message key="gobackStatusYes"/></c:if>
			<c:if test="${repayList.status!='Y' }"><fmt:message key="gobackStatusNo"/></c:if>
			</td>
			
		</tr> 
	</c:forEach>


	</tbody>
	</table>
	<button type="button" onclick="window.location.href='SMEaccountexportlistForgoback.jsp?objectName=SMEWriteOff&objectEvent=PreExportAccountForgoback'" class="btn default"><fmt:message key="Back"/></button>
	</div>
   </div>

			
		    
		   

</div>
<div style="height:160px;"></div>
</form>
</body>
<!-- END BODY -->
</html>