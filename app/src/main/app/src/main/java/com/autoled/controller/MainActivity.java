package com.autoled.controller;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ToggleButton;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import java.util.HashMap;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private EditText ipEditText;
    private SeekBar brightnessSeekBar;
    private SeekBar turnSpeedSeekBar;
    private TextView brightnessText;
    private TextView turnSpeedText;
    private ToggleButton drlToggle;
    private ToggleButton leftTurnToggle;
    private ToggleButton rightTurnToggle;
    private ToggleButton hazardToggle;
    private Button connectButton;
    private Button saveButton;
    
    private RequestQueue requestQueue;
    private Handler handler;
    private String baseUrl = "";
    private boolean isConnected = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        requestQueue = Volley.newRequestQueue(this);
        handler = new Handler(Looper.getMainLooper());
        
        setupListeners();
    }

    private void initViews() {
        ipEditText = findViewById(R.id.ipEditText);
        brightnessSeekBar = findViewById(R.id.brightnessSeekBar);
        turnSpeedSeekBar = findViewById(R.id.turnSpeedSeekBar);
        brightnessText = findViewById(R.id.brightnessText);
        turnSpeedText = findViewById(R.id.turnSpeedText);
        drlToggle = findViewById(R.id.drlToggle);
        leftTurnToggle = findViewById(R.id.leftTurnToggle);
        rightTurnToggle = findViewById(R.id.rightTurnToggle);
        hazardToggle = findViewById(R.id.hazardToggle);
        connectButton = findViewById(R.id.connectButton);
        saveButton = findViewById(R.id.saveButton);

        ipEditText.setText("192.168.4.1");
        brightnessSeekBar.setProgress(230);
        turnSpeedSeekBar.setProgress(350);
        brightnessText.setText("Яркость: 230");
        turnSpeedText.setText("Скорость: 350 мс");
    }

    private void setupListeners() {
        connectButton.setOnClickListener(v -> connectToDevice());
        
        saveButton.setOnClickListener(v -> saveSettings());
        
        brightnessSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                brightnessText.setText("Яркость: " + progress);
                if (isConnected && fromUser) {
                    sendCommand("/api/drl_brightness?val=" + progress);
                }
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        turnSpeedSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                turnSpeedText.setText("Скорость: " + progress + " мс");
                if (isConnected && fromUser) {
                    sendCommand("/api/turn_speed?val=" + progress);
                }
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        drlToggle.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isConnected) {
                Toast.makeText(this, "DRL активен", Toast.LENGTH_SHORT).show();
            }
        });

        leftTurnToggle.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isConnected && isChecked) {
                sendCommand("/api/turn_left?state=1");
                rightTurnToggle.setChecked(false);
                hazardToggle.setChecked(false);
            }
        });

        rightTurnToggle.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isConnected && isChecked) {
                sendCommand("/api/turn_right?state=1");
                leftTurnToggle.setChecked(false);
                hazardToggle.setChecked(false);
            }
        });

        hazardToggle.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isConnected && isChecked) {
                sendCommand("/api/hazard?state=1");
                leftTurnToggle.setChecked(false);
                rightTurnToggle.setChecked(false);
            }
        });
    }

    private void connectToDevice() {
        String ip = ipEditText.getText().toString().trim();
        if (ip.isEmpty()) {
            Toast.makeText(this, "Введите IP адрес", Toast.LENGTH_SHORT).show();
            return;
        }

        baseUrl = "http://" + ip;
        
        StringRequest request = new StringRequest(Request.Method.GET, baseUrl + "/",
            response -> {
                isConnected = true;
                connectButton.setText("Подключено");
                connectButton.setEnabled(false);
                Toast.makeText(MainActivity.this, "Подключено к " + ip, Toast.LENGTH_SHORT).show();
            },
            error -> {
                isConnected = false;
                Toast.makeText(MainActivity.this, "Ошибка подключения: " + error.getMessage(), 
                    Toast.LENGTH_LONG).show();
            });

        requestQueue.add(request);
    }

    private void sendCommand(String endpoint) {
        if (!isConnected) {
            Toast.makeText(this, "Не подключено", Toast.LENGTH_SHORT).show();
            return;
        }

        StringRequest request = new StringRequest(Request.Method.GET, baseUrl + endpoint,
            response -> {
                // Команда выполнена успешно
            },
            error -> {
                Toast.makeText(this, "Ошибка команды", Toast.LENGTH_SHORT).show();
            });

        requestQueue.add(request);
    }

    private void saveSettings() {
        if (!isConnected) {
            Toast.makeText(this, "Не подключено", Toast.LENGTH_SHORT).show();
            return;
        }

        sendCommand("/save");
        Toast.makeText(this, "Настройки сохранены", Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (requestQueue != null) {
            requestQueue.cancelAll("AutoLED");
        }
    }
}
