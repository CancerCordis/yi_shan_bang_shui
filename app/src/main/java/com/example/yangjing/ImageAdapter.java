package com.example.yangjing;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ImageAdapter extends RecyclerView.Adapter<ImageAdapter.ViewHolder> {
    public interface OnImageClickListener {
        void onImageClick(Bitmap bitmap);
    }
    private static OnImageClickListener onImageClickListener;

    public void setOnImageClickListener(OnImageClickListener listener) {
        this.onImageClickListener = listener;
    }

    private static List<ImageModel> imageList;
    private Context context;

    public ImageAdapter(Context context, List<ImageModel> imageList) {
        this.context = context;
        this.imageList = imageList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_image, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ImageModel imageModel = imageList.get(position);
        String filename = imageModel.getImageName();
        Pattern pattern = Pattern.compile("(\\d+)_([^\\.]+)\\.jpg");
        Matcher matcher = pattern.matcher(filename);

        String resultString = null;
        String formattedDate = null;
        if (matcher.find()) {
            // 提取时间戳和结果
            String timestampString = matcher.group(1);
            resultString = matcher.group(2);

            // 将时间戳转为年月日的格式
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");
            try {
                Date date = new Date(Long.parseLong(timestampString));
                formattedDate = dateFormat.format(date);

                // 输出结果
                System.out.println("时间戳: " + timestampString);
                System.out.println("结果: " + resultString);
                System.out.println("格式化的时间戳: " + formattedDate);
            } catch (NumberFormatException e) {
                e.printStackTrace();
            }
        } else {
            System.out.println("未找到匹配的字符串");
        }
        holder.textView.setText(resultString);
        holder.textView2.setText(formattedDate);

        // 使用Glide加载图片
        Glide.with(context)
                .load(imageModel.getImageUrl())
                .into(holder.imageView);
    }

    @Override
    public int getItemCount() {
        return imageList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        TextView textView;
        TextView textView2;
        ViewHolder(View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.imageView);
            textView = itemView.findViewById(R.id.textView);
            textView2 = itemView.findViewById(R.id.textView2);
            imageView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Log.d("","111");
                    int position = getAdapterPosition();
                    if (position != RecyclerView.NO_POSITION) {
                        ImageModel imageModel = imageList.get(position);
                        Bitmap bitmap = getBitmapFromImageView(imageView);
                        // 调用方法将 Bitmap 传递给其他活动
                        onImageClick(bitmap);
                    }
                }
                private void onImageClick(Bitmap bitmap) {
                    if (onImageClickListener != null) {
                        onImageClickListener.onImageClick(bitmap);
                    }
                }
            });

        }
        private Bitmap getBitmapFromImageView(ImageView imageView) {
            Drawable drawable = imageView.getDrawable();
            if (drawable instanceof BitmapDrawable) {
                return ((BitmapDrawable) drawable).getBitmap();
            } else {
                return null;
            }
        }
    }
}
