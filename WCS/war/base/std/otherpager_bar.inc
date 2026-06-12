<meta content="text/html; charset=UTF-8" http-equiv="Content-Type" />
<!-- SongChaoqun date:2008 12 10 -->
<form name="searchForm"
	action="<c:out value='${$engineURL.pull}'/>&objectEvent=Query"
	method="post">
	<label>
		<fmt:message key="searchField"/>
		<select name="selectField" id="selectField" size="1">

			<option value="caseTypeId">
				<fmt:message key="caseTypeId" />
			</option>
			<option value="logType">
				<fmt:message key="logType" />
			</option>
			<option value="fileSize">
				<fmt:message key="fileSize" />
			</option>
			<option value="createDate">
				<fmt:message key="createDate" />
			</option>
			<option value="operation">
				<fmt:message key="operation" />
			</option>
		</select>
	</label>
	<label>
		<fmt:message key="searchKeyWord"/>
		<input type="text" name="keyWord" value='<c:out value="${keyWord}" />' />
	</label>
	<input type="submit" name="Submit3" value='<fmt:message key="Search"/>' />
	</label>
</form>

<fmt:message key="CurrentPage" />
:
<c:out value="${thisObj.pager.currentPage}" />
&nbsp;&nbsp;&nbsp;
<fmt:message key="TotalPage" />
<c:out value="${thisObj.pager.pageCount}" />
<fmt:message key="GotoPage" />
<input id="moveToPage" type="text" class="input3" value="1" />
<input name="Go" type="button" class="button" value="Go"
	onclick="javascript:if(GotoPage(<c:out value="${thisObj.pager.pageCount}"/>,<c:out value="${thisObj.pager.currentPage}"/>)) window.location='<c:out value='${$engineURL.pull}'/>&objectEvent=PageMoveTo&moveToPage='+document.getElementById('moveToPage').value" />
<input name="Submit" type="button" class="button"
	value="<fmt:message key="PreviousPage"/>"
	onclick="if(PreviousPage(<c:out value="${thisObj.pager.pageCount}"/>,<c:out value="${thisObj.pager.currentPage}"/>)) window.location='<c:out value='${$engineURL.pull}&objectEvent=PageMovePrev'/>'" />
<input name="Submit2" type="button" class="button"
	value="<fmt:message key="NextPage"/>"
	onclick="if(NextPage(<c:out value="${thisObj.pager.pageCount}"/>,<c:out value="${thisObj.pager.currentPage}"/>)) window.location='<c:out value='${$engineURL.pull}&objectEvent=PageMoveNext'/>'" />
