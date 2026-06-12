		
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
	<td colspan="3">
	<br>
	<c:choose>
	<c:when test="${addrType==1}" >
	<fmt:message key="custaddr" />:<c:out value="${applyInfo.sendAddr}" />
	</c:when>
	<c:when test="${addrType==2}" >
	<fmt:message key="custempa" />:<c:out value="${applyInfo.sendAddr}" />
	</c:when>
	<c:when test="${addrType==3}" >
	<fmt:message key="billaddr" />:<c:out value="${applyInfo.sendAddr}" />
	</c:when>
	<c:when test="${addrType==4}" >
	<fmt:message key="resideaddr" />:<c:out value="${applyInfo.sendAddr}" />
	</c:when>
	<c:when test="${addrType==5}" >
	<fmt:message key="handaddr" />:<c:out value="${applyInfo.sendAddr}" />
	</c:when>			
	</c:choose>
	<br>
	<fmt:message key="city" />:<c:out value="${applyInfo.sendCity}" />
	<fmt:message key="post" />:<c:out value="${applyInfo.sendGzip}" />
	<br>
	</td>
	</tr>
	<tr class="tableContent">
	<td><div align="center"><fmt:message key="send.cardlist" /></div></td>
	<td colspan="3">
	<c:forEach items="${applyInfo.cards}" var="applycard">
		    <c:out value="${applycard.cardNbr}"/><br>
	</c:forEach>
	</td>
	</tr>	
	
</table>	
</c:forEach>