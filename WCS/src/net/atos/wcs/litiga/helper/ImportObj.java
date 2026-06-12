package net.atos.wcs.litiga.helper;

/**
 * @author Challenger
 * 
 */
public class ImportObj {
	private int order;// 排列序号//TODO
	private String code;// 编码
	private String name;// 名称
	private int maxLength;// 最大长度
	private int minLength;// 最小长度//TODO
	private String dataType;// 数据类型
	private boolean isRequire;// 是否必填//TODO

	public ImportObj(String code, String name, int maxLength, String dataType) {
		super();
		this.code = code;
		this.name = name;
		this.maxLength = maxLength;
		this.dataType = dataType;
	}

	public ImportObj(String code, String name, int maxLength) {
		super();
		this.code = code;
		this.name = name;
		this.maxLength = maxLength;
	}

	public ImportObj(String code, String name, int maxLength, int minLength, String regular) {
		super();
		this.code = code;
		this.name = name;
		this.maxLength = maxLength;
		this.minLength = minLength;
	}

	public ImportObj(int order, String code, String name, int maxLength, int minLength, String dataType, boolean isRequire) {
		super();
		this.order = order;
		this.code = code;
		this.name = name;
		this.maxLength = maxLength;
		this.minLength = minLength;
		this.dataType = dataType;
		this.isRequire = isRequire;
	}

	public ImportObj(String code, String name, int maxLength, int minLength, String dataType, boolean isRequire) {
		super();
		this.code = code;
		this.name = name;
		this.maxLength = maxLength;
		this.minLength = minLength;
		this.dataType = dataType;
		this.isRequire = isRequire;
	}

	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public int getMaxLength() {
		return maxLength;
	}

	public void setMaxLength(int maxLength) {
		this.maxLength = maxLength;
	}

	public int getMinLength() {
		return minLength;
	}

	public void setMinLength(int minLength) {
		this.minLength = minLength;
	}

	public String getDataType() {
		return dataType;
	}

	public void setDataType(String dataType) {
		this.dataType = dataType;
	}

	public boolean isRequire() {
		return isRequire;
	}

	public void setRequire(boolean isRequire) {
		this.isRequire = isRequire;
	}

	public int getOrder() {
		return order;
	}

	public void setOrder(int order) {
		this.order = order;
	}

}
