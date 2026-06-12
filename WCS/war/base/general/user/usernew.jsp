
<%
	String TABLE_COLOR = "blue"; //green red blue yellow purple 
	String PAGE_TITLE = "Model Type";
%>
<%@ include file="/basepage/module/datalist_header.jsp"%>
<script language="JavaScript"
	src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>

<script>
	var CATEGORY_T = "<c:out value="${thisObj.dsMeta.showName}" />";
 	var TABLE_NAME = "<fmt:message key="User1" />";
 	 function submitform()
{		
		var rules = {
 				  formName:'form1',
 				  userId:{minLength: 1,maxLength:255,type:"id"},
 				  userNameCn:{minLength:1,maxLength: 255,type:"string"},
 				  userNameEn:{minLength:0,maxLength: 255,type:"string"},
 				  employeeIdNum:{minLength:1,maxLength: 18,type:"string"},
 				  phoneNum:{minLength:0,maxLength: 20,type:"string"},
 				  phoneExtNum:{minLength:0,maxLength: 8,type:"string"},
 				  loginS:{minLength:1,maxLength: 10,type:"int"},
 				  loginE:{minLength:1,maxLength: 10,type:"int"},
 				  pwdDteS:{minLength:1,maxLength: 10,type:"string"},
 				  pwdDteE:{minLength:1,maxLength: 10,type:"string"},
 				  password:{minLength:1,maxLength: 50,type:"string"},
 				  repeate:{minLength:1,maxLength: 50,type:"string"},
			  };
		
		if(!validateField(rules)){
		   return false;
		}
		if($("#password").val()!=$("#repeate").val()){
			alert("<fmt:message key="passwordRepeatError"/>");
			return false;
		}
		var level=checkStrong($("#password").val());
    	if(level<4){
    		alert("<fmt:message key="PWDRemindWindows"/>")
    		return false;
    	}
    	else{
    		form1.submit(); 
    	}
	
}
</script>
<style>
.inputTexd {
	width: 220px;
}
</style>
<form name="form1" id="form1"
	action="userviews.jsp?objectName=User&objectEvent=Add&orgId=<c:out value="${orglist.orgId}"/>"
	method="post">
	<table class="dataTable table-border">
		<tbody>
			<tr>
				<td width="10%" class="tdTitle"><fmt:message key="UserID" /></td>
				<td  width="40%"><input type="text" class="inputTexd"
					name="userId" id="userId" value="" maxlength="255"><span
					style="color: red;">*</span>
				</td>
				<td width="10%" class="tdTitle"><fmt:message key="employeeIdNum" /></td>
				<td  colspan="3"><input type="text" class="inputTexd" value=""
					name="employeeIdNum" id="employeeIdNum" maxlength="18"><span
					style="color: red;">*</span>
				</td>
			</tr>
			<tr>
				<td class="tdTitle"><fmt:message key="userNameCn" /></td>
				<td><input type="text" class="inputTexd" value=""
					name="userNameCn" id="userNameCn" maxlength="255"><span
					style="color: red;">*</span>
				</td>
				<td class="tdTitle"><fmt:message key="userNameEn" /></td>
				<td><input type="text" class="inputTexd" value=""
					name="userNameEn" id="userNameEn" maxlength="255">
				</td>
			</tr>
			<tr>
				<td class="tdTitle"><fmt:message key="phoneNum" /></td>
				<td><input type="text" class="inputTexd" value=""
					name="phoneNum" id="phoneNum" maxlength="20">
				</td>
				<td class="tdTitle"><fmt:message key="phoneExtNum" /></td>
				<td><input type="text" class="inputTexd" value=""
					name="phoneExtNum" id="phoneExtNum" maxlength="8">
				</td>
			</tr>
			<tr>
				<td class="tdTitle"><fmt:message key="joinDate" /></td>
				<!-- onFocus="WdatePicker({lang:'zh_CN'})" -->
				<td><input name="joinDate" class="inputTexd Wdate" type="text"
					onclick="WdatePicker()" class="Wdate" value="" readonly
					id="joinDate">
				</td>
				<td class="tdTitle"><fmt:message key="dimissionDate" /></td>
				<td><input type="text" class="inputTexd Wdate" value=""
					onclick="WdatePicker()" name="dimissionDate" id="dimissionDate">
				</td>
			</tr>
			<tr>
				<td class="tdTitle"><fmt:message key="loginS" /></td>
				<td><input type="text" value="" class="inputTexd "
					name="loginS" id="loginS" maxlength="22"><span
					style="color: red;">*</span>
				</td>
				
				<td class="tdTitle"><fmt:message key="loginE" /></td>
				<td><input type="text" value="" class="inputTexd" name="loginE"
					id="loginE" maxlength="22"><span style="color: red;">*</span>
				</td>
			</tr>
			
			<tr>
				<td class="tdTitle"><fmt:message key="pwdDteS" /></td>
				<td><input name="pwdDteS" class="inputTexd Wdate" type="text"
					onclick="WdatePicker()" class="Wdate" value="" readonly
					id="pwdDteS"><span
					style="color: red;">*</span>
				</td>
				<td class="tdTitle"><fmt:message key="pwdDteE" /></td>
				<td><input name="pwdDteE" class="inputTexd Wdate" type="text"
					onclick="WdatePicker()" class="Wdate" value="" readonly
					id="pwdDteE"><span
					style="color: red;">*</span>
				</td>
			</tr>

			<tr>
				<td class="tdTitle"><fmt:message key="haltCode" /></td>
				<td ><select id="List" name="haltCode"
					class="inputTexd">
						<option value="N">N</option>
						<option value="Y">Y</option>
				</select><span style="color: red;">*</span>
				</td>
				<td class="tdTitle"><fmt:message key="userType" /></td>
				<td><select id="userType" name="userType"
					class="selectsize">
						<option value="0"><fmt:message key="userType.0" /></option>
						<option value="1"><fmt:message key="userType.1" /></option>
				</select>
				</td>
			</tr>
			<tr>
				<td class="tdTitle"><fmt:message key="password" />
				</td>
				<td><input type="password" class="inputTexd" size="40" value=""
					name="password" id="password" onKeyUp="pwStrength(this.value)"
					onBlur="pwStrength(this.value)">
				</td>
				<td colspan="2">
					<table width="300" border="1" bordercolor="#cccccc" height="20">
						<tr bgcolor="#eeeeee">
							<td width="100" id="strength_L"><fmt:message key="strength_L" /></td>
							<td width="100" id="strength_M"><fmt:message key="strength_M" /></td>
							<td width="100" id="strength_H"><fmt:message key="strength_H" /></td>
						</tr>
					</table><fmt:message key="PWDRemind"/></td>
			</tr>
			<tr>
				<td class="tdTitle"><fmt:message key="confirmpassword" /></td>
				<td colspan="3"><input type="password" class="inputTexd" name="repeate"
					id="repeate" maxlength="50"><span style="color: red;">*</span>
				</td>
			</tr>
			<tr>
				<td class="tdTitle"><fmt:message key="memo" /></td>
				<td colspan="3"><textarea value="" rows="8" cols="60"
						name="memo" id="memo"
						onpropertychange="if(value.length>150) value=value.substr(0,150)"></textarea>
				</td>
			</tr>
		</tbody>
	</table>
	<div class="form-actions">
		<button type="button" onclick="submitform();"
			class="btn <%=TABLE_COLOR%>">
			<fmt:message key="Save" />
		</button>
		<button type="button"
			onclick="window.location.href='userlists.jsp?objectName=User&objectEvent=ViewList&orgId=<c:out value="${orglist.orgId}"/>'"
			class="btn default">
			<fmt:message key="Back" />
		</button>
	</div>
