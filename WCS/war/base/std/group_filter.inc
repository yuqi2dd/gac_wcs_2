
<c:if test="${not empty thisObj.dsMeta.groupField}">
<c:set var="_groupMeta" value="${thisObj.dsMeta.groupMeta}" />

<select name="<c:out value="${_groupMeta.groupField}"/>" 
    onchange="window.location='<c:out value='${$engineURL.pull}&objectEvent=PageFilter&filterField=${_groupMeta.groupField}&filterValue='/>'+encodeURIComponent(this.value)" >
  <option value="" >all</option>
  <c:forEach var="_x" items="${_groupMeta.enumData}">
     <option value="<c:out value='${_x.id}' />" 
     	<c:if test="${thisObj.pager.viewer.filterValue == _x.id}">
     	   selected="true"
     	</c:if>
      > <c:out value="${_x.value}" />
      </option>
  </c:forEach>
</select>	
</c:if>