<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model Type";
 	
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<style>
.tdmodel input{width:300px;}
.tdmodel textarea{width:80%;}
</style>
<script>

	var CATEGORY_T = "<c:out value="${thisObj.dsMeta.showName}" />";
 	var TABLE_NAME = "<c:out value="${thisObj.dsMeta.showName}:${record[thisObj.dsMeta.nameField]}" />";
 	function submitForm(){
 		var rules = {
 				  formName:'form1',
				  modelName:{minLength:1,maxLength: 30,type:"string"},
				  modelNameEng:{minLength:1,maxLength:40,type:"string"}
			  };
			  //alert('sss');
		validateForm(rules,"","");
		
 	}
</script>

<form name="form1" id="form1" action="modelview.jsp?objectName=Model&objectEvent=Update" method="post">
<input type="hidden" name="<c:out value='${thisObj.dsMeta.pkField}' />"
   value="<c:out value='${pkValue}' />" />
<table class="dataTable table-border">
   <tbody>
   <c:forEach items="${thisObj.dsMeta.visibleUpdatableFields}" var="field">
      <tr>
		<td style="width:180px;" class="tdTitle"><c:out value="${field.showName}" /></td>
		<td class="tdmodel">
			<span class="text-muted">
			<%@ include file="/base/std/field_updator.inc" %>
			</span>
		</td>
	  </tr>
	</c:forEach>
   </tbody>
</table>
<div class="form-actions nobg fluid">
   <button type="button" onclick="submitForm()" class="btn colors"><fmt:message key="Save"/></button>
   <button type="button" onclick="window.location.href='modellist.jsp?objectName=Model&objectEvent=Query'" class="btn colors"><fmt:message key="Back"/></button>                              
</div>
</form>

<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>