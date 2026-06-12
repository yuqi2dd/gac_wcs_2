
<%
	String TABLE_COLOR = "blue"; //green red blue yellow purple 
	String PAGE_TITLE = "Model Type";
%>
<%@ include file="/basepage/module/datalist_header.jsp"%>
<script language="JavaScript"
	src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>

<script>

	var CATEGORY_T = "<c:out value="${thisObj.dsMeta.showName}" />";
 	var TABLE_NAME = "<fmt:message key="personalInfo"/>";
 	
 	 	 function submitForm()
{		
		var rules = {
 				  formName:'form1',
 				  userNameCn:{minLength:1,maxLength: 255,type:"string"},
 				  userNameEn:{minLength:0,maxLength: 255,type:"string"},
 				  employeeNum:{minLength:1,maxLength: 20,type:"id"},
 				  employeeIdNum:{minLength:1,maxLength: 18,type:"string"},
 				  phoneNum:{minLength:0,maxLength: 20,type:"int"},
 				  phoneExtNum:{minLength:0,maxLength: 8,type:"int"},
 				  loginS:{minLength:1,maxLength: 10,type:"int"},
 				  loginE:{minLength:1,maxLength: 10,type:"int"},
 				  //repeate:{minLength:0,maxLength: 50,type:"string"},
			  };
		validateForm(rules,"","");  
}
</script>

