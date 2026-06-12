<%@include file="/base/web_engine.jsp"%>
<%@page contentType="text/html;charset=GBK"%>
	<table class="dataTable table-striped table-hover table-border">
		<thead>
			<tr class="header">
				<th><fmt:message key="retalId" />
				</th>
				<th><fmt:message key="paymentDd" />
				</th>
				<th><fmt:message key="principalSettledAmt" />
				</th>
				<th><fmt:message key="interestSettledAmt" />
				</th>
				<th><fmt:message key="monthlyInt" />
				</th>
				<th><fmt:message key="compoundInt" />
				</th>
				<th><fmt:message key="rentalAmt" />
				</th>
				<th><fmt:message key="settleAmt" />
				</th>
				<th><fmt:message key="odAmount" />
				</th>
				<th><fmt:message key="toOverdueDte" />
				</th>
				<th><fmt:message key="caseinfo.overdueDD" />
				</th>
			</tr>
		</thead>
		<tbody>
			<c:forEach var="row" items="${planList}">
				<tr>
					<td><c:out value="${row['rental_id']}" />
					</td>
					<td><fmt:formatDate value="${row['due_dte']}"
							pattern="yyyy-MM-dd" />
					</td>
					<td><c:out value="${row['principal_amt']}" />
					</td>
					<td><c:out value="${row['interest_amt']}" />
					</td>
					<td><c:out value="${row['monthly_interest_amt']}" />
					</td>
					<td><c:out value="${row['compound_interest_amt']}" />
					</td>
					<td><c:out value="${row['rental_amt']}" />
					</td>
					<td><c:out value="${row['settle_amt']}" />
					</td>
					<td><c:out value="${row['principal_outstanding_amt']}" />
					</td>
					<td><fmt:formatDate value="${row['payDate']}"
							pattern="yyyy-MM-dd" />
					</td>
					<td><c:out value="${row['overdue_dd']}" />
					</td>
				</tr>
			</c:forEach>
		</tbody>
	</table>
