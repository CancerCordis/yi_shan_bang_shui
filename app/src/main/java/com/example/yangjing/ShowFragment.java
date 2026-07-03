package com.example.yangjing;

import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.fragment.app.Fragment;

import com.baidu.location.BDAbstractLocationListener;
import com.baidu.location.BDLocation;
import com.baidu.location.LocationClient;
import com.baidu.location.LocationClientOption;
import com.baidu.mapapi.map.BaiduMap;
import com.baidu.mapapi.map.BitmapDescriptor;
import com.baidu.mapapi.map.BitmapDescriptorFactory;
import com.baidu.mapapi.map.MapStatus;
import com.baidu.mapapi.map.MapStatusUpdate;
import com.baidu.mapapi.map.MapStatusUpdateFactory;
import com.baidu.mapapi.map.MapView;
import com.baidu.mapapi.map.MarkerOptions;
import com.baidu.mapapi.map.MyLocationConfiguration;
import com.baidu.mapapi.map.MyLocationData;
import com.baidu.mapapi.map.OverlayOptions;
import com.baidu.mapapi.model.LatLng;
import com.baidu.mapapi.search.core.SearchResult;
import com.baidu.mapapi.search.geocode.GeoCodeOption;
import com.baidu.mapapi.search.geocode.GeoCodeResult;
import com.baidu.mapapi.search.geocode.GeoCoder;
import com.baidu.mapapi.search.geocode.OnGetGeoCoderResultListener;
import com.baidu.mapapi.search.geocode.ReverseGeoCodeResult;

