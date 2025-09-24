package com.example.quizgame.ui;

import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quizgame.R;
import com.example.quizgame.data.CategoryDao;
import com.example.quizgame.data.QuestionDao;
import com.example.quizgame.model.QuestionWithAnswers;
import com.example.quizgame.util.CustomToast;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class QuestionManagementFragment extends Fragment implements QuestionManagementAdapter.OnQuestionActionListener {

    private ImageView btnMenu, btnAddQuestion, btnClearSearch, btnPrevPage, btnNextPage;
    private Spinner spCategory, spLevel;
    private EditText etSearch;
    private TextView tvQuestionCount, tvPageInfo, tvCurrentPage;
    private RecyclerView rvQuestions;
    private LinearLayout layoutPagination;
    private CardView cardEmptyState;

    private QuestionManagementAdapter adapter;
    private QuestionDao questionDao;
    private CategoryDao categoryDao;
    private SharedPreferences prefs;
    private ExecutorService backgroundExecutor;

    private final List<QuestionWithAnswers> allQuestions = new ArrayList<>();
    private final List<QuestionWithAnswers> filtered = new ArrayList<>();

    private static final int ITEMS_PER_PAGE = 10;
    private int currentPage = 1;
    private int totalPages = 1;
    private String searchQuery = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_question_management, container, false);
        initViews(v);
        initData();
        setupListeners();
        loadFiltersAndData();
        return v;
    }

    private void initViews(View v) {
        btnMenu = v.findViewById(R.id.btnMenu);
        btnAddQuestion = v.findViewById(R.id.btnAddQuestion);
        btnClearSearch = v.findViewById(R.id.btnClearSearch);
        btnPrevPage = v.findViewById(R.id.btnPrevPage);
        btnNextPage = v.findViewById(R.id.btnNextPage);
        spCategory = v.findViewById(R.id.spCategory);
        spLevel = v.findViewById(R.id.spLevel);
        etSearch = v.findViewById(R.id.etSearch);
        tvQuestionCount = v.findViewById(R.id.tvQuestionCount);
        tvPageInfo = v.findViewById(R.id.tvPageInfo);
        tvCurrentPage = v.findViewById(R.id.tvCurrentPage);
        rvQuestions = v.findViewById(R.id.rvQuestions);
        layoutPagination = v.findViewById(R.id.layoutPagination);
        cardEmptyState = v.findViewById(R.id.cardEmptyState);
    }

    private void initData() {
        questionDao = new QuestionDao(requireContext());
        categoryDao = new CategoryDao(requireContext());
        prefs = requireActivity().getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
        backgroundExecutor = Executors.newSingleThreadExecutor();

        adapter = new QuestionManagementAdapter(requireContext());
        adapter.setOnQuestionActionListener(this);
        rvQuestions.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvQuestions.setHasFixedSize(true);
        rvQuestions.setItemAnimator(null);
        rvQuestions.setAdapter(adapter);
    }

    private void setupListeners() {
        btnMenu.setOnClickListener(v -> {
            if (getActivity() instanceof AdminDashboardActivity) {
                ((AdminDashboardActivity) getActivity()).getNavigationManager().toggleDrawer();
            }
        });

        btnAddQuestion.setOnClickListener(v -> showAddQuestionDialog());

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchQuery = s.toString().trim();
                btnClearSearch.setVisibility(searchQuery.isEmpty() ? View.GONE : View.VISIBLE);
                currentPage = 1;
                applyFilterAndPaginate();
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        btnClearSearch.setOnClickListener(v -> { etSearch.setText(""); etSearch.clearFocus(); });

        btnPrevPage.setOnClickListener(v -> { if (currentPage > 1) { currentPage--; updateList(); updatePagination(); updateEmpty(); }});
        btnNextPage.setOnClickListener(v -> { if (currentPage < totalPages) { currentPage++; updateList(); updatePagination(); updateEmpty(); }});
    }

    private void loadFiltersAndData() {
        backgroundExecutor.submit(() -> {
            try {
                // Load categories for spinner
                List<CategoryDao.Category> categories = categoryDao.getAllCategories();
                List<String> catNames = new ArrayList<>();
                catNames.add("Tất cả chủ đề");
                for (CategoryDao.Category c : categories) catNames.add(c.name);

                List<String> levels = new ArrayList<>();
                levels.add("Tất cả độ khó");
                levels.add("Dễ");
                levels.add("Khó");

                new Handler(Looper.getMainLooper()).post(() -> {
                    spCategory.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, catNames));
                    spLevel.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, levels));

                    // Listener sau khi set adapter để tránh trigger sớm
                    spCategory.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
                        @Override public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) { currentPage = 1; applyFilterAndPaginate(); }
                        @Override public void onNothingSelected(android.widget.AdapterView<?> parent) {}
                    });
                    spLevel.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
                        @Override public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) { currentPage = 1; applyFilterAndPaginate(); }
                        @Override public void onNothingSelected(android.widget.AdapterView<?> parent) {}
                    });
                });

                // Load tất cả dữ liệu một lần (in-memory filtering + pagination)
                List<QuestionWithAnswers> loaded = questionDao.getAllQuestions(1000000);
                new Handler(Looper.getMainLooper()).post(() -> {
                    allQuestions.clear();
                    allQuestions.addAll(loaded);
                    currentPage = 1;
                    applyFilterAndPaginate();
                });
            } catch (Exception e) {
                new Handler(Looper.getMainLooper()).post(() -> CustomToast.showError(requireContext(), "Lỗi tải dữ liệu câu hỏi"));
            }
        });
    }

    private void applyFilterAndPaginate() {
        filtered.clear();
        String selectedCategory = (String) spCategory.getSelectedItem();
        String selectedLevelVi = (String) spLevel.getSelectedItem();
        boolean allCat = selectedCategory == null || selectedCategory.equals("Tất cả chủ đề");
        boolean allLevel = selectedLevelVi == null || selectedLevelVi.equals("Tất cả độ khó");
        String levelEn = null;
        if (!allLevel) levelEn = selectedLevelVi.equals("Dễ") ? "easy" : "hard";

        for (QuestionWithAnswers q : allQuestions) {
            boolean matchText = searchQuery.isEmpty() || (q.content != null && q.content.toLowerCase().contains(searchQuery.toLowerCase()));
            boolean matchLevel = allLevel || (q.level != null && q.level.equalsIgnoreCase(levelEn));
            boolean matchCat = allCat || (q.categories != null && q.categories.contains(selectedCategory));
            if (matchText && matchLevel && matchCat) filtered.add(q);
        }

        totalPages = (int) Math.ceil((double) Math.max(filtered.size(), 1) / ITEMS_PER_PAGE);
        if (currentPage > totalPages) currentPage = totalPages;
        updateList();
        updatePagination();
        updateEmpty();
        tvQuestionCount.setText(filtered.size() + " câu hỏi");
    }

    private List<QuestionWithAnswers> pageItems() {
        int start = (currentPage - 1) * ITEMS_PER_PAGE;
        int end = Math.min(start + ITEMS_PER_PAGE, filtered.size());
        if (start >= filtered.size()) return new ArrayList<>();
        return filtered.subList(start, end);
    }

    private void updateList() { adapter.updateQuestions(pageItems()); }

    private void updatePagination() {
        tvCurrentPage.setText(String.valueOf(currentPage));
        tvPageInfo.setText("Trang " + currentPage + "/" + totalPages);
        layoutPagination.setVisibility(totalPages > 1 ? View.VISIBLE : View.GONE);
        btnPrevPage.setEnabled(currentPage > 1);
        btnNextPage.setEnabled(currentPage < totalPages);
    }

    private void fetchPageFromDb() {
        String selectedCategory = (String) spCategory.getSelectedItem();
        String selectedLevelVi = (String) spLevel.getSelectedItem();
        String categoryFilter = (selectedCategory == null || selectedCategory.equals("Tất cả chủ đề")) ? null : selectedCategory;
        String levelFilter = null;
        if (selectedLevelVi != null && !selectedLevelVi.equals("Tất cả độ khó")) {
            if (selectedLevelVi.equals("Dễ")) levelFilter = "EASY"; else if (selectedLevelVi.equals("Khó")) levelFilter = "HARD";
        }

        int offset = (currentPage - 1) * ITEMS_PER_PAGE;
        final String catF = categoryFilter;
        final String levF = levelFilter;
        final String qSearch = searchQuery;
        final int off = offset;

        backgroundExecutor.submit(() -> {
            int total = questionDao.countQuestions(catF, levF, qSearch);
            List<QuestionWithAnswers> page = questionDao.findQuestions(catF, levF, qSearch, ITEMS_PER_PAGE, off);
            new Handler(Looper.getMainLooper()).post(() -> {
                // cập nhật filtered như source của trang hiện tại
                filtered.clear();
                filtered.addAll(page);
                totalPages = (int) Math.ceil((double) Math.max(total, 1) / ITEMS_PER_PAGE);
                if (currentPage > totalPages) currentPage = totalPages;
                updateList();
                updatePagination();
                updateEmpty();
                tvQuestionCount.setText(total + " câu hỏi");
            });
        });
    }

    private void updateEmpty() {
        if (filtered.isEmpty()) { cardEmptyState.setVisibility(View.VISIBLE); rvQuestions.setVisibility(View.GONE);} else { cardEmptyState.setVisibility(View.GONE); rvQuestions.setVisibility(View.VISIBLE);}    }

    private void updateCount() { /* count updated in fetchPageFromDb() */ }

    private void showAddQuestionDialog() {
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add_question_admin, null);
        EditText etQuestion = dialogView.findViewById(R.id.etQuestionContent);
        Spinner spCat = dialogView.findViewById(R.id.spDialogCategory);
        Spinner spLv = dialogView.findViewById(R.id.spDialogLevel);
        EditText et1 = dialogView.findViewById(R.id.etAnswer1);
        EditText et2 = dialogView.findViewById(R.id.etAnswer2);
        EditText et3 = dialogView.findViewById(R.id.etAnswer3);
        EditText et4 = dialogView.findViewById(R.id.etAnswer4);
        TextView btnCancel = dialogView.findViewById(R.id.btnCancel);
        TextView btnSave = dialogView.findViewById(R.id.btnSave);

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setView(dialogView)
                .setCancelable(false)
                .create();

        // Load categories & levels
        backgroundExecutor.submit(() -> {
            List<CategoryDao.Category> categories = categoryDao.getAllCategories();
            List<String> names = new ArrayList<>();
            for (CategoryDao.Category c : categories) names.add(c.name);
            List<String> levels = new ArrayList<>();
            levels.add("Dễ");
            levels.add("Khó");
            new Handler(Looper.getMainLooper()).post(() -> {
                spCat.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, names));
                spLv.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, levels));
            });
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        btnSave.setOnClickListener(v -> {
            String content = etQuestion.getText().toString().trim();
            if (content.isEmpty()) { CustomToast.showError(requireContext(), "Nhập nội dung câu hỏi"); return; }
            String lvVi = (String) spLv.getSelectedItem();
            String levelEn = lvVi != null && lvVi.equals("Dễ") ? "EASY" : "HARD";
            String a1Raw = et1.getText().toString().trim();
            String a2Raw = et2.getText().toString().trim();
            String a3Raw = et3.getText().toString().trim();
            String a4Raw = et4.getText().toString().trim();
            boolean c1 = a1Raw.endsWith("(Đáp án đúng)");
            boolean c2 = a2Raw.endsWith("(Đáp án đúng)");
            boolean c3 = a3Raw.endsWith("(Đáp án đúng)");
            boolean c4 = a4Raw.endsWith("(Đáp án đúng)");
            String a1 = removeCorrectLabel(a1Raw);
            String a2 = removeCorrectLabel(a2Raw);
            String a3 = removeCorrectLabel(a3Raw);
            String a4 = removeCorrectLabel(a4Raw);
            if (a1.isEmpty() || a2.isEmpty() || a3.isEmpty() || a4.isEmpty()) { CustomToast.showError(requireContext(), "Nhập đủ 4 đáp án (đáp án 1 là đúng)"); return; }
            if (hasDuplicateAnswers(a1, a2, a3, a4)) { CustomToast.showError(requireContext(), "Các đáp án không được trùng nhau"); return; }

            // map category name -> id
            backgroundExecutor.submit(() -> {
                List<CategoryDao.Category> categories = categoryDao.getAllCategories();
                int selectedIdx = spCat.getSelectedItemPosition();
                if (selectedIdx < 0 || selectedIdx >= categories.size()) {
                    new Handler(Looper.getMainLooper()).post(() -> CustomToast.showError(requireContext(), "Chọn chủ đề"));
                    return;
                }
                int catId = categories.get(selectedIdx).id;

                List<com.example.quizgame.model.AnswerOption> options = new ArrayList<>();
                int correctIndex = resolveCorrectIndex(c1, c2, c3, c4);
                options.add(new com.example.quizgame.model.AnswerOption(null, a1, correctIndex == 0));
                options.add(new com.example.quizgame.model.AnswerOption(null, a2, correctIndex == 1));
                options.add(new com.example.quizgame.model.AnswerOption(null, a3, correctIndex == 2));
                options.add(new com.example.quizgame.model.AnswerOption(null, a4, correctIndex == 3));

                boolean ok = questionDao.addQuestion(content, levelEn, 30, java.util.Collections.singletonList(catId), options);
                new Handler(Looper.getMainLooper()).post(() -> {
                    if (ok) {
                        CustomToast.showSuccess(requireContext(), "Thêm câu hỏi thành công");
                        dialog.dismiss();
                        // reload all and apply filters
                        backgroundExecutor.submit(() -> {
                            List<QuestionWithAnswers> loaded = questionDao.getAllQuestions(1000000);
                            new Handler(Looper.getMainLooper()).post(() -> {
                                allQuestions.clear();
                                allQuestions.addAll(loaded);
                                currentPage = 1;
                                applyFilterAndPaginate();
                            });
                        });
                    } else {
                        CustomToast.showError(requireContext(), "Lỗi thêm câu hỏi");
                    }
                });
            });
        });

        dialog.show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (backgroundExecutor != null) backgroundExecutor.shutdownNow();
    }

    // Actions
    @Override public void onEditQuestion(QuestionWithAnswers question) { showEditQuestionDialog(question); }
    @Override public void onDeleteQuestion(QuestionWithAnswers question) { confirmDeleteQuestion(question); }
    @Override public void onViewQuestion(QuestionWithAnswers question) { /* có thể mở chi tiết sau */ }

    private void showEditQuestionDialog(QuestionWithAnswers q) {
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add_question_admin, null);
        EditText etQuestion = dialogView.findViewById(R.id.etQuestionContent);
        Spinner spCat = dialogView.findViewById(R.id.spDialogCategory);
        Spinner spLv = dialogView.findViewById(R.id.spDialogLevel);
        EditText et1 = dialogView.findViewById(R.id.etAnswer1);
        EditText et2 = dialogView.findViewById(R.id.etAnswer2);
        EditText et3 = dialogView.findViewById(R.id.etAnswer3);
        EditText et4 = dialogView.findViewById(R.id.etAnswer4);
        TextView btnCancel = dialogView.findViewById(R.id.btnCancel);
        TextView btnSave = dialogView.findViewById(R.id.btnSave);
        btnSave.setText("Cập nhật");

        // Prefill
        etQuestion.setText(q.content);
        // Level VI mapping
        String lvVi = (q.level != null && q.level.equalsIgnoreCase("easy")) ? "Dễ" : "Khó";

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setView(dialogView)
                .setCancelable(false)
                .create();

        backgroundExecutor.submit(() -> {
            List<CategoryDao.Category> categories = categoryDao.getAllCategories();
            List<String> names = new ArrayList<>();
            for (CategoryDao.Category c : categories) names.add(c.name);
            List<String> levels = new ArrayList<>();
            levels.add("Dễ");
            levels.add("Khó");
            new Handler(Looper.getMainLooper()).post(() -> {
                spCat.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, names));
                spLv.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, levels));
                // select category (lấy chủ đề đầu tiên nếu có)
                if (q.categories != null && !q.categories.isEmpty()) {
                    int idx = names.indexOf(q.categories.get(0));
                    if (idx >= 0) spCat.setSelection(idx);
                }
                // select level
                spLv.setSelection(lvVi.equals("Dễ") ? 0 : 1);
            });
        });

        // Prefill answers và đánh dấu đáp án đúng bằng chuỗi " (Đáp án đúng)"
        if (q.options != null && q.options.size() >= 4) {
            int correctIdx = -1;
            for (int i = 0; i < 4; i++) {
                if (q.options.get(i).isCorrect) { correctIdx = i; break; }
            }

            String suffix = " (Đáp án đúng)";
            String a1 = q.options.get(0).content;
            String a2 = q.options.get(1).content;
            String a3 = q.options.get(2).content;
            String a4 = q.options.get(3).content;

            et1.setText(correctIdx == 0 ? a1 + suffix : a1);
            et2.setText(correctIdx == 1 ? a2 + suffix : a2);
            et3.setText(correctIdx == 2 ? a3 + suffix : a3);
            et4.setText(correctIdx == 3 ? a4 + suffix : a4);
        }

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        btnSave.setOnClickListener(v -> {
            String content = etQuestion.getText().toString().trim();
            if (content.isEmpty()) { CustomToast.showError(requireContext(), "Nhập nội dung câu hỏi"); return; }
            String lvSelVi = (String) spLv.getSelectedItem();
            String levelEn = lvSelVi != null && lvSelVi.equals("Dễ") ? "easy" : "hard";
            String a1Raw = et1.getText().toString().trim();
            String a2Raw = et2.getText().toString().trim();
            String a3Raw = et3.getText().toString().trim();
            String a4Raw = et4.getText().toString().trim();
            boolean c1 = a1Raw.endsWith("(Đáp án đúng)");
            boolean c2 = a2Raw.endsWith("(Đáp án đúng)");
            boolean c3 = a3Raw.endsWith("(Đáp án đúng)");
            boolean c4 = a4Raw.endsWith("(Đáp án đúng)");
            // Loại bỏ nhãn " (Đáp án đúng)" nếu người dùng không xóa thủ công
            String a1 = removeCorrectLabel(a1Raw);
            String a2 = removeCorrectLabel(a2Raw);
            String a3 = removeCorrectLabel(a3Raw);
            String a4 = removeCorrectLabel(a4Raw);
            if (a1.isEmpty() || a2.isEmpty() || a3.isEmpty() || a4.isEmpty()) { CustomToast.showError(requireContext(), "Nhập đủ 4 đáp án (ô 1 là đáp án đúng)"); return; }
            if (hasDuplicateAnswers(a1, a2, a3, a4)) { CustomToast.showError(requireContext(), "Các đáp án không được trùng nhau"); return; }

            backgroundExecutor.submit(() -> {
                List<CategoryDao.Category> categories = categoryDao.getAllCategories();
                int selectedIdx = spCat.getSelectedItemPosition();
                if (selectedIdx < 0 || selectedIdx >= categories.size()) {
                    new Handler(Looper.getMainLooper()).post(() -> CustomToast.showError(requireContext(), "Chọn chủ đề"));
                    return;
                }
                int catId = categories.get(selectedIdx).id;
                List<com.example.quizgame.model.AnswerOption> options = new ArrayList<>();
                int correctIndex = resolveCorrectIndex(c1, c2, c3, c4);
                options.add(new com.example.quizgame.model.AnswerOption(null, a1, correctIndex == 0));
                options.add(new com.example.quizgame.model.AnswerOption(null, a2, correctIndex == 1));
                options.add(new com.example.quizgame.model.AnswerOption(null, a3, correctIndex == 2));
                options.add(new com.example.quizgame.model.AnswerOption(null, a4, correctIndex == 3));

                boolean ok = questionDao.updateQuestion(q.id, content, levelEn, 30, java.util.Collections.singletonList(catId), options);
                new Handler(Looper.getMainLooper()).post(() -> {
                    if (ok) {
                        CustomToast.showSuccess(requireContext(), "Cập nhật thành công");
                        dialog.dismiss();
                        // reload all and apply filters
                        backgroundExecutor.submit(() -> {
                            List<QuestionWithAnswers> loaded = questionDao.getAllQuestions(1000000);
                            new Handler(Looper.getMainLooper()).post(() -> {
                                allQuestions.clear();
                                allQuestions.addAll(loaded);
                                applyFilterAndPaginate();
                            });
                        });
                    } else {
                        CustomToast.showError(requireContext(), "Lỗi cập nhật câu hỏi");
                    }
                });
            });
        });

        dialog.show();
    }

    private void confirmDeleteQuestion(QuestionWithAnswers q) {
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_delete_confirm, null);
        TextView tvDeleteMessage = dialogView.findViewById(R.id.tvDeleteMessage);
        TextView tvCategoryName = dialogView.findViewById(R.id.tvCategoryName);
        TextView tvCategoryIcon = dialogView.findViewById(R.id.tvCategoryIcon);
        TextView tvQuestionCount = dialogView.findViewById(R.id.tvQuestionCount);
        TextView btnCancel = dialogView.findViewById(R.id.btnCancel);
        TextView btnDelete = dialogView.findViewById(R.id.btnDelete);

        tvDeleteMessage.setText("Bạn có chắc muốn xóa câu hỏi này?");
        tvCategoryName.setText(q.content);
        tvCategoryIcon.setText("❓");
        tvQuestionCount.setText("1 mục");

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setView(dialogView)
                .setCancelable(false)
                .create();

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        btnDelete.setOnClickListener(v -> {
            backgroundExecutor.submit(() -> {
                boolean ok = questionDao.deleteQuestion(q.id);
                new Handler(Looper.getMainLooper()).post(() -> {
                    if (ok) {
                        CustomToast.showSuccess(requireContext(), "Đã xóa câu hỏi");
                        dialog.dismiss();
                        // reload all
                        backgroundExecutor.submit(() -> {
                            List<QuestionWithAnswers> loaded = questionDao.getAllQuestions(1000000);
                            new Handler(Looper.getMainLooper()).post(() -> {
                                allQuestions.clear();
                                allQuestions.addAll(loaded);
                                // nếu trang hiện tại vượt quá tổng trang mới thì đưa về trang cuối
                                currentPage = Math.min(currentPage, Math.max(1, (int) Math.ceil((double) loaded.size() / ITEMS_PER_PAGE)));
                                applyFilterAndPaginate();
                            });
                        });
                    } else {
                        CustomToast.showError(requireContext(), "Lỗi xóa câu hỏi");
                    }
                });
            });
        });

        dialog.show();
    }

    private String removeCorrectLabel(String text) {
        if (text == null) return null;
        String suffix = " (Đáp án đúng)";
        if (text.endsWith(suffix)) {
            String trimmed = text.substring(0, text.length() - suffix.length());
            return trimmed != null ? trimmed.trim() : null;
        }
        return text;
    }

    private boolean hasDuplicateAnswers(String a1, String a2, String a3, String a4) {
        java.util.HashSet<String> set = new java.util.HashSet<>();
        String[] arr = new String[]{a1, a2, a3, a4};
        for (String s : arr) {
            String norm = s == null ? "" : s.trim().toLowerCase();
            if (set.contains(norm)) return true;
            set.add(norm);
        }
        return false;
    }

    private int resolveCorrectIndex(boolean c1, boolean c2, boolean c3, boolean c4) {
        if (c1) return 0;
        if (c2) return 1;
        if (c3) return 2;
        if (c4) return 3;
        // fallback: nếu không đánh dấu, giữ nguyên behavior cũ là ô 1 đúng
        return 0;
    }
}


