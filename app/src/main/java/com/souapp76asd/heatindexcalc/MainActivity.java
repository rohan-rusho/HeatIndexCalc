package com.souapp76asd.heatindexcalc;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private EditText editTextTemp, editTextHumidity;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextTemp = findViewById(R.id.editTextTemp);
        editTextHumidity = findViewById(R.id.editTextHumidity);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnCopy = findViewById(R.id.btnCopy);
        btnShare = findViewById(R.id.btnShare);
        btnReset = findViewById(R.id.btnReset);
        resultCard = findViewById(R.id.resultCard);
        textResult = findViewById(R.id.textResult);

        resultCard.setVisibility(View.VISIBLE);
        textResult.setText("Feels-like temp will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateHeatIndex();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateHeatIndex() {
        String tempStr = editTextTemp.getText().toString().trim();
        String humidityStr = editTextHumidity.getText().toString().trim();

        if (tempStr.isEmpty() || humidityStr.isEmpty()) {
            Toast.makeText(this, "Enter temperature and humidity.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double tempC = Double.parseDouble(tempStr);
            double humidity = Double.parseDouble(humidityStr);

            if (tempC < 0 || humidity < 0 || humidity > 100) {
                resultText = "Temp and humidity must be ≥ 0, humidity ≤ 100.";
            } else {
                // Convert tempC to tempF for the formula
                double tempF = tempC * 9/5.0 + 32;
                // US National Weather Service formula
                double hiF =
                        -42.379 +
                                2.04901523 * tempF +
                                10.14333127 * humidity +
                                -0.22475541 * tempF * humidity +
                                -0.00683783 * tempF * tempF +
                                -0.05481717 * humidity * humidity +
                                0.00122874 * tempF * tempF * humidity +
                                0.00085282 * tempF * humidity * humidity +
                                -0.00000199 * tempF * tempF * humidity * humidity;

                // For T < 80°F or humidity < 40, the result is not accurate; return air temp
                if (tempF < 80 || humidity < 40) {
                    resultText = String.format(Locale.US, "Feels-like: %.2f°C (no effect)", tempC);
                } else {
                    double hiC = (hiF - 32) * 5/9.0; // convert back to Celsius
                    resultText = String.format(Locale.US, "Feels-like: %.2f°C", hiC);
                }
            }

            textResult.setText(resultText);
            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Input valid numbers only.", Toast.LENGTH_SHORT).show();
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
        }
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("HeatIndexCalc Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty()) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextTemp.setText("");
        editTextHumidity.setText("");
        resultText = "";
        textResult.setText("Feels-like temp will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}