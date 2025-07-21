package com.chatsdk.database.model;

import java.io.Serializable;

@SuppressWarnings("serial")
public class GalleryImage implements Serializable {
	private String name;
	private String path;
	private boolean isSelected;

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getPath() {
		return path;
	}

	public void setPath(String path) {
		this.path = path;
	}

	public boolean isSelected() {
		return isSelected;
	}

	public void setSelected(boolean isSelected) {
		this.isSelected = isSelected;
	}
}
