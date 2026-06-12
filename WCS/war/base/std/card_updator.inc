		
<c:set var="tables" value="${layout.tables}" />
<c:forEach items="${tables}" var="table">
	
	<c:if test="${table.title != null}">
	<tr class="tableTitle1 "><td colspan="20">
		<img src="/workbench/base/images/common/titledot.gif" width="9" height="6" hspace="10" align="absmiddle">
		<c:out value="${table.title}"/>
	</td></tr>	
	</c:if>
	<c:forEach items="${table.rows}" var="row">
	<tr class="tableContent">
	  <c:forEach items="${row.columns}" var="column">
	  	<c:set var="field" value="${thisObj.dsMeta.fieldsMap[column.fieldName]}" />
	  	<c:choose>
		<c:when test="${column.nameCell}">
		<td align="left" colspan="<c:out value="${column.colspan}" />">
			<c:out value="${field.showName}"/><c:if test="${not column.nullable}">
		    <font color="red">*</font></c:if>
		</td>
		</c:when>
		<c:otherwise>
		<td colspan="<c:out value="${column.colspan}" />">
			<div align="left"><%@ include file="field_updator.inc"%></div>
		</td>
		</c:otherwise>
		</c:choose>
	  </c:forEach>
	</tr>
	</c:forEach>
</c:forEach>