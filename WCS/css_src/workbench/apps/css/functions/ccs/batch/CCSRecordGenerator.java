package workbench.apps.css.functions.ccs.batch;

import java.io.IOException;
import java.util.List;

public interface CCSRecordGenerator {
	public String DATE_PATTERN_INTERFACE = "yyyyMMddHHmmss";
	public String PRIFIX = "ccs_";
	public void generateFile(List list) throws IOException, Exception;
	public void initFile() throws IOException; ;
	public int writeFile(List list) throws IOException;
	public void generateStsFile() throws IOException;

}
