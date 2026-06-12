		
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
	  	<c:choose>
			<c:when test="${column.nameCell}">
			<td colspan="<c:out value="${column.colspan}" />">
			<div align="left"><c:out value="${field.showName}"/><c:if test="${not column.nullable}">
		    <font color="red">*<font>
		   </c:if></div>
			</td>
		</c:when>
		<c:otherwise>
		<td align="left" colspan="<c:out value="${column.colspan}" />">
			<div align="left">
			<c:choose>
			<c:when test="${not empty FMap}">
			<%@ include file="/std/card_inputor_FMap.inc"%>
			</c:when>
			<c:otherwise>
			<%@ include file="/std/card_inputor.inc"%>
			</c:otherwise>
			</c:choose>
			
			</div>
		</td>
		</c:otherwise>
		</c:choose>
	  </c:forEach>
	</tr>
	</c:forEach>
</table>
</c:forEach>