
<%@include file="/base/web_engine.jsp"%>
<link href="base/css/styles/style.css" rel="stylesheet" type="text/css">

<table border="0" width="100%" height="100%" cellspacing="0"
	cellpadding="0">

	<c:if test="${not empty thisObj.dsMeta.entityRelations}"></c:if>
	<c:forEach var="_relation" items="${thisObj.dsMeta.entityRelations}">
		<c:if test="${_relation.visible}">
			<c:if test="${_relation.name == relation.name}">
				<c:set var="selectedRelation" value="${_relation}" />
			</c:if>
		</c:if>
	</c:forEach>

	<c:choose>
		<c:when test="${selectedRelation.toMapping}">
			<table align="top" width="60%" border="0" cellpadding="2"
				cellspacing="1" class="tableBoder">
				<tr class="tableTitle1 ">
					<td width="50%" align="center">
						<fmt:message key="ID" />
					</td>
					<td width="50%" align="center">
						<fmt:message key="name" />
					</td>
				</tr>
				<c:forEach var="_x" items="${relatedValues}">
					<tr class="tableContent">
						<td align="center">
							<c:out value='${_x[selectedRelation.relatedField]}' />
						</td>
						<td align="center">
							<c:out value='${_x[selectedRelation.relatedNameField]}' />
						</td>
					</tr>
				</c:forEach>
			</table>

		</c:when>
	</c:choose>


</table>