		
<c:set var="tables" value="${layout.tables}" />

<c:forEach items="${tables}" var="table">
<table width="100%" border="0" cellpadding="2" cellspacing="1" class="tableBoder"
	align="center">
	<c:if test="${table.title != null}">
		<c:choose>
			<c:when test="${not table.hideTitle}">
			<tr class="tableTitle1 "><td colspan="<c:out value="${table.totalColspan}"/>">
				<img src="/workbench/base/images/common/titledot.gif" width="9" height="6" hspace="10" align="absmiddle">
				<fmt:message key="${table.title}"/>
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
				<c:choose>
					<c:when test="${field.name=='regWarnFlag' || field.name=='exeWarnFlag'  || field.name=='npWarnFlag'}" >
						<c:if test="${record[field.name]=='Y' || record[field.name]=='y' }" >
							<td colspan="<c:out value="${column.colspan}" />" bgcolor="#FF8080">
								<div align="center" id="<c:out value='${field.name}'/>"><%@include file="field_viewer.inc" %>&nbsp;</div>
							</td>
						</c:if>
						<c:if test="${record[field.name]!='Y' && record[field.name]!='y' }" >
							<td colspan="<c:out value="${column.colspan}" />" class="tableTitlegrey">
								<div align="center" id="<c:out value='${field.name}'/>"><%@include file="field_viewer.inc" %>&nbsp;</div>
							</td>
						</c:if>
					</c:when>
					<c:otherwise>
						<td colspan="<c:out value="${column.colspan}" />" class="tableTitlegrey">
							<div align="center" id="<c:out value='${field.name}'/>"><%@include file="field_viewer.inc" %>&nbsp;</div>
						</td>
			    	</c:otherwise>
			    </c:choose>			
			</c:otherwise>
			</c:choose>
	  </c:forEach>
	</tr>
	</c:forEach>
</table>	
</c:forEach>