package com.example.exp1;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.database.Cursor;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

public class MainActivity extends AppCompatActivity {

    EditText etEmpId, etName, etAddress, etDesignation;
    Button btnInsert, btnUpdate, btnDelete, btnSearch, btnViewAll, btnClear;
    DBHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        db = new DBHelper(this);

        etEmpId = findViewById(R.id.etEmpId);
        etName = findViewById(R.id.etName);
        etAddress = findViewById(R.id.etAddress);
        etDesignation = findViewById(R.id.etDesignation);

        btnInsert = findViewById(R.id.btnInsert);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnDelete = findViewById(R.id.btnDelete);
        btnSearch = findViewById(R.id.btnSearch);
        btnViewAll = findViewById(R.id.btnViewAll);
        btnClear = findViewById(R.id.btnClear);

        btnInsert.setOnClickListener(v -> insert());
        btnUpdate.setOnClickListener(v -> update());
        btnDelete.setOnClickListener(v -> delete());
        btnSearch.setOnClickListener(v -> searchById());
        btnViewAll.setOnClickListener(v -> viewAll());
        btnClear.setOnClickListener(v -> clearFields());
    }

    private void insert() {
        String id = etEmpId.getText().toString().trim();
        String name = etName.getText().toString().trim();
        String addr = etAddress.getText().toString().trim();
        String desig = etDesignation.getText().toString().trim();

        if (TextUtils.isEmpty(id) || TextUtils.isEmpty(name)) {
            Toast.makeText(this, "Employee ID & Name are required", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean ok = db.insertEmployee(id, name, addr, desig);
        if (ok) {
            Toast.makeText(this, "Inserted", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Insert failed (duplicate ID?)", Toast.LENGTH_SHORT).show();
        }
    }

    private void update() {
        String id = etEmpId.getText().toString().trim();
        String name = etName.getText().toString().trim();
        String addr = etAddress.getText().toString().trim();
        String desig = etDesignation.getText().toString().trim();

        if (TextUtils.isEmpty(id)) {
            Toast.makeText(this, "Employee ID is required to update", Toast.LENGTH_SHORT).show();
            return;
        }
        if (TextUtils.isEmpty(name)) {
            Toast.makeText(this, "Name cannot be empty", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean ok = db.updateEmployee(id, name, addr, desig);
        Toast.makeText(this, ok ? "Updated" : "No record with that ID", Toast.LENGTH_SHORT).show();
    }

    private void delete() {
        String id = etEmpId.getText().toString().trim();
        if (TextUtils.isEmpty(id)) {
            Toast.makeText(this, "Employee ID is required to delete", Toast.LENGTH_SHORT).show();
            return;
        }
        boolean ok = db.deleteEmployee(id);
        Toast.makeText(this, ok ? "Deleted" : "No record with that ID", Toast.LENGTH_SHORT).show();
    }

    private void searchById() {
        String id = etEmpId.getText().toString().trim();
        if (TextUtils.isEmpty(id)) {
            Toast.makeText(this, "Enter Employee ID to search", Toast.LENGTH_SHORT).show();
            return;
        }

        try (Cursor c = db.getEmployeeById(id)) {
            if (c != null && c.moveToFirst()) {
                String name = c.getString(c.getColumnIndexOrThrow(DBHelper.COL_NAME));
                String addr = c.getString(c.getColumnIndexOrThrow(DBHelper.COL_ADDRESS));
                String desig = c.getString(c.getColumnIndexOrThrow(DBHelper.COL_DESIGNATION));

                // Fill fields and show dialog
                etName.setText(name);
                etAddress.setText(addr);
                etDesignation.setText(desig);

                String msg = "ID: " + id + "\nName: " + name
                        + "\nAddress: " + addr + "\nDesignation: " + desig;

                showDialog("Employee Found", msg);
            } else {
                showDialog("Not Found", "No employee with ID: " + id);
            }
        }
    }

    private void viewAll() {
        try (Cursor c = db.getAllEmployees()) {
            if (c == null || c.getCount() == 0) {
                showDialog("Employees", "No records");
                return;
            }
            StringBuilder sb = new StringBuilder();
            while (c.moveToNext()) {
                String id = c.getString(c.getColumnIndexOrThrow(DBHelper.COL_ID));
                String name = c.getString(c.getColumnIndexOrThrow(DBHelper.COL_NAME));
                String addr = c.getString(c.getColumnIndexOrThrow(DBHelper.COL_ADDRESS));
                String desig = c.getString(c.getColumnIndexOrThrow(DBHelper.COL_DESIGNATION));
                sb.append("ID: ").append(id)
                        .append("\nName: ").append(name)
                        .append("\nAddress: ").append(addr)
                        .append("\nDesignation: ").append(desig)
                        .append("\n----------------------\n");
            }
            showDialog("All Employees", sb.toString());
        }
    }

    private void clearFields() {
        etEmpId.setText("");
        etName.setText("");
        etAddress.setText("");
        etDesignation.setText("");
        etEmpId.requestFocus();
    }

    private void showDialog(String title, String message) {
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("OK", (d, w) -> d.dismiss())
                .show();
    }
}
