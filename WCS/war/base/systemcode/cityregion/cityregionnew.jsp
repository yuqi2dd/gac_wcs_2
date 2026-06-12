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
				  regionCode:{minLength:4,maxLength:4,type:"id"},
				  regionName:{minLength:1,maxLength: 30,type:"string"},
			  };
		validateForm(rules,"","");
 	}
</script>




<form name="form1" id="form1" action="cityregionview.jsp?objectName=CityRegion&objectEvent=Add" method="post">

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
   <button type="button" onclick="window.location.href='cityregionlist.jsp?objectName=CityRegion&objectEvent=Query'" class="btn default"><fmt:message key="Back"/></button>                              
</div>
</form>

<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>