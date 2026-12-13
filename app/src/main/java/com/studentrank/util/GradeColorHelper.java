package com.studentrank.util;

import android.content.Context;

import androidx.core.content.ContextCompat;

import com.studentrank.R;

/**
 * Maps grades and competition ranks to consistent Material UI colors.
 */
public final class GradeColorHelper {
    private GradeColorHelper() {
    }

    public static int getGradeColor(Context context, String grade) {
        if (grade == null) {
            return ContextCompat.getColor(context, R.color.sr_text_muted);
        }
        switch (grade) {
            case "O":
                return ContextCompat.getColor(context, R.color.sr_grade_o);
            case "A+":
                return ContextCompat.getColor(context, R.color.sr_grade_aplus);
            case "A":
                return ContextCompat.getColor(context, R.color.sr_grade_a);
            case "B+":
                return ContextCompat.getColor(context, R.color.sr_grade_bplus);
            case "B":
                return ContextCompat.getColor(context, R.color.sr_grade_b);
            case "C":
                return ContextCompat.getColor(context, R.color.sr_grade_c);
            case "F":
                return ContextCompat.getColor(context, R.color.sr_grade_f);
            default:
                return ContextCompat.getColor(context, R.color.sr_text_muted);
        }
    }

    public static int getRankTextColor(Context context, int rank) {
        if (rank == 1) {
            return ContextCompat.getColor(context, R.color.sr_rank_gold);
        } else if (rank == 2) {
            return ContextCompat.getColor(context, R.color.sr_rank_silver);
        } else if (rank == 3) {
            return ContextCompat.getColor(context, R.color.sr_rank_bronze);
        }
        return ContextCompat.getColor(context, R.color.sr_primary);
    }

    public static int getRankBackgroundColor(Context context, int rank) {
        if (rank == 1) {
            return ContextCompat.getColor(context, R.color.sr_rank_gold_bg);
        } else if (rank == 2) {
            return ContextCompat.getColor(context, R.color.sr_rank_silver_bg);
        } else if (rank == 3) {
            return ContextCompat.getColor(context, R.color.sr_rank_bronze_bg);
        }
        return ContextCompat.getColor(context, R.color.sr_primary_container);
    }
}
