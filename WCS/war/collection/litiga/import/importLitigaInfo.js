//弹出导入诉讼信息页面
function importLitigaInfo() {
	var goto_page = ctx + '/collection/litiga/import/preImportLitigaInfo.jsp?objectName=LitigaImport&objectEvent=PreImport';
	window.open(goto_page , "导入诉讼信息" ,"dialogHeight=280px;dialogWidth=580px;scrollbars=no;location=no;") ;
}
