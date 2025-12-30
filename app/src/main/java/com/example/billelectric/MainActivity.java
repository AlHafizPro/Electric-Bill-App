package com.example.billelectric;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.text.DecimalFormat;

public class MainActivity extends AppCompatActivity {

    private Spinner monthSpinner;
    private EditText unitsEditText;
    private SeekBar rebateSeekBar;
    private TextView rebateValue, totalCharges, finalCost, errorText;
    private Button calculateButton, saveButton;
    private DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        getSupportActionBar().setTitle("⚡ Bill Calculator");

        dbHelper = new DBHelper(this);
        findViews();
        setupMonthSpinner();
        setupRebateSlider();
        setupButtons();
    }

    private void findViews() {
        monthSpinner = findViewById(R.id.monthSpinner);
        unitsEditText = findViewById(R.id.unitsEditText);
        rebateSeekBar = findViewById(R.id.rebateSeekBar);
        rebateValue = findViewById(R.id.rebateValue);
        totalCharges = findViewById(R.id.totalCharges);
        finalCost = findViewById(R.id.finalCost);
        errorText = findViewById(R.id.errorText);
        calculateButton = findViewById(R.id.calculateButton);
        saveButton = findViewById(R.id.saveButton);
    }

    private void setupMonthSpinner() {
        String[] months = {"January", "February", "March", "April", "May", "June",
                "July", "August", "September", "October", "November", "December"};

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, months);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        monthSpinner.setAdapter(adapter);
    }

    private void setupRebateSlider() {
        rebateSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                rebateValue.setText(progress + "%");
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });
    }

    private void setupButtons() {
        calculateButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateBill();
            }
        });

        saveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveCurrentBill();
            }
        });

        Button savedBillsButton = findViewById(R.id.savedBillsButton);
        Button aboutButton = findViewById(R.id.aboutButton);

        savedBillsButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, BillListActivity.class);
                startActivity(intent);
            }
        });

        aboutButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, AboutActivity.class);
                startActivity(intent);
            }
        });
    }

    private void calculateBill() {
        errorText.setVisibility(View.GONE);

        String month = monthSpinner.getSelectedItem().toString();
        String unitsStr = unitsEditText.getText().toString().trim();
        int rebatePercent = rebateSeekBar.getProgress();

        if (unitsStr.isEmpty()) {
            showError("Please enter electricity units!");
            return;
        }

        double units = Double.parseDouble(unitsStr);

        if (units < 1 || units > 1000) {
            showError("Units must be between 1 and 1000!");
            return;
        }

        double total = calculateCharges(units);
        double discountAmount = total * (rebatePercent / 100.0);
        double finalAmount = total - discountAmount;

        DecimalFormat df = new DecimalFormat("0.00");

        totalCharges.setText("Total Charges: RM " + df.format(total));
        finalCost.setText("Final Cost (" + rebatePercent + "% discount): RM " + df.format(finalAmount));

        totalCharges.setVisibility(View.VISIBLE);
        finalCost.setVisibility(View.VISIBLE);
        saveButton.setVisibility(View.VISIBLE);

        saveButton.setTag(new double[]{units, rebatePercent, total, finalAmount});
    }

    private double calculateCharges(double units) {
        double charges = 0;

        if (units > 200) {
            charges += 200 * 0.218;
            units -= 200;
        } else {
            return units * 0.218;
        }

        if (units > 100) {
            charges += 100 * 0.334;
            units -= 100;
        } else {
            return charges + (units * 0.334);
        }

        if (units > 300) {
            charges += 300 * 0.516;
            units -= 300;
        } else {
            return charges + (units * 0.516);
        }

        charges += units * 0.546;
        return charges;
    }

    private void showError(String message) {
        errorText.setText(message);
        errorText.setVisibility(View.VISIBLE);
        totalCharges.setVisibility(View.GONE);
        finalCost.setVisibility(View.GONE);
        saveButton.setVisibility(View.GONE);
    }

    private void saveCurrentBill() {
        if (saveButton.getTag() == null) {
            Toast.makeText(this, "Calculate bill first!", Toast.LENGTH_SHORT).show();
            return;
        }

        double[] data = (double[]) saveButton.getTag();
        double units = data[0];
        double rebate = data[1];
        double total = data[2];
        double finalAmount = data[3];

        String month = monthSpinner.getSelectedItem().toString();

        long id = dbHelper.saveBill(month, units, rebate, total, finalAmount);

        if (id != -1) {
            Toast.makeText(this, "Bill saved successfully!", Toast.LENGTH_SHORT).show();

            unitsEditText.setText("");
            rebateSeekBar.setProgress(0);
            totalCharges.setVisibility(View.GONE);
            finalCost.setVisibility(View.GONE);
            saveButton.setVisibility(View.GONE);
            saveButton.setTag(null);
        } else {
            Toast.makeText(this, "Failed to save bill", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        dbHelper.close();
        super.onDestroy();
    }
}