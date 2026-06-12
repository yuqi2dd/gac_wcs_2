package workbench.functions.infmodule.batch;

import java.sql.Timestamp;
import java.util.List;

public interface IBatchFileFormat {
 public InterfaceFile generateFile(List content,String name,Timestamp ts);
 public InterfaceFile generateFile(String name);
}
