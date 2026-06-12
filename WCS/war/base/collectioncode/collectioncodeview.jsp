<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model Type";
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>

	var CATEGORY_T = "<c:out value="${thisObj.dsMeta.showName}" />";
 	var TABLE_NAME = "<c:out value="${thisObj.dsMeta.showName}:${record[thisObj.dsMeta.nameField]}" />";
</script>
<c:set var="pkValue" value="${record[thisObj.dsMeta.pkField]}" />
<table class="dataTable table-border">
   <tbody>
<c:forEach items="${thisObj.dsMeta.visibleViewableFields}" var="field">
      <tr>
		<td class="tdTitle"><c:out value="${field.showName}" /></td>
		<td>
			<span class="text-muted" id="<c:out value='${field.name}' />">
			<c:out value="${record[field.name]}"/>
			</span>
		</td>
	  </tr>
</c:forEach>
	<tr>
		<td class="tdTitle"><fmt:message key="belongCaseType"/></td>
		<td>
				<span class="text-muted" id="<c:out value='${field.name}' />">
					<input type="checkbox" name="blPhoneColl" value="Y" disabled <c:if test="${record['blPhoneColl']=='Y'}">checked</c:if>><fmt:message key="tfscollectiongroups.TC"/>
					<input type="checkbox" name="blFieldColl" value="Y" disabled <c:if test="${record['blFieldColl']=='Y'}">checked</c:if>><fmt:message key="tfscollectiongroups.FC"/>
					<input type="checkbox" name="blOutsrColl" value="Y" disabled <c:if test="${record['blOutsrColl']=='Y'}">checked</c:if>><fmt:message key="outsourcing"/>
					<input type="checkbox" name="blLitigColl" value="Y" disabled <c:if test="${record['blLitigColl']=='Y'}">checked</c:if>><fmt:message key="lawsuit.law"/>
					<br>
					<input type="checkbox" name="blRepossCol" value="Y" disabled <c:if test="${record['blRepossCol']=='Y'}">checked</c:if>><fmt:message key="blRepossCol"/>
					<input type="checkbox" name="blInfRepair" value="Y" disabled <c:if test="${record['blInfRepair']=='Y'}">checked</c:if>><fmt:message key="infoRepair"/>
					<input type="checkbox" name="blOtherBowl" value="Y" disabled <c:if test="${record['blOtherBowl']=='Y'}">checked</c:if>><fmt:message key="OE_Other"/>
					<input type="checkbox" name="blPreWrtoff" value="Y" disabled <c:if test="${record['blPreWrtoff']=='Y'}">checked</c:if>><fmt:message key="pendingwriteOff"/>
				</span>
		</td>
	</tr>

   </tbody>
</table>
<div class="form-actions">
   <button type="submit" onclick="window.location.href='collectioncodeupdate.jsp?objectName=CollectionCode&objectEvent=PreUpdate&collectionCodeId=<c:out value="${pkValue}"/>'" class="btn <%=TABLE_COLOR%>"><fmt:message key="Edit"/></button>
   <button type="button" onclick="window.location.href='collectioncodelist.jsp?objectName=CollectionCode&objectEvent=Query'" class="btn default"><fmt:message key="Back"/></button>                              
</div>

<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>