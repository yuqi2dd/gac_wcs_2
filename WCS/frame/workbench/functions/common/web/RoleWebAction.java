package workbench.functions.common.web;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.*;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.poi.hssf.usermodel.*;
import org.apache.poi.ss.usermodel.RichTextString;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.*;
import org.springframework.orm.hibernate.HibernateTemplate;

//import com.lowagie.text.pdf.hyphenation.TernaryTree.Iterator;


import workbench.core.db.SQL;
import workbench.core.db.SQLMapService;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.web.DaoWebAction;
import workbench.entities.generated.*;

import javax.servlet.ServletOutputStream;

public class RoleWebAction extends DaoWebAction{
	private static final Log logger = LogFactory.getLog(RoleWebAction.class);

	@SuppressWarnings({ "unchecked", "rawtypes" })
	public Object actPreSetMapping(){
		String roleId = request("roleId").stringValue();
		List<Model> ret =new ArrayList();
		Role role = (Role)this.getEntityDao().getEntity(roleId);
		SQL sql = SQL.begin().sql("select sm.role_id roleId, sm.model_id modelId, model.model_name modelName from sm_role_model sm,sm_model model  where sm.model_id=model.model_id and role_id=? order by model.model_name", roleId).end();
		List models = JdbcTemplateEx.getInstance().find(sql);
		this.setTransientVar("models", models);
		this.setTransientVar("role", role);
		
		Object entity = this.getEntityDao().getEntity(roleId);
		List params = ((Role)entity).getModelList();
		ret=HibernateTemplateEx.getInstance().find("from Model order by modelName");
		if(params.size()==0){
		}else{
			 for(int i=0;i<params.size();i++){
				
				   for(int j=0;j<ret.size();j++)
				   {
					   if(ret.get(j).getModelId()==params.get(i))
						   ret.remove(ret.get(j));
				   }
			    }
		}
		setTransientVar("modellist", ret);
		setTransientVar("params", params);
		return success();
	}
	public Object actViewModel(){
		String roleId = request("roleId").stringValue();
		 
		Role role = (Role)this.getEntityDao().getEntity(roleId);
		this.setTransientVar("role", role);
		return success();
	}
   public Object actUpdateModel(){
	   String roleId = request("roleId").stringValue();
	   List savelist=request("list1").listValue();
	   
	   String sql0 = "from RoleModel where role = ? ";
	   List<RoleModel> flist= HibernateTemplateEx.getInstance().find(sql0,roleId);
	   Iterator flistit = flist.iterator();
	   while (flistit.hasNext())
	   {
		   HibernateTemplateEx.getInstance().delete(flistit.next());
	   }
      if(savelist!= null){
    	  Iterator it = savelist.iterator();
  		while (it.hasNext()) {
  			RoleModel rolemodel=new RoleModel();
  			rolemodel.setRoleID(roleId);
  		
  			rolemodel.setModelID((String) it.next());
  			HibernateTemplateEx.getInstance().save(rolemodel);}
      }
      else{
      }
		HibernateTemplateEx.getInstance().flush();
		HibernateTemplateEx.getInstance().clear();
		 return this.actViewModel();
   }
   
