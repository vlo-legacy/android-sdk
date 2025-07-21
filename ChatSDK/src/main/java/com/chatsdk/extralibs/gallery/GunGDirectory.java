package com.chatsdk.extralibs.gallery;

import java.util.ArrayList;

public class GunGDirectory {
	private String name;
	private String path;
	private int numImage;
	private int numImageSelected;
	private String date;

	private ArrayList<GunGPhoto> listImage = new ArrayList<GunGPhoto>();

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

	public ArrayList<GunGPhoto> getListImage() {
		return listImage;
	}

	public void setListImage(ArrayList<GunGPhoto> listImage) {
		this.listImage = listImage;
	}

	public String getDate() {
		return date;
	}

	public void setDate(String date) {
		this.date = date;
	}

	public void addImage(GunGPhoto image) {
		listImage.add(image);
	}

	public String getPathImage(int position) {
		return ((GunGPhoto) getListImage().get(position)).getPath();
	}

	public GunGPhoto getFirstImage() {
		if (!listImage.isEmpty()) {
			return listImage.get(0);
		}
		return null;
	}
}
