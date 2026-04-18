package com.example.interfacetest;

import android.Manifest;
import android.annotation.SuppressLint;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.speech.RecognizerIntent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import ai.picovoice.porcupine.PorcupineManager;
import ai.picovoice.porcupine.PorcupineManagerCallback;

public class MainActivity3 extends AppCompatActivity {

    TextView textView;
    Button listenButton, connect, disconnect;
    Handler handler = new Handler(Looper.getMainLooper());
    BluetoothAdapter bluetoothAdapter;
    BluetoothSocket bluetoothSocket;
    OutputStream outputStream;
    private PorcupineManager porcupineManager;

    private static final UUID HC05_UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        setContentView(R.layout.activity_main3);

        textView = findViewById(R.id.command);
        listenButton = findViewById(R.id.listen1);
        connect = findViewById(R.id.connect);
        disconnect = findViewById(R.id.disconnect);

        bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
        if (bluetoothAdapter == null) {
            Toast.makeText(this, "Bluetooth not supported on this device", Toast.LENGTH_SHORT).show();
        }

        listenButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startSpeechRecognition();
            }
        });

        connect.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                connectToBluetoothDevice();
            }
        });

        disconnect.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                disconnectBluetooth();
            }
        });


        if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.BLUETOOTH) != PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(this, android.Manifest.permission.BLUETOOTH_ADMIN) != PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(this, android.Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.BLUETOOTH, Manifest.permission.BLUETOOTH_ADMIN, Manifest.permission.RECORD_AUDIO}, 1);
        }

        PorcupineManagerCallback wakeWordCallback = new PorcupineManagerCallback() {
            @Override
            public void invoke(int keywordIndex) {
                if (keywordIndex == 0) {
                    handler.post(new Runnable() {
                        @Override
                        public void run() {
                            startSpeechRecognition();
                        }
                    });
                }
            }
        };
        try {
            porcupineManager = new PorcupineManager.Builder()
                    .setAccessKey("tNq8SdOm4hRUQ3X1fsRf6M7m97Zj7LjxySLKb2MOqtOoP76mpBue/Q==")
                    .setKeywordPath("picovoice_files/Hey-Smart_en_android_v3_0_0.ppn")
                    .setSensitivity(0.1f)
                    .build(this, wakeWordCallback);
        } catch (Exception e) {
            e.printStackTrace();
        }

        connectToBluetoothDevice();
        startWakeWordDetectionLoop();
    }

    private void startWakeWordDetectionLoop() {
        new Thread(new Runnable() {
            @Override
            public void run() {
                while (true) {
                    try {
                        porcupineManager.start();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        }).start();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 111 && resultCode == RESULT_OK) {
            ArrayList<String> results = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            if (results != null && !results.isEmpty()) {
                String recognizedText = results.get(0).toLowerCase();
                if (recognizedText.contains("turn left")) {
                    textView.setText("Turning Left");
                    sendCommandToBluetooth(26);
                } else if (recognizedText.contains("turn right")) {
                    textView.setText("Turning Right");
                    sendCommandToBluetooth(22);
                } else if (recognizedText.contains("switch off")) {
                    textView.setText("Switch Off");
                    sendCommandToBluetooth(5);
                } else {
                    textView.setText("Unknown Command");
                }
            }
        }
    }

    private void startSpeechRecognition() {
        Speak();
    }

//    private void stopContinuousSpeechRecognition() {
//        isListening = false;
//    }

    private void sendCommandToBluetooth(int command) {
        if (bluetoothSocket != null) {
            try {
                if (outputStream == null) {
                    outputStream = bluetoothSocket.getOutputStream();
                }
                String commandStr = String.valueOf(command);
                outputStream.write(commandStr.getBytes());
                Toast.makeText(this, "Send command to Bluetooth " + commandStr, Toast.LENGTH_SHORT).show();
            } catch (IOException e) {
                e.printStackTrace();
                Toast.makeText(this, "Failed to send command to Bluetooth", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void connectToBluetoothDevice() {
        if (bluetoothSocket == null || !bluetoothSocket.isConnected()) {
            if (bluetoothAdapter != null && !bluetoothAdapter.isEnabled()) {
                Intent enableBtIntent = new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);
                if (ActivityCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
                    // TODO: Consider calling
                    // ActivityCompat#requestPermissions
                    // here to request the missing permissions, and then overriding
                    // public void onRequestPermissionsResult(int requestCode, String[] permissions,
                    // int[] grantResults)
                    // to handle the case where the user grants the permission. See the documentation
                    // for ActivityCompat#requestPermissions for more details.
                    return;
                }
                startActivityForResult(enableBtIntent, 111);
            } else {
                Set<BluetoothDevice> pairedDevices = bluetoothAdapter.getBondedDevices();
                if (pairedDevices.size() > 0) {
                    for (BluetoothDevice device : pairedDevices) {
                        if (device.getName().equals("HC-05")) {
                            try {
                                bluetoothSocket = device.createRfcommSocketToServiceRecord(HC05_UUID);
                                bluetoothSocket.connect();
                                Toast.makeText(this, "Connected to HC-05", Toast.LENGTH_SHORT).show();
                            } catch (IOException e) {
                                e.printStackTrace();
                                Toast.makeText(this, "Failed to connect to HC-05", Toast.LENGTH_SHORT).show();
                            }
                        }
                    }
                }
            }
        }
    }

    private void disconnectBluetooth() {

        if (bluetoothSocket != null) {
            try {
                bluetoothSocket.close();
                Toast.makeText(this, "Disconnected from HC-05", Toast.LENGTH_SHORT).show();
            } catch (IOException e) {
                e.printStackTrace();
                Toast.makeText(this, "Failed to disconnect from HC-05", Toast.LENGTH_SHORT).show();
            }
        }
    }



    @Override
    protected void onPause() {
        super.onPause();
    }

    private void Speak() {
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.US);
        try {
            startActivityForResult(intent, 111);
        } catch (Exception e) {
            Toast.makeText(this, "Failed to start speech recognition", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (porcupineManager != null) {
            try {
                porcupineManager.delete();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        disconnectBluetooth();
    }
}