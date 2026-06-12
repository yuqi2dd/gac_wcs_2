package workbench.core.ext.hibernate.meta;

import java.io.File;
import java.util.Iterator;

import org.dom4j.Element;
import org.hibernate.EntityMode;
import org.hibernate.SessionFactory;
import org.hibernate.metadata.ClassMetadata;

import workbench.exceptions.Debug;
import workbench.functions.common.web.servlet.WorkbenchContextLoaderServlet;

public class DsMetaGenerator {
	File dstPath;
	SessionFactory sessionFactory;
	
	public void setDstPath(File dstPath){
		Debug.check(dstPath);
		this.dstPath = dstPath;
	}
	
	public void setSessionFactory(SessionFactory sessionFactory){
		this.sessionFactory = sessionFactory;
	}
	
	public void generateAll(){
		Iterator it = sessionFactory.getAllClassMetadata().values().iterator();
		HbmIntrospector hbmIntro = new HbmIntrospector();
		ClassMetaIntrospector cmIntro = new ClassMetaIntrospector();
		//cmIntro.setMapping((SessionFactoryImplementor)sessionFactory);
		ClassIntrospector clsIntro = new ClassIntrospector();
		while(it.hasNext()){
			DsMetaElement dsMeta = null;
			ClassMetadata classMeta = (ClassMetadata)it.next();
			Class entityClass = classMeta.getMappedClass(EntityMode.POJO);
			Element classElm = hbmIntro.getClassDescriptor(entityClass);
			if(classElm != null){
				dsMeta = hbmIntro.introspect(classElm);
			}else{
				dsMeta = cmIntro.introspect(classMeta);
			}
			//cmIntro.updateNullability(dsMeta,classMeta);
			clsIntro.addFields(dsMeta,entityClass);
			
			dsMeta.saveTo(new File(dstPath, cmIntro.getEntityName(classMeta)+".xml"));
		}
	}
	
	public static void toBeDel(String[] args){
		File dstPath = new File("d:/meta");
		dstPath.mkdirs();
		SessionFactory sessionFactory = (SessionFactory)WorkbenchContextLoaderServlet.getBean("sessionFactory");
		DsMetaGenerator generator = new DsMetaGenerator();
		generator.setDstPath(dstPath);
		generator.setSessionFactory(sessionFactory);
		generator.generateAll();
	}
}
