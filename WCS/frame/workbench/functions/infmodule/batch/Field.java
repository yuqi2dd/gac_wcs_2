package workbench.functions.infmodule.batch;

public class Field {
	String name;

	String type;

	String Description;

	String alterName;
	
	String defaultValue;

	int length;

	int precision;
	
	String fillType="R";

	public Field(String name2, String fieldtype, String description,
			String altername, String lengthStr) {

		alterName = altername;
		Description = description;
		name = name2;
		type = fieldtype;
		String[] lens = lengthStr.split("\\.");
		length = Integer.parseInt(lens[0]);

		if (lens.length > 1) {
			precision = Integer.parseInt(lens[1]);

		}

	}

	public String getAlterName() {
		return alterName;
	}

	public void setAlterName(String alterName) {
		this.alterName = alterName;
	}

	public String getDescription() {
		return Description;
	}

	public void setDescription(String description) {
		Description = description;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public int getLength() {
		return length;
	}

	public void setLength(int length) {
		this.length = length;
	}

	public int getPrecision() {
		return precision;
	}

	public void setPrecision(int precision) {
		this.precision = precision;
	}

	public String getDefaultValue() {
		return defaultValue;
	}

	public void setDefaultValue(String default_value) {
		defaultValue = default_value;
	}

	public String getFillType() {
		return fillType;
	}

	public void setFillType(String fillType) {
		this.fillType = fillType;
	}
	
	
}
