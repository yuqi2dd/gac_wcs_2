<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 %>
<%@page contentType="text/html;charset=GBK" %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<%@ include file="/base/Validate.jsp"%>
<script src="<%=basePath%>base/js/cal.js" ></script>
<script language="JavaScript" src="<%=basePath%>base/js/checkId.js"></script>
<script type="text/javascript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>
<script type="text/javascript">
//<fmt:message key="OD30Count"/>
 var TABLE_NAME = "<fmt:message key="CMSCustomerInfo"/>";

 
 function add(type){
  parent.dialogParentOpener = parent.dialogOpener;
 var params = "&contractId=<c:out value='${contractId}'/>&taskId=<c:out value='${taskId}'/>&caseId=<c:out value='${caseId}'/>";
	 if(type=='phone'){
		 parent.showDialog(window,800,450,"<fmt:message key="AddPhone"/>","base/customerInfo/customerInfoAdd.jsp?objectName=CustomerInfo&objectEvent=CustomerInfoAdd"+params);
	 }
	 if(type=='address'){
		 parent.showDialog(window,800,450,"<fmt:message key="AddAddress"/>","base/customerInfo/customerInfoAddressAdd.jsp?objectName=CustomerInfo&objectEvent=CustomerInfoAddressAdd"+params);
	 }
	  if(type=='email'){
		 parent.showDialog(window,800,450,"<fmt:message key="AddEmail"/>","base/customerInfo/customerInfoEmailAdd.jsp?objectName=CustomerInfo&objectEvent=CustomerInfoEmailAdd"+params);
	 }
	  if(type=='SMSdefault'){
		 parent.showDialog(window,800,450,"<fmt:message key="DefaultSMSSet"/>","base/customerInfo/SMSDefault.jsp?objectName=CustomerInfo&objectEvent=SMSDefaultSet"+params);
	 }
	  if(type=='addrdefault'){
		 parent.showDialog(window,800,450,"<fmt:message key="DefaultAddressSet"/>","base/customerInfo/addressDefault.jsp?objectName=CustomerInfo&objectEvent=AddrDefaultSet"+params);
	 }
 }
 function editCMSInfo(type,id,typeCde){
 	  parent.dialogParentOpener = parent.dialogOpener;
 	 var params = "&contractId=<c:out value='${contractId}'/>&taskId=<c:out value='${taskId}'/>&caseId=<c:out value='${caseId}'/>";
 	if(type=='wcsPhone'){
 		params=params+"&id="+id+"&phoneTypeCde="+typeCde;
 		parent.showDialog(window,800,450,"<fmt:message key="AddPhone"/>","base/customerInfo/customerInfoWCSPhoneEdit.jsp?objectName=CustomerInfo&objectEvent=CustomerInfoWCSPhoneEdit"+params);
 	}
 	if(type=='wcsAddress'){
 		params=params+"&id="+id+"&addressTypeCde="+typeCde;
 		parent.showDialog(window,800,450,"<fmt:message key="AddAddress"/>","base/customerInfo/customerInfoWCSAddressEdit.jsp?objectName=CustomerInfo&objectEvent=CustomerInfoWCSPAddressEdit"+params);
 	}
 	if(type=='wcsEmail'){
 		params=params+"&id="+id+"&emailTypeCde="+typeCde;
 		parent.showDialog(window,800,450,"<fmt:message key="AddEmail"/>","base/customerInfo/customerInfoWCSEmailEdit.jsp?objectName=CustomerInfo&objectEvent=CustomerInfoWCSEmailEdit"+params);
 	}
 }
 function setCMSInfoValidate(type,seq,bpId,contractId,bpRoleCde,typeCde){
 	parent.dialogParentOpener = parent.dialogOpener;
	if(type=='phone'){
	 var params ="&phoneSeq="+seq+"&bpId="+bpId+"&contractId="+contractId+"&bpRoleCde="+bpRoleCde+"&phoneTypeCde="+typeCde+"&taskId=<c:out value='${taskId}'/>&caseId=<c:out value='${caseId}'/>"
 	 parent.showDialog(window,800,450,"<fmt:message key="EditCMSPhone"/>","base/customerInfo/customerInfoCMSEdit.jsp?objectName=CustomerInfo&objectEvent=CustomerInfoCMSEdit"+params);
 	}else if(type=='address'){
 	var params ="&addressSeq="+seq+"&bpId="+bpId+"&contractId="+contractId+"&bpRoleCde="+bpRoleCde+"&addressTypeCde="+typeCde+"&taskId=<c:out value='${taskId}'/>&caseId=<c:out value='${caseId}'/>"
 	 parent.showDialog(window,800,450,"<fmt:message key="EditCMSAddress"/>","base/customerInfo/customerInfoCMSAddressEdit.jsp?objectName=CustomerInfo&objectEvent=CustomerInfoCMSAddressEdit"+params);
	 }else if(type=='email'){
 	var params ="&emailSeq="+seq+"&bpId="+bpId+"&contractId="+contractId+"&bpRoleCde="+bpRoleCde+"&taskId=<c:out value='${taskId}'/>&caseId=<c:out value='${caseId}'/>"
 	 parent.showDialog(window,800,450,"<fmt:message key="EditCMSEmail"/>","base/customerInfo/customerInfoCMSAEmailEdit.jsp?objectName=CustomerInfo&objectEvent=CustomerInfoCMSEmailEdit"+params);
 	}
 }
 
 function synToCMS(type,id,typeCde){
 var params = "&contractId=<c:out value='${contractId}'/>&taskId=<c:out value='${taskId}'/>&caseId=<c:out value='${caseId}'/>";
 parent.dialogParentOpener = parent.dialogOpener;
 	if(type=='wcsPhone'){
		params=params+"&id="+id+"&phoneTypeCde="+typeCde;
 		parent.showDialog(window,800,450,"<fmt:message key="CMSCustomerInfo"/>","base/customerInfo/customerInfoAlter.jsp?objectName=CustomerInfo&objectEvent=CustomerInfoPhoneSyn"+params);
 	}
 	if(type=='wcsAddress'){
		params=params+"&id="+id+"&addressTypeCde="+typeCde;
 		parent.showDialog(window,800,450,"<fmt:message key="CMSCustomerInfo"/>","base/customerInfo/customerInfoAlter.jsp?objectName=CustomerInfo&objectEvent=CustomerInfoAddressSyn"+params);
 	}
 	if(type=='wcsEmail'){
		params=params+"&id="+id+"&emailTypeCde="+typeCde;
 		parent.showDialog(window,800,450,"<fmt:message key="CMSCustomerInfo"/>","base/customerInfo/customerInfoAlter.jsp?objectName=CustomerInfo&objectEvent=CustomerInfoEmailSyn"+params);
 	}
 }
 function delWCSInfo(type,id,typeCde){
 var params = "&contractId=<c:out value='${contractId}'/>&taskId=<c:out value='${taskId}'/>&caseId=<c:out value='${caseId}'/>";
 parent.dialogParentOpener = parent.dialogOpener;
 	if(type=='wcsPhone'){
 		params=params+"&id="+id+"&phoneTypeCde="+typeCde;
 		parent.showDialog(window,800,450,"<fmt:message key="CMSCustomerInfo"/>","base/customerInfo/customerInfoAlter.jsp?objectName=CustomerInfo&objectEvent=CustomerInfoPhoneDel"+params);
 	}
 	if(type=='wcsAddress'){
 		params=params+"&id="+id+"&addressTypeCde="+typeCde;
 		parent.showDialog(window,800,450,"<fmt:message key="CMSCustomerInfo"/>","base/customerInfo/customerInfoAlter.jsp?objectName=CustomerInfo&objectEvent=CustomerInfoAddressDel"+params);
 	}
 	if(type=='wcsEmail'){
 		params=params+"&id="+id+"&emailTypeCde="+typeCde;
 		parent.showDialog(window,800,450,"<fmt:message key="CMSCustomerInfo"/>","base/customerInfo/customerInfoAlter.jsp?objectName=CustomerInfo&objectEvent=CustomerInfoEmailDel"+params);
 	}
 }
 
	function getReturnData(rDiag){
		form1.submit();
		rDiag.type="SUBMIT"; 

	}
	
	function handleReturnData(rtv){
	if(rtv=="Refresh"){
		window.location.href = window.location.href;
		}
	}
	
