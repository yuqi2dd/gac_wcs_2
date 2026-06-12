package workbench.app.cc.entities.generated;

import java.io.Serializable;

import workbench.entities.generated.Notice;
import workbench.entities.generated.Role;

public class NoticeReader implements Serializable {

	private static final long serialVersionUID = -567370110868702640L;
	
	private String id;

	private Notice notice;
	
	private Role role;

	public Notice getNotice() {
		return notice;
	}

	public void setNotice(Notice notice) {
		this.notice = notice;
	}
	
	public Role getRole() {
		return role;
	}

	public void setRole(Role role) {
		this.role = role;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}
	
}
