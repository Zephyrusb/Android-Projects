package com.example.myapplication;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.*;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class PostJobActivity extends BaseActivity {

    Spinner spinnerTruckType, spinnerWheels, spinnerBrand, spinnerJobNature;
    EditText etCustomBrand, etFrom, etTo, etSalary;
    Button btnSubmitJob;

    DatabaseReference databaseJobs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_post_job);

        databaseJobs = FirebaseDatabase.getInstance().getReference("Jobs");

        spinnerTruckType = findViewById(R.id.spinnerTruckType);
        spinnerWheels = findViewById(R.id.spinnerWheels);
        spinnerBrand = findViewById(R.id.spinnerBrand);
        spinnerJobNature = findViewById(R.id.spinnerJobNature);
        etCustomBrand = findViewById(R.id.etCustomBrand);
        etFrom = findViewById(R.id.etFrom);
        etTo = findViewById(R.id.etTo);
        etSalary = findViewById(R.id.etSalary);
        btnSubmitJob = findViewById(R.id.btnSubmitJob);

        setupSpinners();

        spinnerBrand.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selected = spinnerBrand.getSelectedItem().toString();
                etCustomBrand.setVisibility(selected.equals("Other") ? View.VISIBLE : View.GONE);
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        btnSubmitJob.setOnClickListener(v -> postJob());
    }

    private void setupSpinners() {
        String[] truckTypes = {"Select type of truck", "Container", "Tanker", "Flatbed", "Tipper", "Trailer", "Refrigerated"};
        spinnerTruckType.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, truckTypes));

        String[] wheelOptions = {"Select No. of wheels", "4 Wheeler", "6 Wheeler", "8 Wheeler", "10 Wheeler", "12 Wheeler", "14 Wheeler", "16 Wheeler", "18 Wheeler", "22 Wheeler"};
        spinnerWheels.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, wheelOptions));

        String[] brands = {"Select brand", "Tata", "Ashok Leyland", "Eicher", "Mahindra", "BharatBenz", "Other"};
        spinnerBrand.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, brands));

        String[] jobNature = {"Nature of job", "Monthly", "Contractual", "Trip-wise"};
        spinnerJobNature.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, jobNature));
    }

    private void postJob() {
        String truckType = spinnerTruckType.getSelectedItem().toString();
        String wheels = spinnerWheels.getSelectedItem().toString();
        String brand = spinnerBrand.getSelectedItem().toString().equals("Other")
                ? etCustomBrand.getText().toString().trim()
                : spinnerBrand.getSelectedItem().toString();
        String from = etFrom.getText().toString().trim();
        String to = etTo.getText().toString().trim();
        String nature = spinnerJobNature.getSelectedItem().toString();
        String salary = etSalary.getText().toString().trim();
        String ownerId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        if (TextUtils.isEmpty(from) || TextUtils.isEmpty(to) || TextUtils.isEmpty(salary) || TextUtils.isEmpty(brand)) {
            Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        String jobId = databaseJobs.push().getKey();

        JobModel job = new JobModel(jobId, truckType, wheels, brand, from, to, nature, salary, ownerId);

        databaseJobs.child(jobId).setValue(job).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                Toast.makeText(this, "Job posted successfully!", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Failed to post job: " + task.getException(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
