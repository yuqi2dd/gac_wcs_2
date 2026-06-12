<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>
 	var TABLE_NAME = "<c:out value="${thisObj.dsMeta.showName}:${record[thisObj.dsMeta.nameField]}" />";
</script>
<script>
function submitForm(){
 	var rules = {
 				  formName:'form1',
				  cityCode:{minLength:5,maxLength:5,type:"id"},
				  cityName:{minLength:1,maxLength:30,type:"string"},
	};
	validateForm(rules,"workbench.apps.css.entities.generated.CityInfo","cityCode");
}

</script>
<form name="form1" id="form1" action="cityinfoview.jsp?objectName=CityInfo&objectEvent=Add" method="post">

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
   <button type="button" onclick="submitForm()" class="btn <%=TABLE_COLOR%>"><fmt:message key="Save"/></button>
   <button type="button" onclick="window.location.href='cityinfolist.jsp?objectName=CityInfo&objectEvent=Query'" class="btn default"><fmt:message key="Back"/></button>                              
</div>
</form>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>

