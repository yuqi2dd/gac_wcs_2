<c:if test="${not empty thisObj.dsMeta.entityRelations}">&nbsp;&nbsp;|</c:if>
<c:forEach var="_relation" items="${thisObj.dsMeta.entityRelations}">
<c:if test="${_relation.visible}">
<c:if test="${_relation.name == relation.name}">
  <c:out value="${_relation.showName}" /> 
  <c:set var="selectedRelation" value="${_relation}" />
</c:if>
<c:if test="${_relation.name != relation.name}">
	<a href="<c:out value='${$engineURL.push}&objectEvent=ViewRelation&${thisObj.dsMeta.pkField}=${pkValue}&relation=${_relation.name}' />" ><c:out value="${_relation.showName}" /></a>
</c:if>
</c:if>
</c:forEach>
<c:if test="${thisObj.dsMeta.name=='User'}">
<c:if test = "${relation.name=='role'}">
	<fmt:message key="Role"/>
</c:if>
<c:if test = "${relation.name!='role'}">
	<a href="<c:out value='/workbench/web_engine.do?objectName=User&objectEvent=RoleRelation&user=${pkValue}'/>"><fmt:message key="Role"/>&nbsp;</a>
</c:if>
<c:if test = "${relation.name=='model'}">
	<fmt:message key="Model"/>
</c:if>
<c:if test = "${relation.name!='model'}">
	<a href="<c:out value='/workbench/web_engine.do?objectName=User&objectEvent=ModelRelation&user=${pkValue}'/>"><fmt:message key="Model"/>&nbsp;</a>
</c:if>
<c:if test = "${relation.name=='taskType'}">
	<fmt:message key="taskType"/>
</c:if>
<c:if test = "${relation.name!='taskType'}">
	<a href="<c:out value='/workbench/web_engine.do?objectName=User&objectEvent=TaskTypeRelation&user=${pkValue}'/>"><fmt:message key="taskType"/>&nbsp;</a>
</c:if>
</c:if>