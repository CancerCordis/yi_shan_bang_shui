package com.example.yangjing;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.util.Pair;
import android.view.View;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.gson.Gson;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Serializable;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class ExerciseActivity extends AppCompatActivity {
    private static TextView QuestionView;
    private static TextView NumView;
    private RadioGroup radioGroup;
    private static RadioButton rb1;
    private static RadioButton rb2;
    private static RadioButton rb3;
    private static RadioButton rb4;
    private static Button LastB;
    private static Button NextB;
    private static List<Question> questionList = new ArrayList<>();
    static class UserAnswer implements Serializable {
        private String questionNumber;
        private String questionText;
        String useroption;
        String answer;


        public  UserAnswer(String questionNumber, String questionText,String useroption, String answer) {
            this.questionNumber = questionNumber;
            this.questionText = questionText;
            this.useroption = useroption;
            this.answer = answer;
        }}
    static class Question {
        private String questionNumber;
        private String questionText;
        private List<String> options;
        private String answer;


        public Question(String questionNumber, String questionText, List<String> options, String answer) {
            this.questionNumber = questionNumber;
            this.questionText = questionText;
            this.options = options;
            this.answer = answer;
        }


        @Override
        public String toString() {
            return "Question{" +
                    "questionNumber='" + questionNumber + '\'' +
                    ", questionText='" + questionText + '\'' +
                    ", options=" + options +
                    ", answer='" + answer + '\'' +
                    '}';
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        final int[] a = {0};
        String[] choices;
        choices=new String[5];
        setContentView(R.layout.activity_exercise);
        Intent intent = getIntent();
        String message = intent.getStringExtra("location");
        QuestionView = findViewById(R.id.textView3);
        NumView=findViewById(R.id.textView4);
        radioGroup= findViewById(R.id.radioGroup);
        rb1=findViewById(R.id.radioButton);
        rb2=findViewById(R.id.radioButton2);
        rb3=findViewById(R.id.radioButton3);
        rb4=findViewById(R.id.radioButton4);
        LastB=findViewById(R.id.button15);
        NextB=findViewById(R.id.button14);
        LastB.setText("不测了");
        radioGroup.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                // 通过 checkedId 找到选中的 RadioButton
                RadioButton selectedRadioButton = findViewById(checkedId);

                // 获取选中的 RadioButton 的文本
                String selectedValue = selectedRadioButton.getText().toString();

                // 在这里可以将选中的值传递到后端进行处理
                // 例如，可以使用 Retrofit 或类似的库将值发送到服务器
            }
        });
        NextB.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                int selectedRadioButtonId = radioGroup.getCheckedRadioButtonId();
                Log.d("id", String.valueOf(selectedRadioButtonId));
                RadioButton nowb=findViewById(selectedRadioButtonId);
                choices[a[0]]=String.valueOf(nowb.getText().toString().charAt(0));
                if(a[0] ==0){
                    LastB.setText("上一题");
                }
                if(a[0] ==3){
                    NextB.setText("做好了");
                }
                if(a[0] ==4){

                    Log.d("a04","YEs");
                    Pair<String,String[]> uppair;
                    uppair=new Pair<>("http://192.168.0.103:5000/upload_options/112",choices);
                    new UpLoadOption().execute(uppair);
                    List<UserAnswer>ua=new ArrayList<>();
                    for (int i = 0; i < 5; i++) {
                        UserAnswer useranswer=new UserAnswer(questionList.get(i).questionNumber,questionList.get(i).questionText,choices[i],questionList.get(i).answer);
                        ua.add(useranswer);
                        Log.d("ua",useranswer.useroption);
                    }

                    ExerciseData exerciseData = new ExerciseData(ua, message);
                    Intent intent = new Intent(ExerciseActivity.this, ResultActivity.class);
                    intent.putExtra("exercise_data", exerciseData);
                    startActivity(intent);
                    a[0]=0;
                    finish();


                }else{

                    NumView.setText(questionList.get(a[0]+1).questionNumber+"/5");
                    QuestionView.setText(questionList.get(a[0]+1).questionText);
                    rb1.setText("A."+questionList.get(a[0]+1).options.get(0));
                    rb2.setText("B."+questionList.get(a[0]+1).options.get(1));
                    rb3.setText("C."+questionList.get(a[0]+1).options.get(2));
                    rb4.setText("D."+questionList.get(a[0]+1).options.get(3));
                    a[0] = a[0] +1;
                }


            }
        });
        LastB.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(a[0] ==4){
                    NextB.setText("下一题");
                }
                if(a[0] ==0){
                    finish();
                }else{
                    NumView.setText(questionList.get(a[0] -1).questionNumber+"/5");
                    QuestionView.setText(questionList.get(a[0]-1).questionText);
                    rb1.setText("A."+questionList.get(a[0]-1).options.get(0));
                    rb2.setText("B."+questionList.get(a[0]-1).options.get(1));
                    rb3.setText("C."+questionList.get(a[0]-1).options.get(2));
                    rb4.setText("D."+questionList.get(a[0]-1).options.get(3));
                    a[0]=a[0]-1;
                }




            }
        });
        new FetchDataTask(ExerciseActivity.this).execute("http://192.168.0.103:5000/download_questions/112/" + message);

    }
    private static class UpLoadOption extends AsyncTask<Pair<String,String[]>,Void,Void>{



        @Override
        protected Void doInBackground(Pair<String, String[]>... pairs) {
            try {
                Pair<String,String[]> tp=pairs[0];
                // 创建 OkHttpClient 实例
                OkHttpClient client = new OkHttpClient();
                String jsonData = new Gson().toJson(tp.second);
                Log.d("1", String.valueOf(tp.second[2]));
                RequestBody requestBody = RequestBody.create(MediaType.parse("application/json"), jsonData);
                // 构建请求对象，这里以 POST 请求为例
                Log.d("requestbody",requestBody.toString());
                Request request = new Request.Builder()
                        .url(tp.first)
                        .post(requestBody)
                        .build();
                // 发起请求并获取响应
                Response response = client.newCall(request).execute();

                // 处理响应，这里简单打印响应体
                if (response.isSuccessful()) {
                    String responseBody = response.body().string();
                    Log.d("Response: " ,responseBody);
                } else {
                    Log.d("Request failed with code: " , String.valueOf(response.code()));
                }
            } catch (Exception e) {
                // 处理异常
                e.printStackTrace();
            }
            return null;
        }
    }

    private static class FetchDataTask extends AsyncTask<String, Void, String> {

        private ProgressDialog progressDialog;
        private Context context;

        // Pass the context to the constructor
        public FetchDataTask(Context context) {
            this.context = context;
        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            // Check if the context is not null before creating the ProgressDialog
            if (context != null) {
                progressDialog = new ProgressDialog(context);
                progressDialog.setMessage("Loading...");
                progressDialog.show();
            }
        }

        @Override
        protected String doInBackground(String... params) {
            String questionUrl = params[0];

            try {
                URL url = new URL(questionUrl);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.connect();
                if (connection.getResponseCode() == HttpURLConnection.HTTP_OK) {
                    InputStream inputStream = connection.getInputStream();
                    BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream));
                    StringBuilder stringBuilder = new StringBuilder();
                    String line;
                    while ((line = bufferedReader.readLine()) != null) {
                        stringBuilder.append(line).append("\n");
                    }
                    bufferedReader.close();
                    inputStream.close();
                    return stringBuilder.toString();
                }
                connection.disconnect();
            } catch (Exception e) {
                e.printStackTrace();
            }

            return null;
        }

        @Override
        protected void onPostExecute(String result) {
            super.onPostExecute(result);
            // 解析 JSON 字符串
            JSONObject jsonObject = null;
            try {
                jsonObject = new JSONObject(result);
            } catch (JSONException e) {
                throw new RuntimeException(e);
            }

            // 获取 "questions" 数组
            JSONArray questionsArray = null;
            try {
                questionsArray = jsonObject.getJSONArray("questions");
            } catch (JSONException e) {
                throw new RuntimeException(e);
            }

            // 创建一个容器来存放问题对象


            // 遍历每个问题对象
            for (int i = 0; i < questionsArray.length(); i++) {
                JSONObject questionObject = null;
                try {
                    questionObject = questionsArray.getJSONObject(i);
                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }

                // 解析问题对象中的信息
                String questionNumber = null;
                try {
                    questionNumber = questionObject.getString("question_number");
                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }
                String questionText = null;
                try {
                    questionText = questionObject.getString("question");
                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }
                JSONArray optionsArray = null;
                try {
                    optionsArray = questionObject.getJSONArray("options");
                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }
                String answer = null;
                try {
                    answer = questionObject.getString("answer");
                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }

                // 将选项存放到 List<String> 中
                List<String> optionsList = new ArrayList<>();
                for (int j = 0; j < optionsArray.length(); j++) {
                    try {
                        optionsList.add(optionsArray.getString(j));
                    } catch (JSONException e) {
                        throw new RuntimeException(e);
                    }
                }

                Question question = new Question(questionNumber, questionText, optionsList, answer);
                questionList.add(question);
            }
            NumView.setText(questionList.get(0).questionNumber+"/5");
            QuestionView.setText(questionList.get(0).questionText);
            rb1.setText("A."+questionList.get(0).options.get(0));
            rb2.setText("B."+questionList.get(0).options.get(1));
            rb3.setText("C."+questionList.get(0).options.get(2));
            rb4.setText("D."+questionList.get(0).options.get(3));
            if (progressDialog != null && progressDialog.isShowing()) {
                progressDialog.dismiss();
            }
            Log.d("ques", result);
        }
    }
}