   public Object actRemoveRole(){
	   System.out.println("222222222");
	   String roleId = request("roleId").stringValue();
	   List<RoleModel> roleModelist= HibernateTemplateEx.getInstance().find("from RoleModel where id.roleId = ? ",roleId);
	   List<RolePosition> rolePositionlist= HibernateTemplateEx.getInstance().find("from RolePosition where id.roleId = ? ",roleId);
	   
	   if(roleModelist!=null&&roleModelist.size()>0){
			Exception ex = new Exception("当前角色已经设置了模块，需将该角色模块清空，才能删除!");
			getRequest().setAttribute("ex", ex);
			return forward("/base/error.jsp");
		}
	   if(rolePositionlist !=null &&rolePositionlist.size()>0){
		   Exception ex = new Exception("当前角色已经设置了岗位，需将该角色岗位清空，才能删除!");
			getRequest().setAttribute("ex", ex);
			return forward("/base/error.jsp");
	   }
	   super.actRemove();
	   return success();
   }
	public Object actExportAuth_forRole() throws IOException {
		ServletOutputStream servletOutputStream = null;
		List<Role> rolelist = HibernateTemplateEx.getInstance().find("from Role ");
		List<RoleModel> roleModelist = HibernateTemplateEx.getInstance().find("from RoleModel ");
		List<Model> modelist = HibernateTemplateEx.getInstance().find("from Model order by modelTypeId,modelId");
		List<ModelType> modelTypeList = HibernateTemplateEx.getInstance().find("from ModelType ");
		Map<String, String> modelTypeNameMap = new HashMap<String, String>();
		ModelType mt = null;
		for (int k = 0; k < modelTypeList.size(); k++) {
			mt = modelTypeList.get(k);
			modelTypeNameMap.put(mt.getModelTypeId(), mt.getModeltypeName());
		}
		Map<String, Set<String>> roleModelMap = new HashMap<String, Set<String>>();
		for (int i = 0; i < roleModelist.size(); i++) {
			RoleModel roleModel = roleModelist.get(i);
			Set<String> roleSet = roleModelMap.get(roleModel.getModeID());
			if (roleSet == null) {
				roleSet = new HashSet();
				roleModelMap.put(roleModel.getModeID(), roleSet);
			}
			roleSet.add(roleModel.getRoleID());
		}
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		HSSFWorkbook book = new HSSFWorkbook();
		HSSFSheet sheet = book.createSheet("角色权限清单");
		int rowIndex = 0;
		int cellIndex = 0;
		HSSFRow titleRow = sheet.createRow(rowIndex++);
		HSSFCell cell0 = titleRow.createCell(cellIndex++);
		cell0.setCellType(1);
		cell0.setCellValue((RichTextString)new HSSFRichTextString("菜单"));
				HSSFCell cell1 = titleRow.createCell(cellIndex++);
		cell1.setCellType(1);
		cell1.setCellValue((RichTextString)new HSSFRichTextString("子菜单"));
				HSSFCell tempCell = null;
		for (int j = 0; j < rolelist.size(); j++) {
			Role role = rolelist.get(j);
			tempCell = titleRow.createCell(cellIndex++);
			tempCell.setCellType(1);
			tempCell.setCellValue((RichTextString)new HSSFRichTextString(role.getRoleName()));
		}
		Model tempModel = null;
		HSSFRow tempRow = null;
		//单元格样式1
		HSSFCellStyle titleStyle = book.createCellStyle();
		titleStyle.setAlignment(HSSFCellStyle.ALIGN_CENTER); // 创建一个居中格式
		for (int m = 0; m < modelist.size(); m++) {
			cellIndex = 0;
			tempModel = modelist.get(m);
			tempRow = sheet.createRow(rowIndex++);
			tempCell = tempRow.createCell(cellIndex++);
			tempCell.setCellType(1);
			tempCell.setCellValue((RichTextString)new HSSFRichTextString(modelTypeNameMap.get(tempModel.getModelTypeId())));
			tempCell = tempRow.createCell(cellIndex++);
			tempCell.setCellType(1);
			tempCell.setCellValue((RichTextString)new HSSFRichTextString(tempModel.getModelName()));
			Set<String> roleSet = roleModelMap.get(tempModel.getModelId());
			for (int i1 = 0; i1 < rolelist.size(); i1++) {
				tempCell = tempRow.createCell(cellIndex++);
				tempCell.setCellType(1);
				if (roleSet != null && roleSet.contains(((Role)rolelist.get(i1)).getRoleId())){
					tempCell.setCellValue((RichTextString)new HSSFRichTextString("1"));
					tempCell.setCellStyle(titleStyle);
				}
			}
		}
		for (int n = 0; n < rolelist.size() + 2; n++)
			sheet.autoSizeColumn((short)n);
		book.write(out);
		out.flush();
		ByteArrayInputStream in = new ByteArrayInputStream(out.toByteArray());
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		setContentType("application/vnd.ms-excel;charset=GBK");
		setHeader("Content-disposition", "attachment;filename=ExportAuth_forRole_" + sdf.format(Calendar.getInstance().getTime()) + ".xls");
		OutputStream ops = null;
		try {
			byte[] b = new byte[1024];
			int cnt = 0;
			servletOutputStream = getResponse().getOutputStream();
			while (true) {
				cnt = in.read(b);
				if (cnt == -1)
					break;
				servletOutputStream.write(b, 0, cnt);
			}
		} finally {
			if (in != null)
				in.close();
			if (servletOutputStream != null)
				servletOutputStream.close();
		}
		return finish();
	}

