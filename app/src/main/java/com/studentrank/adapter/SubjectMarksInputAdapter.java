package com.studentrank.adapter;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.textfield.TextInputEditText;
import com.studentrank.R;
import com.studentrank.model.Subject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * RecyclerView adapter for entering/editing marks per subject with inline range validation.
 */
public class SubjectMarksInputAdapter extends RecyclerView.Adapter<SubjectMarksInputAdapter.MarksViewHolder> {

    private final List<Subject> subjects = new ArrayList<>();
    private final Map<Long, String> enteredText = new HashMap<>();

    public void setData(List<Subject> subjectList, Map<Long, Integer> existingMarks) {
        subjects.clear();
        enteredText.clear();
        if (subjectList != null) {
            subjects.addAll(subjectList);
        }
        if (existingMarks != null) {
            for (Map.Entry<Long, Integer> entry : existingMarks.entrySet()) {
                if (entry.getValue() != null) {
                    enteredText.put(entry.getKey(), String.valueOf(entry.getValue()));
                }
            }
        }
        notifyDataSetChanged();
    }

    /**
     * Parses and validates all subject inputs. Returns null if any input is invalid (marks error on field).
     */
    public Map<Long, Integer> collectValidatedMarks() throws IllegalArgumentException {
        Map<Long, Integer> result = new HashMap<>();
        for (Subject subject : subjects) {
            String raw = enteredText.get(subject.getDbId());
            if (raw == null || raw.trim().isEmpty()) {
                result.put(subject.getDbId(), null);
                continue;
            }
            int score;
            try {
                score = Integer.parseInt(raw.trim());
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException("Invalid number for " + subject.getName());
            }
            if (score < 0 || score > subject.getMaxMarks()) {
                throw new IllegalArgumentException(
                        subject.getName() + " marks must be between 0 and " + subject.getMaxMarks());
            }
            result.put(subject.getDbId(), score);
        }
        return result;
    }

    @NonNull
    @Override
    public MarksViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_marks_input, parent, false);
        return new MarksViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MarksViewHolder holder, int position) {
        Subject subject = subjects.get(position);
        holder.tvName.setText(subject.getCode() + " - " + subject.getName());
        holder.tvRange.setText(String.format(Locale.US, "Max: %d  •  Pass: %d",
                subject.getMaxMarks(), subject.getPassMarks()));

        if (holder.currentWatcher != null) {
            holder.etMarks.removeTextChangedListener(holder.currentWatcher);
        }

        String existing = enteredText.getOrDefault(subject.getDbId(), "");
        holder.etMarks.setText(existing);
        holder.etMarks.setError(null);

        holder.currentWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                String value = s != null ? s.toString().trim() : "";
                enteredText.put(subject.getDbId(), value);
                if (!value.isEmpty()) {
                    try {
                        int val = Integer.parseInt(value);
                        if (val < 0 || val > subject.getMaxMarks()) {
                            holder.etMarks.setError("0 - " + subject.getMaxMarks());
                        } else {
                            holder.etMarks.setError(null);
                        }
                    } catch (NumberFormatException e) {
                        holder.etMarks.setError("Digits only");
                    }
                } else {
                    holder.etMarks.setError(null);
                }
            }
        };
        holder.etMarks.addTextChangedListener(holder.currentWatcher);
    }

    @Override
    public int getItemCount() {
        return subjects.size();
    }

    static class MarksViewHolder extends RecyclerView.ViewHolder {
        final TextView tvName;
        final TextView tvRange;
        final TextInputEditText etMarks;
        TextWatcher currentWatcher;

        MarksViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvMarksSubjectName);
            tvRange = itemView.findViewById(R.id.tvMarksSubjectRange);
            etMarks = itemView.findViewById(R.id.etSubjectMarks);
        }
    }
}
