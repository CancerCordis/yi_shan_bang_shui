package com.example.yangjing;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.method.ScrollingMovementMethod;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomsheet.BottomSheetDialog;

import org.json.JSONException;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

public class TakeFragment extends Fragment {
    private static final int REQUEST_IMAGE_CAPTURE = 101;
    private static final int REQUEST_IMAGE_PICK = 102;
    private ImageView imageView;
    private String textView;
    private String baiketext;
    Map<String, InputStream> stringToInputStreamMap = new HashMap<>();
    public TakeFragment() {
        // Required empty public constructor
    }

    @SuppressLint("WrongThread")
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                Bundle savedInstanceState) {

            View view = inflater.inflate(R.layout.fragment_take, container, false);
            imageView = view.findViewById(R.id.imageView2);

            Button cameraButton = view.findViewById(R.id.button);
            Button galleryButton = view.findViewById(R.id.button8);

        cameraButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                dispatchTakePictureIntent();
            }
        });

        galleryButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {


                openGallery();
            }
        });
        Bitmap bitmap = getBitmapFromArguments(getArguments());
        if (bitmap != null) {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, 80, baos);
            byte[] bitmapData = baos.toByteArray();
            InputStream inputStream = new ByteArrayInputStream(bitmapData);
            if (inputStream != null) {

                processImageFromInputStream(inputStream);


            }
            imageView.setImageBitmap(bitmap);

        }
        return view;
    }
    private Bitmap getBitmapFromArguments(Bundle arguments) {
        if (arguments != null && arguments.containsKey("bitmap")) {
            byte[] byteArray = arguments.getByteArray("bitmap");
            return BitmapFactory.decodeByteArray(byteArray, 0, byteArray.length);
        }
        return null;
    }
    private void dispatchTakePictureIntent() {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (takePictureIntent.resolveActivity(requireActivity().getPackageManager()) != null) {
            startActivityForResult(takePictureIntent, REQUEST_IMAGE_CAPTURE);
        }
    }

    private void openGallery() {
        Intent galleryIntent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(galleryIntent, REQUEST_IMAGE_PICK);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == Activity.RESULT_OK) {
            if (requestCode == REQUEST_IMAGE_CAPTURE) {
                // 处理拍摄照片

                Bundle extras = data.getExtras();
                Log.d("",extras.toString());
                if (extras != null) {
                    Bitmap imageBitmap = (Bitmap) extras.get("data");
                    if (imageBitmap != null) {
                        ByteArrayOutputStream baos = new ByteArrayOutputStream();
                        imageBitmap.compress(Bitmap.CompressFormat.JPEG, 100, baos);
                        byte[] bitmapData = baos.toByteArray();
                        InputStream inputStream = new ByteArrayInputStream(bitmapData);
                        if (inputStream != null) {

                            processImageFromInputStream(inputStream);


                        }
                        imageView.setImageBitmap(imageBitmap);
                    }
                }
            } else if (requestCode == REQUEST_IMAGE_PICK && data != null) {
                // 处理从相册选择的图片
                Uri selectedImageUri = data.getData();
                if (selectedImageUri != null) {
                    try {
                        InputStream inputStream = requireActivity().getContentResolver().openInputStream(selectedImageUri);
                        if (inputStream != null) {

                            processImageFromInputStream(inputStream);
                        }
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            }
        }
    }

    private byte[] readBytesFromInputStream(InputStream inputStream) throws IOException {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        byte[] buffer = new byte[1024];
        int bytesRead;

        while ((bytesRead = inputStream.read(buffer)) != -1) {
            byteArrayOutputStream.write(buffer, 0, bytesRead);
        }

        return byteArrayOutputStream.toByteArray();
    }

    private void processImageFromInputStream(InputStream inputStream) {
        File tempFile = null;
        try {
            // 创建一个临时文件
            tempFile = createTempImageFile();
            // 将输入流中的数据写入临时文件
            writeInputStreamToFile(inputStream, tempFile);
            // 获取临时文件的路径
            String imagePath = tempFile.getAbsolutePath();
            new LandmarkTask().execute(imagePath);
            // 调用 Landmark 类的方法并传递临时文件的路径
            // 显示图像
            Bitmap selectedImageBitmap = BitmapFactory.decodeFile(imagePath);
            imageView.setImageBitmap(selectedImageBitmap);
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (tempFile != null) {
                // 删除临时文件
                tempFile.delete();
            }
            if (inputStream != null) {
                try {
                    inputStream.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }
    private class LandmarkTask extends AsyncTask<String, Void, String> {

        protected String doInBackground(String... imagePath) {
            // 在后台线程中执行网络请求
            String result = Landmark.landmark(imagePath[0]);
            return result;
        }


        protected void onPostExecute(String result) {
            super.onPostExecute(result);
            // 处理网络请求的响应，更新 UI
            if (result != null) {
                textView=result;
                ContentValues values = new ContentValues();
                Context context = getActivity();
                new BaikeTask().execute(result);
            }
        }
    }
    private class BaikeTask extends AsyncTask<String, Void, String> {


        protected String doInBackground(String... neirong) {
            // 在后台线程中执行网络请求
            String result = null;
            try {
                Log.d("",neirong[0]);
                if(neirong[0].equals("")) return "无法识别";
                result = BaiduBaike.Baike(neirong[0]);
            } catch (IOException | JSONException e) {
                throw new RuntimeException(e);
                 
            }
            return result;
        }


        protected void onPostExecute(String result) {
            super.onPostExecute(result);
            // 处理网络请求的响应，更新 UI
            if (result != null) {

                baiketext=result;

                BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(getActivity());
                bottomSheetDialog.setContentView(R.layout.result);
                bottomSheetDialog.setCanceledOnTouchOutside(false);
                // 获取并更新 BottomSheetDialog 中的视图
                TextView resulttext = bottomSheetDialog.findViewById(R.id.textView11);
                TextView baike = bottomSheetDialog.findViewById(R.id.textView13);
                Button out=bottomSheetDialog.findViewById(R.id.button13);
                Button toEX=bottomSheetDialog.findViewById(R.id.button9);
                if(baiketext.equals("无法识别")){
                    toEX.setVisibility(View.GONE);
                }
                else {
                    toEX.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            Intent intent = new Intent(getContext(), ExerciseActivity.class);

                            // 在 Intent 中添加字符串数据
                            String message = textView;

                            intent.putExtra("location", message);
                            bottomSheetDialog.dismiss();

                            // 启动另一个活动
                            startActivity(intent);
                        }
                    });
                }
                out.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        bottomSheetDialog.dismiss();
                    }
                });
                baike.setMovementMethod(new ScrollingMovementMethod());
                baike .setOnTouchListener(new View.OnTouchListener() {
                    @Override
                    public boolean onTouch(View v, MotionEvent event) {
                        v.getParent().requestDisallowInterceptTouchEvent(true);
                        switch (event.getAction() & MotionEvent.ACTION_MASK) {
                            case MotionEvent.ACTION_UP:
                                v.getParent().requestDisallowInterceptTouchEvent(false);
                                break;
                        }
                        return false;
                    }
                });
                resulttext.setText(textView);
                baike.setText(baiketext);


                // 显示 BottomSheetDialog
                bottomSheetDialog.show();
                if(textView.trim().isEmpty()){
                    Log.d("","不用上传");
                }else{
// 获取 ImageView 中的 Drawable 并转换为 Bitmap
                    Bitmap bitmap = ((BitmapDrawable)imageView.getDrawable()).getBitmap();
                    imageView.setImageBitmap(bitmap);
                    ImageTra. uploadImage(bitmap,textView);

                }


            }
        }
    }

    private File createTempImageFile() throws IOException {
        String tempFileName = "temp_image.jpg";
        File storageDir = requireContext().getExternalCacheDir();
        return new File(storageDir, tempFileName);
    }

    private void writeInputStreamToFile(InputStream inputStream, File outputFile) throws IOException {
        try (FileOutputStream fos = new FileOutputStream(outputFile)) {
            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                fos.write(buffer, 0, bytesRead);
            }
        }
    }
}
