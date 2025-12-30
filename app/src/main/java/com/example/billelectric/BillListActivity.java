package com.example.billelectric;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.text.DecimalFormat;
import java.util.ArrayList;

public class BillListActivity extends AppCompatActivity {

    private ListView listView;
    private DBHelper dbHelper;
    private ArrayList<BillItem> billList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bill_list);

        getSupportActionBar().setTitle("📋 Saved Bills");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        dbHelper = new DBHelper(this);
        listView = findViewById(R.id.listViewBills);
        TextView emptyText = findViewById(R.id.emptyText);

        loadBills();
        setupListView(emptyText);
    }

    private void loadBills() {
        billList = dbHelper.getAllBills();
    }

    private void setupListView(TextView emptyText) {
        if (billList.isEmpty()) {
            emptyText.setVisibility(View.VISIBLE);
            listView.setVisibility(View.GONE);
        } else {
            emptyText.setVisibility(View.GONE);
            listView.setVisibility(View.VISIBLE);

            ArrayList<String> displayList = new ArrayList<>();
            DecimalFormat df = new DecimalFormat("0.00");

            for (BillItem bill : billList) {
                String display = bill.getMonth() + " - RM " + df.format(bill.getFinalCost());
                displayList.add(display);
            }

            ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                    android.R.layout.simple_list_item_1, displayList);
            listView.setAdapter(adapter);

            listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                @Override
                public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                    BillItem bill = billList.get(position);
                    Intent intent = new Intent(BillListActivity.this, BillDetailActivity.class);
                    intent.putExtra("BILL_ID", bill.getId());
                    startActivity(intent);
                }
            });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBills();
        TextView emptyText = findViewById(R.id.emptyText);
        setupListView(emptyText);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}