package com.example.yangjing;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

public class ResultActivity extends AppCompatActivity {


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);
        TextView locationView=findViewById(R.id.textViewlocation);
        TextView q1view=findViewById(R.id.textView1);
        TextView q2view=findViewById(R.id.textView2);
        TextView q3view=findViewById(R.id.textView3);
        TextView q4view=findViewById(R.id.textView4);
        TextView q5view=findViewById(R.id.textView5);
        TextView numview=findViewById(R.id.textView14);
        TextView perview=findViewById(R.id.textView15);
        ImageView[] imageViews = new ImageView[5];
        imageViews[0]=findViewById(R.id.imageView1);
        imageViews[1]=findViewById(R.id.imageView2);
        imageViews[2]=findViewById(R.id.imageView3);
        imageViews[3]=findViewById(R.id.imageView4);
        imageViews[4]=findViewById(R.id.imageView5);

        q1view.setText("第一题");
        q2view.setText("第二题");
        q3view.setText("第三题");
        q4view.setText("第四题");
        q5view.setText("第五题");
        Bundle bundle = getIntent().getBundleExtra("pair_key");
        ExerciseData exerciseData = (ExerciseData) getIntent().getSerializableExtra("exercise_data");
        List<ExerciseActivity.UserAnswer> ua = exerciseData.getUserAnswers();
        String message = exerciseData.getMessage();


                locationView.setText(message);
                int rightnum=0;
                for(int i=0;i<5;i++){
                    if (String.valueOf(ua.get(i).useroption.charAt(0)).equals(ua.get(i).answer)){
                        imageViews[i].setImageResource(R.drawable.baseline_check_24);
                        rightnum++;
                    }
                    else {
                        imageViews[i].setImageResource(R.drawable.baseline_clear_24);
                    }
                }
                numview.setText(String.valueOf(rightnum));
                String per=String.valueOf(((double) rightnum/5)*100);
                perview.setText(per+"%");

                // 在这里进行你的逻辑操作






    }
}