import org.json.JSONArray;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link ShowFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class ShowFragment extends Fragment {
    private MapView mMapView = null;
    private BaiduMap mBaiduMap;
    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";
    private Button dingwei;
    private Button locationButton;
    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;
    private View rootview;
    private LocationClient mLocationClient;
    private String city;
    public ShowFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment ShowFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static ShowFragment newInstance(String param1, String param2) {
        ShowFragment fragment = new ShowFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }


    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        // Inflate the layout for this fragment
        LocationClient.setAgreePrivacy(true);
        rootview=inflater.inflate(R.layout.fragment_show,container,false);
        mMapView =  rootview.findViewById(R.id.bmapView);
        dingwei=rootview.findViewById(R.id.button3);
        locationButton=rootview.findViewById(R.id.button4);
        mBaiduMap = mMapView.getMap();
        mBaiduMap.setMyLocationEnabled(true);

        class MyLocationListener extends BDAbstractLocationListener {
            @Override
            public void onReceiveLocation(BDLocation location) {
                // mapView 销毁后不在处理新接收的位置
                if (location == null || mMapView == null) {
                    return;
                }

                // 处理定位结果
                handleLocation(location);
            }

            private boolean isFirstLoc = true;

            private void handleLocation(BDLocation location) {
                MyLocationData locData = new MyLocationData.Builder()
                        .accuracy(location.getRadius())
                        .direction(location.getDirection())
                        .latitude(location.getLatitude())
                        .longitude(location.getLongitude())
                        .build();

                mBaiduMap.setMyLocationData(locData);

                if (isFirstLoc) {
                    MyLocationConfiguration configuration = new MyLocationConfiguration(
                            MyLocationConfiguration.LocationMode.NORMAL,
                            true,
                            null,
                            0,
                            0
                    );
                    mBaiduMap.setMyLocationConfiguration(configuration);

                    double latitude = location.getLatitude();
                    double longitude = location.getLongitude();

                    // 将地图视角移动到当前位置
                    LatLng targetLatLng = new LatLng(latitude, longitude);
                    MapStatus mapStatus = new MapStatus.Builder().target(targetLatLng).zoom(16.0f).build();
                    MapStatusUpdate mapStatusUpdate = MapStatusUpdateFactory.newMapStatus(mapStatus);
                    mBaiduMap.setMapStatus(mapStatusUpdate);

                    isFirstLoc = false;
                }
            }
        }

        dingwei.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (mLocationClient != null && mLocationClient.isStarted()) {
                    mLocationClient.stop();
                }

                try {
                    mLocationClient = new LocationClient(requireActivity().getApplicationContext());
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }

                LocationClientOption option = new LocationClientOption();
                option.setOpenGps(true);
                option.setCoorType("bd09ll");
                option.setScanSpan(1000);
                mLocationClient.setLocOption(option);
                MyLocationListener myLocationListener = new MyLocationListener();
                mLocationClient.registerLocationListener(myLocationListener);
                mLocationClient.start();
            }
        });
        locationButton.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View view) {
                new GetImageListTask().execute("http://192.168.0.103:5000/all_locations/112");
            }

        });


        return rootview;
    }
    private void addPointToMap(LatLng point, BaiduMap baiduMap) {
        // 创建标记
        MarkerOptions markerOptions = new MarkerOptions()
                .position(point)
                .icon(BitmapDescriptorFactory.fromResource(R.mipmap.ic_launcher)); // 设置标记图标

        // 添加标记到地图
        baiduMap.addOverlay(markerOptions);
    }

    private class GetImageListTask extends AsyncTask<String, Void, List<String>> {
        @Override
        protected List<String> doInBackground(String... params) {
            String imageUrl = params[0];
            List<String> locationNames = new ArrayList<>();

            try {
                URL url = new URL(imageUrl);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.connect();

                if (connection.getResponseCode() == HttpURLConnection.HTTP_OK) {
                    InputStream responseStream = connection.getInputStream();
                    BufferedReader reader = new BufferedReader(new InputStreamReader(responseStream, "UTF-8"));
                    StringBuilder responseStringBuilder = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        responseStringBuilder.append(line);
                    }
                    // 假设响应是包含地点名称的JSON数组


                    reader.close();
                    JSONArray jsonArray = new JSONArray(responseStringBuilder.toString());

                    // 遍历数组并将每个元素添加到imageUrls列表中
                    for (int i = 0; i < jsonArray.length(); i++) {
                        String location = jsonArray.getString(i);
                        locationNames.add(location);
                    }

                }
                connection.disconnect();
            } catch (Exception e) {
                e.printStackTrace();
            }

            List<String> responseStringBuilder;
            return locationNames;
        }

        @Override
        protected void onPostExecute(List<String> result) {
            if (result != null && !result.isEmpty()) {


                for (String locationName : result) {
                    GeoCoder mCoder = GeoCoder.newInstance();
                    OnGetGeoCoderResultListener listener = new OnGetGeoCoderResultListener() {
                        @Override
                        public void onGetGeoCodeResult(GeoCodeResult geoCodeResult) {
                            if (null != geoCodeResult && null != geoCodeResult.getLocation()) {
                                if (geoCodeResult == null || geoCodeResult.error != SearchResult.ERRORNO.NO_ERROR) {
                                    //没有检索到结果
                                    Log.d("geo","no");
                                    return;
                                } else {
                                    BitmapDescriptor bitmap = BitmapDescriptorFactory
                                            .fromResource(R.drawable.hr);
                                    double latitude = geoCodeResult.getLocation().latitude;
                                    double longitude = geoCodeResult.getLocation().longitude;
                                    LatLng point = new LatLng(latitude, longitude+0.02);
                                    OverlayOptions option = new MarkerOptions()
                                            .position(point).icon(bitmap).anchor(0.5f, 0.5f).scaleX(0.2f).scaleY(0.2f);;
                                    mBaiduMap.addOverlay(option);
                                }
                            }
                        }

                        @Override
                        public void onGetReverseGeoCodeResult(ReverseGeoCodeResult reverseGeoCodeResult) {

                        }
                    };
                    mCoder.setOnGetGeoCodeResultListener(listener);
                    if(1==1){

                        mCoder.geocode(new GeoCodeOption().city("上海").address(locationName));
                        mCoder.destroy();
                    }



                }
            }
        }
    }
    @Override
    public void onResume() {
        super.onResume();
        //在activity执行onResume时执行mMapView. onResume ()，实现地图生命周期管理
        mMapView.onResume();
    }
    @Override
    public void onPause() {
        super.onPause();
        //在activity执行onPause时执行mMapView. onPause ()，实现地图生命周期管理
        mMapView.onPause();
    }
    @Override
    public void onDestroy() {
        super.onDestroy();
        // 在activity执行onDestroy时执行mMapView.onDestroy()，实现地图生命周期管理
        mBaiduMap.setMyLocationEnabled(false);
        mMapView.onDestroy();
        mMapView = null;
    }
}




