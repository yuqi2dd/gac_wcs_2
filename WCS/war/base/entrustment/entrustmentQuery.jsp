
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script language="JavaScript" src="<%=basePath%>ui/scripts/validation/validateInput.js"></script>
<script type="text/javascript">
var TABLE_NAME = "<fmt:message key='collectionCaseQuery'/>";
function submitform()
{
if( Validator.Validate(form1,2))
{
form1.submit();
}
}

</script>

<script>
jQuery(function(){
$("#entrustmentSet").click(function() {
var chkids = ""
var flag = false;
$(":checkbox").each(function() {
if ($(this).attr("checked") == "checked") {
if($(this).attr("alt")=="Y"){
flag = true;
}else{
chkids +=$(this).val()+",";
}
}
});
if(flag){
alert("<fmt:message key='entrustmentError'/>");
}else{
var params = "&taskid="+chkids;
openWin("entrustment",params);
}
});
$("#entrustmentCancel").click(function() {
var chkids = ""
var flag = false;
$(":checkbox").each(function() {
if ($(this).attr("checked") == "checked") {
if($(this).attr("alt")=="Y"){
chkids +=$(this).val()+",";
}else{
flag = true;
}
}
});
if(flag){
alert("<fmt:message key='entrustmentCancelError'/>");
}else{
if (confirm("<fmt:message key='sureEntrustmentCancel'/>")) {
var params = "&taskid="+chkids;
var url = "entrustmentlist.jsp?objectName=TaskEntrustment&objectEvent=EntrustmentCancel"
window.location = url+params;
}
}
});

$("#categoryList").hover(function(){
$(this).addClass("selected");
$(this).children("a:eq(0)").addClass("h2-tit");
$(this).children("ul").show();
},function(){
$(this).removeClass("selected");
$(this).children(".tit").removeClass("h2-tit");
$(this).children("ul").hide();
})
})
function openWin(name,params){
parent.showDialog(window,600,300,name,"base/entrustment/entrustmentset.jsp?objectName=TaskEntrustment&objectEvent=PreEntrustment"+params);
}
function goPage(taskId,caseId,categoryId)
{
var url = "taskview.jsp?objectName=TaskManager&objectEvent=QueryTask"
window.location = url + "&taskId="+taskId +"&caseId="+caseId + "&categoryId="+categoryId;
}
function submitData(){
	var tId = $("#taskCategory option:selected").val(); 
	var newTaskCategoryId = "";
	if(tId=="ALL"){
		$("#taskCategory option").each(function(){ //遍历全部option
	        var txt = $(this).val();
	        if(txt != "ALL"){ 		
	        	newTaskCategoryId+=""+txt+",";
	        }
	    });
		if(newTaskCategoryId!=""){
			newTaskCategoryId = newTaskCategoryId.substring(0,newTaskCategoryId.length-1);
			$("#taskCategoryId").val(newTaskCategoryId);
		}
	}else{
		$("#taskCategoryId").val(tId);
	}
	form1.submit();
}
</script>
</head>
<!-- END HEAD -->
<!-- BEGIN BODY -->
<body>

	
				<form name="form1"
					action="entrustmentlist.jsp?objectName=TaskEntrustment&objectEvent=QueryTaskList"
					method="post">
					<input type="hidden" name="taskCategoryId" id="taskCategoryId" value="">
					<table class="dataTable table-striped table-hover table-border">
						<tr>
							<td width="30%" align="right"><fmt:message key='CategoryName'/></td>
							<td width="10%"><select name="taskCategoryType"
								style="width:50" size=1 class="select">
									<option value="=">=</option>
							</select></td>
							<td>
							<select name="taskCategory" id="taskCategory">
								<c:if test="${not empty listcategory}">
									<option value="ALL"></option>
								</c:if>
								<c:forEach items="${listcategory}" var="listcategory">
									<option value="<c:out value="${listcategory.taskCategoryId}"/>"><c:out value="${listcategory.taskCategoryNameCn}"/></option>
								</c:forEach>
							</select>
							</td>
						</tr>
						<tr>
							<td width="30%" align="right"><fmt:message key='telphoneNo'/></td>
							<td width="10%"><select name="phoneNbr"
								style="width:50" size=1 class="select">

									<option value="=">=</option>

									<option value="like">like</option>

							</select></td>
							<td><input name="phoneNbr" value="" maxlength="11" onblur="validInput_Num(this)"/></td>
						</tr>
						
						<tr>
							<td width="30%" align="right"><fmt:message key='VehicleRegistNbr'/></td>
							<td width="10%"><select
								name="vehicleRegistrationNbr"
								style="width:50" size=1 class="select">

									<option value="=">=</option>

									<option value="like">like</option>

									<option value="in">in</option>

							</select></td>
							<td><input name="vehicleRegistrationNbr" value="" maxlength="9" onblur="validInput_CharAndNum(this)"/></td>
						</tr>
						
						<tr>
							<td width="30%" align="right"><fmt:message key='GacBpMain.bpIndividual.nidNbr'/></td>
							<td width="10%"><select
								name="businessPartnerId"
								style="width:50" size=1 class="select">
									<option value="=">=</option>
									<option value="like">like</option>
									<option value="in">in</option>
							</select></td>
							<td><input name="businessPartnerId" value="" maxlength="18" onblur="validInput_CharAndNum(this)"/></td>
						</tr>
						<tr>
							<td width="30%" align="right"><fmt:message key='ContractBp.bpMain.businessPartnerNme'/></td>
							<td width="10%"><select
								name="businessPartnerNme" style="width:50"
								size=1 class="select">
									<option value="=">=</option>
							</select></td>
							<td><input name="businessPartnerNme" value="" maxlength="20" onblur="validInput_GbkAndChar(this)"/></td>
						</tr>

						<tr>
							<td width="30%" align="right"><fmt:message key='contractNo'/></td>
							<td width="10%"><select name="contractNo"
								style="width:50" size=1 class="select">

									<option value="=">=</option>

									<option value="in">in</option>

							</select></td>
							<td><input name="contractNo" value="" maxlength="10" onblur="validInput_CharAndNum(this)"/></td>
						</tr>
						<tr>
							<td width="30%" align="right"><fmt:message key='CaseSumNew.overdueDD'/></td>
							<td width="10%"><select name="dueDate"
								style="width:50" size=1 class="select">

									<option value="=">=</option>

									<option value="in">>=</option>

							</select></td>
							<td><input name="dueDate" value="" /></td>
						</tr>
						<tr>
							<td width="30%" align="right"><fmt:message key='CaseSumNew.overdueDD1'/></td>
							<td width="10%"><select name="dueDate2"
								style="width:50" size=1 class="select">

									<option value="=">=</option>

									<option value="in"><=</option>

							</select></td>
							<td><input name="dueDate2" value="" /></td>
						</tr>
						<tr>
							<td width="30%" align="right"><fmt:message key='CaseSum.paymentStatus'/></td>
							<td width="10%"><select name="op_paymentStatus"
								style="width:50" size=1 class="select">

									<option value="=">=</option>

							</select></td>
							<td><input name="paymentStatus" value="" />

							</td>
						</tr>

						<tr>
							<td width="30%" align="right"><fmt:message key='CaseSumNew.etStatus'/></td>
							<td width="10%"><select name="op_etStatus"
								style="width:50" size=1 class="select">

									<option value="=">=</option>

							</select></td>
							<td><input name="etStatus" value="" /></td>
						</tr>

						<tr>
							<td width="30%" align="right"><fmt:message key='restructureFlag'/></td>
							<td width="10%"><select name="op_balloonResCode"
								style="width:50" size=1 class="select">

									<option value="=">=</option>

							</select></td>
							<td><select name="balloonResCode" size=1
								class="select">
								<option value=""></option>
								<option value="T"><fmt:message key="Yes"/></option>
								<option value="F"><fmt:message key="No"/></option>
							</select></td>
	
							</td>
						</tr>

						<tr>
							<td width="30%" align="right"><fmt:message key='CaseSumNew.ptpResult'/></td>
							<td width="10%"><select name="op_ptpBroken"
								style="width:50" size=1 class="select">
									<option value="=">=</option>
							</select></td>
							<td><select name="ptpBroken" size=1
								class="select">
								<option value=""></option>
								<option value="S"><fmt:message key='S'/></option>
								<option value="B"><fmt:message key='B'/></option>
							</select></td>
						</tr>

						<tr>
							<td width="30%" align="right"><fmt:message key='CaseSum.rentalTerms'/></td>
							<td width="10%"><select name="rentalTerms"
								style="width:50" size=1 class="select">

									<option value="=">=</option>

									<option value="&lt;=">&lt;=</option>

									<option value="&gt;=">&gt;=</option>

							</select></td>
							<td><input name="rentalTerms" value="" />

							</td>
						</tr>

						<tr>
							<td width="30%" align="right"><fmt:message key='CaseSum.rentalUnPaid'/></td>
							<td width="10%"><select name="rentalUnPaid"
								style="width:50" size=1 class="select">

									<option value="=">=</option>

									<option value="&lt;=">&lt;=</option>

									<option value="&gt;=">&gt;=</option>

							</select></td>
							<td><input name="rentalUnPaid" value="" />

							</td>
						</tr>

						<tr>
							<td width="30%" align="right"><fmt:message key='CityRegion'/></td>
							<td width="10%"><select name="regionCodeType"
								style="width:50" size=1 class="select">
									<option value="=">=</option>
							</select></td>
							<td><select name="regionCode" size=1
								class="select">
								<option></option>
								<c:forEach items="${listRegion}" var="listRegion">
									<option value="<c:out value="${listRegion.regionCode}"/>"><c:out value="${listRegion.regionName}"/></option>
								</c:forEach>
							</select></td>
						</tr>

						<tr>
							<td width="30%" align="right"><fmt:message key='Contract.paymentDd'/></td>
							<td width="10%"><select name="od1DueDays"
								style="width:50" size=1 class="select">

									<option value="=">=</option>

									<option value="&lt;=">&lt;=</option>

									<option value="&gt;=">&gt;=</option>

							</select></td>
							<td><input name="od1DueDays" value="" /></td>
						</tr>

						<tr>
							<td width="30%" align="right"><fmt:message key='stateCde'/></td>
							<td width="10%"><select name="stateNme"
								style="width:50" size=1 class="select">

									<option value="=">=</option>

							</select></td>
							<td><input name="stateNme" value="" /></td>
						</tr>
						<tr>
							<td width="30%" align="right"><fmt:message key='isentrustment'/></td>
							<td width="10%"><select name="isentrustmentType"
								style="width:50" size=1 class="select">
									<option value="=">=</option>
							</select></td>
							<td>
								<select name="isentrustment"
								style="width:50" size=1 class="select">
								    <option value="N">N</option>
									<option value="Y">Y</option>
								</select>
							</td>
						</tr>
							<tr>
							<td width="30%" align="right"><fmt:message key='mandataryUser'/></td>
							<td width="10%"><select name="mandataryUser"
								style="width:50" size=1 class="select">
									<option value="in">in</option>
									<option value="=">=</option>
							</select></td>
							<td><input name="mandataryUser" value="" /></td>
						</tr>

						<tr>
							<td colspan='3' align="center"><input type="button" onclick="submitData()"
								width="100" value="<fmt:message key='Query'/>" class="button" />
								<input type="Reset" width="100" value="<fmt:message key='Reset'/>" class="button" /></td>
						</tr>
					</table>
		
	<script>
jQuery(document).ready(function() {
$("#table_title").text(TABLE_NAME);
});
</script>
</form>
</body>
<!-- END BODY -->
</html>


