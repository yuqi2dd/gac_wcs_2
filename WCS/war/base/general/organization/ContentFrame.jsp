	<c:choose>
		<c:when test="${operation=='newentity'}">
			<FRAME src="rolecontent.do?mode=new&operation=open&entityClassName=<c:out value="${entityClassName}"/>" name="content">
		</c:when>
		<c:when test="${operation=='opensearch'}">
			<FRAME src="searchTemplates.do?operation=opensearch&search=<c:out value="${search}"/>" name="content">
		</c:when>
		<c:when test="${operation=='searchbyclass'}">
			<FRAME src="searchTemplates.do?operation=searchbyclass&entityClassName=<c:out value="${entityClassName}"/>" name="content">
		</c:when>
		<c:when test="${not empty entityId}">
			<FRAME src="rolecontent.do?entityClassName=<c:out value="${entityClassName}"/>&entityId=<c:out value="${entityId}"/>" name="content">
		</c:when>
		<c:otherwise>
			<FRAME src="/workbench/base/StaticContent.jsp" name="content">
		</c:otherwise>
	</c:choose>
