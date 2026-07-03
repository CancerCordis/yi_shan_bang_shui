package com.example.yangjing;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class HistoryActivity extends AppCompatActivity implements ImageAdapter.OnImageClickListener {
    private RecyclerView recyclerView;
    private ImageAdapter imageAdapter;
    private List<ImageModel> imageList;
    private ImageView imageView;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        recyclerView = findViewById(R.id.recyclerView);
        imageList = new ArrayList<>();
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        imageAdapter = new ImageAdapter(this, imageList);
        imageAdapter.setOnImageClickListener(this);
        recyclerView.setAdapter(imageAdapter);
        new GetImageListTask().execute("http://192.168.0.103:5000/image_list/112");
    }
    @Override
    public void onImageClick(Bitmap bitmap) {
        Intent intent = new Intent(this, MainActivity.class);
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, stream);
        byte[] byteArray = stream.toByteArray();
        intent.putExtra("bitmap", byteArray);
        startActivity(intent);
    }

    // AsyncTask 用于获取图片列表
    private class GetImageListTask extends AsyncTask<String, Void, List<String>> {
        @Override
        protected List<String> doInBackground(String... params) {
            String imageUrl = params[0];
            List<String> imageUrls = new ArrayList<>();

            try {
                URL url = new URL(imageUrl);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.connect();

                if (connection.getResponseCode() == HttpURLConnection.HTTP_OK) {
                    InputStream responseStream = connection.getInputStream();
                    // 解析服务器返回的图片列表

                    imageUrls = parseImageList(responseStream);
                    Log.d("imageUrl",imageUrls .toString());
                    responseStream.close();
                }
                connection.disconnect();
            } catch (Exception e) {
                e.printStackTrace();
            }

            return imageUrls;
        }

        @Override
        protected void onPostExecute(List<String> result) {
            if (result != null && !result.isEmpty()) {
                // 遍历图片列表，为每张图片创建新的 AsyncTask 下载并显示图片

                for (String imageUrl : result) {
                    // 使用路由 /download_images/<user_id>/<filename> 获取图片

                    new DownloadImageTask().execute(imageUrl);
                }
            }
        }
    }

    // AsyncTask 用于下载并显示图片
    private class DownloadImageTask extends AsyncTask<String, Void, Bitmap> {
        private  String imagename;
        @Override
        protected Bitmap doInBackground(String... params) {
            String imageUrl = params[0];
            imagename=getFileNameFromUrl(imageUrl);
            Log.d("imageUrl",imageUrl);
            try {
                URL url = new URL(imageUrl);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setDoInput(true);
                connection.connect();
                return BitmapFactory.decodeStream(connection.getInputStream());
            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
        }

        @Override
        protected void onPostExecute(Bitmap result) {
            if (result != null) {

                imageList.add(generateImageModel(imagename,result));
                // 通知适配器数据发生变化
                imageAdapter.notifyDataSetChanged();
            }
        }
        private String getFileNameFromUrl(String imageUrl) {
            // 使用字符串处理方法获取最后一个斜杠后的内容
            int lastSlashIndex = imageUrl.lastIndexOf("/");
            if (lastSlashIndex != -1 && lastSlashIndex < imageUrl.length() - 1) {
                return imageUrl.substring(lastSlashIndex + 1);
            }
            return "";
        }
    }

    // 解析服务器返回的图片列表
    public static List<String> parseImageList(InputStream stream) {
        List<String> imageUrls = new ArrayList<>();

        try {
            // 将输入流转换为字符串
            Scanner scanner = new Scanner(stream, "UTF-8").useDelimiter("\\A");
            String response = scanner.hasNext() ? scanner.next() : "";

            // 解析JSON数组
            JSONArray jsonArray = new JSONArray(response);
            for (int i = 0; i < jsonArray.length(); i++) {
                String fileName = jsonArray.getString(i);
                // 构建完整的图片URL，假设服务器返回的是相对路径
                String imageUrl = "http://192.168.0.103:5000/download_images/112/" + fileName;
                imageUrls.add(imageUrl);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return imageUrls;
    }
    private ImageModel generateImageModel(String name,Bitmap bitmap) {
        // 创建一个新的 ImageModel 对象
        return new ImageModel(name, bitmap);
    }

}
