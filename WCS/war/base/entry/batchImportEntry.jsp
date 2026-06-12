<%@page contentType="text/html;charset=GBK" %>
<%
	String TABLE_COLOR= "blue"; //green red blue yellow purple
%>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script type="text/javascript">
	var TABLE_NAME = "<fmt:message key='batchImportEntry.page.main'/>";

	// 页面加载时自动查询所有数据
	window.onload = function() {
		// 检查是否已经执行过查询（通过URL参数判断）
		var urlParams = new URLSearchParams(window.location.search);
		var objectEvent = urlParams.get('objectEvent');
		if(objectEvent == 'PreImport'){
			setTimeout(function() {
				queryAllEntries();
			}, 100); // 延迟100ms确保页面完全加载
		}
	};

	function queryAllEntries(){
		// 查询所有数据的简化版本
		var url = "<%=basePath%>base/entry/batchImportEntry.jsp?objectName=BatchImportEntry&objectEvent=PreQuery&moveToPage=1";
		document.form1.action = url;
		document.form1.submit();
	}
</script>
<script language="JavaScript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>

<script type="text/javascript">
	var TABLE_NAME = "<fmt:message key='batchImportEntry.page.main'/>";

	function queryEntries(){
		// 保持所有查询条件
		var entryDateFrom = document.getElementById('entryDateFrom').value;
		var entryDateTo = document.getElementById('entryDateTo').value;
		var remittanceTimeSeqNo = document.getElementById('remittanceTimeSeqNo').value;
		var contractNo = document.getElementById('contractNo').value;
		var entryResult = document.getElementById('entryResult').value;
		var payeeBankName = document.getElementById('payeeBankName').value;
		var cmsPerson = document.getElementById('cmsPerson').value;
		var writeoffStatus = document.getElementById('writeoffStatus').value;

		var url = "<%=basePath%>base/entry/batchImportEntry.jsp?objectName=BatchImportEntry&objectEvent=QueryBatchEntries&moveToPage=1";
		if(entryDateFrom) url += "&entryDateFrom=" + encodeURIComponent(entryDateFrom);
		if(entryDateTo) url += "&entryDateTo=" + encodeURIComponent(entryDateTo);
		if(remittanceTimeSeqNo) url += "&remittanceTimeSeqNo=" + encodeURIComponent(remittanceTimeSeqNo);
		if(contractNo) url += "&contractNo=" + encodeURIComponent(contractNo);
		if(entryResult) url += "&entryResult=" + encodeURIComponent(entryResult);
		if(payeeBankName) url += "&payeeBankName=" + encodeURIComponent(payeeBankName);
		if(cmsPerson) url += "&cmsPerson=" + encodeURIComponent(cmsPerson);
		if(writeoffStatus) url += "&writeoffStatus=" + encodeURIComponent(writeoffStatus);

		document.form1.action = url;
		document.form1.submit();
	}

	function downloadQueryResult(){
		// 构建查询参数
		var params = "?objectName=BatchImportEntry&objectEvent=DownloadQueryResult";
		var entryDateFrom = document.getElementById("entryDateFrom").value;
		var entryDateTo = document.getElementById("entryDateTo").value;
		var remittanceTimeSeqNo = document.getElementById("remittanceTimeSeqNo").value;
		var contractNo = document.getElementById("contractNo").value;
		var entryResult = document.getElementById("entryResult").value;
		var payeeBankName = document.getElementById("payeeBankName").value;
		var cmsPerson = document.getElementById("cmsPerson").value;
		var writeoffStatus = document.getElementById("writeoffStatus").value;

		if(entryDateFrom) params += "&entryDateFrom=" + encodeURIComponent(entryDateFrom);
		if(entryDateTo) params += "&entryDateTo=" + encodeURIComponent(entryDateTo);
		if(remittanceTimeSeqNo) params += "&remittanceTimeSeqNo=" + encodeURIComponent(remittanceTimeSeqNo);
		if(contractNo) params += "&contractNo=" + encodeURIComponent(contractNo);
		if(entryResult) params += "&entryResult=" + encodeURIComponent(entryResult);
		if(payeeBankName) params += "&payeeBankName=" + encodeURIComponent(payeeBankName);
		if(cmsPerson) params += "&cmsPerson=" + encodeURIComponent(cmsPerson);
		if(writeoffStatus) params += "&writeoffStatus=" + encodeURIComponent(writeoffStatus);

		window.open("<%=basePath%>base/blank.jsp" + params);
	}

	function showImportModal(){
		document.getElementById('importModal').style.display = 'block';
	}

	function hideImportModal(){
		document.getElementById('importModal').style.display = 'none';
	}

	// 自定义分页函数，保持查询条件
	function customPage(action, pageNo) {
		// 获取当前表单的查询条件
		var entryDateFrom = document.getElementById('entryDateFrom').value;
		var entryDateTo = document.getElementById('entryDateTo').value;
		var remittanceTimeSeqNo = document.getElementById('remittanceTimeSeqNo').value;
		var contractNo = document.getElementById('contractNo').value;
		var entryResult = document.getElementById('entryResult').value;
		var payeeBankName = document.getElementById('payeeBankName').value;
		var cmsPerson = document.getElementById('cmsPerson').value;
		var writeoffStatus = document.getElementById('writeoffStatus').value;

		// 构建URL
		var url = "<%=basePath%>base/entry/batchImportEntry.jsp?objectName=BatchImportEntry&objectEvent=" + action;
		if(pageNo) {
			url += "&moveToPage=" + pageNo;
		}
		if(entryDateFrom) url += "&entryDateFrom=" + encodeURIComponent(entryDateFrom);
		if(entryDateTo) url += "&entryDateTo=" + encodeURIComponent(entryDateTo);
		if(remittanceTimeSeqNo) url += "&remittanceTimeSeqNo=" + encodeURIComponent(remittanceTimeSeqNo);
		if(contractNo) url += "&contractNo=" + encodeURIComponent(contractNo);
		if(entryResult) url += "&entryResult=" + encodeURIComponent(entryResult);
		if(payeeBankName) url += "&payeeBankName=" + encodeURIComponent(payeeBankName);
		if(cmsPerson) url += "&cmsPerson=" + encodeURIComponent(cmsPerson);
		if(writeoffStatus) url += "&writeoffStatus=" + encodeURIComponent(writeoffStatus);

		// 提交表单
		document.form1.action = url;
		document.form1.submit();
	}

	// 重写标准分页函数
	function page(action, pageNo) {
		customPage(action, pageNo);
	}

	// 同步按钮功能
	function syncEntry(batchAccountId, importSeqNo) {
		if (!confirm("<fmt:message key='batchImportEntry.tip.confirmSync'/>")) {
			return;
		}

		// 显示等待提示
		showWait(true);

		// 构建同步请求URL
		var url = "<%=basePath%>base/blank.jsp?objectName=BatchImportEntry&objectEvent=SyncEntry&batchAccountId=" + batchAccountId + "&importSeqNo=" + encodeURIComponent(importSeqNo);

		// 提交同步请求
		document.form1.action = url;
		document.form1.submit();
	}

	function importFile(){
		var file = document.getElementById("file").value;
		if(file == null || file == ""){
			alert("<fmt:message key='batchImportEntry.tip.selectFile'/>");
			return;
		}

		var str = file.lastIndexOf(".");
		var newStr = file.substring(str);
		if(newStr == ".xls" || newStr == ".xlsx"){
			// 将选择的文件复制到隐藏的上传字段
			var fileInput = document.getElementById("fileInput");
			var fileUpload = document.getElementById("fileUpload");
			if(fileInput.files.length > 0) {
				// 创建FileList对象
				var dt = new DataTransfer();
				dt.items.add(fileInput.files[0]);
				fileUpload.files = dt.files;
			}

			document.importForm.action="<%=basePath%>base/entry/batchImportEntryRs.jsp?objectName=BatchImportEntry&objectEvent=BatchImport";
			showWait(true);
			document.importForm.submit();
		}else{
			alert("<fmt:message key='FileFormatError'/>");
		}
	}

	function showWait(show){
		if(show){
			document.getElementById("wait").style.visibility = "visible";
			document.getElementById("wait").style.cursor = "wait";
		}else{
			document.getElementById("wait").style.visibility = "hidden";
		}
	}
