package com.example.quizgame.ui;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.quizgame.R;
import com.example.quizgame.data.RankDao;
import com.example.quizgame.util.CustomToast;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class RankFragment extends Fragment {
    private RecyclerView recyclerViewRank;
    private ProgressBar progressBar;
    private LinearLayout layoutEmpty;
    private RankAdapter rankAdapter;
    private RankDao rankDao;
    private List<RankAdapter.RankItem> rankItems;
    private ExecutorService executorService;
    private Handler mainHandler;
    
    // Phân trang
    private static final int PAGE_SIZE = 10;
    private int currentPage = 0;
    private boolean isLoading = false;
    private boolean hasMoreData = true;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        executorService = Executors.newSingleThreadExecutor();
        mainHandler = new Handler(Looper.getMainLooper());
        rankDao = new RankDao(requireContext());
        rankItems = new ArrayList<>();
    }

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_rank, container, false);
        
        initViews(view);
        setupRecyclerView();
        loadRankingData();
        
        return view;
    }

    private void initViews(View view) {
        recyclerViewRank = view.findViewById(R.id.recyclerViewRank);
        progressBar = view.findViewById(R.id.progressBar);
        layoutEmpty = view.findViewById(R.id.layoutEmpty);
    }

    private void setupRecyclerView() {
        rankAdapter = new RankAdapter(requireContext(), rankItems);
        recyclerViewRank.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerViewRank.setAdapter(rankAdapter);
        
        // Thêm scroll listener để load more
        recyclerViewRank.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                
                LinearLayoutManager layoutManager = (LinearLayoutManager) recyclerView.getLayoutManager();
                if (layoutManager != null) {
                    int visibleItemCount = layoutManager.getChildCount();
                    int totalItemCount = layoutManager.getItemCount();
                    int firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition();
                    
                    if (!isLoading && hasMoreData) {
                        if ((visibleItemCount + firstVisibleItemPosition) >= totalItemCount) {
                            loadMoreData();
                        }
                    }
                }
            }
        });
    }

    private void loadRankingData() {
        showLoading(true);
        
        executorService.execute(() -> {
            try {
                List<RankAdapter.RankItem> newItems = rankDao.getRankingList(PAGE_SIZE, 0);
                int totalUsers = rankDao.getTotalUsersWithScore();
                
                mainHandler.post(() -> {
                    rankItems.clear();
                    rankItems.addAll(newItems);
                    rankAdapter.notifyDataSetChanged();
                    
                    currentPage = 0;
                    hasMoreData = newItems.size() == PAGE_SIZE && rankItems.size() < totalUsers;
                    
                    if (rankItems.isEmpty()) {
                        showEmptyState(true);
                    } else {
                        showEmptyState(false);
                    }
                    
                    showLoading(false);
                });
                
            } catch (Exception e) {
                mainHandler.post(() -> {
                    showLoading(false);
                    CustomToast.showError(requireContext(), "Lỗi khi tải dữ liệu xếp hạng: " + e.getMessage());
                });
            }
        });
    }

    private void loadMoreData() {
        if (isLoading || !hasMoreData) return;
        
        isLoading = true;
        currentPage++;
        
        executorService.execute(() -> {
            try {
                int offset = currentPage * PAGE_SIZE;
                List<RankAdapter.RankItem> newItems = rankDao.getRankingList(PAGE_SIZE, offset);
                int totalUsers = rankDao.getTotalUsersWithScore();
                
                mainHandler.post(() -> {
                    int startPosition = rankItems.size();
                    rankItems.addAll(newItems);
                    rankAdapter.notifyItemRangeInserted(startPosition, newItems.size());
                    
                    hasMoreData = newItems.size() == PAGE_SIZE && rankItems.size() < totalUsers;
                    isLoading = false;
                });
                
            } catch (Exception e) {
                mainHandler.post(() -> {
                    isLoading = false;
                    currentPage--; // Rollback page
                    CustomToast.showError(requireContext(), "Lỗi khi tải thêm dữ liệu: " + e.getMessage());
                });
            }
        });
    }

    private void showLoading(boolean show) {
        if (show) {
            progressBar.setVisibility(View.VISIBLE);
            recyclerViewRank.setVisibility(View.GONE);
            layoutEmpty.setVisibility(View.GONE);
        } else {
            progressBar.setVisibility(View.GONE);
            recyclerViewRank.setVisibility(View.VISIBLE);
        }
    }

    private void showEmptyState(boolean show) {
        if (show) {
            layoutEmpty.setVisibility(View.VISIBLE);
            recyclerViewRank.setVisibility(View.GONE);
        } else {
            layoutEmpty.setVisibility(View.GONE);
            recyclerViewRank.setVisibility(View.VISIBLE);
        }
    }

    /**
     * Refresh dữ liệu xếp hạng
     */
    public void refreshRanking() {
        currentPage = 0;
        hasMoreData = true;
        loadRankingData();
    }

    /**
     * Lấy thông tin xếp hạng của user hiện tại
     */
    public void showCurrentUserRank() {
        SharedPreferences prefs = requireContext().getSharedPreferences("user_session", Context.MODE_PRIVATE);
        String currentUserId = prefs.getString("user_id", null);
        
        if (currentUserId == null) {
            CustomToast.showError(requireContext(), "Chưa đăng nhập");
            return;
        }
        
        executorService.execute(() -> {
            try {
                RankAdapter.RankItem userRank = rankDao.getUserRank(currentUserId);
                
                mainHandler.post(() -> {
                    if (userRank != null) {
                        String message = String.format("Bạn đang xếp hạng #%d với %d điểm", 
                                userRank.rank, userRank.totalScore);
                        CustomToast.showSuccess(requireContext(), message);
                    } else {
                        CustomToast.showError(requireContext(), "Chưa có điểm số để xếp hạng");
                    }
                });
                
            } catch (Exception e) {
                mainHandler.post(() -> {
                    CustomToast.showError(requireContext(), "Lỗi khi lấy thông tin xếp hạng: " + e.getMessage());
                });
            }
        });
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (executorService != null) {
            executorService.shutdown();
        }
    }
}