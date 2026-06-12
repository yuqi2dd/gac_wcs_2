<!-- Amend the people:SongChaoqun date:2008-12-10 -->
<meta content="text/html; charset=UTF-8" http-equiv="Content-Type" />
<form name="searchForm"
	action="<c:out value='${$engineURL.pull}'/>&objectEvent=Query&model=<c:out value='${thisObj.dsMeta.name}' />"
	method="post">
	<label>
		<fmt:message key="searchField" />
		<select name="selectField" size="1">
			<c:forEach items="${thisObj.dsMeta.queriableFields}" var="field">
				<option value='<c:out value="${field.name}" />'>
					<c:out value="${field.showName}" />
				</option>
			</c:forEach>
		</select>
	</label>
	<label>
		<label>
			<fmt:message key="searchKeyWord" />
			<input type="text" name="keyWord"
				value='<c:out value="${keyWord}" />' />
		</label>
		<input type="submit" name="Submit3" class="button"
			value='<fmt:message key="Search"/>' />
	</label>
</form>