</script>

<BR>
<!-- 查询条件区域 -->
<form name="form1" method="post" action="">
	<table class="dataTable table-striped table-hover table-border">
		<tbody>
		<tr>
			<td class="tdTitle"><fmt:message key='batchImportEntry.query.entryDateRange'/>：</td>
			<td colspan="3">
				<input id="entryDateFrom" name="entryDateFrom" type="text" size="12" value="<c:out value="${param.entryDateFrom}"/>"
					   class="Wdate" onfocus="WdatePicker({startDate:'%y-%M-%d',dateFmt:'yyyy-MM-dd',maxDate:'%y-%M-#{%d+180}'})"/>
				&nbsp;至&nbsp;
				<input id="entryDateTo" name="entryDateTo" type="text" size="12" value="<c:out value="${param.entryDateTo}"/>"
					   class="Wdate" onfocus="WdatePicker({startDate:'%y-%M-%d',dateFmt:'yyyy-MM-dd',maxDate:'%y-%M-#{%d+180}'})"/>
			</td>
		</tr>
		<tr>
			<td class="tdTitle"><fmt:message key='batchImportEntry.query.remittanceTimeSeqNo'/>：</td>
			<td>
				<input id="remittanceTimeSeqNo" name="remittanceTimeSeqNo" type="text" size="20" value="<c:out value="${param.remittanceTimeSeqNo}"/>"/>
			</td>
			<td class="tdTitle"><fmt:message key='batchImportEntry.query.contractNo'/>：</td>
			<td>
				<input id="contractNo" name="contractNo" type="text" size="20" value="<c:out value="${param.contractNo}"/>"/>
			</td>
		</tr>
		<tr>
			<td class="tdTitle"><fmt:message key='batchImportEntry.query.entryResult'/>：</td>
			<td>
				<select id="entryResult" name="entryResult">
					<option value=""><fmt:message key='batchImportEntry.tip.pleaseSelect'/></option>
