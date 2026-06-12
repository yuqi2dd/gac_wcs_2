
<%
	String TABLE_COLOR = "blue"; //green red blue yellow purple 
	String PAGE_TITLE = "Model Type";
%>
<%@ include file="/basepage/module/datalist_header.jsp"%>
<script language="JavaScript"
	src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>

<script>
 	var TABLE_NAME = "<fmt:message key="AgentPhone" />";
 	
 	function validateFormNew(rules,className, pkField){
		if(!validateField(rules))
			return false;
	    validatePhoneNo(rules);
		
   }

 	 function submitform()
     {	
 		form1.submit();
 	}
     
</script>
<style>
.inputTexd {
	width: 220px;
}
</style>
<form name="form1" id="form1"
	action="phoneCategoryList.jsp?objectName=AgentPhone&objectEvent=AddPhoneCategory"
	method="post">
	<table class="dataTable table-border">
		<tbody>
			<tr>
				<td width="10%" class="tdTitle"><fmt:message key="AgentPhone.phoneNo" /></td>
				<td  width="40%">
				<select style="width:160px" id="phone" name="phone" size=1 class="select">
			   		  <c:forEach items="${agentPhonelist}" var="phonelist">
						<option value="<c:out value="${phonelist['phone_No']}"/>">
						<c:out value="${phonelist['phone_No']}"/></option>
					</c:forEach>
 		       </select><span	style="color: red;">*</span>
				</td>
			</tr>
			<tr>
				<td class="tdTitle"><fmt:message key="taskCategoryId" /></td>
				<td>
			         <select style="width:160px" id="category" name="category" size=1 class="select">
			   		  <c:forEach items="${listCategory}" var="codelist">
						<option value="<c:out value="${codelist['task_category_id']}"/>"><c:out value="${codelist['task_category_name_cn']}"/></option>
					</c:forEach>
 		       </select>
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
			onclick="window.location.href='phoneCategoryList.jsp?objectName=AgentPhone&objectEvent=PhoneCategoryList'"
			class="btn <%=TABLE_COLOR%>">
			<fmt:message key="Back" />
		</button>
	</div>
</form>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp"%>
<script>


//CharMode鍑芥暟 
//娴嬭瘯鏌愪釜瀛楃鏄睘浜庡摢涓�绫�. 
function CharMode(iN)
{ 
	if (iN>=48 && iN <=57) //鏁板瓧 
		return 1; 
	if (iN>=65 && iN <=90) //澶у啓瀛楁瘝 
		return 2; 
	if (iN>=97 && iN <=122) //灏忓啓 
		return 4; 
	else 
		return 8; //鐗规畩瀛楃 
} 

//bitTotal鍑芥暟 
//璁＄畻鍑哄綋鍓嶅瘑鐮佸綋涓竴鍏辨湁澶氬皯绉嶆ā寮� 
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

//checkStrong鍑芥暟 
//杩斿洖瀵嗙爜鐨勫己搴︾骇鍒� 

function checkStrong(sPW)
{ 
	if (sPW.length<=8) 
		return 0; //瀵嗙爜澶煭 
	Modes=0; 
	for (i=0; i<sPW.length; i++)
	{ 
		//娴嬭瘯姣忎竴涓瓧绗︾殑绫诲埆骞剁粺璁′竴鍏辨湁澶氬皯绉嶆ā寮�. 
		Modes|=CharMode(sPW.charCodeAt(i)); 
	} 
	return bitTotal(Modes); 
} 

//褰撶敤鎴锋斁寮�閿洏鎴栧瘑鐮佽緭鍏ユ澶卞幓鐒︾偣鏃�,鏍规嵁涓嶅悓鐨勭骇鍒樉绀轰笉鍚岀殑棰滆壊 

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