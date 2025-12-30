package com.example.billelectric;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.text.DecimalFormat;

public class BillDetailActivity extends AppCompatActivity {

    private int billId;
    private BillItem bill;
    private DBHelper dbHelper;

    private TextView textMonth, textUnits, textRebate, textTotal, textFinal;
    private Button buttonEdit, buttonDelete;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bill_detail);

        getSupportActionBar().setTitle("📄 Bill Details");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        dbHelper = new DBHelper(this);
        billId = getIntent().getIntExtra("BILL_ID", -1);

        if (billId == -1) {
            Toast.makeText(this, "Error loading bill", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        findViews();
        loadBillDetails();
        setupButtons();
    }

    private void findViews() {
        textMonth = findViewById(R.id.textMonth);
        textUnits = findViewById(R.id.textUnits);
        textRebate = findViewById(R.id.textRebate);
        textTotal = findViewById(R.id.textTotal);
        textFinal = findViewById(R.id.textFinal);
        buttonEdit = findViewById(R.id.buttonEdit);
        buttonDelete = findViewById(R.id.buttonDelete);
    }

    private void loadBillDetails() {
        bill = dbHelper.getBillById(billId);

        if (bill != null) {
            DecimalFormat df = new DecimalFormat("0.00");

            textMonth.setText("Month: " + bill.getMonth());
            textUnits.setText("Units Used: " + bill.getUnits() + " kWh");
            textRebate.setText("Discount: " + bill.getRebate() + "%");
            textTotal.setText("Total Charges: RM " + df.format(bill.getTotalCharges()));
            textFinal.setText("Final Cost: RM " + df.format(bill.getFinalCost()));
        }
    }

    private void setupButtons() {
        buttonEdit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(BillDetailActivity.this,
                        "Edit feature coming soon!", Toast.LENGTH_SHORT).show();
            }
        });

        buttonDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDeleteDialog();
            }
        });
    }

    private void showDeleteDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Bill")
                .setMessage("Are you sure you want to delete this bill?")
                .setPositiveButton("Delete", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dbHelper.deleteBill(billId);
                        Toast.makeText(BillDetailActivity.this,
                                "Bill deleted!", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}