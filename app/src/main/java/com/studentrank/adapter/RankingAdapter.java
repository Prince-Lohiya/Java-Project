package com.studentrank.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.studentrank.R;
import com.studentrank.model.StudentPerformance;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * RecyclerView adapter displaying ranked student performance rows.
 */
public class RankingAdapter extends RecyclerView.Adapter<RankingAdapter.RankingViewHolder> {

    public interface OnPerformanceClickListener {
        void onPerformanceClicked(StudentPerformance performance);
    }

    private final List<StudentPerformance> items = new ArrayList<>();
    private final OnPerformanceClickListener listener;

    public RankingAdapter(OnPerformanceClickListener listener) {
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
    public RankingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_ranking, parent, false);
        return new RankingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RankingViewHolder holder, int position) {
        StudentPerformance sp = items.get(position);
        int rank = sp.getRank();
        holder.tvRank.setText(rank > 0 ? "#" + rank : "-");

        if (rank == 1) {
            holder.tvRank.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.sr_gold));
        } else {
            holder.tvRank.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.sr_primary));
        }

        String name = sp.getStudent().getName() + (sp.isTopper() ? "  ★ Topper" : "");
        holder.tvName.setText(name);
        holder.tvSub.setText(String.format(Locale.US, "%s  •  %s  •  Total: %d/%d",
                sp.getStudent().getUsn(),
                sp.getStudent().getClassName(),
                sp.getTotalObtained(),
                sp.getTotalMaxMarks()));

        if (!sp.hasMarks()) {
            holder.tvPct.setText("--");
            holder.tvStatus.setText("NO MARKS");
            holder.tvStatus.setBackgroundResource(R.drawable.bg_badge_fail);
            holder.tvStatus.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.sr_text_secondary));
        } else {
            holder.tvPct.setText(String.format(Locale.US, "%.2f%%", sp.getPercentage()));
            holder.tvStatus.setText(sp.getGrade() + " • " + sp.getStatusText());
            holder.tvStatus.setBackgroundResource(sp.isPassed() ? R.drawable.bg_badge_pass : R.drawable.bg_badge_fail);
            holder.tvStatus.setTextColor(ContextCompat.getColor(
                    holder.itemView.getContext(),
                    sp.isPassed() ? R.color.sr_pass : R.color.sr_fail));
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onPerformanceClicked(sp);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class RankingViewHolder extends RecyclerView.ViewHolder {
        final TextView tvRank;
        final TextView tvName;
        final TextView tvSub;
        final TextView tvPct;
        final TextView tvStatus;

        RankingViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRank = itemView.findViewById(R.id.tvRankBadge);
            tvName = itemView.findViewById(R.id.tvRankStudentName);
            tvSub = itemView.findViewById(R.id.tvRankStudentSub);
            tvPct = itemView.findViewById(R.id.tvRankPercentage);
            tvStatus = itemView.findViewById(R.id.tvRankGradeStatus);
        }
    }
}