<form name="form1" id="form1"
	action="userviews.jsp?objectName=User&objectEvent=Update&userId=<c:out value="${user.userId}"/>"
	 method="post">
	<table class="dataTable table-border">
		<tbody>

			<tr>
				<td class="tdTitle"><fmt:message key="UserID" /></td>
				<td><c:out value="${user.userId}" />
				</td>
				<td class="tdTitle"><fmt:message key="employeeNum" /></td>
				<td><input type="text"
					value="<c:out value="${user.employeeNum}"/>" name="employeeNum"
					id="employeeNum" maxlength="20">
				</td>
				<!--  <td class="tdTitle"><fmt:message key="OrgID"/></td>
		<td>
		<c:out value="${user.org.orgId}"/>
			
		</td>
	</tr>
	   <tr>
		<td class="tdTitle"><fmt:message key="employeeNum"/></td>
		<td>
			<input type="text" value="<c:out value="${user.employeeNum}"/>" name="employeeNum" maxlength="20">
	
		</td>
		<td class="tdTitle"><fmt:message key="orgName"/></td>
		<td>
			<c:out value="${user.org.orgName}"/>
		</td>
	</tr>-->
			<tr>
				<td class="tdTitle"><fmt:message key="userNameCn" /></td>
				<td><input type="text"
					value="<c:out value="${user.userNameCn}"/>" name="userNameCn"
					id="userNameCn" maxlength="255">
				</td>
				<td class="tdTitle"><fmt:message key="userNameEn" /></td>
				<td><input type="text"
					value="<c:out value="${user.userNameEn}"/>" name="userNameEn"
					id="userNameEn" maxlength="255">
				</td>
			</tr>
			<tr>
				<td class="tdTitle"><fmt:message key="employeeIdNum" /></td>
				<td colspan="3"><input type="text"
					value="<c:out value="${user.employeeIdNum}"/>" name="employeeIdNum"
					id="employeeIdNum" maxlength="18">
				</td>
				<!--  <td class="tdTitle"><fmt:message key="salaryClass"/></td>
		<td>
			<input type="text" value="<c:out value="${user.salaryClass}"/>" name="salaryClass" maxlength="10">
		</td>-->
			</tr>
			<tr>
				<td class="tdTitle"><fmt:message key="phoneNum" /></td>
				<td><input type="text"
					value="<c:out value="${user.phoneNum}"/>" name="phoneNum"
					id="phoneNum" maxlength="20">
				</td>
				<td class="tdTitle"><fmt:message key="phoneExtNum" /></td>
				<td><input type="text"
					value="<c:out value="${user.phoneExtNum}"/>" name="phoneExtNum"
					id="phoneExtNum" maxlength="8">
				</td>
			</tr>
			<tr>
				<!-- <td class="tdTitle"><fmt:message key="employeeOutName"/></td>
		<td>
			<input type="text" value="<c:out value="${user.employeeOutName}"/>" name="employeeOutName" maxlength="45">
		</td>-->
				<td class="tdTitle"><fmt:message key="joinDate" /></td>
				<!-- onFocus="WdatePicker({lang:'zh_CN'})" -->

				<td><input name="joinDate" type="text" onclick="WdatePicker()"
					class="Wdate" value="<c:out value="${user.joinDate}"/>" readonly>
				</td>
				<td class="tdTitle"><fmt:message key="dimissionDate" /></td>
				<td><input name="dimissionDate" type="text"
					onclick="WdatePicker()" class="Wdate"
					value="<c:out value="${user.dimissionDate}"/>" readonly>
				</td>
			</tr>
			<!--  <tr>
		<td class="tdTitle"><fmt:message key="dimissionDate"/></td>
		<td>
			<input name="dimissionDate" type="text" onclick="WdatePicker()" class="Wdate" value="<c:out value="${user.dimissionDate}"/>" readonly>
		</td>
		<td class="tdTitle"><fmt:message key="nativePlace"/></td>
		<td>
			<input type="text" value="<c:out value="${user.nativePlace}"/>" name="nativePlace" maxlength="30">
			
		</td>
	</tr>
	 <tr>
		<td class="tdTitle"><fmt:message key="memo"/></td>
		<td>
		<textarea value="<c:out value="${user.memo}"/>" name="memo" rows="8" cols="60" onpropertychange="if(value.length>150) value=value.substr(0,150)" ></textarea>
		</td>
		<td class="tdTitle"><fmt:message key="kpiResult"/></td>
		<td>
			<input type="text" value="<c:out value="${user.kpiResult}"/>" name="kpiResult" maxlength="20">
		</td>
	</tr>-->
			<tr>
				<!--  <td class="tdTitle"><fmt:message key="mlId"/></td>
		<td>
			<%-- <input type="text" value="<c:out value="${user.mlId}"/>" name="mlId"> --%>
			<select id="List" name="mlId"  class="selectsize" > 
				  <c:forEach var="mlId" items="${user.mlId}" varStatus="vt">
				 
                 <option  value="<c:out value="${mlId}"/>" ><c:out value="${mlId}"/></option>  
                  
                 </c:forEach> 
                
                 </select>
		</td>-->
				<td class="tdTitle"><fmt:message key="loginS" /></td>
				<td><input type="text" value="<c:out value="${user.loginS}"/>"
					name="loginS" id="loginS" maxlength="22">
				</td>
				<td class="tdTitle"><fmt:message key="loginE" /></td>
				<td><input type="text" value="<c:out value="${user.loginE}"/>"
					name="loginE" id="loginE" maxlength="22">
				</td>
			</tr>
			
			<tr>
				<td class="tdTitle"><fmt:message key="pwdDteS" /></td>
				<td><input name="pwdDteS" type="text"
					onclick="WdatePicker()" class="Wdate"
					value="<c:out value="${user.pwdDteS}"/>" readonly>
				</td>
				<td class="tdTitle"><fmt:message key="pwdDteE" /></td>
				<td><input name="pwdDteE" type="text"
					onclick="WdatePicker()" class="Wdate"
					value="<c:out value="${user.pwdDteE}"/>" readonly>
				</td>
			</tr>

			<tr>
				<!-- <td class="tdTitle"><fmt:message key="loginE"/></td>
		<td>
			<input type="text" value="<c:out value="${user.loginE}"/>" name="loginE" maxlength="22">
		</td> -->
				<td class="tdTitle"><fmt:message key="haltCode" /></td>
				<td ><select id="List" name="haltCode"
					class="selectsize">
						<option value="Y"
							<c:if test="${user.haltCode=='Y'}">selected="selected"</c:if>>Y</option>
						<option value="N"
							<c:if test="${user.haltCode=='N'}">selected="selected"</c:if>>N</option>
				</select>
				</td>
				<td class="tdTitle"><fmt:message key="userType" /></td>
				<td><select id="userType" name="userType"
					class="selectsize">
						<option value="0"
							<c:if test="${user.userType=='0'}">selected="selected"</c:if>><fmt:message key="userType.0" /></option>
						<option value="1"
							<c:if test="${user.userType=='1'}">selected="selected"</c:if>><fmt:message key="userType.1" /></option>
				</select>
				</td>
			</tr>
			<!-- <tr>
		<td class="tdTitle"><fmt:message key="haltReason"/></td>
		<td>
			<select id="List" name="haltReason"  class="selectsize" > 
				  <c:forEach var="haltReason" items="${user.haltReason}" varStatus="vt">
				 
                 <option  value="<c:out value="${haltReason}"/>" ><c:out value="${haltReason}"/></option>  
                  
                 </c:forEach> 
                
                 </select>
		</td>
		<td class="tdTitle"><fmt:message key="haltDate"/></td>
		<td>
			<input type="text" class="Wdate" value="<c:out value="${user.haltDate}"/>" name="haltDate" onclick="WdatePicker()" readonly>
		 
		</td>
	</tr>
	<tr>
		<td class="tdTitle"><fmt:message key="lstLoginTime"/></td>
		<td>
			<c:out value="${user.lstLoginTime}"/>
		</td>
		<td class="tdTitle"><fmt:message key="callName"/></td>
		<td>
			<input type="text" value="<c:out value="${user.callName}"/>" name="callName"  maxlength="20">
		</td>
	</tr> -->
			
			<tr>
				<td class="tdTitle"><fmt:message key="memo" /></td>
				<td colspan="3"><textarea value="<c:out value="${user.memo}"/>"
						name="memo" rows="8" cols="60"
						onpropertychange="if(value.length>150) value=value.substr(0,150)"></textarea>
				</td>
			</tr>
			<tr>
				<td class="tdTitle"><fmt:message key="password" /></td>
				<td colspan="3"><a href="changePassword.jsp?objectName=User&objectEvent=PersonalDetail&userId=<c:out value="${user.userId}"/>"><fmt:message key='changepassword'/></a>
				</td>
			</tr>
		</tbody>
	</table>
	<div class="form-actions">
		<button type="button" onclick="submitForm();"
			class="btn <%=TABLE_COLOR%>">
			<fmt:message key="Save" />
		</button>
		<button type="button"
			onclick="window.location.href='userlists.jsp?objectName=User&objectEvent=ViewList&orgId=<c:out value="${user.org.orgId}"/>'"
			class="btn default">
			<fmt:message key="Back" />
		</button>
	</div>
</form>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp"%>

