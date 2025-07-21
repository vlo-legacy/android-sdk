package com.chatsdk.database.model;

import java.util.ArrayList;

public class GalleryDirectory {
	private String name;
	private String path;
	private int numImage;
	private int numImageSelected;
	private String date;

	private ArrayList<GalleryImage> listImage = new ArrayList<GalleryImage>();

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

	public int getNumImage() {
		return numImage;
	}

	public void setNumImage(int numImage) {
		this.numImage = numImage;
	}

	public int getNumImageSelected() {
		return numImageSelected;
	}

	public void setNumImageSelected(int numImageSelected) {
		this.numImageSelected = numImageSelected;
	}

	public ArrayList<GalleryImage> getListImage() {
		return listImage;
	}

	public void setListImage(ArrayList<GalleryImage> listImage) {
		this.listImage = listImage;
	}

	public String getDate() {
		return date;
	}

	public void setDate(String date) {
		this.date = date;
	}

	public void addImage(GalleryImage image) {
		listImage.add(image);
	}

	public GalleryImage getFirstImage() {
		if (!listImage.isEmpty()) {
			return listImage.get(0);
		}
		return null;
	}
}
