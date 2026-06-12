<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model Type";
 	
 %>
  <%@page contentType="text/html;charset=GBK" %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script type="text/javascript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>
<script type="text/javascript" src="<%=basePath%>base/js/cal.js"></script>
<script>

	var CATEGORY_T = "<c:out value="${thisObj.dsMeta.showName}" />";
 	var TABLE_NAME = "<fmt:message key="SendNotice"/>";
 	function submitForm(){
 		var allBox=document.getElementById("a1");
 		var role = document.getElementsByName("roles");
 		if(!allBox.checked){
 	          var yes=false;
 	          for(var i = 0; i < role.length ; i++){
 	             	if(role[i].checked){
 	             		yes=true;
 	             	}
 	          }  
 	          if(!yes){ 
 	                alert("you do not select role");
 	                return false;
 	          }
 	     } 
 		 var rules = {
 				 formName:'form1',
 				 title:{minLength: 1,maxLength:50,type:"string"},
 				 body:{minLength:1,maxLength: 300,type:"string"}
		 };
		validateForm(rules,"","");
 	}
</script>
<script>
function selAll(a,Obj)
	{
	  var collid = document.getElementById(a);
 	  var coll = document.getElementsByName(Obj);
  	  if (collid.checked){
      for(var i = 0; i < coll.length; i++)
        coll[i].checked = true;
  	 }else{
       for(var i = 0; i < coll.length; i++)
         coll[i].checked = false;
  	  }
   	
	}	
</script>

<form name="form1" id="form1" action="noticelist.jsp?objectName=Notice&objectEvent=SaveNotice" method="post">
<table class="dataTable table-border">
   
    <tr >
      <td class="tdTitle" align="right"><fmt:message key="NoticeTitle"/>&nbsp;</td>
      <td><input type="text" name="title" value="" id="title" size="81"></td>
    </tr>
   <tr >
      <td class="tdTitle" align="right"><fmt:message key="Content"/>&nbsp;</td>
      <td><textarea name="body" cols="80" rows="6" value="" id="body"></textarea></td>
    </tr>
    
    <tr >
      <td class="tdTitle" align="right">是否推送消息&nbsp;</td>
      <td>
      <input type="radio" class="noborder" name="isPushMessage" id="isPushMessage1" value="N" onclick="changeConsumer('position')" checked>否
      <input type="radio" class="noborder" name="isPushMessage" id="isPushMessage2" value="Y" onclick="changeConsumer('user')">是
      </td>
    </tr>
    <tr >
      <td class="tdTitle" align="right"><fmt:message key="noticeReader"/>&nbsp;</td>
      <td>
        <div>
	  		<input type="checkBox" class="noborder" name="allBox"  id="a1"  onClick="selAll('a1','roles')"><fmt:message key="SelectAll"/>
	  	<br>
	  		<c:forEach items="${roleList}" var="role" varStatus="status">
	  			<c:if test="${status.count%5==0}"><br></c:if>
	  			<input type="checkbox" class="noborder" name="roles" value="<c:out value="${role.roleId}"/>"><c:out value="${role.roleNameI18N}"/>&nbsp;&nbsp;
	 		</c:forEach>
	  	</div>
      </td>
    </tr>
    <tr >
		<td class="tdTitle" align="right"><fmt:message key="invalidDate"/></td><td><input type="text" readonly name="invalidDate" id="invalidDate" value="<c:out value ='${invalidDate}'/>" class="Wdate" type="text" onFocus="WdatePicker({lang:'<c:out value="${sessionScope.language}"/>'})"/></td>
	</tr>
    <tr >
      <td colspan="2" align="center">
      <button type="button" onclick="submitForm()" class="btn blue" ><fmt:message key="Save"/></button>
	  <button type="button" onclick="window.location.href='noticelist.jsp?objectName=Notice&objectEvent=Query'"  class="btn default"><fmt:message key="Back"/></button>
	  </td>
	</tr>
    
  </table>
</form>

<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>