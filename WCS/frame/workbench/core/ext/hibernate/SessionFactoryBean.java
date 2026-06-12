package workbench.core.ext.hibernate;

import java.io.File;
import java.io.IOException;

import org.hibernate.HibernateException;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.orm.hibernate3.LocalSessionFactoryBean;

import workbench.exceptions.global.exceptions.Exceptions;

/**
 * @author Canonical <canonical.cqh@gmail.com>
 * @since 2006-3-27
 */
public class SessionFactoryBean extends LocalSessionFactoryBean implements ApplicationContextAware{
	ApplicationContext context;
	String configPath;
	Configuration configuration;
	
	public SessionFactoryBean(){}
	
	public void setApplicationContext(ApplicationContext context){
		this.context = context;
	}
	
	public void setConfigPath(String configPath){
		this.configPath = configPath;
	}
	
	public void setMappingDirectory(File file){
		super.setMappingDirectoryLocations(new Resource[]{new FileSystemResource(file)});
	}
	
	public void setMappingFile(File file){
		super.setMappingLocations(new Resource[]{new FileSystemResource(file)});
	}
	
	public void afterPropertiesSet()throws IOException{
		if(this.configPath != null){
			setMappingDirectoryLocations(context.getResources(this.configPath));
		}
		super.afterPropertiesSet();
	}
	
	public synchronized void reinit(){
		try{
			SessionFactory sf = (SessionFactory)getObject();
			afterPropertiesSet();
			sf.close();
		}catch(Exception e){
			throw Exceptions.source(e);
		}
	}
	
	public SessionFactory getSessionFactory(){
		return (SessionFactory)getObject();
	}
	
	public Configuration getConfiguration(){
		return this.configuration;
	}
	
	protected void postProcessConfiguration(Configuration config) throws HibernateException {
		this.configuration = config;
	}	
	
