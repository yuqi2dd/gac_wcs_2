<c:choose>
	<c:when test="${_hdr.dataType=='Date'}">
		<fmt:parseDate value="${_row[_index]}" pattern="yyyy-MM-dd" var="testdate" />
		<fmt:formatDate value="${testdate}" pattern="yyyy-MM-dd" />
	</c:when>
	<c:when test="${_hdr.dataType=='DateTime'}">
		<fmt:parseDate value="${_row[_index]}" pattern="yyyy-MM-dd HH:mm:ss" var="testdate" />
		<fmt:formatDate value="${testdate}" pattern="yyyy-MM-dd HH:mm:ss" />
	</c:when>
	<c:when test="${not empty _hdr.nameField}">
	 <c:out value="${_row[_index][_hdr.nameField]}" />
	</c:when>
	<c:when test="${empty _hdr.enumName}">
		<c:set var="hdrName" value="${_hdr.name}" />
		<c:remove var="curValue" />
		<c:forTokens items="${_hdr.name}" delims="." var="current">
			<c:choose>
				<c:when test="${empty curValue}">
					<c:set var="curValue" value="${_row[_index]}" />
				</c:when>
				<c:otherwise>
					<c:set var="curValue" value="${curValue[current]}" />
				</c:otherwise>
			</c:choose>
		</c:forTokens>
		<c:out value="${curValue}" />
	</c:when>
	<c:otherwise>
	<c:choose>
	<c:when test="${_hdr.enumMetaType=='ResourceManual'}">
	<c:set var="KeyWord" value="${_hdr.enumDataMap[_row[_index]]}"/>
	<fmt:message key="${KeyWord}"/>
	</c:when>
	<c:otherwise>
	<c:if test="${_row[_hdr.name]=='ALL'}">
		<c:out value="ALL"/>
	</c:if>
	<c:out value="${_hdr.enumDataMap[_row[_index]]}" />
	</c:otherwise>
	</c:choose>	
	</c:otherwise>
</c:choose>
