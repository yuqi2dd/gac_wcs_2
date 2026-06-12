<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model";
 %>
<%@ include file="/base/message/message_header.jsp" %>
<script>

	var CATEGORY_T = "<c:out value="${thisObj.dsMeta.showName}" />";
 	var TABLE_NAME = "<fmt:message key="SendMessage"/>";
</script>

<table class="dataTable table-striped table-hover">
	<thead>
		<tr>
		    <th>
		      <a class="btn blue" href="sendmessagenews.jsp?objectName=Message&objectEvent=PreAdd"><span class="fa-plus"></span>New</a>
		    </th>
	    	<th ><fmt:message key="MessageTitle"/></th>
			<th style="width: 120px"><fmt:message key="Content"/></th>
			<th ><fmt:message key="createTime"/></th>
			<!-- <th >expired</th> -->
			<th><fmt:message key="receiver"/></th>
		</tr>
	</thead>
	<tbody>
	<c:forEach var="list" items="${thisObj.pager.pageData}" >
		<tr>
			<td>
			<a href="sendmessageview.jsp?objectName=Message&objectEvent=ViewDetail&messageId=<c:out value="${list.msg.messageId}"/>"><fmt:message key="View" /></a>
			|
			<a onclick="del();" href="sendmessagelist.jsp?objectName=Message&objectEvent=RemoveSend&messageId=<c:out value="${list.msg.messageId}"/>"><fmt:message key="delete" /></a>
			</td>
		<td><c:out value="${list.msg.messageTitle}"/></td>
		<td style="word-break:break-all;word-wrap:break-word;"><c:out value="${list.msg.messageBody}"/></td>
		<td><c:out value="${list.msg.createTime}"/></td>
        <%-- <td><c:out value="${list.expired}"/></td> --%>
        <td><c:forEach var="rec" items="${list.msg.receivers}">
        	<c:if test="${rec.isSender==null}">
        		<c:out value="${rec.receiver.userId}"/>
       		</c:if>
       		</c:forEach></td> 
		
		</tr>
		 </c:forEach>
</tbody>
</table>
<%@ include file="/basepage/module/datalist_footer.jsp" %>

<script language = "javascript"> 
function del(){
if (!confirm("Are you sure delete?")) {
            window.event.returnValue = false;
        }
  
}
</script>