</script>

<!--CMS客户联系信息-->
<div class="portlet colors">
<!-- BEGIN Category Title-->
<div class="portlet-title">
 <div class="caption"><i class="fa-home"></i><span id="TABLE1"><fmt:message key="contactPhoneInfo"/></span></div>
</div>
</div>
<table class="dataTable table-striped table-hover">
	<thead class="flip-content">
		<tr>
	    	<th><fmt:message key="Role"/></th>
			<th><fmt:message key="name"/></th>
			<th><fmt:message key="phoneType"/></th>
			<th><fmt:message key="ContactPhone"/></th>
			<th><fmt:message key="msgSource"/></th>
			<th><fmt:message key="isValid"/></th>
			<th><fmt:message key="Operation"/></th>
		</tr>
	</thead>
	<tbody>
	<c:forEach var="phone" items="${phoneList}" varStatus="rowLine">
		<tr>
			<td><c:out value="${phone.bpRole}"/></td>
			<td><c:out value="${phone.bpName}"/></td>
			<td><c:out value="${phone.phoneType}"/></td>
			<td><c:out value ="${phone.phoneNo}"/></td>
			<td><c:out value="${phone.msgSource}"/></td>
			<td><c:out value="${phone.validateInfo}"/></td>
			<td><a href="javascript:setCMSInfoValidate('phone','<c:out value="${phone.phoneSeq}" />','<c:out value="${phone.bpId}" />',
			'<c:out value="${phone.contractId}" />','<c:out value="${phone.bpRoleCde}"/>',
			'<c:out value="${phone.phoneTypeCde}" />')" class="tit"><fmt:message key="Edit"/></a></td>
		</tr>
		</c:forEach>