	/*
	public void updateDatabaseSchema() throws HibernateException {
		logger.info("Updating database schema for Hibernate SessionFactory");
		SessionFactory sf = getSessionFactory();
		HibernateTemplate hibernateTemplate = new HibernateTemplate(sf);
		hibernateTemplate.setFlushMode(HibernateTemplate.FLUSH_NEVER);
		hibernateTemplate.execute(
			new HibernateCallback() {
				public Object doInHibernate(Session session) throws HibernateException, SQLException {
					Connection con = session.connection();
					final Dialect dialect = Dialect.getDialect(configuration.getProperties());
					DatabaseMetadata metadata = new DatabaseMetadata(con, dialect);
					String[] sql = configuration.generateSchemaUpdateScript(dialect, metadata);
					executeSchemaScript(con, sql);
					return null;
				}
			}
		);
	}	
	
	public String[] generateSchemaUpdateScript(Dialect dialect, DatabaseMetadata databaseMetadata) throws HibernateException {
		configuration.buildMappings();

		String defaultCatalog = configuration.getProperty(Environment.DEFAULT_CATALOG);
		String defaultSchema = configuration.getProperty(Environment.DEFAULT_SCHEMA);

		ArrayList script = new ArrayList( 50 );

		Iterator iter = configuration.getTableMappings();
		while ( iter.hasNext() ) {
			Table table = ( Table ) iter.next();
			if ( table.isPhysicalTable() ) {

				TableMetadata tableInfo = databaseMetadata.getTableMetadata( table.getName(),
						table.getSchema(),
						table.getCatalog() );
				if ( tableInfo == null ) {
					script.add( table.sqlCreateString( 
							dialect, 
							mapping, 
							defaultCatalog,
							defaultSchema ) );
				}
				else {
					Iterator subiter = table.sqlAlterStrings( 
							dialect, 
							mapping, 
							tableInfo, 
							defaultCatalog,
							defaultSchema );
					while ( subiter.hasNext() ) script.add( subiter.next() );
				}

				Iterator comments = table.sqlCommentStrings(dialect, defaultCatalog, defaultSchema);
				while ( comments.hasNext() ) {
					script.add( comments.next() );
				}
				
			}
		}

		iter = configuration.getTableMappings();
		while ( iter.hasNext() ) {
			Table table = ( Table ) iter.next();
			if ( table.isPhysicalTable() ) {

				TableMetadata tableInfo = databaseMetadata.getTableMetadata( table.getName(),
						table.getSchema(),
						table.getCatalog() );

				if ( dialect.hasAlterTable() ) {
					Iterator subIter = table.getForeignKeyIterator();
					while ( subIter.hasNext() ) {
						ForeignKey fk = ( ForeignKey ) subIter.next();
						if ( fk.isPhysicalConstraint() ) {
							boolean create = tableInfo == null || (
									tableInfo.getForeignKeyMetadata( fk.getName() ) == null && (
									//Icky workaround for MySQL bug:
									!( dialect instanceof MySQLDialect ) ||
									tableInfo.getIndexMetadata( fk.getName() ) == null
									)
									);
							if ( create ) script.add( fk.sqlCreateString( 
									dialect, 
									mapping, 
									defaultCatalog,
									defaultSchema ) );
						}
					}
				}

			}

		}

		iter = iterateGenerators( dialect );
		while ( iter.hasNext() ) {
			PersistentIdentifierGenerator generator = ( PersistentIdentifierGenerator ) iter.next();
			Object key = generator.generatorKey();
			if ( !databaseMetadata.isSequence( key ) && !databaseMetadata.isTable( key ) ) {
				String[] lines = generator.sqlCreateStrings( dialect );
				for ( int i = 0; i < lines.length; i++ ) script.add( lines[i] );
			}
		}

		return ArrayHelper.toStringArray( script );
	}	
	
	private Iterator iterateGenerators(Dialect dialect) throws MappingException {

		TreeMap generators = new TreeMap();
		String defaultCatalog = configuration.getProperty(Environment.DEFAULT_CATALOG);
		String defaultSchema = configuration.getProperty(Environment.DEFAULT_SCHEMA);

		Iterator iter = configuration.getClassMappings();
		while ( iter.hasNext() ) {
			PersistentClass pc = ( PersistentClass ) iter.next();

			if ( !pc.isInherited() ) {

				IdentifierGenerator ig = pc.getIdentifier()
					.createIdentifierGenerator( 
							dialect, 
							defaultCatalog,
							defaultSchema,
							(RootClass) pc
					);

				if ( ig instanceof PersistentIdentifierGenerator ) {
					generators.put( ( ( PersistentIdentifierGenerator ) ig ).generatorKey(), ig );
				}

			}
		}

		iter = configuration.getCollectionMappings();
		while ( iter.hasNext() ) {
			Collection collection = ( Collection ) iter.next();

			if ( collection.isIdentified() ) {

				IdentifierGenerator ig = ( ( IdentifierCollection ) collection ).getIdentifier()
						.createIdentifierGenerator( 
								dialect, 
								defaultCatalog,
								defaultSchema,
								null
						);

				if ( ig instanceof PersistentIdentifierGenerator ) {
					generators.put( ( ( PersistentIdentifierGenerator ) ig ).generatorKey(), ig );
				}

			}
		}

		return generators.values().iterator();
	}	
	
	Mapping mapping = buildMapping();
	
	private Mapping buildMapping() {
		return new Mapping() {

			public Type getIdentifierType(String persistentClass) throws MappingException {
				PersistentClass pc = ( ( PersistentClass ) configuration.getClassMapping( persistentClass ) );
				if (pc==null) throw new MappingException("persistent class not known: " + persistentClass);
				return pc.getIdentifier().getType();
			}

			public String getIdentifierPropertyName(String persistentClass) throws MappingException {
				final PersistentClass pc = ( PersistentClass ) configuration.getClassMapping( persistentClass );
				if (pc==null) throw new MappingException("persistent class not known: " + persistentClass);
				if ( !pc.hasIdentifierProperty() ) return null;
				return pc.getIdentifierProperty().getName();
			}

			public Type getPropertyType(String persistentClass, String propertyName) throws MappingException {
				final PersistentClass pc = ( PersistentClass ) configuration.getClassMapping( persistentClass );
				if (pc==null) throw new MappingException("persistent class not known: " + persistentClass);
				Property prop = pc.getProperty(propertyName);
				if (prop==null)  throw new MappingException("property not known: " + persistentClass + '.' + propertyName);
				return prop.getType();
			}
		};
	}
		
		public Iterator sqlAlterStrings(Table table, Dialect dialect, Mapping p, TableMetadata tableInfo, String defaultCatalog, String defaultSchema)
		throws HibernateException {
	
	StringBuffer root = new StringBuffer( "alter table " )
			.append( table.getQualifiedName( dialect, defaultCatalog, defaultSchema ) )
			.append( ' ' )
			.append( dialect.getAddColumnString() );
	
	Iterator iter = table.getColumnIterator();
	List results = new ArrayList();
	while ( iter.hasNext() ) {
		Column col = ( Column ) iter.next();
	
		ColumnMetadata columnInfo = tableInfo.getColumnMetadata( col.getName() );
	
		if ( columnInfo == null ) {
			// the column doesnt exist at all.
			StringBuffer alter = new StringBuffer( root.toString() )
					.append( ' ' )
					.append( col.getQuotedName( dialect ) )
					.append( ' ' )
					.append( col.getSqlType( dialect, p ) );
			
			boolean useUniqueConstraint = col.isUnique() && 
					dialect.supportsUnique() && 
					( !col.isNullable() || dialect.supportsNotNullUnique() );
			if ( useUniqueConstraint ) {
				alter.append( " unique" );
			}
			
			if ( col.hasCheckConstraint() && dialect.supportsColumnCheck() ) {
				alter.append( " check(" )
						.append( col.getCheckConstraint() )
						.append( ")" );
			}
	
			String columnComment = col.getComment();
			if (columnComment!=null) alter.append( dialect.getColumnComment(columnComment) );
	
			results.add( alter.toString() );
		}
	
	}
	
	return results.iterator();
	}	
		
*/		
}