<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model Type";
 	
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>

	var CATEGORY_T = "<c:out value="${thisObj.dsMeta.showName}" />";
 	var TABLE_NAME = "<c:out value="${thisObj.dsMeta.showName}:${record[thisObj.dsMeta.nameField]}" />";
</script>
<style>
.smsEdit{
	background-color:#F3F2F2;
}
</style>
<script language="javascript">
function showDialog(){
	
	parent.showDialog(window,400,300,"Property","<%=basePath%>base/plugIns/propertyListNew.jsp?objectName=TemplateMgmt&objectEvent=GetProperty&entityName=CaseSumSms");
}
function handleReturnData(data){
	var docField = document.getElementById("contentTemplateDocument");
	insertAtCursor(docField,"[["+data+"]]");
	parent.closeDialog();
}
 function insertAtCursor(myField, myValue) {
	 //IE support
	 if (document.selection) {
		 myField.focus();
		 sel = document.selection.createRange();
		 sel.text = myValue;
		 sel.select();
	 }
	 //MOZILLA/NETSCAPE support 
	 else if (myField.selectionStart || myField.selectionStart == '0') {
		 var startPos = myField.selectionStart;
		 var endPos = myField.selectionEnd;
		 // save scrollTop before insert www.keleyi.com
		 var restoreTop = myField.scrollTop;
		 myField.value = myField.value.substring(0, startPos) + myValue + myField.value.substring(endPos, myField.value.length);
		 if (restoreTop > 0) {
		 myField.scrollTop = restoreTop;
		 }
		 myField.focus();
		 myField.selectionStart = startPos + myValue.length;
		 myField.selectionEnd = startPos + myValue.length;
	 } else {
		 myField.value += myValue;
		 myField.focus();
	 }
 }
 
 function submitform(){
	 form1.action = form1.action + "&disableFlag="+$("#disableFlag").val();
	 form1.submit();
}
</script>
<form name="form1" action="templatemgview.jsp?objectName=TemplateMG&objectEvent=Update&contentType=<c:out value="${param.contentType}"/>" method="post">
<input type="hidden" name="<c:out value='${thisObj.dsMeta.pkField}' />"
   value="<c:out value='${pkValue}' />" />
<table class="dataTable table-border">
   <tbody>
   <c:forEach items="${thisObj.dsMeta.visibleUpdatableFields}" var="field">
      <tr>
		<td class="tdTitle" style="width:130px;"><c:out value="${field.showName}" /></td>
		<td>
			<c:if test="${field.name != 'contentTemplateDocument'}">
			<%@ include file="/base/std/field_updator.inc" %>
			<c:choose>
				<c:when test="${contentType == '1004' }">
					<input type="hidden" value="N" name="disableFlag" id="disableFlag">
				</c:when>
				<c:otherwise>
					<a style="margin-left:20%;">
				<span style="color:black;">
					<fmt:message key="haltCode" />
				</span>
				<span>
					<select name="disableFlag" id="disableFlag" autofocus="autofocus" value="<c:out value="${record.disableFlag}"/> ">
					
					<option value="Y" <c:if test="${record.disableFlag=='Y'}">selected</c:if>>Y</option>
					<option value="N" <c:if test="${record.disableFlag=='N'}">selected</c:if>>N</option>
				</select>
				</span>
			</a>
				</c:otherwise>
			</c:choose>
			
			</c:if>
			<c:if test="${field.name == 'contentTemplateDocument'}">
			<div class="smsEdit">
				<span class="" onclick="showDialog()"><image title="Property" src="<%=basePath%>ui/css/images/editor/property.gif"/></span>
				<!--<span class=""><image title="Today" src="<%=basePath%>ui/css/images/editor/today.gif"/></span>
			--></div>	
				<textarea id="contentTemplateDocument" name="contentTemplateDocument" value="<c:out value="${record.contentTemplateDocument}"/>" dataType="Require" maxLength="1000" style="width:98%" rows="8" require="true"><c:out value="${record.contentTemplateDocument}"/></textarea><font color='red'>*</font>
			</c:if>
		</td>
	  </tr>
	</c:forEach>
   </tbody>
</table>
<div class="form-actions nobg fluid">
   <button type="button" class="btn <%=TABLE_COLOR%>" onclick="submitform();"><fmt:message key="Save"/></button>
   <button type="button" onclick="window.location.href='templatemglist.jsp?objectName=TemplateMG&objectEvent=Query&contentType=<c:out value="${param.contentType}"/>'" class="btn default"><fmt:message key="Back"/></button>                              
</div>
</form>

<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>