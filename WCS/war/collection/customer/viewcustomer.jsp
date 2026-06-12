<%@include file="/base/web_engine.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>
<%@page contentType="text/html;charset=GBK" %>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
	<title>Workbench Collection System Home</title>
	<%@ include file="/basepage/header.jsp" %>
</head>
<!-- END HEAD -->
<!-- BEGIN BODY -->
<body>
  
  <div class="page-content">
  <!-- BEGIN portlet -->
  <div class="portlet colors">
	<div class="portlet-row">
	
<%@page contentType="text/html;charset=GBK" %>
<style>
	.dataTable {margin-bottom:5px;}
</style>

<table class="dataTable table-striped table-hover table-border">
	<thead>
	<tr>
		<th colspan="8"><fmt:message key="BPInformation"/></th>
	</tr>
	</thead>
	<tr align="center">
		<td width="10%"><fmt:message key="GacBpRole.id.roleCde"/></td>
		<td width="10%"><fmt:message key="GacContractBp.bpMain.businessPartnerNme"/></td>
		<td width="10%"><fmt:message key="FiveLevel"/></td>
		<td width="30%"><fmt:message key="occupation"/></td>
		<td width="5%"><fmt:message key="Gender"/></td>
		<td width="10%"><fmt:message key="IDType"/></td>
		<td width="15%"><fmt:message key="IDNo."/></td>
		<td width="10%"><fmt:message key="BrithDay"/></td>
	</tr>
	<c:forEach var="customerList" items="${customerList}">
	<tr align="center">
		<td><c:out value="${customerList.ROLE_DSC}"/></td>
		<td><c:out value="${customerList.BUSINESS_PARTNER_NME}"/></td>
		<td><c:out value="${customerList.LOAN_CLASSIFICATION_DSC}"/></td>
		<td><c:out value="${customerList.OCCUPATION_DSC}"/></td>
		<td>
			<c:choose>
				<c:when test="${customerList.gender_sts =='M'}">ÄÐ</c:when>
				<c:otherwise>Å®</c:otherwise>
			</c:choose>
		</td>
		<td><c:out value="${customerList.ID_CARD_TYPE}"/></td>
		<td><c:out value="${customerList.BUSINESS_PARTNER_NBR}"/></td>
		<td><fmt:formatDate value="${customerList.DOB_DTE}" pattern="yyyy-MM-dd" /></td>
	</tr>
	</c:forEach>
</table>

<table class="dataTable table-striped table-hover table-border">
	<thead>
	<tr>
		<th colspan="8"><fmt:message key="contactPhoneInfo"/></th>
	</tr>
	</thead>
	<tr align="center">
		<td width="15%"><fmt:message key="GacBpRole.id.roleCde"/></td>
		<td width="25%"><fmt:message key="GacContractBp.bpMain.businessPartnerNme"/></td>
		<td width="25%"><fmt:message key="phoneType"/></td>
		<td width="15%"><fmt:message key="areaNo"/></td>
		<td width="20%"><fmt:message key="BpPhone.phoneNbr"/></td>
	</tr>
	<c:forEach var="phoneList" items="${phoneList}">
	<tr align="center">
		<td><c:out value="${phoneList.ROLE_DSC}"/></td>
		<td><c:out value="${phoneList.BUSINESS_PARTNER_NME}"/></td>
		<td><c:out value="${phoneList.PHONE_TYPE_CDE}"/></td>
		<td><c:out value="${phoneList.AREA_CDE}"/></td>
		<td><c:out value="${phoneList.PHONE_NBR}"/></td>
	</tr>
	</c:forEach>
</table>


<table class="dataTable table-striped table-hover table-border">
	<thead>
	<tr>
		<th colspan="8"><fmt:message key="contactAddressInfo"/></th>
	</tr>
	</thead>
	<tr align="center">
		<td width="10%"><fmt:message key="GacBpRole.id.roleCde"/></td>
		<td width="12%"><fmt:message key="GacContractBp.bpMain.businessPartnerNme"/></td>
		<td width="12%"><fmt:message key="addressType"/></td>
		<td width="40%"><fmt:message key="ContractAddress"/></td>
		<td width="10%"><fmt:message key="Postcode"/></td>
		<td width="8%"><fmt:message key="CaseSum.cityNme"/></td>
		<td width="8%"><fmt:message key="CaseSum.stateNme"/></td>
	</tr>
	<c:forEach var="addressList" items="${addressList}">
	<tr align="center">
		<td><c:out value="${addressList.ROLE_DSC}"/></td>
		<td><c:out value="${addressList.BUSINESS_PARTNER_NME}"/></td>
		<td><c:out value="${addressList.ADDRESS_TYPE_CDE}"/></td>
		<td><c:out value="${addressList.BUILDING_NME}"/></td>
		<td><c:out value="${addressList.postal_cde}"/></td>
		<td><c:out value="${addressList.city_cde}"/></td>
		<td><c:out value="${addressList.state_cde}"/></td>
	</tr>
	</c:forEach>
</table>
<br/>
<br/>
<br/>
<br/>
<br/>
<br/>
<br/>
<br/>
<br/>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp"%>
