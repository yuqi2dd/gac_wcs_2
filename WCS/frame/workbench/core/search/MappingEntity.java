package workbench.core.search;

public class MappingEntity {
public static String INNER_JOIN="inner join";
public static String LEFT_JOIN="left join";
public static String RIGHT_JOIN="right join";
private String name=null;
private String op=INNER_JOIN;
private String on=null;
private String from=null;
private String to=null;
public String getName() {
	return name;
}
public void setName(String name) {
	this.name = name;
}
public String getOn() {
	return on;
}
public void setOn(String on) {
	this.on = on;
}
public String getOp() {
	return op;
}
public void setOp(String op) {
	this.op = op;
}
public String getFrom() {
	return from;
}
public void setFrom(String from) {
	this.from = from;
}
public String getTo() {
	return to;
}
public void setTo(String to) {
	this.to = to;
}
public MappingEntity(String name,String from ,String to,String op,String on){
	this.name=name;
	this.from=from;
	this.to=to;
	this.op=op;
	this.on=on;
}
public String toSQL(String className,String alias){
	return on.replaceAll(className+"\\.",alias+".");
}
public String toFromSQL(){
	return to+" "+name;
}

}
