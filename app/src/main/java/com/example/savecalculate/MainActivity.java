package com.example.savecalculate;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.LinearLayout;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

public class MainActivity extends AppCompatActivity {

    private EditText inputOriginalPrice, inputDiscounts;
    private CardView resultCardSaveCalc;
    private TextView textResultSummarySaveCalc, textResultDetailsSaveCalc;
    private AppCompatButton btnCalculateSaveCalc, btnResetSaveCalc, btnCopySaveCalc, btnShareSaveCalc;
    private LinearLayout bottomBarSaveCalc;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        inputOriginalPrice = findViewById(R.id.inputOriginalPrice);
        inputDiscounts = findViewById(R.id.inputDiscounts);
        resultCardSaveCalc = findViewById(R.id.resultCardSaveCalc);
        textResultSummarySaveCalc = findViewById(R.id.textResultSummarySaveCalc);
        textResultDetailsSaveCalc = findViewById(R.id.textResultDetailsSaveCalc);

        btnCalculateSaveCalc = findViewById(R.id.btnCalculateSaveCalc);
        btnResetSaveCalc = findViewById(R.id.btnResetSaveCalc);
        btnCopySaveCalc = findViewById(R.id.btnCopySaveCalc);
        btnShareSaveCalc = findViewById(R.id.btnShareSaveCalc);
        bottomBarSaveCalc = findViewById(R.id.bottomBarSaveCalc);

        setupInitialBar();

        btnCalculateSaveCalc.setOnClickListener(v -> {
            calculate();
            showBottomBarButtons();
        });

        btnResetSaveCalc.setOnClickListener(v -> {
            resetAll();
            setupInitialBar();
        });

        btnCopySaveCalc.setOnClickListener(v -> {
            copyResultToClipboard();
        });

        btnShareSaveCalc.setOnClickListener(v -> {
            shareResult();
        });
    }

    private void setupInitialBar() {
        btnCopySaveCalc.setVisibility(View.GONE);
        btnShareSaveCalc.setVisibility(View.GONE);

        LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) btnResetSaveCalc.getLayoutParams();
        params.weight = 3;
        btnResetSaveCalc.setLayoutParams(params);
    }

    private void showBottomBarButtons() {
        btnCopySaveCalc.setVisibility(View.VISIBLE);
        btnShareSaveCalc.setVisibility(View.VISIBLE);

        LinearLayout.LayoutParams copyParams = (LinearLayout.LayoutParams) btnCopySaveCalc.getLayoutParams();
        copyParams.weight = 1;
        btnCopySaveCalc.setLayoutParams(copyParams);

        LinearLayout.LayoutParams shareParams = (LinearLayout.LayoutParams) btnShareSaveCalc.getLayoutParams();
        shareParams.weight = 1;
        btnShareSaveCalc.setLayoutParams(shareParams);

        LinearLayout.LayoutParams resetParams = (LinearLayout.LayoutParams) btnResetSaveCalc.getLayoutParams();
        resetParams.weight = 1;
        btnResetSaveCalc.setLayoutParams(resetParams);
    }

    private void calculate() {
        String priceStr = inputOriginalPrice.getText().toString().trim();
        String discountsStr = inputDiscounts.getText().toString().trim();

        if (!priceStr.isEmpty() && !discountsStr.isEmpty()) {
            try {
                double originalPrice = Double.parseDouble(priceStr);

                // Parse discounts: support "20%+10%+5%"
                String[] splits = discountsStr.split("\\+");
                double runningPrice = originalPrice;
                double totalDiscountFraction = 0;
                StringBuilder discountSteps = new StringBuilder();

                for (String split : splits) {
                    split = split.trim();
                    if (split.endsWith("%")) {
                        double discValue = Double.parseDouble(split.replace("%", "")) / 100.0;
                        double stepSavings = runningPrice * discValue;
                        runningPrice = runningPrice * (1.0 - discValue);
                        discountSteps.append(split).append(": -").append(String.format("%.2f", stepSavings)).append("\n");
                    }
                }

                double finalPrice = runningPrice;
                double totalSavings = originalPrice - finalPrice;
                double effectiveDiscountRate = (totalSavings / originalPrice) * 100;

                resultCardSaveCalc.setVisibility(View.VISIBLE);
                textResultSummarySaveCalc.setText("Discount Calculation Result");

                String details = "Original Price: " + String.format("%.2f", originalPrice) +
                        "\nDiscount Steps:\n" + discountSteps.toString() +
                        "Final Price: " + String.format("%.2f", finalPrice) +
                        "\nTotal Savings: " + String.format("%.2f", totalSavings) +
                        "\nEffective Discount Rate: " + String.format("%.2f", effectiveDiscountRate) + "%";

                textResultDetailsSaveCalc.setText(details);

            } catch (Exception e) {
                resultCardSaveCalc.setVisibility(View.VISIBLE);
                textResultSummarySaveCalc.setText("Error: Invalid input");
                textResultDetailsSaveCalc.setText("Please enter a valid price and discount format (e.g. 20%+10%).");
            }
        }
    }

    private void resetAll() {
        inputOriginalPrice.setText("");
        inputDiscounts.setText("");
        resultCardSaveCalc.setVisibility(View.GONE);

        textResultSummarySaveCalc.setText("Result will appear here");
        textResultDetailsSaveCalc.setText("Details...");
    }

    private void copyResultToClipboard() {
        String result = textResultSummarySaveCalc.getText().toString() + "\n" +
                textResultDetailsSaveCalc.getText().toString();
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("SaveCalc Result", result);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Result copied to clipboard", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        String result = textResultSummarySaveCalc.getText().toString() + "\n" +
                textResultDetailsSaveCalc.getText().toString();
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, result);
        startActivity(Intent.createChooser(shareIntent, "Share result via"));
        Toast.makeText(this, "Share result", Toast.LENGTH_SHORT).show();
    }
}