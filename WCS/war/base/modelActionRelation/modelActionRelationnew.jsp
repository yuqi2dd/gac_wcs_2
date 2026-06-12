<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model Type";
 	
 %>
 <%@page contentType="text/html;charset=GBK" %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>

	var CATEGORY_T = "<c:out value="${thisObj.dsMeta.showName}" />";
 	var TABLE_NAME = "<c:out value="${thisObj.dsMeta.showName}:${record[thisObj.dsMeta.nameField]}" />";

 	 function submitform()
 	{
 		if(validateForm()){
 			if(confirm('确定插入数据吗？')){
 				form1.submit();
 			}
 		}
 	}

 	function validateForm(){
 		var rules = {
 	 				  formName:'form1',
 	 				  modelId:{minLength: 1,maxLength:10,type:"string"},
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

<form name="form1" action="modelActionRelationlist.jsp?objectName=ModelActionRelation&objectEvent=Add" method="post">

<table class="table table-striped">
   <tbody>
   <c:forEach items="${thisObj.dsMeta.visibleAddableFields}" var="field">
      <tr>
		<td><c:out value="${field.showName}" /></td>
		<td>
			<span class="text-muted">
			<%@ include file="/base/std/field_inputor.inc" %>
			</span>
		</td>
	  </tr>
	</c:forEach>
   </tbody>
</table>
<div class="form-actions nobg fluid">
   <button type="button" onclick="submitform()" class="btn <%=TABLE_COLOR%>"><fmt:message key="Save"/></button>
   <button type="button" onclick="window.location.href='modelActionRelationlist.jsp?objectName=ModelActionRelation&objectEvent=Query'" class="btn default"><fmt:message key="Back"/></button>                              
</div>
</form>

<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>