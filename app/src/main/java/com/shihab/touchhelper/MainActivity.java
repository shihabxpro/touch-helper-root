package com.shihab.touchhelper;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import java.io.BufferedReader;
import java.io.InputStreamReader;

public class MainActivity extends Activity {

    private TextView statusText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        statusText = findViewById(R.id.statusText);

        bind(R.id.btnBrightnessUp, () -> changeBrightness(25));
        bind(R.id.btnBrightnessDown, () -> changeBrightness(-25));
        bind(R.id.btnQs, () -> runRoot("cmd statusbar expand-settings", "Quick Settings খোলা হলো"));
        bind(R.id.btnNotif, () -> runRoot("cmd statusbar expand-notifications", "Notification খোলা হলো"));
        bind(R.id.btnDisplay, () -> openSettings(Settings.ACTION_DISPLAY_SETTINGS));
        bind(R.id.btnWifi, () -> openSettings(Settings.ACTION_WIFI_SETTINGS));
        bind(R.id.btnBluetooth, () -> openSettings(Settings.ACTION_BLUETOOTH_SETTINGS));
        bind(R.id.btnAllSettings, () -> openSettings(Settings.ACTION_SETTINGS));
        bind(R.id.btnRotate, this::toggleAutoRotate);

        refreshBrightness();
    }

    private void bind(int id, Runnable action) {
        Button b = findViewById(id);
        b.setOnClickListener(v -> action.run());
    }

    private void runRoot(String command, String successMessage) {
        try {
            Process p = Runtime.getRuntime().exec(new String[]{"su", "-c", command});
            int code = p.waitFor();
            if (code == 0) {
                show(successMessage);
            } else {
                String err = readStream(p.getErrorStream());
                show("ব্যর্থ (code " + code + ")" + (err.isEmpty() ? "" : ": " + err));
            }
        } catch (Exception e) {
            show("Root কমান্ড চালানো যায়নি: " + e.getMessage());
        }
    }

    private String runRootForOutput(String command) {
        try {
            Process p = Runtime.getRuntime().exec(new String[]{"su", "-c", command});
            String out = readStream(p.getInputStream()).trim();
            p.waitFor();
            return out;
        } catch (Exception e) {
            return "";
        }
    }

    private String readStream(java.io.InputStream is) throws Exception {
        BufferedReader br = new BufferedReader(new InputStreamReader(is));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = br.readLine()) != null) {
            if (sb.length() > 0) sb.append('\n');
            sb.append(line);
        }
        br.close();
        return sb.toString();
    }

    private void changeBrightness(int delta) {
        String curStr = runRootForOutput("settings get system screen_brightness");
        int cur = 120;
        try {
            cur = Integer.parseInt(curStr.trim());
        } catch (Exception ignored) {
        }
        int next = cur + delta;
        if (next < 0) next = 0;
        if (next > 255) next = 255;
        final int target = next;
        runRoot("settings put system screen_brightness_mode 0; settings put system screen_brightness " + target,
                "ব্রাইটনেস: " + target + " / 255");
        statusText.setText("ব্রাইটনেস: " + target + " / 255");
    }

    private void refreshBrightness() {
        String curStr = runRootForOutput("settings get system screen_brightness");
        if (curStr == null || curStr.isEmpty()) {
            statusText.setText("ব্রাইটনেস: জানা যায়নি (root দিন)");
        } else {
            statusText.setText("ব্রাইটনেস: " + curStr + " / 255");
        }
    }

    private void toggleAutoRotate() {
        String cur = runRootForOutput("settings get system accelerometer_rotation").trim();
        if ("1".equals(cur)) {
            runRoot("settings put system accelerometer_rotation 0", "অটো-রোটেশন বন্ধ");
        } else {
            runRoot("settings put system accelerometer_rotation 1", "অটো-রোটেশন চালু");
        }
    }

    private void openSettings(String action) {
        try {
            Intent intent = new Intent(action);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
        } catch (Exception e) {
            show("সেটিংস খোলা যায়নি: " + e.getMessage());
        }
    }

    private void show(String msg) {
        statusText.setText(msg);
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }
}
