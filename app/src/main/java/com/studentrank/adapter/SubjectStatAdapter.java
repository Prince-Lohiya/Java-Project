package com.studentrank.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.studentrank.R;
import com.studentrank.model.SubjectStats;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * RecyclerView adapter displaying subject-wise average, high/low marks, and pass rate.
 */
public class SubjectStatAdapter extends RecyclerView.Adapter<SubjectStatAdapter.StatViewHolder> {

    private final List<SubjectStats> items = new ArrayList<>();

    public void submitList(List<SubjectStats> list) {
        items.clear();
        if (list != null) {
            items.addAll(list);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public StatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_subject_stat, parent, false);
        return new StatViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StatViewHolder holder, int position) {
        SubjectStats st = items.get(position);
        holder.tvTitle.setText(st.getSubject().getCode() + " - " + st.getSubject().getName());
        holder.tvAvgPct.setText(String.format(Locale.US, "%.1f%%", st.getAveragePercentage()));
        holder.progressBar.setProgress((int) Math.round(st.getAveragePercentage()));

        if (st.getStudentCount() == 0) {
            holder.tvDetails.setText("No marks entered yet");
        } else {
            holder.tvDetails.setText(String.format(
                    Locale.US,
                    "Avg: %.1f/%d  •  High: %d  •  Low: %d  •  Pass Rate: %.0f%% (%d/%d)",
                    st.getAverageMarks(),
                    st.getSubject().getMaxMarks(),
                    st.getHighestMarks(),
                    st.getLowestMarks(),
                    st.getPassRate(),
                    st.getPassCount(),
                    st.getStudentCount()
            ));
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class StatViewHolder extends RecyclerView.ViewHolder {
        final TextView tvTitle;
        final TextView tvAvgPct;
        final ProgressBar progressBar;
        final TextView tvDetails;

        StatViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvStatSubjectTitle);
            tvAvgPct = itemView.findViewById(R.id.tvStatAvgPct);
            progressBar = itemView.findViewById(R.id.progressSubjectAvg);
            tvDetails = itemView.findViewById(R.id.tvStatDetails);
        }
    }
}
