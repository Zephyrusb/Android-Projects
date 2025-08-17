package com.example.myapplication;

import android.os.Bundle;
import android.view.View;
import android.widget.*;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class EditJobActivity extends BaseActivity {

    Spinner spinnerTruckType, spinnerWheels, spinnerBrand, spinnerJobNature;
    EditText etCustomBrand, etFrom, etTo, etSalary;
    Button btnUpdateJob;

    DatabaseReference databaseJobs;
    String jobId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_job);

        // Initialize Firebase
        databaseJobs = FirebaseDatabase.getInstance().getReference("Jobs");

        // Initialize UI components
        initializeViews();
        setupSpinners();

        // Get and validate intent extras
        getAndValidateIntentExtras();

        // Set up listeners
        setupListeners();
    }

    private void initializeViews() {
        spinnerTruckType = findViewById(R.id.spinnerTruckType);
        spinnerWheels = findViewById(R.id.spinnerWheels);
        spinnerBrand = findViewById(R.id.spinnerBrand);
        spinnerJobNature = findViewById(R.id.spinnerJobNature);
        etCustomBrand = findViewById(R.id.etCustomBrand);
        etFrom = findViewById(R.id.etFrom);
        etTo = findViewById(R.id.etTo);
        etSalary = findViewById(R.id.etSalary);
        btnUpdateJob = findViewById(R.id.btnUpdateJob);
    }

    private void setupSpinners() {
        // Truck types spinner
        String[] truckTypes = {"Select type of truck", "Container", "Tanker", "Flatbed", "Tipper", "Trailer", "Refrigerated"};
        spinnerTruckType.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, truckTypes));

        // Wheels spinner
        String[] wheelOptions = {"Select No. of wheels", "4 Wheeler", "6 Wheeler", "8 Wheeler", "10 Wheeler", "12 Wheeler", "14 Wheeler", "16 Wheeler", "18 Wheeler", "22 Wheeler"};
        spinnerWheels.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, wheelOptions));

        // Brand spinner
        String[] brands = {"Select brand", "Tata", "Ashok Leyland", "Eicher", "Mahindra", "BharatBenz", "Other"};
        spinnerBrand.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, brands));

        // Job nature spinner
        String[] jobNature = {"Nature of job", "Monthly", "Contractual", "Trip-wise"};
        spinnerJobNature.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, jobNature));
    }

    private void getAndValidateIntentExtras() {
        // Get all intent extras with null checks
        jobId = getIntent().getStringExtra("jobId");
        if (jobId == null) {
            Toast.makeText(this, "Job ID not provided", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        String truckType = getIntent().getStringExtra("truckType");
        String wheels = getIntent().getStringExtra("wheels");
        String brand = getIntent().getStringExtra("brand");
        String from = getIntent().getStringExtra("from");
        String to = getIntent().getStringExtra("to");
        String nature = getIntent().getStringExtra("nature");
        String salary = getIntent().getStringExtra("salary");

        // Pre-fill the form with existing data
        setSpinnerValue(spinnerTruckType, truckType != null ? truckType : "");
        setSpinnerValue(spinnerWheels, wheels != null ? wheels : "");
        setSpinnerValue(spinnerJobNature, nature != null ? nature : "");

        // Handle brand specially for "Other" case
        if (brand != null) {
            if (brand.equals("Other")) {
                // If brand is "Other", show custom brand field
                etCustomBrand.setVisibility(View.VISIBLE);
                String customBrand = getIntent().getStringExtra("customBrand");
                etCustomBrand.setText(customBrand != null ? customBrand : "");
            } else {
                // Regular brand selection
                setSpinnerValue(spinnerBrand, brand);
                etCustomBrand.setVisibility(View.GONE);
            }
        } else {
            // Brand is null, default to "Select brand"
            spinnerBrand.setSelection(0);
            etCustomBrand.setVisibility(View.GONE);
        }

        // Set other fields
        etFrom.setText(from != null ? from : "");
        etTo.setText(to != null ? to : "");
        etSalary.setText(salary != null ? salary : "");
    }

    private void setupListeners() {
        // Brand spinner listener for "Other" selection
        spinnerBrand.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedBrand = parent.getItemAtPosition(position).toString();
                etCustomBrand.setVisibility(selectedBrand.equals("Other") ? View.VISIBLE : View.GONE);

                // Clear custom brand field when switching away from "Other"
                if (!selectedBrand.equals("Other")) {
                    etCustomBrand.setText("");
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        // Update button click listener
        btnUpdateJob.setOnClickListener(v -> updateJob());
    }

    private void setSpinnerValue(Spinner spinner, String value) {
        if (value == null || value.isEmpty()) {
            spinner.setSelection(0); // Default to first item
            return;
        }

        ArrayAdapter adapter = (ArrayAdapter) spinner.getAdapter();
        if (adapter != null) {
            for (int i = 0; i < adapter.getCount(); i++) {
                if (adapter.getItem(i).toString().equalsIgnoreCase(value)) {
                    spinner.setSelection(i);
                    return;
                }
            }
            spinner.setSelection(0); // Default if value not found
        }
    }

    private void updateJob() {
        // Get current values with null checks
        String truckType = spinnerTruckType.getSelectedItem() != null ?
                spinnerTruckType.getSelectedItem().toString() : "";
        String wheels = spinnerWheels.getSelectedItem() != null ?
                spinnerWheels.getSelectedItem().toString() : "";
        String nature = spinnerJobNature.getSelectedItem() != null ?
                spinnerJobNature.getSelectedItem().toString() : "";

        // Handle brand selection (regular or "Other")
        String brand;
        if (spinnerBrand.getSelectedItem() != null) {
            String selectedBrand = spinnerBrand.getSelectedItem().toString();
            brand = selectedBrand.equals("Other") ?
                    etCustomBrand.getText().toString().trim() :
                    selectedBrand;
        } else {
            brand = "";
        }

        String from = etFrom.getText().toString().trim();
        String to = etTo.getText().toString().trim();
        String salary = etSalary.getText().toString().trim();

        // Validate all fields
        if (truckType.equals("Select type of truck") ||
                wheels.equals("Select No. of wheels") ||
                nature.equals("Nature of job") ||
                from.isEmpty() ||
                to.isEmpty() ||
                salary.isEmpty() ||
                brand.isEmpty()) {

            Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // Get current user ID
        String ownerId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        // Create updated job object
        JobModel updatedJob = new JobModel(jobId, truckType, wheels, brand, from, to, nature, salary, ownerId);

        // Update in Firebase
        databaseJobs.child(jobId).setValue(updatedJob)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(this, "Job updated successfully!", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(this, "Failed to update job", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}