<%@ page language="java" import="java.util.*" pageEncoding="GBK"%>
<%@page import="workbench.core.java.util.WorkbenchConfig"%>
 <%@include file="base/web_engine.jsp" %> 
<fmt:setLocale value='zh_CN'/>

<%
       // String language=request.getParameter("language");
        String language="zh_CN";
		String path = request.getContextPath();

		String basePath = request.getScheme() + "://" + request.getServerName()
				+ ":" + request.getServerPort() + path + "/";
		String version = WorkbenchConfig.getVersion();	
		 // out.println("version: "+version);		
		
%>


<!DOCTYPE html>
<html>
  <head>
    <title><fmt:message key="Login"/></title>
 	<link type="text/css" rel="stylesheet" href="ui/css/login/css/login.css"></link>
	<script src="<%=basePath%>base/js/callcenter.js" type="text/javascript"></script>
	<script src="<%=basePath%>ui/scripts/jquery-min.js" type="text/javascript"></script>
	<script id="clobscript" type="text/javascript" src="<%=basePath%>base/js/clobs/clobs.js?id=gacsofinco&i=9&v=1&20140326"></script>
	<script src="<%=basePath%>base/js/aes/aes.js" type="text/javascript"></script>
	<script src="<%=basePath%>base/js/aes/pad-zeropadding-min.js" type="text/javascript"></script>
	<script>
		var flagT = true;
		var totalNum = 180;
		$(document).ready(function() {
			$.ajax({
				type:"POST",
				async: false,
				url:"<%=basePath%>base/ajaxpage.jsp?objectName=Login&objectEvent=GetVildCodeFlag",
				success:function(result){
					result = result.replace(/\r\n/g,'');
					if(result == "N") {
						$("tr.showVlid").hide();
					}
				}
			});

			$("#getVildCode").click(function() {
				if (flagT){
					var data={
						username: $("#usernameShow").val()
					};
					$.ajax({
						type:"POST",
						async: false,
						data: data,
						url:"<%=basePath%>base/ajaxpage.jsp?objectName=Login&objectEvent=GetVildCode",
						success:function(result){
							result = result.replace(/\r\n/g,'');
							if (result == "Y") {
								chengeviyfValue();
							}else{
								alert("验证码获取失败，请联系管理员！");
							}
						}
					});
				}
			});
		});

		function chengeviyfValue(){
            $("#getVildCode").val("剩余("+totalNum+")秒");
            if (totalNum == 0) {//时间到了 没有值，清空session中保存的验证码
                $("#getVildCode").val("获取验证码");
                $('#getVildCode').attr("disabled",false);
                $.ajax({
                    type:"POST",
                    async: false,
                    url:"<%=basePath%>base/ajaxpage.jsp?objectName=Login&objectEvent=RemoveVildCode",
                    success:function(result){
                        alert("验证码已失效，请重新点击获取！");
                    }
                });
                totalNum = 180;
                flagT = true;
                return;
            }else {
                flagT = false;//当totalNum的值不等于0时，不让在点击发送按钮
                $('#getVildCode').attr("disabled",true);

            }
            totalNum--;
            setTimeout("chengeviyfValue()",1000);
		}

	function login(){
		var userName = $("#usernameShow").val();
		var password = $("#password").val();
		var verificationCode = $("#verificationCode").val();
		for(var i=0;i<userName.length;i++){
			if(!checkInputChar(userName.charAt(i), "用户名中")){
				return false;
			}
		}


		for(var i=0;i<verificationCode.length;i++){
			if(verificationCode.charCodeAt(i)<48 || verificationCode.charCodeAt(i)>57){
				alert("验证码只能输入数字");
				return false;
			}
		}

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

		userName = encrypt(userName,key_S,iv_S);
		password = encrypt(password,key_S,iv_S);
		// $("#username").removeAttr("maxlength");
		$("#password").removeAttr("maxlength");
		$("#username").val(userName);
		$("#password").val(password);

		return true;
	}

	function checkInputChar(char, inputName){
		var reg = RegExp(/\s/);
		if("<"==char){
			alert(inputName + "输入的字符'<'非法");
		}else if(">"==char){
			alert(inputName + "输入的字符'>'非法");
		}else if('"'==char){
			alert(inputName + "输入的字符'" + '"' + "'非法");
		}else if("'"==char){
			alert(inputName + '输入的字符"' + "'" + '"非法');
		}else if("&"==char){
			alert(inputName + "输入的字符'&'非法");
		}else if("#"==char){
			alert(inputName + "输入的字符'#'非法");
		}else if(reg.test(char.toString())){
			alert(inputName + "输入的空格非法");
		}else{
			return true;
		}
		return false;
	}

	//ASE128加密
	function encrypt(data,key_S,iv_S){
		var key  = CryptoJS.enc.Latin1.parse(key_S);
		var iv   = CryptoJS.enc.Latin1.parse(iv_S);
		return CryptoJS.AES.encrypt(data, key, {iv:iv,mode:CryptoJS.mode.CBC,padding:CryptoJS.pad.ZeroPadding}).toString();
	}
	logout();
	</script>
  </head>
  
  <body class="login">
		<form name="form1" id="form1" action="quietLogon.jsp?objectName=Login&objectEvent=QuietLogon&actionType=doLogin" method="post">
		<input type="hidden" name="FV_REDIRECT" value="./index.jsp"/>
		<div class="top"></div>
		<div class="welcome">
			<table class="logintable" align="center">
				<tr>
					<td colspan="2" class="logo"></td>
				</tr>
				<tr>
					<td class="des"><fmt:message key="UserID"/></td>
					<td><input type="text" placeholder="Enter your name" id="usernameShow" value="" maxlength="18"/>
                        <input type="hidden" id="username" name="username"/>
					<c:if test="${validateResult == 'false'}"><br/><font color="red"><fmt:message key="loginControlFail" /></font></c:if>
					</td>
				</tr>
				<tr>
					<td class="des"><fmt:message key="password"/></td>
					<td><input type="password" placeholder="Password" id="password" name="password" value="" maxlength="18"/></td>
				</tr>
				<tr class="showVlid">
					<td class="des"><fmt:message key="verificationCode"/></td>
					<td>
						<input type="text" placeholder="Verification Code" id="verificationCode" name="verificationCode" value="" maxlength="6"/>&nbsp;
						<input type="button" id="getVildCode" name='getVildCode' value="获取验证码" />

					</td>
				</tr>
				<tr>
					<td colspan="2" class="btn" style="color:#026FAC"><fmt:message key="language"/>
					<select name="language">
						<option value="zh_CN"><fmt:message key="zh_cn"/></option>
						<option value="en_EN">English</option>
					</select>
					<input type="submit" onclick="return login()" value=" "/></td>
				</tr>
			</table>
		</div>
		</form>
	</body>
</html>
  
