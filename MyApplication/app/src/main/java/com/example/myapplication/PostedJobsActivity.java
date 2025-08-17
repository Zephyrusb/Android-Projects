package com.example.myapplication;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

import java.util.ArrayList;

public class PostedJobsActivity extends BaseActivity {

    ListView listPostedJobs;
    ArrayAdapter<String> adapter;
    ArrayList<String> jobTitles;
    ArrayList<JobModel> jobObjects;

    DatabaseReference jobsRef;
    String currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_posted_jobs);

        listPostedJobs = findViewById(R.id.listPostedJobs);
        jobTitles = new ArrayList<>();
        jobObjects = new ArrayList<>();
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, jobTitles);
        listPostedJobs.setAdapter(adapter);

        currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        jobsRef = FirebaseDatabase.getInstance().getReference("Jobs");

        loadUserJobs();

        listPostedJobs.setOnItemClickListener((parent, view, position, id) -> showOptionsDialog(position));
    }

    private void loadUserJobs() {
        jobsRef.orderByChild("ownerId").equalTo(currentUserId)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot snapshot) {
                        jobTitles.clear();
                        jobObjects.clear();

                        for (DataSnapshot jobSnapshot : snapshot.getChildren()) {
                            JobModel job = jobSnapshot.getValue(JobModel.class);
                            jobTitles.add(job.getTruckType() + " (" + job.getFrom() + " → " + job.getTo() + ")");
                            jobObjects.add(job);
                        }

                        adapter.notifyDataSetChanged();
                    }

                    @Override
                    public void onCancelled(DatabaseError error) {
                        Toast.makeText(PostedJobsActivity.this,         "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void showOptionsDialog(int position) {
        JobModel selectedJob = jobObjects.get(position);

        String[] options = {"View", "Edit", "Delete"};

        new AlertDialog.Builder(this)
                .setTitle("Job Options")
                .setItems(options, (dialog, which) -> {
                    switch (which) {
                        case 0: viewJob(selectedJob); break;
                        case 1: editJob(selectedJob); break;
                        case 2: deleteJob(selectedJob); break;
                    }
                })
                .show();
    }

    private void viewJob(JobModel job) {
        String message = "\nTruck Type: " + job.getTruckType() +
                "\n\nWheels: " + job.getWheels() +
                "\n\nBrand: " + job.getBrand() +
                "\n\nFrom: " + job.getFrom() +
                "\n\nTo: " + job.getTo() +
                "\n\nNature: " + job.getJobNature() +
                "\n\nSalary: ₹" + job.getSalary();

        new AlertDialog.Builder(this)
                .setTitle("Job Details\n")
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }

    private void editJob(JobModel job) {
        Intent intent = new Intent(this, EditJobActivity.class); // You’ll create this activity
        intent.putExtra("jobId", job.getJobId());
        intent.putExtra("truckType", job.getTruckType());
        intent.putExtra("wheels", job.getWheels());
        intent.putExtra("brand", job.getBrand());
        intent.putExtra("customBrand", job.getBrand()); // if brand is "Other"
        intent.putExtra("from", job.getFrom());
        intent.putExtra("to", job.getTo());
        intent.putExtra("nature", job.getJobNature());
        intent.putExtra("salary", job.getSalary());
        startActivity(intent);
    }

    private void deleteJob(JobModel job) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Job")
                .setMessage("Are you sure you want to delete this job?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    jobsRef.child(job.getJobId()).removeValue()
                            .addOnSuccessListener(aVoid -> Toast.makeText(this, "Job deleted", Toast.LENGTH_SHORT).show())
                            .addOnFailureListener(e -> Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                })
                .setNegativeButton("No", null)
                .show();
    }
}
