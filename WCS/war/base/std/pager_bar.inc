<!-- Amend the people:wangxin date:2008-12-3 pager_bar_inc Divided into two parts -->
<fmt:message key="CurrentPage"/>: 
<c:out value="${thisObj.pager.currentPage}"/>&nbsp;&nbsp;&nbsp;<fmt:message key="TotalPage"/>
<c:out value="${thisObj.pager.pageCount}"/> <fmt:message key="GotoPage"/>
<input id="moveToPage" type="text" class="input3" value="1" />
<input name="Go" type="button" class="button" value="Go" 
onclick="javascript:this.disabled=true;if(GotoPage(<c:out value="${thisObj.pager.pageCount}"/>,<c:out value="${thisObj.pager.currentPage}"/>)) window.location='<c:out value='${$engineURL.pull}'/>&objectEvent=PageMoveTo&moveToPage='+document.getElementById('moveToPage').value"/>
<input name="Submit" type="button" class="button" value="<fmt:message key="PreviousPage"/>"
onclick="this.disabled=true;if(PreviousPage(<c:out value="${thisObj.pager.pageCount}"/>,<c:out value="${thisObj.pager.currentPage}"/>)) window.location='<c:out value='${$engineURL.pull}&objectEvent=PageMovePrev'/>'"/>
<input name="Submit2" type="button" class="button" value="<fmt:message key="NextPage"/>"
onclick="this.disabled=true;if(NextPage(<c:out value="${thisObj.pager.pageCount}"/>,<c:out value="${thisObj.pager.currentPage}"/>)) window.location='<c:out value='${$engineURL.pull}&objectEvent=PageMoveNext'/>'"/>
