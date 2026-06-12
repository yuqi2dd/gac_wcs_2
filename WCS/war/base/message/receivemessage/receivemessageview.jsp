<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model Type";
 %>
<%@ include file="/base/message/message_header.jsp" %>
<script>

	var CATEGORY_T = "<c:out value="${thisObj.dsMeta.showName}" />";
 	var TABLE_NAME = "<fmt:message key="ReceiveMessage"/>";
</script>
<script language = "javascript"> 
function del(replier,user){
if(replier == user){
	if (!confirm("Are you sure delete?")) {
            window.event.returnValue = false;
        }
}else{
alert("you can't delete this");
window.event.returnValue = false;
}

  
}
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
			<c:out value="${messages.messageBody}" escapeXml="false" />
		</td>
	</tr>
	<tr>
		<td class="tdTitle"><fmt:message key="createTime"/></td>
		<td>
			<c:out value="${messages.createTime}"/>
		</td>
	</tr>
	<tr>
		<td class="tdTitle"><fmt:message key="receiver"/></td>
		<td>
			<c:forEach var="rec" items="${messages.receivers}"><c:out value="${rec.receiver.userId}"/> </c:forEach>
		</td>
	</tr>
   </tbody>
</table>
<div id="reply">
<form name="form1"  action="receivemessageview.jsp?objectName=Message&objectEvent=ReplyAdd&messageId=<c:out value="${messages.messageId}"/>&receiver=<c:out value="${mlist.replier.userId}"/>"  method="post">
<table class="dataTable table-border">
    <tr>
		<td class="tdTitle">&nbsp;<fmt:message key="Reply"/>&nbsp;&nbsp;</td>
		<td>
			<textarea rows="5" cols="100" name="replyBody"></textarea>
		</td>
		<td>
		<button type="submit" class="btn blue" ><fmt:message key="OK"/></button>
		</td>
	</tr>
</table>
</form>
</div>
<table class="dataTable table-striped table-hover">
	<thead>
		<tr>
		    <th>#</th>
	    	<th ><fmt:message key="replier"/></th>
			<th ><fmt:message key="replyTime"/></th>
			<th style="width: 520px"><fmt:message key="replyBody"/></th>
			
		</tr>
	</thead>
	<tbody>
	<c:forEach var="mlist" items="${thisObj.pager.pageData}">
		<tr>
			<td>
			 
			<a onclick="del('<c:out value="${mlist.replier.userId}"/>','<c:out value="${username}"/>')"  href="receivemessageview.jsp?objectName=Message&objectEvent=RemoveReply&replyId=<c:out value="${mlist.mrId}"/>&messageId=<c:out value="${mlist.message.messageId}"/>" ><fmt:message key="delete" /></a>
			<!-- href="" -->
			</td>
			<c:set var="messages" value="${mlist.message}" />
	
		<td><c:out value="${mlist.replier.userId}"/></td>
		<td><c:out value="${mlist.replyTime}"/> </td>
		<td style="word-break:break-all;word-wrap:break-word;"><c:out value="${mlist.replyBody}"/></td>
         
		</tr>
		 </c:forEach>
</tbody>
</table>
<div class="form-actions">
     <button class="btn blue" id="p" ><fmt:message key="Reply"/></button>
     <button type="button" onclick="window.location.href='receivemessagelist.jsp?objectName=Message&objectEvent=QueryReceive'" class="btn default"><fmt:message key="Back"/></button>                              
</div>
<%@ include file="/basepage/module/datalist_footer.jsp" %>
