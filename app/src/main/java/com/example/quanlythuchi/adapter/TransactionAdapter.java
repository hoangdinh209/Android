package com.example.quanlythuchi.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quanlythuchi.R;
import com.example.quanlythuchi.model.ListItem;
import com.example.quanlythuchi.model.Transaction;
import com.example.quanlythuchi.util.CategoryIcons;
import com.example.quanlythuchi.util.CurrencyUtil;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class TransactionAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    public interface OnItemClickListener {
        void onClick(Transaction t);
        void onLongClick(Transaction t);
    }

    private final Context context;
    private List<ListItem> items;
    private final OnItemClickListener listener;

    public TransactionAdapter(Context context, List<Transaction> initial, OnItemClickListener l) {
        this.context = context;
        this.listener = l;
        this.items = new ArrayList<>();
        if (initial != null) {
            for (Transaction t : initial) items.add(ListItem.item(t));
        }
    }

    /** Cập nhật phẳng, không có section header (dùng cho Search) */
    public void updateData(List<Transaction> newData) {
        items.clear();
        if (newData != null) {
            for (Transaction t : newData) items.add(ListItem.item(t));
        }
        notifyDataSetChanged();
    }

    /** Cập nhật CÓ nhóm theo ngày */
    public void updateDataGrouped(List<Transaction> newData) {
        items.clear();
        if (newData == null || newData.isEmpty()) {
            notifyDataSetChanged();
            return;
        }

        Map<String, List<Transaction>> groups = new HashMap<>();
        List<String> orderedDates = new ArrayList<>();
        for (Transaction t : newData) {
            String date = t.getDate();
            if (!groups.containsKey(date)) {
                groups.put(date, new ArrayList<Transaction>());
                orderedDates.add(date);
            }
            groups.get(date).add(t);
        }

        for (String date : orderedDates) {
            List<Transaction> dayList = groups.get(date);
            double income = 0, expense = 0;
            for (Transaction t : dayList) {
                if (t.isIncome()) income += t.getAmount();
                else expense += t.getAmount();
            }
            items.add(ListItem.header(formatDateHeader(date), income, expense));
            for (Transaction t : dayList) items.add(ListItem.item(t));
        }
        notifyDataSetChanged();
    }

    private String formatDateHeader(String date) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            Date d = sdf.parse(date);
            if (d == null) return date;

            Calendar today = Calendar.getInstance();
            Calendar target = Calendar.getInstance();
            target.setTime(d);

            today.set(Calendar.HOUR_OF_DAY, 0); today.set(Calendar.MINUTE, 0);
            today.set(Calendar.SECOND, 0);  today.set(Calendar.MILLISECOND, 0);
            target.set(Calendar.HOUR_OF_DAY, 0); target.set(Calendar.MINUTE, 0);
            target.set(Calendar.SECOND, 0);  target.set(Calendar.MILLISECOND, 0);

            long diffMs = today.getTimeInMillis() - target.getTimeInMillis();
            long days = diffMs / (1000L * 60 * 60 * 24);

            if (days == 0) return "Hôm nay";
            if (days == 1) return "Hôm qua";

            return new SimpleDateFormat("EEEE, dd/MM/yyyy", new Locale("vi", "VN"))
                    .format(d);
        } catch (Exception e) {
            return date;
        }
    }

    @Override
    public int getItemViewType(int position) {
        return items.get(position).getType();
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(context);
        if (viewType == ListItem.TYPE_HEADER) {
            View v = inflater.inflate(R.layout.item_section_header, parent, false);
            return new HeaderVH(v);
        } else {
            View v = inflater.inflate(R.layout.item_transaction, parent, false);
            return new ItemVH(v);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder vh, int position) {
        ListItem it = items.get(position);

        if (vh instanceof HeaderVH) {
            HeaderVH h = (HeaderVH) vh;
            h.tvTitle.setText(it.getHeaderTitle());

            StringBuilder sb = new StringBuilder();
            if (it.getHeaderIncome() > 0) {
                sb.append("+").append(CurrencyUtil.format(it.getHeaderIncome()));
            }
            if (it.getHeaderExpense() > 0) {
                if (sb.length() > 0) sb.append("   ");
                sb.append("-").append(CurrencyUtil.format(it.getHeaderExpense()));
            }
            h.tvSummary.setText(sb.toString());
        } else {
            ItemVH h = (ItemVH) vh;
            Transaction t = it.getTransaction();
            String cat = t.getCategory() != null ? t.getCategory() : "Khác";

            h.tvIcon.setText(CategoryIcons.getIcon(cat));
            h.tvCategory.setText(cat);
            String note = t.getNote();
            h.tvNote.setText(note != null && !note.isEmpty() ? note : "(Không ghi chú)");
            h.tvDate.setText(t.getDate());

            if (t.isIncome()) {
                h.tvAmount.setText("+ " + CurrencyUtil.format(t.getAmount()));
                h.tvAmount.setTextColor(context.getResources().getColor(R.color.colorIncome));
            } else {
                h.tvAmount.setText("- " + CurrencyUtil.format(t.getAmount()));
                h.tvAmount.setTextColor(context.getResources().getColor(R.color.colorExpense));
            }

            h.itemView.setOnClickListener(v -> {
                if (listener != null) listener.onClick(t);
            });
            h.itemView.setOnLongClickListener(v -> {
                if (listener != null) listener.onLongClick(t);
                return true;
            });
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class HeaderVH extends RecyclerView.ViewHolder {
        TextView tvTitle, tvSummary;
        HeaderVH(View v) {
            super(v);
            tvTitle = v.findViewById(R.id.tvHeaderTitle);
            tvSummary = v.findViewById(R.id.tvHeaderSummary);
        }
    }

    static class ItemVH extends RecyclerView.ViewHolder {
        TextView tvIcon, tvCategory, tvNote, tvAmount, tvDate;
        ItemVH(View v) {
            super(v);
            tvIcon = v.findViewById(R.id.tvIcon);
            tvCategory = v.findViewById(R.id.tvCategory);
            tvNote = v.findViewById(R.id.tvNote);
            tvAmount = v.findViewById(R.id.tvAmount);
            tvDate = v.findViewById(R.id.tvDate);
        }
    }
}
