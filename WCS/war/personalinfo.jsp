
<%
	String TABLE_COLOR = "blue"; //green red blue yellow purple 
	String PAGE_TITLE = "Model Type";
%>
<%@ include file="/basepage/module/datalist_header.jsp"%>
<script>
	var CATEGORY_T = "<c:out value="${thisObj.dsMeta.showName}" />";
	var TABLE_NAME = "<c:out value="${thisObj.dsMeta.showName}:${userId}" />";

	$(document).ready(function() {
		var phone = <c:out value="${user.phoneNum}"/>+"";
		var reg = new RegExp("^[0-9]*$");
		if(!reg.test(phone)){
			alert("<fmt:message key="noticeChanPhone"/>!");
		}else if(phone.length != 11){
			alert("<fmt:message key="noticeChanPhone"/>!");
		}
	})
</script>

<form name="form1"
	action=""
	onsubmit="" method="post">

	<table class="dataTable table-border">
		<tbody>

			<tr>
				<td class="tdTitle" width="10%"><fmt:message key="UserID" />
				</td>
				<td width="40%"><c:out value="${user.userId}" /></td>
				<td width="10%" class="tdTitle"><fmt:message
						key="employeeIdNum" />
				</td>
				<td width="40%"><c:out value="${user.employeeIdNum}" /></td>
			</tr>
			<tr>
				<td class="tdTitle"><fmt:message key="userNameCn" />
				</td>
				<td><c:out value="${user.userNameCn}" /></td>
				<td class="tdTitle"><fmt:message key="userNameEn" />
				</td>
				<td><c:out value="${user.userNameEn}" /></td>
			</tr>


			<tr>
				<td class="tdTitle"><fmt:message key="phoneNum" />
				</td>
				<td><c:out value="${user.phoneNum}" />
                    <a href="changePhone.jsp?objectName=User&objectEvent=PersonalDetail&userId=<c:out value="${username}"/>"><fmt:message key='modify'/></a>
                </td>
				<td class="tdTitle"><fmt:message key="phoneExtNum" />
				</td>
				<td><c:out value="${user.phoneExtNum}" /></td>
			</tr>
			<tr>
				<td class="tdTitle"><fmt:message key="joinDate" />
				</td>
				<td><c:out value="${user.joinDate}" /></td>
				<td class="tdTitle"><fmt:message key="dimissionDate" />
				</td>
				<td><c:out value="${user.dimissionDate}" /></td>
			</tr>
			<tr>
				<td class="tdTitle"><fmt:message key="loginS" />
				</td>
				<td><c:out value="${user.loginS}" /></td>
				<td class="tdTitle"><fmt:message key="loginE" />
				</td>
				<td><c:out value="${user.loginE}" /></td>
			</tr>
			<tr>
				<td class="tdTitle"><fmt:message key="pwdDteS" />
				</td>
				<td><c:out value="${user.pwdDteS}" /></td>
				<td class="tdTitle"><fmt:message key="pwdDteE" />
				</td>
				<td><c:out value="${user.pwdDteE}" /></td>
			</tr>
			<tr>
				<td class="tdTitle"><fmt:message key="lstLoginTime" />
				</td>
				<td colspan="3"><c:out value="${user.lstLoginTime}" /></td>
			</tr>
			
			<tr>
				<td class="tdTitle"><fmt:message key="PositionName" />
				</td>
				<td colspan="3" style="word-break:break-all;word-wrap:break-word;">
					<c:forEach var="position" items="${user.positions}">
						<c:out value="${position.positionName}" />
					</c:forEach></td>
			</tr>
			<tr><td class="tdTitle"><fmt:message key="password" /></td>
				<td colspan="3" style="word-break:break-all;word-wrap:break-word;">
				<a href="noticePwd.jsp?objectName=User&objectEvent=PersonalDetail&userId=<c:out value="${username}"/>"><fmt:message key='changepassword'/></a>
				</td>
			</tr>
			

		</tbody>
	</table>
	

	<%@ include file="/basepage/module/datalist_footer_nopage.jsp"%>


		