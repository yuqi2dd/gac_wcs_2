<%@ include file="/basepage/module/datalist_header.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>

<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
<script>
	var CATEGORY_T = "<c:out value="${thisObj.dsMeta.showName}" />";
 	var TABLE_NAME = "<c:out value="${thisObj.dsMeta.showName}" />";
</script>
<script>
	jQuery(function(){
		$("#reView").click(function() {
			var chkids = ""
			var flag = false;
			$(":checkbox").each(function() {
				if ($(this).attr("checked") == "checked") {
					chkids +=$(this).val()+",";
				}
			});
			if(chkids==""){
				alert("<fmt:message key="SelectCheckRecord"/>");
			}else{
				if (confirm("<fmt:message key="IsCheck"/>")) {
					var params = "&entryId="+chkids;
					window.location = "writeoffRecorded.jsp?objectName=RepayEntryWriteOff&objectEvent=UpdRepay"+params;
		        }
			}
		});
})

	</script>

<body>
<table class="dataTable table-striped table-hover">
	<thead>
		<tr>
		    <th>
		     	<fmt:message key="Operation"/>
		    </th>
	    <c:set var="_fields" value="${thisObj.dsMeta.visibleListableFields}" />
	    	<th><fmt:message key="CaseSum.contractNo"/></th>
	    	<th><fmt:message key="customerName"/></th>
	    <c:forEach var="_hdr" items="${_fields}">
			<th><c:out value="${_hdr.showName}" /></th>
		</c:forEach>
		</tr>
	</thead>
	<tbody>
	<c:forEach var="_row" items="${thisObj.pager.pageData}" varStatus="vt">
		<tr>
			<td>
				<input type='checkbox' name='chkTaskid' title="<c:out value="${_row[0][thisObj.dsMeta.pkField]}" />" alt="<c:out value="${_row[0][thisObj.dsMeta.pkField]}" />" value="<c:out value="${_row[0][thisObj.dsMeta.pkField]}" />">
			</td>
			<td NOWRAP="true">
					<c:out value="${_row[1]}" />
			</td>
			<td NOWRAP="true">
					<c:out value="${_row[2]}" />
			</td>
			<c:forEach var="_hdr" items="${_fields}">
				<td NOWRAP="true">
				<c:choose>
					<c:when test="${_hdr.name == 'remark'}">
						<script>
						var cmsRemark =  "<c:out value="${_row[0][_hdr.name]}" />" ;
						if(cmsRemark.length>15){
							document.write("<div title=\""+ cmsRemark +"\">"+ cmsRemark.substring(0,15)+"..." +"</div>");
						}else{
							document.write("<div title=\""+ cmsRemark +"\">"+ cmsRemark +"</div>");
						}
					</script>
					</c:when>
    				<c:otherwise><c:out value="${_row[0][_hdr.name]}" /></c:otherwise>
				</c:choose>
				</td>
			</c:forEach>
		</tr>
	</c:forEach>
</tbody>
</table>
<%@ include file="/basepage/module/datalist_footer.jsp" %>
<button id="reView" type="button" class="btn" ><fmt:message key="Check"/></button>
<script>
	      jQuery(document).ready(function() {    
	    	  
	    	 if(""!="<c:out value="${mes}"/>"){
	    		 alert("<fmt:message key="interest.is.being.applied"/>");
	    	 }
	    	  
	         var t = "<c:out value="${type}"/>";
	         if(t=="save"){
	         	parent.closeDialog();
	         }
	      });
	    </script>
</body>
</html>