<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model Type";
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>

	var CATEGORY_T = "<c:out value="${thisObj.dsMeta.showName}" />";
 	var TABLE_NAME = "<c:out value="${thisObj.dsMeta.showName}:${position.positionId}" />";
</script>
<form name="form1" action="position_org_lists.jsp?objectName=Position&objectEvent=Add&orgId=<c:out value="${orgId}"/>"  method="post">

<table class="dataTable table-border">
   <tbody>
      <tr>
		<td class="tdTitle"><fmt:message key="positionId"/></td>
		<td>
			<input type="text" value="" name="positionId">
		</td>
	</tr>
	   <tr>
		<td class="tdTitle"><fmt:message key="positionName"/></td>
		<td>
			<input type="text" value="" name="positionName">
		</td>
	</tr>
	<tr>
		<td class="tdTitle"><fmt:message key="positionNameEn"/></td>
		<td>
			<input type="text" value="" name="positionNameEn">
		</td>
	</tr>
	 <tr>
		<td class="tdTitle"><fmt:message key="positionDesc"/></td>
		<td>
			<input type="text" value="" name="positionDesc">
		</td>
	</tr>
	<tr>
		<td class="tdTitle"><fmt:message key="positionDescEn"/></td>
		<td>
			<input type="text" value="" name="positionDescEn">
		</td>
	</tr>
	 <tr>
		<td class="tdTitle"><fmt:message key="parentPosition"/></td>
		<td>
			<input type="text" value="" name="parentPosition">
		</td>
	</tr>
	 <tr>
		<td class="tdTitle"><fmt:message key="org"/></td>
		<td>
			<c:out value="${orgId}"/>
		</td>
	</tr>
    <tr>
		<td class="tdTitle"><fmt:message key="assignPattern"/></td>
		<td>
			<select id="List" name="assignPattern"  class="selectsize" > 
                 <option  value="" ></option>  
                 </select>
		</td>
	</tr>
	  <tr>
		<td class="tdTitle"><fmt:message key="phase"/></td>
		<td>
			<select id="List" name="phase"  class="selectsize" > 
                 <option  value="" ></option>  
                  
            </select>
		</td>
	</tr>
	 <tr>
		<td class="tdTitle"><fmt:message key="region"/></td>
		<td>
			<input type="text" value="" name="region">
		</td>
	</tr>
	<tr>
		<td class="tdTitle"><fmt:message key="lmDelegOrgName"/></td>
		<td>
			<input type="text" value="" name="lmDelegOrgName">
		</td>
	</tr>
	<tr>
		<td class="tdTitle"><fmt:message key="lmDelegOrgPhone"/></td>
		<td>
			<input type="text" value="" name="lmDelegOrgPhone">
		</td>
	</tr>
	<tr>
		<td class="tdTitle"><fmt:message key="lmDelegOrgContact"/></td>
		<td>
			<input type="text" value="" name="lmDelegOrgContact">
		</td>
	</tr>
   </tbody>
</table>
<div class="form-actions">
   <button type="submit"  class="btn <%=TABLE_COLOR%>" onclick=""><fmt:message key="Save"/></button>
   
   <button type="button" onclick="window.location.href='position_org_lists.jsp?objectName=Position&objectEvent=OrgListDetail&orgId=<c:out value="${orgId}"/>'" class="btn default"><fmt:message key="Back"/></button>                              
</div>
</form>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>



