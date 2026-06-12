<%@ page pageEncoding="GBK"%>
<%@ include file="/base/IncludeTop.jsp"%>
<script type="text/javascript" src="base/js/datePicker/WdatePicker.js"></script>
<script>
function validate()
	{
		var frm = $("form1");
		if(frm.title.value.length==0)
		{
			alert(Message.getMessage('TitleNotNull'));
			frm.title.focus();
			return false;
		}
		if (frm.body.value.length<=0) {
			alert(Message.getMessage('NoticeContentNotNull'));
			return false;
		} else if(frm.body.value.length>100)
		{
			alert(Message.getMessage('MsgTooLong'));
			return false;
		}
		//阅读对象是否选择验证
		var allRoles = document.getElementsByName('roles');
		var oneChecked = false;
		for (var i=0;i<allRoles.length;i++) {
			if (allRoles[i].checked==true) {
				oneChecked=true;
				break;
			}
		}
		if (!oneChecked) {
			alert(Message.getMessage('PositionNotNull'));
			return false;
		}
		//日期验证，不能为空却不能早于今日
		var dateInput = new Date(document.getElementById('invalidDate').value.replace(/\-/g, "\/"));
		var today = new Date();
		if (document.getElementById('invalidDate').value.length<=0 || dateInput < today) {
			alert(Message.getMessage('NoticeExpireDate'));
			return false;			
		}
		frm.submit();
}
function selAll(box,sname)
	{
		var frm = $("form1");
		for(var i=0;i<frm.elements.length;i++)
		{
			var e = frm.elements[i];
			if(e.type=="checkbox" && e.name==sname)
			{
				e.checked = box.checked;
			}
		}
	}
</script>
<script src="<%=basePath%>base/js/cal.js"></script>
<body>
<form name="form1" method="post" action="<%=basePath%>base/general/notice/PublishNotice.jsp?objectName=Notice&objectEvent=SaveNotice">
<table width="90%" border="0" cellpadding="2" cellspacing="1" class="tableBoder" align="center">
    <tr class="tableTitle1" height="30">
      <td colspan="2" align="center"><fmt:message key="SendNotice"/></td>
    </tr>
    <tr class="tableContent">
      <td width="10%" align="right"><fmt:message key="Title"/>&nbsp;</td>
      <td><input type="text" name="title"></td>
    </tr>
   <tr class="tableContent">
      <td align="right"><fmt:message key="Content"/>&nbsp;</td>
      <td><textarea name="body" cols="80" rows="6"></textarea></td>
    </tr>
    <tr class="tableContent">
      <td align="right"><fmt:message key="noticeReader"/>&nbsp;</td>
      <td>
        <div>
	  		<input type="checkBox" class="noborder" name="allBox" onClick="selAll(this,'roles')"><fmt:message key="SelectAll"/>
	  	<br>
	  		<c:forEach items="${roleList}" var="role" varStatus="status">
	  			<c:if test="${status.count%5==0}"><br></c:if>
	  			<input type="checkbox" class="noborder" name="roles" value="<c:out value="${role.roleId}"/>"><c:out value="${role.roleNameI18N}"/>&nbsp;&nbsp;
	 		</c:forEach>
	  	</div>
      </td>
    </tr>
    <tr class="tableContent">
		<td align="right"><fmt:message key="invalidDate"/></td><td><input type="text" readonly name="invalidDate" value="<c:out value ='${invalidDate}'/>" class="Wdate" type="text" onFocus="WdatePicker({lang:'<c:out value="${sessionScope.language}"/>'})"/></td>
	</tr>
    <tr class="tableContent">
      <td colspan="2" align="center">
      	<input type="hidden" name="operation" value="save">
       	<input type="button" name="Submit" value="<fmt:message key='Release'/>" class="button" onClick="validate()">
      	<input type="button" name="Return" value="<fmt:message key='Return'/>" class="button" onClick="form1.action='<%=basePath%>web_engine.do?objectName=Notice&objectEvent=Query';form1.submit();"></td>
   </tr>
    <c:if test="${result=='success'}">
     <tr class="tableContent">
      <td colspan="2" align="center">
       	<font color="red"><fmt:message key='Operation_Success'/>！</font>
    </tr>
    </c:if>
  </table>
</form>
</body>