<%--					<option value="E" <c:if test="${param.entryResult == 'E'}">selected</c:if>><fmt:message key='batchImportEntry.status.entry.E'/></option>--%>
<%--					<option value="F" <c:if test="${param.entryResult == 'F'}">selected</c:if>><fmt:message key='batchImportEntry.status.entry.F'/></option>--%>
					<option value="N" <c:if test="${param.entryResult == 'N'}">selected</c:if>><fmt:message key='batchImportEntry.status.entry.N'/></option>
					<option value="P" <c:if test="${param.entryResult == 'P'}">selected</c:if>><fmt:message key='batchImportEntry.status.entry.P'/></option>
<%--					<option value="R" <c:if test="${param.entryResult == 'R'}">selected</c:if>><fmt:message key='batchImportEntry.status.entry.R'/></option>--%>
					<option value="Y" <c:if test="${param.entryResult == 'Y'}">selected</c:if>><fmt:message key='batchImportEntry.status.entry.Y'/></option>
				</select>
			</td>
			<td class="tdTitle"><fmt:message key='batchImportEntry.query.payeeBankName'/>：</td>
			<td>
				<input id="payeeBankName" name="payeeBankName" type="text" size="20" value="<c:out value="${param.payeeBankName}"/>"/>
			</td>
		</tr>
		<tr>
			<td class="tdTitle"><fmt:message key='batchImportEntry.query.cmsPerson'/>：</td>
			<td>
				<input id="cmsPerson" name="cmsPerson" type="text" size="20" value="<c:out value="${param.cmsPerson}"/>"/>
			</td>
			<td class="tdTitle"><fmt:message key='batchImportEntry.query.writeoffStatus'/>：</td>
			<td>
				<select id="writeoffStatus" name="writeoffStatus">
					<option value=""><fmt:message key='batchImportEntry.tip.pleaseSelect'/></option>
					<option value="Y" <c:if test="${param.writeoffStatus == 'Y'}">selected</c:if>><fmt:message key='batchImportEntry.status.writeoff.Y'/></option>
					<option value="N" <c:if test="${param.writeoffStatus == 'N'}">selected</c:if>><fmt:message key='batchImportEntry.status.writeoff.N'/></option>
					<option value="E" <c:if test="${param.writeoffStatus == 'E'}">selected</c:if>><fmt:message key='batchImportEntry.error.contractNotExist'/></option>
				</select>
			</td>
		</tr>
		</tbody>
	</table>
</form>

<!-- 操作按钮区域 -->
<BR>
<table class="dataTable table-striped table-hover table-border">
	<tbody>
	<tr>
		<td colspan="4" align="center">
			<button type="button" onclick="queryEntries()" class="btn <%=TABLE_COLOR%>"><fmt:message key='batchImportEntry.action.search'/></button>
			<button type="button" onclick="window.open('<%=basePath%>base/blank.jsp?objectName=BatchImportEntry&objectEvent=DownloadTemplate')" class="btn <%=TABLE_COLOR%>"><fmt:message key='batchImportEntry.action.downloadTemplate'/></button>
			<button type="button" onclick="showImportModal()" class="btn <%=TABLE_COLOR%>"><fmt:message key='batchImportEntry.action.importTemplate'/></button>
			<button type="button" onclick="downloadQueryResult()" class="btn <%=TABLE_COLOR%>"><fmt:message key='batchImportEntry.action.downloadQueryResult'/></button>
		</td>
	</tr>
	</tbody>
