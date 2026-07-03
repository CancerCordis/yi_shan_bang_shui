package com.example.yangjing;

import android.graphics.Bitmap;

public class ImageModel {

    private String imageName;
    private Bitmap image;

    public ImageModel(String imageName,Bitmap image) {
        this.imageName = imageName;
        this.image= image;
    }

    public String getImageName() {
        return imageName;
    }

    public Bitmap getImageUrl() {
        return image;
    }
}
