package com.example.quanlythuchi.activity;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.quanlythuchi.R;
import com.example.quanlythuchi.database.DatabaseHelper;
import com.example.quanlythuchi.util.CurrencyUtil;
import com.example.quanlythuchi.util.SessionManager;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.Description;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.utils.ColorTemplate;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Map;

public class StatisticsActivity extends AppCompatActivity {

    private PieChart pieChart;
    private BarChart barChart;
    private TextView tvSummary, tvPieTitle, tvBarTitle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_statistics);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Thống kê");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        pieChart = findViewById(R.id.pieChart);
        barChart = findViewById(R.id.barChart);
        tvSummary = findViewById(R.id.tvSummary);
        tvPieTitle = findViewById(R.id.tvPieTitle);
        tvBarTitle = findViewById(R.id.tvBarTitle);

        int userId = new SessionManager(this).getUserId();
        DatabaseHelper db = new DatabaseHelper(this);

        // Tổng quan
        double[] sum = db.getSummary(userId);
        tvSummary.setText("Tổng thu: " + CurrencyUtil.format(sum[0])
                + "\nTổng chi: " + CurrencyUtil.format(sum[1])
                + "\nSố dư: " + CurrencyUtil.format(sum[2]));

        // ===== Pie chart: chi tiêu theo danh mục =====
        Map<String, Double> catMap = db.getExpenseByCategory(userId);
        if (catMap.isEmpty()) {
            pieChart.setVisibility(android.view.View.GONE);
            tvPieTitle.setText("Chi tiêu theo danh mục: (chưa có dữ liệu)");
        } else {
            List<PieEntry> entries = new ArrayList<>();
            for (Map.Entry<String, Double> e : catMap.entrySet()) {
                entries.add(new PieEntry(e.getValue().floatValue(), e.getKey()));
            }
            PieDataSet dataSet = new PieDataSet(entries, "");
            dataSet.setColors(ColorTemplate.MATERIAL_COLORS);
            dataSet.setValueTextSize(12f);
            dataSet.setValueTextColor(Color.WHITE);
            PieData data = new PieData(dataSet);
            pieChart.setData(data);
            Description desc = new Description();
            desc.setText("");
            pieChart.setDescription(desc);
            pieChart.setEntryLabelTextSize(11f);
            pieChart.setEntryLabelColor(Color.WHITE);
            pieChart.setHoleRadius(40f);
            pieChart.setTransparentCircleRadius(45f);
            Legend l = pieChart.getLegend();
            l.setTextSize(12f);
            l.setWordWrapEnabled(true);
            pieChart.animateY(800);
            pieChart.invalidate();
        }

        // ===== Bar chart: thu/chi 12 tháng =====
        int year = Calendar.getInstance().get(Calendar.YEAR);
        tvBarTitle.setText("Thu/Chi năm " + year);
        double[][] monthly = db.getMonthlyStats(userId, year);

        List<BarEntry> incomeEntries = new ArrayList<>();
        List<BarEntry> expenseEntries = new ArrayList<>();
        boolean hasData = false;
        for (int i = 0; i < 12; i++) {
            incomeEntries.add(new BarEntry(i, (float) monthly[0][i]));
            expenseEntries.add(new BarEntry(i, (float) monthly[1][i]));
            if (monthly[0][i] > 0 || monthly[1][i] > 0) hasData = true;
        }

        if (!hasData) {
            barChart.setVisibility(android.view.View.GONE);
            tvBarTitle.setText("Thu/Chi năm " + year + ": (chưa có dữ liệu)");
        } else {
            BarDataSet setIncome = new BarDataSet(incomeEntries, "Thu");
            setIncome.setColor(Color.parseColor("#4CAF50"));
            BarDataSet setExpense = new BarDataSet(expenseEntries, "Chi");
            setExpense.setColor(Color.parseColor("#F44336"));

            BarData barData = new BarData(setIncome, setExpense);
            barData.setValueTextSize(9f);
            float groupSpace = 0.2f;
            float barSpace = 0.05f;
            float barWidth = 0.35f;
            barData.setBarWidth(barWidth);
            barChart.setData(barData);

            String[] months = {"T1","T2","T3","T4","T5","T6","T7","T8","T9","T10","T11","T12"};
            XAxis xAxis = barChart.getXAxis();
            xAxis.setValueFormatter(new IndexAxisValueFormatter(months));
            xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
            xAxis.setGranularity(1f);
            xAxis.setCenterAxisLabels(true);

            Description d = new Description();
            d.setText("");
            barChart.setDescription(d);
            barChart.getAxisRight().setEnabled(false);
            barChart.setDragEnabled(true);
            barChart.setVisibleXRangeMaximum(6);
            barChart.groupBars(-0.5f, groupSpace, barSpace);
            barChart.animateY(800);
            barChart.invalidate();
        }
    }

    @Override
    public boolean onSupportNavigateUp() { finish(); return true; }
}
