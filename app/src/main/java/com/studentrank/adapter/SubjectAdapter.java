package com.studentrank.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.studentrank.R;
import com.studentrank.model.Subject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * RecyclerView adapter for Subject management (edit & delete).
 */
public class SubjectAdapter extends RecyclerView.Adapter<SubjectAdapter.SubjectViewHolder> {

    public interface OnSubjectActionListener {
        void onEditSubject(Subject subject);
        void onDeleteSubject(Subject subject);
    }

    private final List<Subject> items = new ArrayList<>();
    private final OnSubjectActionListener listener;

    public SubjectAdapter(OnSubjectActionListener listener) {
        this.listener = listener;
    }

    public void submitList(List<Subject> subjects) {
        items.clear();
        if (subjects != null) {
            items.addAll(subjects);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public SubjectViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_subject, parent, false);
        return new SubjectViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SubjectViewHolder holder, int position) {
        Subject subject = items.get(position);
        holder.tvTitle.setText(subject.getCode() + " - " + subject.getName());
        holder.tvLimits.setText(String.format(Locale.US, "Max Marks: %d  •  Pass Marks: %d",
                subject.getMaxMarks(), subject.getPassMarks()));

        holder.btnEdit.setOnClickListener(v -> listener.onEditSubject(subject));
        holder.btnDelete.setOnClickListener(v -> listener.onDeleteSubject(subject));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class SubjectViewHolder extends RecyclerView.ViewHolder {
        final TextView tvTitle;
        final TextView tvLimits;
        final MaterialButton btnEdit;
        final MaterialButton btnDelete;

        SubjectViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvSubjectTitle);
            tvLimits = itemView.findViewById(R.id.tvSubjectLimits);
            btnEdit = itemView.findViewById(R.id.btnEditSubject);
            btnDelete = itemView.findViewById(R.id.btnDeleteSubject);
        }
    }
}
