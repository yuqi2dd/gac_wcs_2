
<%
	String TABLE_COLOR = "blue"; //green red blue yellow purple 
	String PAGE_TITLE = "Model Type";
%>
<%@ include file="/basepage/module/datalist_header.jsp"%>
<script language="JavaScript"
	src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>

<script>
 	var TABLE_NAME = "<fmt:message key="AccountEventCode" />";

   function submitform()
   {	
		var rules = {
 			   formName:'form1',
 				eventKey:{minLength: 1,maxLength:50,type:"id"},
 				mainEventType:{minLength: 1,maxLength:10,type:"int"},
 				subEventType:{minLength: 1,maxLength:10,type:"int"},
 				amountCode:{minLength: 1,maxLength:10,type:"int"},
 				mainEventDec:{maxLength:50,type:"string"},
 				subEventDec:{maxLength:50,type:"string"},
 				amountDec:{maxLength:50,type:"string"}
			  };
		validateForm(rules,"net.atos.wcs.entity.accountEventCode.AccountEventCode","eventKey"); 
   }
     
</script>
<style>
.inputTexd {
	width: 220px;
}
</style>
<form name="form1" id="form1"
	action="accEventCodeviews.jsp?objectName=AccountEventCode&objectEvent=Add"
	method="post">
	<table class="dataTable table-border">
		<tbody>
			<tr>
				<td  class="tdTitle"><fmt:message key="eventKey" /></td>
				<td><input type="text" class="inputTexd"
					name="eventKey" id="eventKey" value="" maxlength="100" onkeyup="this.value = this.value.toUpperCase();"/><span
					style="color: red;">*</span>
				</td>
			</tr>
			<tr>
				<td class="tdTitle"><fmt:message key="mainEventType" /></td>
			    <td ><input type="text" class="inputTexd"
					name="mainEventType" id="mainEventType" value="" maxlength="10"><span
					style="color: red;">*</span>
				</td>			
			</tr>
			<tr>
				<td class="tdTitle"><fmt:message key="mainEventDec" /></td>
			    <td><input type="text" class="inputTexd"
					name="mainEventDec" id="mainEventDec" value="" maxlength="50">
				</td>
			</tr>
			<tr>
				<td class="tdTitle"><fmt:message key="subEventType" /></td>
			     <td><input type="text" class="inputTexd"
					name="subEventType" id="subEventType" value="" maxlength="10"><span
					style="color: red;">*</span>
				</td>
			</tr>
			<tr>
				<td class="tdTitle"><fmt:message key="subEventDec" /></td>
			    <td><input type="text" class="inputTexd"
					name="subEventDec" id="subEventDec" value="" maxlength="50">
				</td>
			</tr>
			<tr>
				<td class="tdTitle"><fmt:message key="amountCode" /></td>
			    <td><input type="text" class="inputTexd"
					name="amountCode" id="amountCode" value="" maxlength="10"><span
					style="color: red;">*</span>
				</td>
			</tr>
			<tr>
				<td class="tdTitle"><fmt:message key="amountDec" /></td>
			    <td><input type="text" class="inputTexd"
					name="amountDec" id="amountDec" value="" maxlength="50">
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
			onclick="window.location.href='accEventCodelists.jsp?objectName=AccountEventCode&objectEvent=ViewList'"
			class="btn <%=TABLE_COLOR%>">
			<fmt:message key="Back" />
		</button>
	</div>
</form>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp"%>
<script>


//CharMode函数 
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
	if (sPW.length<=8) 
		return 0; //密码太短 
	Modes=0; 
	for (i=0; i<sPW.length; i++)
	{ 
		//测试每一个字符的类别并统计一共有多少种模式. 
		Modes|=CharMode(sPW.charCodeAt(i)); 
	} 
	return bitTotal(Modes); 
} 

//当用户放开键盘或密码输入框失去焦点时,根据不同的级别显示不同的颜色 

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