<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model Type";
 	
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<%@page contentType="text/html;charset=GBK" %>
<script>

	var CATEGORY_T = "<c:out value="${thisObj.dsMeta.showName}" />";
 	var TABLE_NAME = "<c:out value="${thisObj.dsMeta.showName}:${record[thisObj.dsMeta.nameField]}" />";
</script>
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
 
 function onSubmit(){
	var cId = $('input[name="contentTemplateId"]').val();
	var cName = $('input[name="contentTemplateName"]').val();
	var smsContent =  $("#contentTemplateDocument").val();
	var pattern = new RegExp("[~'!@#$%^&*()-+=:]");
	if(jQuery.trim(cId).length!=8){
			alert("请输入8位模块代码！");
			return false;
	}else if(pattern.test(jQuery.trim(cId))){
 			alert("模块代码含非法字符！");
 			return false;
 	}else if(jQuery.trim(cName).length==0||jQuery.trim(cName).length>=30){
 			alert("模块名称不能为空且必须小于30个字符！");
 			return false;
 	}else if(smsContent==null || smsContent==""){
		alert("内容不能为空！");
		return false;
	}else if(getStrLength(smsContent)>=500){
		alert("内容不能超过500个字符！");
		return false;
	}
	return true;
 }
 function getStrLength(str) { 
    var len = str.length; 
    var reLen = 0; 
    for (var i = 0; i < len; i++) {        
        if (str.charCodeAt(i) < 27 || str.charCodeAt(i) > 126) { 
            reLen += 2; 
        } else { 
            reLen++; 
        } 
    } 
    return reLen;    
 }
</script>
<form name="form1" action="templatemgview.jsp?objectName=TemplateMG&objectEvent=Add" method="post" onsubmit="return onSubmit()">
<table class="dataTable table-border">
   <tbody>
   <c:forEach items="${thisObj.dsMeta.visibleAddableFields}" var="field">
      <tr>
      	<c:choose> 
      		<c:when test="${contentType == '1004' && field.name == 'disableFlag' }">
      		<td  />
      		</c:when>
      		<c:otherwise><td class="tdTitle"><c:out value="${field.showName}" /></td></c:otherwise>
      	</c:choose>
		
		<td>
			<c:choose>  
	    		<c:when test="${param.contentType == '1004' && field.name == 'disableFlag' }">
	   			<div style="display:none;" class="smsEdit">
	   				<span>
					<select name="disableFlag" id="disableFlag" autofocus="autofocus" value="<c:out value="${record.disableFlag}"/> ">
					
					<option value="Y" >Y</option>
					<option value="N" selected="selected">N</option>
				</select>
				</span>
				</div>	
				
	    		</c:when>
	    		
	    		<c:when test="${param.contentType == '1003' && field.name == 'disableFlag' }">
	   			<div class="smsEdit">
	   				<span>
					<select name="disableFlag" id="disableFlag" autofocus="autofocus" value="<c:out value="${record.disableFlag}"/> ">
					
					<option value="Y" >Y</option>
					<option value="N" selected="selected">N</option>
				</select>
				</span>
				</div>	
				
	    		</c:when>
	    		<c:when test="${field.name == 'contentType'}">
	   			<div class="smsEdit">
	   				<select style="width:160px" id="contentType" name="contentType" size=1 class="select">
	   					<c:if test="${param.contentType=='1003'}">
		   					<option value="1003"><fmt:message key="1003"/></option>
		   				</c:if>
		   				<c:if test="${param.contentType!='1003'}">
		   					<option value="1004"><fmt:message key="1004"/></option>
	   					</c:if>
	   				</select>
				</div>		
	    		</c:when>
	    		<c:otherwise>
	    		<c:if test="${field.name != 'contentTemplateDocument'}">
					<span class="text-muted">
						<%@ include file="/base/std/field_inputor.inc" %>
					</span>
				</c:if>
				<c:if test="${field.name == 'contentTemplateDocument'}">
					<div class="smsEdit">
						<span class="" onclick="showDialog()"><image title="Property" src="<%=basePath%>ui/css/images/editor/property.gif"/></span>
					</div>	
					<textarea id="contentTemplateDocument" name="contentTemplateDocument" value="<c:out value="${record.contentTemplateDocument}"/>" dataType="Require" maxLength="1000" style="width:98%" rows="8" require="true"><c:out value="${record.contentTemplateDocument}"/></textarea><font color='red'>*</font>
				</c:if>
				</c:otherwise>
    		</c:choose>
		</td>
	  </tr>
	</c:forEach>
   </tbody>
</table>
<div class="form-actions nobg fluid">
   <button type="submit" class="btn <%=TABLE_COLOR%>"><fmt:message key="Save"/></button>
   <button type="button" onclick="window.location.href='templatemglist.jsp?objectName=TemplateMG&objectEvent=Query&contentType=<c:out value="${param.contentType}"/>'" class="btn default"><fmt:message key="Back"/></button>                              
</div>
</form>

<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>