<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model Type";
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>

	var CATEGORY_T = "<c:out value="${thisObj.dsMeta.showName}" />";
 	var TABLE_NAME = "<fmt:message key="personalInfo"/>";
</script>
<c:set var="pkValue" value="${record[thisObj.dsMeta.pkField]}" />
<table class="dataTable table-border">
   <tbody>

      <tr>
		<td width=15% class="tdTitle"><fmt:message key="UserID"/></td>
		<td>
			<c:out value="${user.userId}"/>
		</td>
		<td class="tdTitle"><fmt:message key="employeeNum"/></td>
		<td>
			<c:out value="${user.employeeNum}"/>
		</td>
		<!-- <td class="tdTitle"><fmt:message key="OrgID"/></td>
		<td>
			<c:out value="${user.org.orgId}"/>
		</td>
	</tr>
	   <tr>
		<td class="tdTitle"><fmt:message key="employeeNum"/></td>
		<td>
			<c:out value="${user.employeeNum}"/>
		</td>
		<td class="tdTitle"><fmt:message key="orgName"/></td>
		<td>
			<c:out value="${user.org.orgName}"/>
		</td> -->
	</tr>
	 <tr>
		<td width="15%" class="tdTitle"><fmt:message key="userNameCn"/></td>
		<td width="35%">
			<c:out value="${user.userNameCn}"/>
		</td>
		<td width="15%" class="tdTitle"><fmt:message key="userNameEn"/></td>
		<td>
			<c:out value="${user.userNameEn}"/>
		</td>
	</tr>
	 <tr>
		<td class="tdTitle"><fmt:message key="employeeIdNum"/></td>
		<td colspan="3">
			<c:out value="${user.employeeIdNum}"/>
		</td>
		<!--  <td class="tdTitle"><fmt:message key="salaryClass"/></td>
		<td>
			<c:out value="${user.salaryClass}"/>
		</td>-->
	</tr>
	 <tr>
		<td class="tdTitle"><fmt:message key="phoneNum"/></td>
		<td>
			<c:out value="${user.phoneNum}"/>
		</td>
		<td class="tdTitle"><fmt:message key="phoneExtNum"/></td>
		<td>
			<c:out value="${user.phoneExtNum}"/>
		</td>
	</tr>
    <tr>
		<!-- <td class="tdTitle"><fmt:message key="employeeOutName"/></td>
		<td>
			<c:out value="${user.employeeOutName}"/>
		</td> -->
		<td class="tdTitle"><fmt:message key="joinDate"/></td>
		<td>
			<c:out value="${user.joinDate}"/>
		</td>
		<td class="tdTitle"><fmt:message key="dimissionDate"/></td>
		<td>
			<c:out value="${user.dimissionDate}"/>
		</td>
	</tr>
	  <!-- <tr>
		<td class="tdTitle"><fmt:message key="dimissionDate"/></td>
		<td>
			<c:out value="${user.dimissionDate}"/>
		</td>
		<td class="tdTitle"><fmt:message key="nativePlace"/></td>
		<td>
			<c:out value="${user.nativePlace}"/>
		</td>
	</tr>
	 <tr>
		<td class="tdTitle"><fmt:message key="memo"/></td>
		<td>
			<c:out value="${user.memo}"/>
		</td>
		<td class="tdTitle"><fmt:message key="kpiResult"/></td>
		<td>
			<c:out value="${user.kpiResult}"/>
		</td>
	</tr> -->
	 <tr>
		<!-- <td class="tdTitle"><fmt:message key="mlId"/></td>
		<td>
			<c:out value="${user.mlId}"/>
		</td> -->
		<td class="tdTitle"><fmt:message key="loginS"/></td>
		<td>
			<c:out value="${user.loginS}"/>
		</td>
		<td class="tdTitle"><fmt:message key="loginE"/></td>
		<td>
			<c:out value="${user.loginE}"/>
		</td>
	</tr>
	
	<tr>
	<td class="tdTitle"><fmt:message key="pwdDteS"/></td>
		<td>
			<c:out value="${user.pwdDteS}"/>
		</td>
		<td class="tdTitle"><fmt:message key="pwdDteE"/></td>
		<td>
			<c:out value="${user.pwdDteE}"/>
		</td>
	</tr>
	
	<tr>
		<!-- <td class="tdTitle"><fmt:message key="loginE"/></td>
		<td>
			<c:out value="${user.loginE}"/>
		</td> -->
		<td class="tdTitle"><fmt:message key="haltCode"/></td>
		<td >
			<c:out value="${user.haltCode}"/>
		</td>
		<td class="tdTitle"><fmt:message key="userType" /></td>
		<td >
			<c:if test="${user.userType=='0'}"><fmt:message key="userType.0" /></c:if>
			<c:if test="${user.userType=='1'}"><fmt:message key="userType.1" /></c:if>
		</td>
	</tr>
	<!-- <tr>
		<td class="tdTitle"><fmt:message key="haltReason"/></td>
		<td>
			<c:out value="${user.haltReason}"/>
		</td>
		<td class="tdTitle"><fmt:message key="haltDate"/></td>
		<td>
			<c:out value="${user.haltDate}"/>
		</td>
	</tr> -->
	<tr>
		<td class="tdTitle"><fmt:message key="lstLoginTime"/></td>
		<td colspan="3">
			<c:out value="${user.lstLoginTime}"/>
		</td>
		<!-- <td class="tdTitle"><fmt:message key="callName"/></td>
		<td>
			<c:out value="${user.callName}"/>
		</td> -->
	</tr>
   </tbody>
</table>
<div class="form-actions">
   <button type="button" onclick="window.location.href='userupdates.jsp?objectName=User&objectEvent=PreUpdate&userId=<c:out value="${user.userId}"/>'" class="btn <%=TABLE_COLOR%>"><fmt:message key="Edit"/></button>
   <button type="button" onclick="window.location.href='userpositionview.jsp?objectName=User&objectEvent=ViewPosition&userId=<c:out value="${user.userId}"/>'" class="btn <%=TABLE_COLOR%>"><fmt:message key="Position"/></button>
   <button type="button" onclick="window.location.href='userroleview.jsp?objectName=User&objectEvent=ViewRole&userId=<c:out value="${user.userId}"/>'" class="btn <%=TABLE_COLOR%>"><fmt:message key="Role"/></button>
   
   <button type="button" onclick="window.location.href='userlists.jsp?objectName=User&objectEvent=ViewList&orgId=<c:out value="${user.org.orgId}"/>'" class="btn default"><fmt:message key="Back"/></button>                              
</div>

<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>