</tbody>
</table>

<div class="portlet colors">
<!-- BEGIN Category Title-->
<div class="portlet-title">
 <div class="caption"><i class="fa-home"></i><span id="TABLE2"><fmt:message key="contactAddressInfo"/></span></div>
</div>
</div>
<table class="dataTable table-striped table-hover">
<thead class="flip-content">
	<tr>
		<th><fmt:message key="Role"/></th>
		<th><fmt:message key="name"/></th>
		<th><fmt:message key="addressType"/></th>
		<th><fmt:message key="ContractAddress"/></th>
		<th><fmt:message key="msgSource"/></th>
		<th><fmt:message key="isValid"/></th>
		<th><fmt:message key="Operation"/></th>
	</tr>
</thead>
<tbody>
	<c:forEach var="address" items="${addressList}" varStatus="rowLine">
		<tr>
		<td><c:out value="${address.bpRole}"/></td>
		<td><c:out value="${address.bpName}"/></td>
		<td><c:out value="${address.addressType}"/></td>
		<td><c:out value ="${address.addressDetail}"/></td>
		<td><c:out value="${address.msgSource}"/></td>
		<td><c:out value="${address.validateInfo}"/></td>
		<td><a href="javascript:setCMSInfoValidate('address','<c:out value="${address.addressSeq}" />','<c:out value="${address.bpId}" />',
			'<c:out value="${address.contractId}" />','<c:out value="${address.bpRoleCde}"/>',
			'<c:out value="${address.addressTypeCde}" />')" class="tit"><fmt:message key="Edit"/></a></td>
		</tr>
	</c:forEach>
</tbody>
</table>

<div class="portlet colors">
<!-- BEGIN Category Title-->
<div class="portlet-title">
 <div class="caption"><i class="fa-home"></i><span id="TABLE3"><fmt:message key="EmailInfo"/></span></div>
</div>
</div>
<table class="dataTable table-striped table-hover">
<thead class="flip-content">
	<tr>
		<th><fmt:message key="Role"/></th>
		<th><fmt:message key="name"/></th>
		<th><fmt:message key="EmailAddress"/></th>
		<th><fmt:message key="msgSource"/></th>
		<th><fmt:message key="isValid"/></th>
		<th><fmt:message key="Operation"/></th>
	</tr>
