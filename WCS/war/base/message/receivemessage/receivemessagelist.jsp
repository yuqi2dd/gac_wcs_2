<%
 	String TABLE_COLOR= "colors"; //green red blue yellow purple 
 %>
<%@ include file="/base/message/message_header.jsp" %>
<script>
	var CATEGORY_T = "<c:out value="${ReceiveMessage}" />";
 	var TABLE_NAME = "<fmt:message key="ReceiveMessage"/>";
</script>

<table class="dataTable table-striped table-hover">
	<thead>
		<tr>
			<th>
				<input type="checkbox" name="chkTriger" onclick="selectAll(this)" value="Y"/>
				|
				<a id="batchDel" onclick="batchDel();" href="javascript:void(0);"><fmt:message key="batchDelete" /></a>
			</th>
		    <th><fmt:message key="IsRead"/></th>
		    <th><fmt:message key="Sender"/></th>
	    	<th ><fmt:message key="MessageTitle"/></th>
			<th ><fmt:message key="createTime"/></th>
			<th ><fmt:message key="Content"/></th>
			<!-- <th>receiver</th> -->
		</tr>
	</thead>
	<tbody>
	<c:forEach var="list" items="${thisObj.pager.pageData}">
		<c:if test="${list.msgRead=='N'}">
			<tr style="font-weight: bolder">
		</c:if>
		<c:if test="${list.msgRead=='Y'}">
			<tr>
		</c:if>
		
			<td>
			<input type="checkbox" name="chkCaseId" value="<c:out value="${list.mrId}"/>" />
				|
			<a href="receivemessageview.jsp?objectName=Message&objectEvent=ViewDetail&messageId=<c:out value="${list.msg.messageId}"/>&receiId=<c:out value="${list.mrId}"/>"><fmt:message key="View" /></a>
			|
			<a onclick="del();" href="receivemessagelist.jsp?objectName=Message&objectEvent=RemoveReceiv&receiveId=<c:out value="${list.mrId}"/>&messageId=<c:out value="${list.msg.messageId}"/>"><fmt:message key="delete" /></a>
			</td>
		<td><c:out value="${list.msgRead}"/></td>
		<td><c:out value="${list.msg.sender.userId}"/></td>
		<td style="width:20%"><c:out value="${list.msg.messageTitle}"/></td>
		<td style="width:10%"><c:out value="${list.msg.createTime}"/></td>
        <td style="width:50%"><c:out value="${list.msg.messageBody}" escapeXml="false"/></td>
       <%--  <td><c:forEach var="rec" items="${list.msg.receivers}"><c:out value="${rec.receiver.userId}"/> </c:forEach></td> 
		 --%>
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
function batchDel(){
	var sel = $('input[name="chkCaseId"]:checked');
	if (sel.length == 0){
		alert("<fmt:message key="Please_select_one"/>!");
		$('#batchDel').attr('href', "javascript:void(0);");
	}else if (confirm("Are you sure delete?")) {
		var arr = [];
		var index = 0;
		for(var i=0;i<sel.length;i++)
		{
			if(sel[i].checked)
			{
				arr[index++] = sel[i].value;
			}
		}
		$('#batchDel').attr('href', "receivemessagelist.jsp?objectName=Message&objectEvent=BatchRemoveReceiv&mrIds="+arr);
	}else {
		$('#batchDel').attr('href', "javascript:void(0);");
	}

}
function selectAll(obj){
	var sel = document.getElementsByName("chkCaseId");
	for(var i=0;i<sel.length;i++){
		sel[i].checked = obj.checked;
	}
}
</script>

