		
<c:set var="tables" value="${layout.tables}" />

<c:forEach items="${tables}" var="table">
<table width="100%" border="0" cellpadding="2" cellspacing="1" class="tableBoder"
	align="center">	
	<c:if test="${table.title != null}">
	<tr class="tableTitle1 "><td colspan="<c:out value="${table.totalColspan}"/>">
		<img src="/workbench/images/common/titledot.gif" width="9" height="6" hspace="10" align="absmiddle">
		<c:out value="${table.title}"/>
	</td></tr>	
	</c:if>
	<c:forEach items="${table.rows}" var="row">
	<tr class="tableContent">
	  <c:forEach items="${row.columns}" var="column">
	  <c:set var="field" value="${meta.fieldsMap[column.fieldName]}" />
	  <c:set var="s_f" value="${resultMap[field.name]}"/>
	  <c:set var="isDiff" value="${s_f['diff']}"/>
	  	<c:choose>
			<c:when test="${column.nameCell}">
			<td colspan="<c:out value="${column.colspan}" />" align="left">
			<font <c:choose> <c:when test="${!isDiff}">color="#FF0000"</c:when> <c:otherwise>color="#008000"</c:otherwise></c:choose>>
			<c:out value="${field.showName}"/></font><c:if test="${not column.nullable}">
		    <font color="red">*</font>
		   </c:if>
			</td>
		</c:when>
		<c:otherwise>
		<td align="left" colspan="<c:out value="${column.colspan}" />">
		<font <c:choose> <c:when test="${!isDiff}">color="#FF0000"</c:when> <c:otherwise>color="#008000"</c:otherwise></c:choose>><%@ include file="/std/field_updator_inputReview.inc"%>&nbsp;&nbsp;&nbsp;<c:out value="${s_f['second']}"/></font>
		</td>
		</c:otherwise>
		</c:choose>
	  </c:forEach>
	</tr>
	</c:forEach>
</table>
</c:forEach>