</form>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp"%>
<script>


//CharModeå½æ° 
//æµè¯æä¸ªå­ç¬¦æ¯å±äºåªä¸ç±». 
function CharMode(iN)
{ 
	if (iN>=48 && iN <=57) //æ°å­ 
		return 1; 
	if (iN>=65 && iN <=90) //å¤§åå­æ¯ 
		return 2; 
	if (iN>=97 && iN <=122) //å°å 
		return 4; 
	else 
		return 8; //ç¹æ®å­ç¬¦ 
} 

//bitTotalå½æ° 
//è®¡ç®åºå½åå¯ç å½ä¸­ä¸å±æå¤å°ç§æ¨¡å¼ 
function bitTotal(num)
{ 
	modes=0; 
	for (i=0; i<4; i++)
	{ 
		if (num & 1) modes++; 
		num>>>=1; 
	} 
	return modes; 
} 

//checkStrongå½æ° 
//è¿åå¯ç çå¼ºåº¦çº§å« 

function checkStrong(sPW)
{ 
	if (sPW.length<8) 
		return 0; //å¯ç å¤ªç­ 
	Modes=0; 
	for (i=0; i<sPW.length; i++)
	{ 
		//æµè¯æ¯ä¸ä¸ªå­ç¬¦çç±»å«å¹¶ç»è®¡ä¸å±æå¤å°ç§æ¨¡å¼. 
		Modes|=CharMode(sPW.charCodeAt(i)); 
	} 
	return bitTotal(Modes); 
} 

//å½ç¨æ·æ¾å¼é®çæå¯ç è¾å¥æ¡å¤±å»ç¦ç¹æ¶,æ ¹æ®ä¸åççº§å«æ¾ç¤ºä¸åçé¢è² 

function pwStrength(pwd)
{ 
	O_color="#eeeeee"; 
	L_color="#FF0000"; 
	M_color="#FF9900"; 
	H_color="#33CC00"; 
	if (pwd==null||pwd=='')
	{ 
		Lcolor=Mcolor=Hcolor=O_color; 
	} 
	else
	{ 
		S_level = checkStrong(pwd); 
		switch(S_level) 
		{ 
			case 0: 
				Lcolor = Mcolor = Hcolor = O_color; 
			case 1: 
				Lcolor = L_color; 
				Mcolor = Hcolor = O_color; 
				break;
			case 2:
				Lcolor = L_color;
				Mcolor = Hcolor = O_color;
				break;
			case 3:
				Lcolor = Mcolor = M_color; 
				Hcolor = O_color; 
				break; 
			default: 
				Lcolor=Mcolor=Hcolor=H_color; 
		} 
	} 

	document.getElementById("strength_L").style.background=Lcolor; 
	document.getElementById("strength_M").style.background=Mcolor; 
	document.getElementById("strength_H").style.background=Hcolor; 
	return; 
} 

</script>