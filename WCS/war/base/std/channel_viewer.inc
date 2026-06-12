		
<c:set var="tables" value="${layout.tables}" />

<c:forEach items="${tables}" var="table">
<table width="100%" border="0" cellpadding="2" cellspacing="1" class="tableBoder"
	align="center">
	<c:if test="${table.title != null}">
		<c:choose>
			<c:when test="${not table.hideTitle}">
			<tr class="tableTitle1 "><td colspan="<c:out value="${table.totalColspan}"/>">
				<img src="/workbench/base/images/common/titledot.gif" width="9" height="6" hspace="10" align="absmiddle">
				<c:out value="${table.title}"/>
			</td></tr>
			</c:when>
			<c:otherwise>
				<tr></tr>
			</c:otherwise>
		</c:choose>
	</c:if>
	<c:forEach items="${table.rows}" var="row">
	<tr class="tableContent">
	  <c:forEach items="${row.columns}" var="column">
	  <c:set var="field" value="${meta.fieldsMap[column.fieldName]}" />
	  	<c:choose>
			<c:when test="${column.nameCell}">
				<td colspan="<c:out value="${column.colspan}" />">
				<div align="center"><c:out value="${field.showName}"/></div>
				</td>
			</c:when>
			<c:otherwise>
			<td colspan="<c:out value="${column.colspan}" />" class="tableTitlegrey">
				<div align="center" id="<c:out value='${field.name}'/>"><%@include file="field_viewer.inc" %>&nbsp;</div>
			</td>
			</c:otherwise>
			</c:choose>
	  </c:forEach>
	</tr>
	</c:forEach>
	<tr class="tableContent">
	<td><div align="center"><fmt:message key="custmaddr" /></div></td>
<input type="hidden" name="compaddr" value="<c:out value='${customer.custempa1}'/><c:out value='${customer.custempa2}'/><c:out value='${customer.custempa3}'/><c:out value='${customer.custempa4}'/>">
<input type="hidden" name="compzip" value="<c:out value="${customer.custempaz}"/>">
<input type="hidden" name="compcity" value="<c:out value="${customer.custempctc}"/>">
<input type="hidden" name="homeaddr" value="<c:out value='${customer.custaddr1}'/><c:out value='${customer.custaddr2}'/>">
<input type="hidden" name="homezip" value="<c:out value="${customer.custzip}"/>">
<input type="hidden" name="homecity" value="<c:out value="${customer.custcity}"/>">
<!-- 
<input type="hidden" name="resideaddr" value="<c:out value="${resideaddr}"/>"> 
<input type="hidden" name="residezip" value="">
<input type="hidden" name="residecity" value="">
-->
<input type="hidden" name="billaddr" value="<c:out value='${customer.custmaddr1}'/><c:out value='${customer.custmaddr2}'/>">
<input type="hidden" name="billzip" value="<c:out value="${customer.custmzip}"/>">
<input type="hidden" name="billcity" value="<c:out value="${customer.custmcity}"/>">
	<td colspan="3">
	<input type="radio" name="addrType" value="2" checked> <fmt:message key="custempa" />&nbsp;&nbsp;&nbsp;&nbsp;<fmt:message key="city" />:<c:out value="${customer.custempctc}"/>&nbsp;&nbsp;&nbsp;&nbsp;<fmt:message key="post" />:<c:out value="${customer.custempaz}" /><br>
	<input type="radio" name="addrType" value="1" > <fmt:message key="custaddr" />&nbsp;&nbsp;&nbsp;&nbsp;<fmt:message key="city" />:<c:out value="${customer.custcity}"/>&nbsp;&nbsp;&nbsp;&nbsp;<fmt:message key="post" />:<c:out value="${customer.custzip}" /><br>
	<input type="radio" name="addrType" value="3" > <fmt:message key="billaddr" />&nbsp;&nbsp;&nbsp;&nbsp;<fmt:message key="city" />:<c:out value="${customer.custmcity}"/>&nbsp;&nbsp;&nbsp;&nbsp;<fmt:message key="post" />:<c:out value="${customer.custmzip}" /><br>
	<input type="radio" name="addrType" value="4" > <fmt:message key="resideaddr" />&nbsp;&nbsp;&nbsp;&nbsp;<fmt:message key="city" />:<input type="text" name="residezip" size="10" maxlength="10">&nbsp;&nbsp;&nbsp;&nbsp;<fmt:message key="post" />:<input type="text" name="residecity" size="6" maxlength="6"><br>	
	<input type="radio" name="addrType" value="5" > <fmt:message key="handaddr" /><input type="text" name="handaddr" size="30" maxlength="60"/>&nbsp;&nbsp;&nbsp;&nbsp; <fmt:message key="city" />:<input type="text" name="handcity" size="10" maxlength="10"/>&nbsp;&nbsp;&nbsp;&nbsp;<fmt:message key="post" />:<input type="text" name="handzip" size="6" maxlength="6"><br>
	</td>
	</tr>
	<tr class="tableContent">
	<td><div align="center"><fmt:message key="chooseCard" /></div></td>
	<td colspan="3">
	<!--  
	<c:forEach items="${accountInfoList}" var="row">
		<c:forEach items="${row}" var="rowvalue">			
			<c:if test="${rowvalue.key=='crdnbr'}">
				<input type="checkbox" name="cards" checked="true" value="<c:out value="${rowvalue.value}"/>"/><c:out value="${rowvalue.value}"/><br>
			</c:if>
		</c:forEach>
	</c:forEach>
	-->
	<c:forEach items="${cardList}" var="row">
		<c:if test="${row!=''}">
				<input type="checkbox" name="cards" checked="true" value="<c:out value="${row}"/>"/><c:out value="${row}"/><br>	
		</c:if>
	</c:forEach>
	</td>
	</tr>
</table>	

</c:forEach>