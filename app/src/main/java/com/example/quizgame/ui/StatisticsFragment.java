package com.example.quizgame.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.quizgame.R;
import com.example.quizgame.data.StatsDao;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.Description;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.utils.ColorTemplate;
import java.util.ArrayList;
import java.util.List;

public class StatisticsFragment extends Fragment {

    private StatsDao statsDao;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_statistics, container, false);
        statsDao = new StatsDao(requireContext());

        PieChart pieLevel = root.findViewById(R.id.chart_level_distribution);
        BarChart barTopCat = root.findViewById(R.id.chart_top_categories);
        LineChart lineDau = root.findViewById(R.id.chart_dau);
        android.widget.TextView tvAvgAcc = root.findViewById(R.id.tv_avg_accuracy);
        android.widget.TextView tvGamesToday = root.findViewById(R.id.tv_games_today);
        android.widget.RadioGroup rgDau = root.findViewById(R.id.rg_dau_filter);

        // Header menu button: mở drawer qua NavigationManager trong Activity
        android.widget.ImageView btnMenu = root.findViewById(R.id.btnMenu);
        if (btnMenu != null && getActivity() instanceof AdminDashboardActivity) {
            btnMenu.setOnClickListener(v -> ((AdminDashboardActivity) getActivity()).getNavigationManager().toggleDrawer());
        }

        setupLevelDistribution(pieLevel);
        setupTopCategories(barTopCat);
        setupKPIs(tvAvgAcc, tvGamesToday);
        setupDAU(lineDau, 7);
        rgDau.setOnCheckedChangeListener((group, checkedId) -> {
            int days = 7;
            if (checkedId == R.id.rb_dau_30) days = 30;
            else if (checkedId == R.id.rb_dau_90) days = 90;
            setupDAU(lineDau, days);
        });

        return root;
    }

    private void setupLevelDistribution(PieChart chart) {
        List<StatsDao.LabelValue> data = statsDao.questionDistributionByLevel();
        List<PieEntry> entries = new ArrayList<>();
        for (StatsDao.LabelValue lv : data) {
            String label = "easy".equals(lv.label) ? "Dễ" : ("hard".equals(lv.label) ? "Khó" : lv.label);
            entries.add(new PieEntry(lv.value, label));
        }
        PieDataSet set = new PieDataSet(entries, "Phân phối theo độ khó");
        set.setColors(ColorTemplate.MATERIAL_COLORS);
        set.setValueTextColor(0xFF333333);
        set.setValueTextSize(12f);
        PieData pieData = new PieData(set);
        chart.setData(pieData);
        chart.setUsePercentValues(true);
        chart.setEntryLabelColor(0xFF333333);
        chart.setCenterText("Độ khó");
        chart.setCenterTextColor(0xFF666666);
        chart.setHoleRadius(45f);
        Description d = new Description(); d.setText(""); chart.setDescription(d);
        chart.getLegend().setEnabled(true);
        chart.animateY(800);
        chart.invalidate();
    }

    private void setupTopCategories(BarChart chart) {
        List<StatsDao.LabelValue> data = statsDao.topCategoriesByQuestions(5);
        List<BarEntry> entries = new ArrayList<>();
        final ArrayList<String> labels = new ArrayList<>();
        for (int i = 0; i < data.size(); i++) {
            entries.add(new BarEntry(i, data.get(i).value));
            labels.add(data.get(i).label);
        }
        BarDataSet set = new BarDataSet(entries, "Top chủ đề theo số câu hỏi");
        set.setColors(ColorTemplate.COLORFUL_COLORS);
        set.setValueTextColor(0xFF333333);
        set.setValueTextSize(10f);
        BarData barData = new BarData(set);
        barData.setBarWidth(0.6f);
        chart.setData(barData);
        chart.getXAxis().setGranularity(1f);
        chart.getXAxis().setValueFormatter(new com.github.mikephil.charting.formatter.ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                int index = (int) value;
                return index >= 0 && index < labels.size() ? labels.get(index) : "";
            }
        });
        chart.getXAxis().setLabelRotationAngle(25f);
        chart.getXAxis().setTextColor(0xFF333333);
        chart.getAxisLeft().setTextColor(0xFF333333);
        chart.getAxisRight().setEnabled(false);
        chart.setDrawGridBackground(false);
        chart.setExtraOffsets(8f, 8f, 8f, 16f);
        Description d = new Description(); d.setText(""); chart.setDescription(d);
        chart.getLegend().setEnabled(true);
        chart.animateY(800);
        chart.invalidate();
    }

    private void setupDAU(LineChart chart, int days) {
        List<StatsDao.LabelValue> data = statsDao.dailyActiveUsers(days);
        List<Entry> entries = new ArrayList<>();
        final ArrayList<String> labels = new ArrayList<>();
        for (int i = 0; i < data.size(); i++) {
            entries.add(new Entry(i, data.get(i).value));
            labels.add(data.get(i).label);
        }
        LineDataSet set = new LineDataSet(entries, days + " ngày");
        set.setColor(0xFF3F51B5);
        set.setCircleColor(0xFF3F51B5);
        set.setValueTextColor(0xFF333333);
        set.setValueTextSize(10f);
        LineData lineData = new LineData(set);
        chart.setData(lineData);
        chart.getXAxis().setGranularity(1f);
        chart.getXAxis().setValueFormatter(new com.github.mikephil.charting.formatter.ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                int index = (int) value;
                return index >= 0 && index < labels.size() ? labels.get(index) : "";
            }
        });
        chart.getXAxis().setTextColor(0xFF333333);
        chart.getAxisLeft().setTextColor(0xFF333333);
        chart.getAxisRight().setEnabled(false);
        chart.setDrawGridBackground(false);
        Description d = new Description(); d.setText(""); chart.setDescription(d);
        chart.getLegend().setEnabled(true);
        chart.animateX(800);
        chart.invalidate();
    }

    private void setupKPIs(android.widget.TextView tvAvgAcc, android.widget.TextView tvGamesToday) {
        double acc = statsDao.getAverageAccuracyPercent();
        int gamesToday = statsDao.getGamesPlayedToday();
        tvAvgAcc.setText(String.format(java.util.Locale.getDefault(), "%.1f%%", acc));
        tvGamesToday.setText(String.valueOf(gamesToday));
    }
}


