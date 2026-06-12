<script language="JavaScript">
function setStatus(checkObj,fId){

  var s_objId="s_div_"+fId;
  var h_objId="h_div_"+fId;
   
 if(checkObj.checked)
   {
     
      $(h_objId).style.display = "none";
              
      $(h_objId).style.visibility = "hidden";
      $(s_objId).style.display = "block";
              
      $(s_objId).style.visibility = "visible";
      var eleObj=document.getElementsByName(fId);
     
      if(eleObj!=undefined&&eleObj[0]!=undefined){
          
          eleObj[0].focus();
      
      }
   }
  else{
         $(s_objId).style.display = "none";    
         $(s_objId).style.visibility = "hidden";
         $(h_objId).style.display = "block";     
         $(h_objId).style.visibility = "visible";
  }
  
}
</script>
<c:set var="tables" value="${layout.tables}" />
<c:forEach items="${tables}" var="table">
	
	<c:if test="${table.title != null}">
	<tr class="tableTitle1 "><td colspan="20">
		<img src="/workbench/base/images/common/titledot.gif" width="9" height="6" hspace="10" align="absmiddle">
		<c:out value="${table.title}"/>
	</td></tr>	
	</c:if>
	<c:forEach items="${table.rows}" var="row">
	<tr class="tableContent">
	  <c:forEach items="${row.columns}" var="column">
	  	<c:set var="field" value="${thisObj.dsMeta.fieldsMap[column.fieldName]}" />
	  	<c:choose>
		<c:when test="${column.nameCell}">
		<td class="tableTitle" align="left" colspan="<c:out value="${column.colspan}" />">
			<c:out value="${field.showName}"/><c:if test="${not column.nullable}">
		    <font color="red">*</font></c:if>
		</td>
		</c:when>
		<c:otherwise>
			<td colspan="<c:out value="${column.colspan}" />">
		<c:choose>
		<c:when test="${field.updatable==true}">
			
			<div align="left" id="s_div_<c:out value='${field.name}'/>" style="display:none;visibility:hidden"><%@ include file="field_updator.inc"%></div>
			<div align="left" id="h_div_<c:out value='${field.name}'/>" style="display:block;visibility:visible"><%@ include file="field_viewer.inc"%></div>
			
	
			<div><input type="checkbox" name="<c:out value='${field.name}'/>_checkbox" class="noborder" onclick="setStatus(this,'<c:out value='${field.name}'/>')"></div>
			
		</c:when>
		<c:otherwise>
	
		  <div align="left" id = "<c:out value='${field.name}'/>"><%@ include file="field_viewer.inc"%></div>
		
		</c:otherwise>
		</c:choose>
		</c:otherwise>
		</c:choose>
		</td>
	  </c:forEach>
	</tr>
	</c:forEach>
</c:forEach>