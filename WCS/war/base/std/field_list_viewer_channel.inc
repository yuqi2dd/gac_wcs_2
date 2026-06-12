<c:choose>
	<c:when test="${_hdr.dataType=='Date'}">
		<fmt:parseDate value="${_row[_hdr.name]}" pattern="yyyy-MM-dd" var="testdate" />
		<fmt:formatDate value="${testdate}" pattern="yyyy-MM-dd" />
	</c:when>
	<c:when test="${_hdr.dataType=='DateTime'}">
		<fmt:parseDate value="${_row[_hdr.name]}" pattern="yyyy-MM-dd HH:mm:ss" var="testdate" />
		<fmt:formatDate value="${testdate}" pattern="yyyy-MM-dd HH:mm:ss" />
	</c:when>

	 
	<c:when test="${empty _hdr.enumName}">
	   <c:set  var="__count" value="0"/>
		<c:remove var="curValue" />
		<c:forTokens items="${_hdr.name}" delims="." var="current">
			<c:choose>
				<c:when test="${empty curValue&&__count==0}">
					<c:set var="curValue" value="${_row[current]}" />
					<c:set var="__count" value="${__count+1}"/>
				</c:when>
				<c:when test="${__count>1}">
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
	<c:set var="KeyWord" value="${_hdr.enumDataMap[_row[_hdr.name]]}"/>
	<fmt:message key="${KeyWord}"/>
	</c:when>
	<c:otherwise>
	<c:out value="${_hdr.enumDataMap[_row[_hdr.name]]}" />
	</c:otherwise>
	</c:choose>	
	</c:otherwise>
</c:choose>