</thead>
<tbody>
	<c:forEach var="email" items="${emailList}" varStatus="rowLine">
		<tr>
			<td><c:out value="${email.bpRole}"/></td>
			<td><c:out value="${email.bpName}"/></td>
			<td><c:out value ="${email.emailAddress}"/></td>
			<td><c:out value="${email.msgSource}"/></td>
			<td><c:out value="${email.validateInfo}"/></td>
			<td><a href="javascript:setCMSInfoValidate('email','<c:out value="${email.emailSeq}" />','<c:out value="${email.bpId}" />',
			'<c:out value="${email.contractId}" />','<c:out value="${email.bpRoleCde}"/>','')" class="tit"><fmt:message key="Edit"/></td>
		</tr>
	</c:forEach>
</tbody>
</table>
<div style="width:100%;height:35px;">
</div>
<!--WCS客户联系信息-->
<div class="portlet colors">
<!-- BEGIN Category Title-->
<div class="portlet-title">
 <div class="caption"><i class="fa-home"></i><span id="TABLE4"><fmt:message key="WCSCustomerInfo"/></span></div>
</div>
</div>

<div class="portlet colors">
<!-- BEGIN Category Title-->
<div class="portlet-title">
 <div class="caption"><i class="fa-home"></i><span id="TABLE5"><fmt:message key="contactPhoneInfo"/></span></div>
</div>
</div>
<table class="dataTable table-striped table-hover">
<thead class="flip-content">
	<tr>
		<th><fmt:message key="Role"/></th>
		<th><fmt:message key="name"/></th>
		<th><fmt:message key="phoneType"/></th>
		<th><fmt:message key="ContactPhone"/></th>
		<th><fmt:message key="msgSource"/></th>
		<th><fmt:message key="isValid"/></th>
		<th><fmt:message key="synToCMS"/></th>
		<th><fmt:message key="Operation"/></th>
	</tr>
</thead>
<tbody>
<c:forEach var="wcsPhone" items="${wcsPhoneList}" varStatus="rowLine">
	<tr>
		<td><c:out value="${wcsPhone.bpRole}"/></td>
		<td><c:out value="${wcsPhone.bpName}"/></td>
		<td><c:out value="${wcsPhone.phoneType}"/></td>
		<td><c:out value ="${wcsPhone.phoneNo}"/></td>
		<td><c:out value="${wcsPhone.msgSource}"/></td>
		<td><c:out value="${wcsPhone.validateInfo}"/></td>
		<td>
		<c:if test="${wcsPhone.bpRoleCde!='00000'}" >
		<c:if test="${wcsPhone.status=='0'}" ><fmt:message key="noSyn"/></c:if>
		<c:if test="${wcsPhone.status=='1'}" ><fmt:message key="SynFalse"/></c:if>
		<c:if test="${wcsPhone.status=='2'}" ><fmt:message key="hasSyn"/></c:if>
		</c:if>
		</td>
		<td>
		<c:if test="${wcsPhone.status!='2'}" >
		<a href="javascript:editCMSInfo('wcsPhone','<c:out value="${wcsPhone.id}" />','<c:out value="${wcsPhone.phoneTypeCde}" />')" class="tit"><fmt:message key="Edit"/></a>
		<a href="javascript:delWCSInfo('wcsPhone','<c:out value="${wcsPhone.id}" />','<c:out value="${wcsPhone.phoneTypeCde}" />')" class="tit"><fmt:message key="delete"/></a>
		<%--<c:if test="${wcsPhone.bpRoleCde!='00000'}" >
		<a href="javascript:synToCMS('wcsPhone','<c:out value="${wcsPhone.id}" />','<c:out value="${wcsPhone.phoneTypeCde}" />')" class="tit"><fmt:message key="synToCMS"/></a>
		</c:if>--%>
		</c:if>
		</td>
	</tr>
</c:forEach>
</tbody>
</table>
<div style="width:100%;height:35px;text-align:right">
	<div style="width:30;padding-right:7%;"><input type="button" width="100" value="<fmt:message key="Add"/>" class="button" onclick="add('phone');"/></div>
</div>

