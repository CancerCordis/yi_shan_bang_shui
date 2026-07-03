package com.example.yangjing;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.amap.api.maps.MapsInitializer;
import com.google.android.material.tabs.TabLayout;

import java.io.ByteArrayOutputStream;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button buttonshow;
        MapsInitializer.updatePrivacyShow(this,true,true);
        MapsInitializer.updatePrivacyAgree(this,true);
        TabLayout tabLayout = findViewById(R.id.tabLayout);
        TabLayout.Tab tab1=tabLayout.getTabAt(0);
        TabLayout.Tab tab2=tabLayout.getTabAt(1);
        TabLayout.Tab tab3=tabLayout.getTabAt(2);
        TabLayout.Tab tab4=tabLayout.getTabAt(3);
        FragmentManager fragmentManager = getSupportFragmentManager();
        TakeFragment myf=new TakeFragment();
        MyDBHelper dbHelper = new MyDBHelper(this);
        SQLiteDatabase database = dbHelper.getWritableDatabase();
        isTableExists("MBRdb",database);
        if (!myf.isAdded()) {
            FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
            transaction.replace(R.id.frameLayout, myf);
            transaction.commit();
        }

        tab1.view.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!myf.isAdded()) {
                    FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
                    transaction.replace(R.id.frameLayout, myf);
                    transaction.commit();
                }
            }
        });

        tab2.view.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ShowFragment myf2=new ShowFragment();
                if (!myf2.isAdded()) {
                    FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
                    transaction.replace(R.id.frameLayout, myf2);
                    transaction.commit();
                }
            }
        });
        tab3.view.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ReviewFragment myf3=new ReviewFragment();
                if (!myf3.isAdded()) {
                    FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
                    transaction.replace(R.id.frameLayout, myf3);
                    transaction.commit();
                }
            }
        });
        tab4.view.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                PersonalFragment myf4=new PersonalFragment();
                if (!myf4.isAdded()) {
                    FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
                    transaction.replace(R.id.frameLayout, myf4);
                    transaction.commit();
                }
            }
        });
        Intent intent = getIntent();
        if (intent != null) {
            int imageResource = intent.getIntExtra("imageResource", 0);
            String text = intent.getStringExtra("text");

            // 传递数据给 Fragment
            TakeFragment fragment = new TakeFragment();
            Bundle bundle = new Bundle();
            bundle.putInt("imageResource", imageResource);
            bundle.putString("text", text);
            fragment.setArguments(bundle);

            // 将 Fragment 添加到主活动中
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.frameLayout, fragment)
                    .commit();
        }
        Bitmap bitmap = getBitmapFromIntent(getIntent());

        // 在这里处理获取到的 Bitmap，例如传递给 TakeFragment
        if (bitmap != null) {
            TakeFragment takeFragment = new TakeFragment();
            Bundle args = new Bundle();
            args.putByteArray("bitmap", convertBitmapToByteArray(bitmap));
            takeFragment.setArguments(args);

            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.frameLayout, takeFragment)
                    .commit();
        }


    }
    private Bitmap getBitmapFromIntent(Intent intent) {
        if (intent != null && intent.hasExtra("bitmap")) {
            byte[] byteArray = intent.getByteArrayExtra("bitmap");
            return BitmapFactory.decodeByteArray(byteArray, 0, byteArray.length);
        }
        return null;
    }

    private byte[] convertBitmapToByteArray(Bitmap bitmap) {
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
        return stream.toByteArray();
    }
    public boolean isTableExists(String tableName, SQLiteDatabase db) {
        String query = "SELECT name FROM sqlite_master WHERE type='table' AND name='" + tableName + "'";
        Cursor cursor = db.rawQuery(query, null);
        boolean exists = (cursor != null && cursor.getCount() > 0);
        if (cursor != null) {
            cursor.close();
        }
        if(exists) Log.d("","表已存在");
        return exists;
    }
}