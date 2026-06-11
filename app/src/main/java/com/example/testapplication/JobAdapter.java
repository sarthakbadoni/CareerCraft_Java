package com.example.testapplication;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class JobAdapter extends RecyclerView.Adapter<JobAdapter.JobViewHolder> {

    List<Job> jobList;

    public JobAdapter(List<Job> jobList) {
        this.jobList = jobList;
    }

    @NonNull
    @Override
    public JobViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.job_item, parent, false);

        return new JobViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull JobViewHolder holder, int position) {

        Job job = jobList.get(position);

        holder.role.setText(job.role);
        holder.match.setText("Match Score: " + job.match_score + "%");
        holder.salary.setText("Salary: " + job.average_salary_india);
        holder.reason.setText(job.why_recommended);
    }

    @Override
    public int getItemCount() {
        return jobList.size();
    }

    public static class JobViewHolder extends RecyclerView.ViewHolder {

        TextView role, match, salary, reason;

        public JobViewHolder(@NonNull View itemView) {
            super(itemView);

            role = itemView.findViewById(R.id.tvRole);
            match = itemView.findViewById(R.id.tvMatch);
            salary = itemView.findViewById(R.id.tvSalary);
            reason = itemView.findViewById(R.id.tvReason);
        }
    }
}