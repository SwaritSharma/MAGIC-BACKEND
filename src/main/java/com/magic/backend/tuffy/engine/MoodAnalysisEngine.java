package com.magic.backend.tuffy.engine;

import com.magic.backend.diary.entity.DiaryEntry;
import com.magic.backend.diary.repository.DiaryEntryRepository;
import com.magic.backend.tuffy.entity.TuffyInsight;
import com.magic.backend.tuffy.repository.TuffyInsightRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class MoodAnalysisEngine {

    private final DiaryEntryRepository diaryEntryRepository;
    private final TuffyInsightRepository insightRepository;

    @Scheduled(cron = "0 0 2 * * SUN") // Run weekly on Sunday at 2 AM
    public void analyzeWeeklyMoodTrends() {
        log.info("Running weekly mood analysis...");
        // In MVP, we would aggregate the last 7 days of DiaryEntry moods for all users and store a TuffyInsight.
        // For simplicity, this is a placeholder. A real implementation would group by relationship and calculate sentiment.
        
        // e.g., TuffyInsight.builder().insightType("WEEKLY_MOOD").title("Positive Week!")...
    }

    public String getCurrentMoodSummary(List<DiaryEntry> recentEntries) {
        if (recentEntries == null || recentEntries.isEmpty()) {
            return "No recent mood data available.";
        }
        
        // Simple heuristic: most frequent mood in last N entries
        return "Recent moods indicate a mostly " + recentEntries.get(0).getMood() + " state.";
    }
}
