<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model Type";
 	
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>

	var CATEGORY_T = "<c:out value="${thisObj.dsMeta.showName}" />";
 	var TABLE_NAME = "<c:out value="${thisObj.dsMeta.showName}:${record[thisObj.dsMeta.nameField]}" />";
</script>

<form name="form1" id="form1" action="clientgroupcodeview.jsp?objectName=ClientGroupCode&objectEvent=Add" method="post">

<table class="dataTable table-border">
   <tbody>
   <c:forEach items="${thisObj.dsMeta.visibleAddableFields}" var="field">
      <tr>
		<td class="tdTitle"><c:out value="${field.showName}" /></td>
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
   <button type="button" class="btn <%=TABLE_COLOR%>" onclick="getReturnData();"><fmt:message key="Save"/></button>
   <button type="button" onclick="window.location.href='clientgroupcodelist.jsp?objectName=ClientGroupCode&objectEvent=Query'" class="btn default"><fmt:message key="Back"/></button>                              
</div>
</form>

<script>
	function getReturnData(){
		var rules = {
	   		formName:'form1',
	   		clientGroupId:{minLength:5,maxLength: 5,type:"int"},
	   		clientGroupName:{minLength:1,maxLength: 100,type:"String"},
    	};
    	 
   	if(validateField(rules,"","")){
   			form1.submit();
   			return true;
    	}else{
    		alert("<fmt:message key='inputErrorPlsCheck'/>!");
    		return false;
   		};
	}
</script>

<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>