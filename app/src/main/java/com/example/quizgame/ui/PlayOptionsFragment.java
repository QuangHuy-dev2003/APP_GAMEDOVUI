package com.example.quizgame.ui;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatButton;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.quizgame.R;
import com.example.quizgame.data.CategoryDao;
import com.example.quizgame.data.DifficultyDao;
import com.example.quizgame.db.QuizDbHelper;
import com.example.quizgame.util.CustomToast;
import java.util.List;

public class PlayOptionsFragment extends Fragment {
    private QuizDbHelper dbHelper;
    private RecyclerView rvCategories, rvDifficulties;
    private CategoryAdapter categoryAdapter;
    private DifficultyAdapter difficultyAdapter;
    private CategoryDao categoryDao;
    private DifficultyDao difficultyDao;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.dialog_play_options, container, false);
        rvCategories = view.findViewById(R.id.rvCategories);
        rvDifficulties = view.findViewById(R.id.rvDifficulties);
        AppCompatButton btnStart = view.findViewById(R.id.btnStart);
        ImageView btnQuayVe = view.findViewById(R.id.btnQuayVe);

        categoryDao = new CategoryDao(requireContext());
        difficultyDao = new DifficultyDao();

        setupCategories();
        setupDifficulties();

        btnQuayVe.setOnClickListener(v -> requireActivity().onBackPressed());
        btnStart.setOnClickListener(v -> {
            // Lấy chủ đề và độ khó đã chọn từ adapter
            int selectedCat = categoryAdapter.getSelectedId();
            String selectedDiff = difficultyAdapter.getSelected();
            Log.d("PlayOptionsFragment", "btnStart clicked, selectedCat=" + selectedCat + ", selectedDiff=" + selectedDiff);
            if (selectedCat == -1 || selectedDiff == null) {
                String message = "Vui lòng chọn ";
                if (selectedCat == -1) message += "chủ đề ";
                if (selectedDiff == null) message += "độ khó ";
                message += "trước khi bắt đầu!";
                CustomToast.showWarning(getContext(), message);
                return;
            }
            // Map độ khó sang giá trị DB
            String dbLevel = "easy";
            if (selectedDiff.equalsIgnoreCase("khó") || selectedDiff.equalsIgnoreCase("hard")) dbLevel = "hard";
            else if (selectedDiff.equalsIgnoreCase("dễ") || selectedDiff.equalsIgnoreCase("easy")) dbLevel = "easy";
            Log.d("PlayOptionsFragment", "Mapped level for DB: " + dbLevel);
            Bundle args = new Bundle();
            args.putString("categoryId", String.valueOf(selectedCat));
            args.putString("level", dbLevel);
            Log.d("PlayOptionsFragment", "Bundle created: " + args);
            PlayFragment playFragment = new PlayFragment();
            playFragment.setArguments(args);
            try {
                requireActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.nav_host_fragment, playFragment)
                    .addToBackStack(null)
                    .commit();
                Log.d("PlayOptionsFragment", "Fragment transaction committed");
                CustomToast.showSuccess(getContext(), "Bắt đầu chơi với " + selectedDiff + "!");
            } catch (Exception e) {
                Log.e("PlayOptionsFragment", "Error replacing fragment", e);
                CustomToast.showError(getContext(), "Lỗi khi bắt đầu game!");
            }
        });
        return view;
    }

    private void setupCategories() {
        List<CategoryDao.Category> categories = categoryDao.getAllCategories();
        categoryAdapter = new CategoryAdapter(getContext(), categories);
        GridLayoutManager gridLayoutManager = new GridLayoutManager(getContext(), 3, RecyclerView.VERTICAL, false);
        rvCategories.setLayoutManager(gridLayoutManager);
        rvCategories.setAdapter(categoryAdapter);

    }

    private void setupDifficulties() {
        List<String> diffs = difficultyDao.getAllDifficulties();
        difficultyAdapter = new DifficultyAdapter(getContext(), diffs);
        androidx.recyclerview.widget.LinearLayoutManager linearLayoutManager = new androidx.recyclerview.widget.LinearLayoutManager(getContext(), RecyclerView.HORIZONTAL, false);
        rvDifficulties.setLayoutManager(linearLayoutManager);
        rvDifficulties.setAdapter(difficultyAdapter);

    }
}
