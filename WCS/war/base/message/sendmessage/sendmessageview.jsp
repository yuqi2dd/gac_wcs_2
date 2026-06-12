<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model Type";
 %>
<%@ include file="/base/message/message_header.jsp" %>
<script>

	var CATEGORY_T = "<c:out value="${thisObj.dsMeta.showName}" />";
 	var TABLE_NAME = "<fmt:message key="SendMessage"/>";
</script>
<script type="text/javascript">
$(document).ready(function(){
  $("#reply").hide();
  $("#p").click(function(){
  $("#reply").toggle();
  });
});
</script>
<c:forEach var="messagelist" items="${thisObj.pager.pageData}">
	<c:set var="messages" value="${messagelist.message}" />
	    
	</c:forEach>
<table class="dataTable table-border">
   <tbody>

     <tr>
		<td class="tdTitle"><fmt:message key="title"/></td>
		<td>
			<c:out value="${messages.messageTitle}"/>
		</td>
	</tr>
	 <tr>
		<td class="tdTitle"><fmt:message key="Content"/></td>
		<td>
			<c:out value="${messages.messageBody}"/>
		</td>
	</tr>
	<tr>
		<td class="tdTitle"><fmt:message key="createTime"/></td>
		<td>
			<c:out value="${messages.createTime}"/>
		</td>
	</tr>
	<tr>
		<td class="tdTitle">receiver</td>
		<td>
			<c:forEach var="rec" items="${messages.receivers}"><c:out value="${rec.receiver.userId}"/> </c:forEach>
		</td>
	</tr>
   </tbody>
</table>
<div id="reply">
<form name="form1"  action="sendmessageview.jsp?objectName=Message&objectEvent=ReplyAdd&messageId=<c:out value="${messages.messageId}"/>&receiver=<c:out value="${mlist.replier.userId}"/>"  method="post">
<table class="dataTable table-border">
    <tr>
		<td class="tdTitle">&nbsp;Reply&nbsp;&nbsp;</td>
		<td>
			<textarea rows="5" cols="100" name="replyBody"></textarea>
		</td>
		<td>
		<button type="submit" class="btn blue" ><fmt:message key="Back"/></button>
		</td>
	</tr>
</table>
</form>
</div>
<table class="dataTable table-striped table-hover">
	<thead>
		<tr>
		    <th>#</th>
	    	<th >replier</th>
	    	<!-- <th>replyReceiver</th> -->
			<th >replyTime</th>
			<th style="width: 500px">replyBody</th>
			
		</tr>
	</thead>
	<tbody>
	<c:forEach var="mlist" items="${thisObj.pager.pageData}">
		<tr>
			<td>
			<%-- <a href="sendmessageview.jsp?objectName=Message&objectEvent=ViewDetail&messageId=<c:out value="${list.msg.messageId}"/>">reply</a>
			| --%>
			<a onclick="del();" href="sendmessageview.jsp?objectName=Message&objectEvent=RemoveReply&replyId=<c:out value="${mlist.mrId}"/>&messageId=<c:out value="${mlist.message.messageId}"/>"><fmt:message key="delete" /></a>
			</td>
			<c:set var="messages" value="${mlist.message}" />
	
		<td><c:out value="${mlist.replier.userId}"/></td>
		<%-- <td><c:out value="${mlist.replyReceiver.userId}"/></td> --%>
		<td><c:out value="${mlist.replyTime}"/> </td> 
		<td style="word-break:break-all;word-wrap:break-word;"><c:out value="${mlist.replyBody}"/></td>
        
		</tr>
		 </c:forEach>
</tbody>
</table>
<div class="form-actions">
 <button class="btn blue" id="p" >reply</button>
   <button type="button" onclick="window.location.href='sendmessagelist.jsp?objectName=Message&objectEvent=QuerySend&userId=<c:out value="${username}"/>'" class="btn default"><fmt:message key="Back"/></button>                              
</div>
<%@ include file="/basepage/module/datalist_footer.jsp" %>

<script language = "javascript"> 
function del(){
if (!confirm("Are you sure delete?")) {
            window.event.returnValue = false;
        }
  
}
</script>