</table>

<!-- 同步结果显示区域 -->
<c:if test="${not empty syncResult}">
	<BR>
	<div class="alert alert-info" style="text-align: center; margin: 10px 0; padding: 10px; background-color: #f0f8ff; border: 1px solid #b0d4f1; border-radius: 4px;">
		<c:out value="${syncResult}"/>
	</div>
</c:if>

<!-- 数据表格区域 -->
<BR>
<table class="dataTable table-striped table-hover table-border">
	<thead>
	<th><fmt:message key='batchImportEntry.field.sequenceNo'/></th>
	<th><fmt:message key='batchImportEntry.field.importSeqNo'/></th>
	<%--		<th><fmt:message key='batchImportEntry.field.entryDate'/></th>--%>
	<th><fmt:message key='batchImportEntry.field.contractNo'/></th>
	<th><fmt:message key='batchImportEntry.field.remittanceTimeSeqNo'/></th>
	<th><fmt:message key='batchImportEntry.field.amount'/></th>
	<th><fmt:message key='batchImportEntry.field.payeeBankName'/></th>
	<%--		<th><fmt:message key='batchImportEntry.field.customerName'/></th>--%>
	<th><fmt:message key='batchImportEntry.field.cmsPerson'/></th>
	<th><fmt:message key='batchImportEntry.field.inputPerson'/></th>
	<th><fmt:message key='batchImportEntry.field.reviewerPerson'/></th>

	<%--		<th><fmt:message key='batchImportEntry.field.payeeBranchName'/></th>--%>
	<%--		<th><fmt:message key='batchImportEntry.field.bsb'/></th>--%>
	<%--		<th><fmt:message key='batchImportEntry.field.payeeAccount'/></th>--%>
	<th><fmt:message key='batchImportEntry.field.writeoffStatus'/></th>
	<th><fmt:message key='batchImportEntry.field.submitResult'/></th>
	<th><fmt:message key='batchImportEntry.field.entryResult'/></th>
	<th><fmt:message key='batchImportEntry.field.remark'/></th>
	<th><fmt:message key='batchImportEntry.field.operation'/></th>
	</thead>
	<tbody>
	<c:if test="${not empty thisObj.pager.pageData}">
		<c:forEach var="rs" items="${thisObj.pager.pageData}" varStatus="vs">
			<tr>
				<td>
					<c:choose>
						<c:when test="${not empty thisObj.pager}">
							<c:out value="${(thisObj.pager.currentPage - 1) * thisObj.pager.pageSize + vs.index + 1}"/>
						</c:when>
						<c:otherwise>
							<c:out value="${vs.index + 1}"/>
						</c:otherwise>
					</c:choose>
				</td>
					<%--					<td><c:out value="${rs.ENTRY_DATE}"/></td>--%>
				<td><c:out value="${rs.IMPORT_SEQ_NO}"/></td>
				<td><c:out value="${rs.CONTRACT_NO}"/></td>
				<td><c:out value="${rs.REMITTANCE_TIME_SEQ_NO}"/></td>
				<td><c:out value="${rs.AMOUNT}"/></td>
				<td><c:out value="${rs.PAYEE_BANK_NAME}"/></td>
				<td><c:out value="${rs.CMS_PERSON}"/></td>
				<td><c:out value="${rs.INPUT_PERSON}"/></td>
				<td><c:out value="${rs.REVIEWER_PERSON}"/></td>
				<td><c:out value="${rs.WRITEOFF_STATUS}"/></td>
				<td>
					<c:choose>
						<c:when test="${rs.SUBMIT_RESULT=='T'}">
							<fmt:message key='batchImportEntry.status.submit.T'/>
						</c:when>
						<c:when test="${rs.SUBMIT_RESULT=='Y'}">
							<fmt:message key='batchImportEntry.status.submit.Y'/>
						</c:when>
						<c:when test="${rs.SUBMIT_RESULT=='N'}">
							<fmt:message key='batchImportEntry.status.submit.N'/>
						</c:when>
						<c:otherwise>
							<fmt:message key='batchImportEntry.status.submit.T'/>
						</c:otherwise>
					</c:choose>
				</td>
				<td>
					<c:choose>
						<c:when test="${rs.ENTRY_RESULT=='E'}">
							<fmt:message key='batchImportEntry.status.entry.E'/>
						</c:when>
						<c:when test="${rs.ENTRY_RESULT=='F'}">
							<fmt:message key='batchImportEntry.status.entry.F'/>
						</c:when>
						<c:when test="${rs.ENTRY_RESULT=='N'}">
							<fmt:message key='batchImportEntry.status.entry.N'/>
						</c:when>
						<c:when test="${rs.ENTRY_RESULT=='P'}">
							<fmt:message key='batchImportEntry.status.entry.P'/>
						</c:when>
						<c:when test="${rs.ENTRY_RESULT=='R'}">
							<fmt:message key='batchImportEntry.status.entry.R'/>
						</c:when>
						<c:when test="${rs.ENTRY_RESULT=='Y'}">
							<fmt:message key='batchImportEntry.status.entry.Y'/>
						</c:when>
						<c:otherwise>
							<!-- 入账结果为空时显示空白 -->
						</c:otherwise>
					</c:choose>
				</td>
				<td><c:out value="${rs.REMARK}"/></td>
				<td>
					<!-- 操作列：如果入账结果是为F或P或R的时候，显示"同步"按钮 -->
					<c:choose>
						<c:when test="${rs.ENTRY_RESULT == 'F' || rs.ENTRY_RESULT == 'P' || rs.ENTRY_RESULT == 'R'}">
							<c:if test="${rs.WRITEOFF_STATUS != 'Y'}">
								<button type="button" onclick="syncEntry('<c:out value="${rs.BATCH_ACCOUNT_ID}"/>', '<c:out value="${rs.IMPORT_SEQ_NO}"/>')" class="btn blue">
									<fmt:message key='batchImportEntry.action.sync'/>
								</button>
							</c:if>
						</c:when>
						<c:otherwise>
							<!-- 不展示任何按钮 -->
						</c:otherwise>
					</c:choose>
				</td>

					<%--					<td><c:out value="${rs.PAYEE_BRANCH_NAME}"/></td>--%>
					<%--					<td><c:out value="${rs.BSB}"/></td>--%>
					<%--					<td><c:out value="${rs.PAYEE_ACCOUNT}"/></td>--%>

			</tr>
		</c:forEach>
	</c:if>
	<c:if test="${empty thisObj.pager.pageData}">
		<tr>
			<td colspan="15" style="text-align:center; color:#666; padding:20px;">
				<fmt:message key='batchImportEntry.tip.noRecordsFound'/>
			</td>
		</tr>
	</c:if>
	</tbody>