<div class="portlet colors">
<!-- BEGIN Category Title-->
<div class="portlet-title">
 <div class="caption"><i class="fa-home"></i><span id="TABLE5"><fmt:message key="contactAddressInfo"/></span></div>
</div>
</div>
<table class="dataTable table-striped table-hover">
<thead class="flip-content">
	<tr>
		<th><fmt:message key="Role"/></th>
		<th><fmt:message key="name"/></th>
		<th><fmt:message key="addressType"/></th>
		<th><fmt:message key="ContractAddress"/></th>
		<th><fmt:message key="msgSource"/></th>
		<th><fmt:message key="isValid"/></th>
		<th><fmt:message key="synToCMS"/></th>
		<th><fmt:message key="Operation"/></th>
	</tr>
</thead>
<tbody>
<c:forEach var="wcsAddress" items="${wcsAddressList}" varStatus="rowLine">
	<tr>
		<td><c:out value="${wcsAddress.bpRole}"/></td>
		<td><c:out value="${wcsAddress.bpName}"/></td>
		<td><c:out value="${wcsAddress.addressType}"/></td>
		<td><c:out value ="${wcsAddress.addressDetail}"/></td>
		<td><c:out value="${wcsAddress.msgSource}"/></td>
		<td><c:out value="${wcsAddress.validateInfo}"/></td>
		<td>
		<c:if test="${wcsAddress.bpRoleCde!='00000'}" >
		<c:if test="${wcsAddress.status=='0'}" ><fmt:message key="noSyn"/></c:if>
		<c:if test="${wcsAddress.status=='1'}" ><fmt:message key="SynFalse"/></c:if>
		<c:if test="${wcsAddress.status=='2'}" ><fmt:message key="hasSyn"/></c:if>
		</c:if>
		</td>
		<td>
		<c:if test="${wcsAddress.status!='2'}" >
		<a href="javascript:editCMSInfo('wcsAddress','<c:out value="${wcsAddress.id}" />','<c:out value="${wcsAddress.addressTypeCde}" />')" class="tit"><fmt:message key="Edit"/></a>
		<a href="javascript:delWCSInfo('wcsAddress','<c:out value="${wcsAddress.id}" />','<c:out value="${wcsAddress.addressTypeCde}" />')" class="tit"><fmt:message key="delete"/></a>
		<%--<c:if test="${wcsAddress.bpRoleCde!='00000'}" >
		<a href="javascript:synToCMS('wcsAddress','<c:out value="${wcsAddress.id}" />','<c:out value="${wcsAddress.addressTypeCde}" />')" class="tit"><fmt:message key="synToCMS"/></a>
		</c:if>--%>
		</c:if>
		</td>
	</tr>
	</c:forEach>
</tbody>
</table>
<div style="width:100%;height:35px;text-align:right">
<div style="width:30;padding-right:7%;"><input type="button" width="100" value="<fmt:message key="Add"/>" class="button" onclick="add('address');"/></div>
</div>

<div class="portlet colors">
<!-- BEGIN Category Title-->
<div class="portlet-title">
 <div class="caption"><i class="fa-home"></i><span id="TABLE8"><fmt:message key="EmailInfo"/></span></div>
</div>
</div>
<table class="dataTable table-striped table-hover">
<thead class="flip-content">
	<tr>
		<th><fmt:message key="Role"/></th>
		<th><fmt:message key="name"/></th>
		<th><fmt:message key="EmailAddress"/></th>
		<th><fmt:message key="msgSource"/></th>
		<th><fmt:message key="isValid"/></th>
		<th><fmt:message key="synToCMS"/></th>
		<th><fmt:message key="Operation"/></th>
	</tr>