	public Object actExportAuth_forPosition() throws IOException {
		ServletOutputStream servletOutputStream = null;
		List<Role> rolelist = HibernateTemplateEx.getInstance().find("from Role ");
		List<Position> positionList = HibernateTemplateEx.getInstance().find("from Position ");
		List<RoleModel> roleModelist = HibernateTemplateEx.getInstance().find("from RoleModel ");
		List<Model> modelist = HibernateTemplateEx.getInstance().find("from Model order by modelTypeId,modelId");
		List<ModelType> modelTypeList = HibernateTemplateEx.getInstance().find("from ModelType ");
		Map<String, String> modelTypeNameMap = new HashMap<String, String>();
		ModelType mt = null;
		for (int k = 0; k < modelTypeList.size(); k++) {
			mt = modelTypeList.get(k);
			modelTypeNameMap.put(mt.getModelTypeId(), mt.getModeltypeName());
		}
		Map<String, Set<String>> roleModelMap = new HashMap<String, Set<String>>();
		for (int i = 0; i < roleModelist.size(); i++) {
			RoleModel roleModel = roleModelist.get(i);
			Set<String> roleSet = roleModelMap.get(roleModel.getModeID());
			if (roleSet == null) {
				roleSet = new HashSet();
				roleModelMap.put(roleModel.getModeID(), roleSet);
			}
			roleSet.add(roleModel.getRoleID());
		}
		ByteArrayOutputStream out = new ByteArrayOutputStream();
//		HSSFWorkbook book = new HSSFWorkbook();
		XSSFWorkbook book = (XSSFWorkbook) new XSSFWorkbook();
		XSSFSheet sheet = book.createSheet("角色权限清单");
		int rowIndex = 0;
		int cellIndex = 0;
		XSSFRow titleRow = sheet.createRow(rowIndex++);
		XSSFCell cell0 = titleRow.createCell(cellIndex++);
		cell0.setCellType(1);
		cell0.setCellValue((RichTextString)new XSSFRichTextString("菜单"));
		XSSFCell cell1 = titleRow.createCell(cellIndex++);
		cell1.setCellType(1);
		cell1.setCellValue((RichTextString)new XSSFRichTextString("子菜单"));
		XSSFCell tempCell = null;
		/*for (int j = 0; j < rolelist.size(); j++) {
			Role role = rolelist.get(j);
			tempCell = titleRow.createCell(cellIndex++);
			tempCell.setCellType(1);
			tempCell.setCellValue((RichTextString)new HSSFRichTextString(role.getRoleName()));
		}*/
		for (int j = 0; j < positionList.size(); j++) {
			Position position = positionList.get(j);
			tempCell = titleRow.createCell(cellIndex++);
			tempCell.setCellType(1);
			tempCell.setCellValue((RichTextString)new XSSFRichTextString(position.getPositionName()));
		}
		Model tempModel = null;
		XSSFRow tempRow = null;
		//单元格样式1
		XSSFCellStyle titleStyle = book.createCellStyle();
		titleStyle.setAlignment(HSSFCellStyle.ALIGN_CENTER); // 创建一个居中格式
		Set<String> roleSet = null;
		for (int m = 0; m < modelist.size(); m++) {
			cellIndex = 0;
			tempModel = modelist.get(m);
			tempRow = sheet.createRow(rowIndex++);
			tempCell = tempRow.createCell(cellIndex++);
			tempCell.setCellType(1);
			tempCell.setCellValue((RichTextString)new XSSFRichTextString(modelTypeNameMap.get(tempModel.getModelTypeId())));
			tempCell = tempRow.createCell(cellIndex++);
			tempCell.setCellType(1);
			tempCell.setCellValue((RichTextString)new XSSFRichTextString(tempModel.getModelName()));
			logger.info("【actExportAuth_forPosition】,m=" + m + "modelName=" + tempModel.getModelName());
			roleSet = roleModelMap.get(tempModel.getModelId());
			/*for (int i1 = 0; i1 < rolelist.size(); i1++) {
				tempCell = tempRow.createCell(cellIndex++);
				tempCell.setCellType(1);
				if (roleSet != null && roleSet.contains(((Role)rolelist.get(i1)).getRoleId()))
					tempCell.setCellValue((RichTextString)new HSSFRichTextString("1"));
			}*/
			for(int p = 0; p < positionList.size(); p++){
				Set<Role> pRoleSet = positionList.get(p).getRoles();
				logger.info("actExportAuth_forPosition,p="+ p +"," + positionList.get(p).getPositionId() + "-" + positionList.get(p).getPositionName() + ",pRoleSet.size=" + pRoleSet.size());
				tempCell = tempRow.createCell(cellIndex++);
				tempCell.setCellType(1);
				if(roleSet != null && pRoleSet != null){
					for(Iterator it=pRoleSet.iterator(); it.hasNext(); ){
						if (roleSet.contains(((Role)it.next()).getRoleId())){
							tempCell.setCellValue((RichTextString)new XSSFRichTextString("1"));
							tempCell.setCellStyle(titleStyle);
							break;
						}
					}
				}
			}
		}
		for (int n = 0; n < positionList.size() + 2; n++)
			sheet.autoSizeColumn((short)n);
		book.write(out);
		out.flush();
		ByteArrayInputStream in = new ByteArrayInputStream(out.toByteArray());
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		setContentType("application/vnd.ms-excel;charset=GBK");
		setHeader("Content-disposition", "attachment;filename=ExportAuth_forPosition_" + sdf.format(Calendar.getInstance().getTime()) + ".xlsx");
		OutputStream ops = null;
		try {
			byte[] b = new byte[1024];
			int cnt = 0;
			servletOutputStream = getResponse().getOutputStream();
			while (true) {
				cnt = in.read(b);
				if (cnt == -1)
					break;
				servletOutputStream.write(b, 0, cnt);
			}
		} finally {
			if (in != null)
				in.close();
			if (servletOutputStream != null)
				servletOutputStream.close();
		}
		return finish();
	}
}