</table>

<!-- 导入模态框 -->
<div id="importModal" style="display:none; position:fixed; z-index:1000; left:0; top:0; width:100%; height:100%; background-color:rgba(0,0,0,0.4);">
	<div style="background-color:white; margin:15% auto; padding:20px; border:1px solid #888; width:400px; border-radius:5px;">
		<div style="text-align:right;">
			<span onclick="hideImportModal()" style="color:#aaa; font-size:28px; font-weight:bold; cursor:pointer;">&times;</span>
		</div>
		<form name="importForm" method="post" enctype="multipart/form-data" action="">
			<table width="100%">
				<tr>
					<td>
						<input id="file" name="file" type="text" size="40" readonly="readonly" style="border:1px solid #ccc; padding:5px;"/>
						<button type="button" onclick="document.getElementById('fileInput').click()" class="btn <%=TABLE_COLOR%>">
							<fmt:message key='batchImportEntry.action.selectLocalFile'/>
						</button>
						<input id="fileInput" name="fileInput" type="file" style="display:none;" onchange="document.getElementById('file').value=this.value"/>
						<input id="fileUpload" name="file" type="file" style="display:none;"/>
					</td>
				</tr>
				<tr>
					<td style="text-align:center; padding-top:20px;">
						<button type="button" onclick="importFile()" class="btn <%=TABLE_COLOR%>">
							<fmt:message key='batchImportEntry.action.confirm'/>
						</button>
						<button type="button" onclick="hideImportModal()" class="btn gray">
							<fmt:message key='batchImportEntry.action.close'/>
						</button>
					</td>
				</tr>
			</table>
		</form>
	</div>
</div>

<!-- 等待提示 -->
<div id="wait" style="visibility:hidden;z-index:9;left:0px;width:100%;cursor:wait;position:absolute;top:0px;height:100%">
	<table width="100%" height="100%">
		<tr align="center" valign="middle">
			<td>
				<table width="169" height="62" bgcolor="#ffff80" style="FILTER: Alpha(Opacity=75);width: 169px; height: 62px">
					<tr align="center" valign="middle">
						<td><fmt:message key="PleaseWaiting"/></td>
					</tr>
				</table>
			</td>
		</tr>
	</table>
</div>

</div>

<%@ include file="/basepage/module/datalist_footer.jsp" %>