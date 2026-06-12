<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>

<script language="JavaScript" src="<%=basePath%>collection/litiga/import/importLitigaInfo.js"></script>

<script language="javascript">
	var TABLE_NAME = "<fmt:message key='Litiga.ImportLitigaInfo'/>";
	var ctx = '<%=request.getContextPath() %>';//获取上下文路径
	
	//关闭当前窗口
	function closeCurrWin(){
		window.opener=null; 
		window.open('','_self'); 
		window.close();
	}
	
	//返回导入
	function backImport() {
		closeCurrWin();//关闭当前窗口
// 		setTimeout("importLitigaInfo();", 1);//延迟几毫秒执行-弹出导入诉讼信息页面
	}
</script>
<BR>
<table class="dataTable table-striped table-hover table-border" >
		<tbody>
		<tr>
			<td  style="table-layout:fixed; word-break: break-all; word-wrap: break-word;">
				<c:if test="${isSuccess == true}">
					<c:out value="${errStr[0]}"/>
				</c:if>
					
				<c:if test="${isSuccess != true}">
					<span style="color: red;">
						<c:forEach var="ft" items="${errStr}">
							<c:out value="${ft}"/></br>
						</c:forEach>
					</span>
				</c:if>
			</td>
			<td><a href="javascript:void(0);" onclick="backImport();"><fmt:message key='Back'/></a></button></td>
		</tr>
	</tbody>
	</table>
<!-- --------------------------------Operation Button------------------------------------------------ -->

<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>