 <%@page contentType="text/html;charset=GBK" %>
<%
 	String TABLE_COLOR= "green"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model Type";

 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>

	var CATEGORY_T = "<c:out value="${thisObj.dsMeta.showName}" />";
 	var TABLE_NAME = "<c:out value="${thisObj.dsMeta.showName}:${record[thisObj.dsMeta.nameField]}" />";
	
 	 function submitform()
  	{
 		if($('#jspOld').val()==$('#jsp').val().trim()
 				&&$('#actionOld').val()==$('#action').val().trim()
 				&&$('#methodOld').val()==$('#method').val().trim()){
 			alert('请修改后再点击提交');
 			return;
 		}
  		if(validateForm()){
  			if(confirm('确定修改数据吗？')){
 				form1.submit();
 			}
  		}
  	}

  	function validateForm(){
  		var rules = {
  	 				  formName:'form1',
  					  jsp:{minLength: 1,maxLength:300,type:"string"},
  					  action:{minLength: 0,maxLength:300,type:"string"},
  					  method:{minLength: 0,maxLength:300,type:"string"}
  				  };
  		if(!validateField(rules)){
  		   return false;
  		}
  		return true;
  	}  
 	
</script>

<form name="form1" action="modelActionRelationlist.jsp?objectName=ModelActionRelation&objectEvent=Update" method="post">
<table class="dataTable table-border">
   <tbody>
      <tr>
		<td class="tdTitle" style="width:160px;"><fmt:message key="ModelName"/></td>
		<td>
			<c:out value="${modelActionMap.model_name}"/>
			<input type="hidden" value="<c:out value="${modelActionMap.model_id}"/>" name="modelIdOld"/>
		</td>
	  </tr>
	  <tr>
		<td class="tdTitle"><fmt:message key="Jsp"/></td>
		<td>
			<input type="text" style="width:90%"; value="<c:out value="${modelActionMap.jsp}"/>" name="jsp" id="jsp"/>
			<input type="hidden" value="<c:out value="${modelActionMap.jsp}"/>" name="jspOld" id="jspOld"/>
		</td>
	  </tr>
	  <tr>
		<td class="tdTitle"><fmt:message key="Action"/></td>
		<td>
			<input type="text" value="<c:out value="${modelActionMap.action}"/>" name="action" id="action"/>
			<input type="hidden" value="<c:out value="${modelActionMap.action}"/>" name="actionOld" id="actionOld"/>
		</td>
	  </tr>
	  <tr>
		<td class="tdTitle"><fmt:message key="Method"/></td>
		<td>
			<input type="text" value="<c:out value="${modelActionMap.method}"/>" name="method" id="method"/>
			<input type="hidden" value="<c:out value="${modelActionMap.method}"/>" name="methodOld" id="methodOld"/>
		</td>
	  </tr>
   </tbody>
</table>
<div class="form-actions nobg fluid">
   <button type="button" onclick="submitform()" class="btn <%=TABLE_COLOR%>"><fmt:message key="Save"/></button>
   <button type="button" onclick="window.location.href='modelActionRelationlist.jsp?objectName=ModelActionRelation&objectEvent=Query'" class="btn default"><fmt:message key="Back"/></button>                              
</div>
</form>

<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>