<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model Type";
 	
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script type="text/javascript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>
<script type="text/javascript" src="<%=basePath%>base/js/cal.js"></script>
<script>

	var CATEGORY_T = "<c:out value="${thisObj.dsMeta.showName}" />";
 	var TABLE_NAME = "<c:out value="${thisObj.dsMeta.showName}:${record[thisObj.dsMeta.nameField]}" />";
</script>
<script>
function validate()
	{ 
      var title = document.getElementById("title").value;
    var body = document.getElementById("body").value;
    if(title == "" || body == ""){
        alert("is empty");
     	return false;
    }  
    if(body.length > 300){ 
         alert("body is too long!"+body.length);
         return false;
    }
    
     return true;
	}


</script>
<form name="form1" action="noticeview.jsp?objectName=Notice&objectEvent=Update&noticeId=<c:out value="${notice.noticeId}"/>"  onsubmit="return validate()" method="post">
<table class="dataTable table-border">
   
    <tr >
      <td class="tdTitle" align="right"><fmt:message key="title"/>&nbsp;</td>
      <td><input type="text" name="title" value="<c:out value="${notice.title}"/>" id="title"></td>
    </tr>
   <tr >
      <td class="tdTitle" align="right"><fmt:message key="Content"/>&nbsp;</td>
      <td><textarea name="body" cols="80" rows="6" value="" id="body"><c:out value="${notice.body}"/></textarea></td>
    </tr>
    <tr >
		<td class="tdTitle" align="right"><fmt:message key="invalidDate"/></td><td><input type="text" readonly name="invalidDate" id="invalidDate" value="<c:out value="${notice.invalidDate}"/>" class="Wdate" type="text" onFocus="WdatePicker({startDate:'<c:out value="${businessDate}"/>',lang:'<c:out value="${sessionScope.language}"/>',minDate:'<c:out value="${businessDate}"/>'})"/></td>
	</tr>
    <tr >
      <td colspan="2" align="center">
      <button type="submit" class="btn blue" ><fmt:message key="Save"/></button>
	  <button type="button" onclick="window.location.href='noticelist.jsp?objectName=Notice&objectEvent=Query'"  class="btn default"><fmt:message key="Back"/></button>
	  </td>
	</tr>
    
  </table>
</form>

<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>