<c:if test="${$engineURL.pull.cardPage}">
<a href="<c:out value='${$engineURL.push}&objectEvent=Query&noRequery=false' />"><fmt:message key='List'/></a>
<a href="<c:out value='${$engineURL.pull}&objectEvent=ItemMoveFirst' />">&lt;&lt;</a>
<a href="<c:out value='${$engineURL.pull}&objectEvent=ItemMovePrev' />">&lt;</a>
<c:out value="${thisObj.pager.currentPos}/${thisObj.pager.totalCount}" />
<a href="<c:out value='${$engineURL.pull}&objectEvent=ItemMoveNext' />">&gt;</a>
<a href="<c:out value='${$engineURL.pull}&objectEvent=ItemMoveLast' />">&gt;&gt;</a>
</c:if>