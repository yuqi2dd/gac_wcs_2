<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model Type";
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>
 	var TABLE_NAME = "<fmt:message key="changepassword"/>";
</script>

<form name="form1" action="personalinfo.jsp?objectName=User&objectEvent=ExpiredPawChange" method="post">

<table class="dataTable table-border">
   <tbody>

      <tr>
		<td class="tdTitle" width="10%"><fmt:message key="UserID"/></td>
		<td width="40%">
			<c:out value="${user.userId}"/>
		</td>
	</tr>
	<tr>
		<td class="tdTitle"><fmt:message key="pwdDteE"/></td>
		<td>
			<c:out value="${user.pwdDteE}"/><c:if test="${param.notice==1}">&nbsp;<span style="font-weight:bold;color: red;"><fmt:message key="changPs"/></span></c:if>
		</td>
	</tr>
	<tr>
		<td class="tdTitle"><fmt:message key="oldpassword"/></td>
		<td><input type="password" value="" size="40" id="oldPassword"></td>
	</tr>
	<tr>
		<td class="tdTitle"><fmt:message key="changepassword"/></td>
		<td><input type="password" value="" size="40" id="password" onKeyUp="pwStrength(this.value)"
					onBlur="pwStrength(this.value)"></td>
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
		<td class="tdTitle"><fmt:message key="confirmPWD"/></td>
		<td>
			<input type="password" id="repeate" >
			<input type="hidden" name="repeatePas" id="repeatePas">
		</td>
	</tr>
	
   </tbody>
</table>
<div class="form-actions">
  <button type="button" class="btn <%=TABLE_COLOR%>" onclick="checkpassword()"><fmt:message key="Save"/></button>
   </div>
</form>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>
<script src="<%=basePath%>base/js/aes/aes.js" type="text/javascript"></script>
<script src="<%=basePath%>base/js/aes/pad-zeropadding-min.js" type="text/javascript"></script>


<script>
function checkpassword()
{
	var repeate = document.getElementById("repeate").value;
    var pwd = document.getElementById("password").value;
    var oldPassword = document.getElementById("oldPassword").value;
    if(pwd == ""||repeate==""||oldPassword==""){
    	alert("<fmt:message key="UserOrPWDEmtry"/>");
    	return false;
    }
    if(pwd != ""){
    	var level=checkStrong(pwd);
    	if(level<4){
    		alert("<fmt:message key="PWDRemindWindows"/>")
    		return false;
    	}
    }
    if(repeate != pwd){
            alert("<fmt:message key="passwordRepeatError"/>");
            return false;
        }
    else{
		var url = '<%=basePath%>base/ajaxpage.jsp?objectName=User&objectEvent=CheckHistoryPaw';
		var userid="<c:out value="${user.userId}"/>";
		var key_S;var iv_S;
		$.ajax({
			type:"POST",
			async: false,
			url:"<%=basePath%>base/ajaxpage.jsp?objectName=Login&objectEvent=GetKeyIv",
			success:function(result){
				result = result.replace(/\r\n/g,'');
				key_S = result.split("-")[0];
				iv_S = result.split("-")[1];
			}
		});
		userid = encrypt(userid,key_S,iv_S);
		repeate = encrypt(repeate,key_S,iv_S);
		oldPassword = encrypt(oldPassword,key_S,iv_S);
		
		// First verify old password
		var verifyUrl = '<%=basePath%>base/ajaxpage.jsp?objectName=User&objectEvent=VerifyOldPassword';
		$.post(verifyUrl,{ userId:userid, oldPassword:oldPassword }, function(verifyResult){
			verifyResult = verifyResult.replace(/\s+/g,"");
			if(verifyResult == "N"){
				alert("<fmt:message key="oldPasswordError"/>");
				return false;
			}
			
			// If old password is correct, proceed with history check
			$.post(url,{ userId:userid, repeate:repeate }, function(result){
			result   =   result.replace(/\s+/g,"");
			if(result == "N"){
				alert("<fmt:message key="newEqualsO"/>");
				return false;
			}
			else
			{	
				var repeatePas = document.getElementById("repeatePas");
				repeatePas.value =repeate;
				form1.submit();
			}
		});
		});
     }
}
//测试某个字符是属于哪一类. 
function CharMode(iN)
{ 
	if (iN>=48 && iN <=57) //数字 
		return 1; 
	if (iN>=65 && iN <=90) //大写字母 
		return 2; 
	if (iN>=97 && iN <=122) //小写 
		return 4;
	else 
		return 8; //特殊字符
} 

//bitTotal函数 
//计算出当前密码当中一共有多少种模式 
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

//checkStrong函数 
//返回密码的强度级别 

function checkStrong(sPW)
{ 
	if (sPW.length<8) 
		return 0; //密码太短 
	Modes=0; 
	for (i=0; i<sPW.length; i++)
	{ 
		//测试每一个字符的类别并统计一共有多少种模式. 
		Modes|=CharMode(sPW.charCodeAt(i)); 
	} 
	return bitTotal(Modes); 
} 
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

//ASE128加密
function encrypt(data,key_S,iv_S){
	var key  = CryptoJS.enc.Latin1.parse(key_S);
	var iv   = CryptoJS.enc.Latin1.parse(iv_S);
	return CryptoJS.AES.encrypt(data, key, {iv:iv,mode:CryptoJS.mode.CBC,padding:CryptoJS.pad.ZeroPadding}).toString();
}
   
</script>

