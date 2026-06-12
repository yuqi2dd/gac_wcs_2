
<%
	String TABLE_COLOR = "blue"; //green red blue yellow purple 
	String PAGE_TITLE = "Model";
%>
<%@ include file="/basepage/module/datalist_header.jsp"%>
<script>
	var CATEGORY_T = "<c:out value="${table.tableName}" />";
	var TABLE_NAME = "<c:out value="${table.tableName}" />";
</script>

			<table class="dataTable table-striped table-hover table-border">
				<thead>
					<tr >
						<th style="width:50px;text-align:center"><fmt:message
								key="Seq" />
						</th>
						<th style="width:80px;text-align:center" align="center"><fmt:message
								key="Operation" /></th>
						<c:forEach var="def" items="${conDef}">
							<th nowrap="true"><c:out value="${def.des}" />
							</th>
						</c:forEach>
						<!--<th>
							 <fmt:message key="ob.selectorObType"/>
						</th>-->
						<th ><fmt:message
								key="selectorResult" />
						</th>
					</tr>
				</thead>
				<tbody>
					<c:set var="sn" value="0" />
					<c:forEach var="con" items="${rows}" varStatus="vt">
						<c:set var="r" value="${con.key}" />
						<tr  class="tableContent">
							<c:set var="sn" value="${sn+1}" />
							<td style="text-align:center"><c:out value="${sn }" />
							</td>
							<td nowrap="true"><div align="center">
									<a
										href="UpdateCondition.jsp?objectName=DataSelector&objectEvent=PreUpdateCon&tableId=<c:out value='${table.tableId}'/>&rowId=<c:out value='${r.rowId}' />">
										<fmt:message key="Edit" />
									</a>|<a onclick="del()"
										href="ListCondition.jsp?objectName=DataSelector&objectEvent=RemoveCon&tableId=<c:out value='${table.tableId}'/>&rowId=<c:out value='${r.rowId}' />"><fmt:message
											key="delete" />
									</a>
								</div></td>
							<c:set var="cols" value="${con.value}" />
							<c:forEach var="def" items="${conDef}">
								<c:set var="c" value="${cols[def.columnName]}" />
								<td><span style="color:red;font-weight:bold;"><c:out
											value="${c.columnOperator}" />
								</span>&nbsp;<c:out value="${c.columnValue}" />
								</td>
							</c:forEach>
							<!-- <td></td> -->
							<td style="background-color:#E0E0B2"><c:out
									value="${r.rowResultName}" />
							</td>
						</tr>
					</c:forEach>
				</tbody>
			</table>
<table align="right">
	<tr>
		<td width="70%"></td>
		<td width="15%"><input type="button"
			value="<fmt:message key='Add'/>" class="button1"
			onclick="window.location='AddCondition.jsp?objectName=DataSelector&objectEvent=PreAddCon&tableId=<c:out value="${table.tableId}"/>'" />
		</td>
	</tr>
</table>

<script language="javascript">
	function del() {
		if (!confirm("Are you sure delete?")) {
			window.event.returnValue = false;
		}

	}
</script>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>