package com.studentrank.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.studentrank.R;
import com.studentrank.model.Student;
import com.studentrank.model.StudentPerformance;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * RecyclerView adapter displaying students with quick actions for marks, edit, delete, and details.
 */
public class StudentAdapter extends RecyclerView.Adapter<StudentAdapter.StudentViewHolder> {

    public interface OnStudentActionListener {
        void onStudentClicked(StudentPerformance performance);
        void onEnterMarksClicked(Student student);
        void onEditClicked(Student student);
        void onDeleteClicked(Student student);
    }

    private final List<StudentPerformance> items = new ArrayList<>();
    private final OnStudentActionListener listener;

    public StudentAdapter(OnStudentActionListener listener) {
        this.listener = listener;
    }

    public void submitList(List<StudentPerformance> list) {
        items.clear();
        if (list != null) {
            items.addAll(list);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public StudentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_student, parent, false);
        return new StudentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StudentViewHolder holder, int position) {
        StudentPerformance sp = items.get(position);
        Student s = sp.getStudent();

        holder.tvName.setText(s.getName());
        holder.tvMeta.setText(String.format(Locale.US, "%s  •  %s  •  %s (Sem %d)",
                s.getStudentId(), s.getUsn(), s.getClassName(), s.getSemester()));

        if (!sp.hasMarks()) {
            holder.tvBadge.setText("NO MARKS");
            holder.tvBadge.setBackgroundResource(R.drawable.bg_badge_fail);
            holder.tvBadge.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.sr_text_secondary));
        } else {
            String text = String.format(Locale.US, "%.1f%% (%s)", sp.getPercentage(), sp.getGrade());
            holder.tvBadge.setText(text);
            holder.tvBadge.setBackgroundResource(sp.isPassed() ? R.drawable.bg_badge_pass : R.drawable.bg_badge_fail);
            holder.tvBadge.setTextColor(ContextCompat.getColor(
                    holder.itemView.getContext(),
                    sp.isPassed() ? R.color.sr_pass : R.color.sr_fail));
        }

        holder.itemView.setOnClickListener(v -> listener.onStudentClicked(sp));
        holder.btnMarks.setOnClickListener(v -> listener.onEnterMarksClicked(s));
        holder.btnEdit.setOnClickListener(v -> listener.onEditClicked(s));
        holder.btnDelete.setOnClickListener(v -> listener.onDeleteClicked(s));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class StudentViewHolder extends RecyclerView.ViewHolder {
        final TextView tvName;
        final TextView tvMeta;
        final TextView tvBadge;
        final MaterialButton btnMarks;
        final MaterialButton btnEdit;
        final MaterialButton btnDelete;

        StudentViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvStudentName);
            tvMeta = itemView.findViewById(R.id.tvStudentMeta);
            tvBadge = itemView.findViewById(R.id.tvStudentPctBadge);
            btnMarks = itemView.findViewById(R.id.btnStudentMarks);
            btnEdit = itemView.findViewById(R.id.btnStudentEdit);
            btnDelete = itemView.findViewById(R.id.btnStudentDelete);
        }
    }
}