</thead>
<tbody>
	<c:forEach var="wcsEmail" items="${wcsEmailList}" varStatus="rowLine">
	<tr>
		<td><c:out value="${wcsEmail.bpRole}"/></td>
		<td><c:out value="${wcsEmail.bpName}"/></td>
		<td><c:out value="${wcsEmail.emailDetail}"/></td>
		<td><c:out value="${wcsEmail.msgSource}"/></td>
		<td><c:out value="${wcsEmail.validateInfo}"/></td>
		<td>
		<c:if test="${wcsEmail.bpRoleCde!='00000'}" >
		<c:if test="${wcsEmail.status=='0'}" ><fmt:message key="noSyn"/></c:if>
		<c:if test="${wcsEmail.status=='1'}" ><fmt:message key="SynFalse"/></c:if>
		<c:if test="${wcsEmail.status=='2'}" ><fmt:message key="hasSyn"/></c:if>
		</c:if>
		</td>
		<td>
		<c:if test="${wcsEmail.status!='2'}" >
		<a href="javascript:editCMSInfo('wcsEmail','<c:out value="${wcsEmail.id}" />','<c:out value="${wcsEmail.emailTypeCde}" />')" class="tit"><fmt:message key="Edit"/></a>
		<a href="javascript:delWCSInfo('wcsEmail','<c:out value="${wcsEmail.id}" />','<c:out value="${wcsEmail.emailTypeCde}" />')" class="tit"><fmt:message key="delete"/></a>
		<%--<c:if test="${wcsEmail.bpRoleCde!='00000'}" >
		<a href="javascript:synToCMS('wcsEmail','<c:out value="${wcsEmail.id}" />','<c:out value="${wcsEmail.emailTypeCde}" />')" class="tit"><fmt:message key="synToCMS"/></a>
		</c:if>--%>
		</c:if>
		</td>
	</tr>
	</c:forEach>
</tbody>
</table>
<div style="width:100%;height:35px;text-align:right">
<div style="width:30;padding-right:7%;"><input type="button" width="100" value="<fmt:message key="Add"/>" class="button" onclick="add('email');"/></div>
</div>

<div class="portlet colors">
<!-- BEGIN Category Title-->
<div class="portlet-title">
 <div class="caption"><i class="fa-home"></i><span id="TABLE6"><fmt:message key="defaultSMS"/></span></div>
</div>
</div>
<table class="dataTable table-striped table-hover">
<thead class="flip-content">
	<tr>
	<th><fmt:message key="Role"/></th>
	<th><fmt:message key="name"/></th>
	<th><fmt:message key="phoneNo"/></th>
	<th><fmt:message key="Operation"/></th>
	</tr>
</thead>
<tbody>
	<tr>
		<td><c:out value="${defaultSMS.bpRole}"/></td>
		<td><c:out value="${defaultSMS.bpName}"/></td>
		<td><c:out value="${defaultSMS.defaultPhoneNo}"/></td>
		<td><input type="button" width="100" value="<fmt:message key="set"/>" class="button" onclick="add('SMSdefault');"/></td>
	</tr>
</tbody>
</table>

<div class="portlet colors">
<!-- BEGIN Category Title-->
<div class="portlet-title">
 <div class="caption"><i class="fa-home"></i><span id="TABLE7"><fmt:message key="defaultAddress"/></span></div>
</div>
</div>
<table class="dataTable table-striped table-hover">
<thead class="flip-content">
	<tr>
	<th><fmt:message key="Role"/></th>
	<th><fmt:message key="name"/></th>
	<th><fmt:message key="Address"/></th>
	<th><fmt:message key="Operation"/></th>
	</tr>
</thead>
<tbody>
	<tr>
		<td><c:out value="${defaultMailingAddress.bpRole}"/></td>
		<td><c:out value="${defaultMailingAddress.bpName}"/></td>
		<td><c:out value="${defaultMailingAddress.defaultAddressDetail}"/></td>
		<td><input type="button" width="100"  value="<fmt:message key="set"/>" class="button" onclick="add('addrdefault');"/></td>
	</tr>
</tbody>
</table>
<form id="form1" name="form1"  action="<%=basePath%>base/customerInfo/customerInfoAlter.jsp?objectName=CustomerInfo&objectEvent=ConfirmClose" method="post">
<input type="hidden"  name="caseId" value="<c:out value="${caseId}"/>"/>
</form>

 <script>
      jQuery(document).ready(function() {    
         var t = "<c:out value="${type}"/>";
         if(t=="saved"){
         	parent.closeDialog();
         	parent.handleParentReturn("Refresh");
         }
      });
    </script> 
    
<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>