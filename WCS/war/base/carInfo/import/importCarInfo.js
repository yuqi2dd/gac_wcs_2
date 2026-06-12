//弹出导入车辆信息页面
function importCarInfo(taskCategoryId,assignMethod,queryType) {
//	alert("taskCategoryId:" + taskCategoryId);
//	alert("assignMethod:" + assignMethod);
	var goto_page = ctx + '/base/carInfo/import/preImportCarInfo.jsp?objectName=CarInfo&objectEvent=PreImport&taskCategoryId='+taskCategoryId+"&type="+assignMethod+"&queryType="+queryType;
	window.open(goto_page , "导入车辆信息" ,"dialogHeight=280px;dialogWidth=580px;scrollbars=no;location=no;") ;
}
