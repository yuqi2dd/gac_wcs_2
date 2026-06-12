package workbench.functions.content.services;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import workbench.core.search.MappingEntity;

public interface IContentSQL{
public String getName();
public String toSQLString(List paras);
public String toSQLString(String templateId); 
public Map  getColumnListMap(String templateId);
}
