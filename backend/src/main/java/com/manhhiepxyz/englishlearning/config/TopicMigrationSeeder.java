package com.manhhiepxyz.englishlearning.config;

import com.manhhiepxyz.englishlearning.entity.topic.Topic;
import com.manhhiepxyz.englishlearning.enums.EnglishLevel;
import com.manhhiepxyz.englishlearning.repository.topic.TopicRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Migration Seeder: Chạy một lần khi khởi động để:
 * 1. Đánh dấu các Topic đánh giá cũ (dùng description = 'LEVEL_ASSESSMENT') thành isAssessment = true.
 * 2. Chuẩn hóa lại orderIndex của tất cả Learning Topics theo nhóm (module, level).
 *
 * Chạy sau AdminSeeder (Order 20).
 */
@Component
@RequiredArgsConstructor
@Slf4j
@Order(20)
public class TopicMigrationSeeder implements ApplicationRunner {

    private final TopicRepository topicRepository;

    @Override
    @Transactional
    public void run(ApplicationArguments args) throws Exception {
        log.info("🔧 TopicMigrationSeeder: Starting migration...");

        int assessmentMigrated = migrateOldAssessmentTopics();
        int orderFixed = normalizeOrderIndexes();

        log.info("✅ TopicMigrationSeeder: Done. Assessment migrated: {}, Order fixed: {}",
                assessmentMigrated, orderFixed);
    }

    /**
     * Bước 1: Chuyển các topic có description = 'LEVEL_ASSESSMENT' sang isAssessment = true.
     * Đây là backward compatibility với dữ liệu cũ.
     */
    private int migrateOldAssessmentTopics() {
        List<Topic> allTopics = topicRepository.findAll();
        int count = 0;

        for (Topic topic : allTopics) {
            // Kiểm tra: đã là isAssessment = true rồi thì bỏ qua
            if (Boolean.TRUE.equals(topic.getIsAssessment())) {
                continue;
            }

            // Kiểm tra marker cũ: description = 'LEVEL_ASSESSMENT'
            boolean isOldAssessmentMarker = "LEVEL_ASSESSMENT".equals(topic.getDescription());

            // Kiểm tra marker cũ: orderIndex = 0 và isActive = false (pattern cũ)
            boolean isOldMarkerPattern = topic.getOrderIndex() != null
                    && topic.getOrderIndex() == 0
                    && Boolean.FALSE.equals(topic.getIsActive());

            if (isOldAssessmentMarker || isOldMarkerPattern) {
                log.info("🔄 Migrating old assessment topic ID={} ('{}') -> isAssessment=true",
                        topic.getId(), topic.getName());

                topic.setIsAssessment(true);
                topic.setIsActive(true); // Kích hoạt lại để có thể dùng
                // Reset orderIndex nếu = 0 (pattern cũ)
                if (topic.getOrderIndex() != null && topic.getOrderIndex() == 0) {
                    topic.setOrderIndex(0);
                }

                topicRepository.save(topic);
                count++;
            }
        }

        if (count > 0) {
            log.info("✅ Migrated {} old assessment topics to isAssessment=true", count);
        } else {
            log.info("ℹ️ No old assessment topics to migrate");
        }

        return count;
    }

    /**
     * Bước 2: Chuẩn hóa orderIndex cho tất cả Learning Topics (isAssessment=false).
     * Mỗi nhóm (module, level) sẽ có index riêng từ 1, 2, 3...
     */
    private int normalizeOrderIndexes() {
        List<Topic> allTopics = topicRepository.findAll();
        int fixedCount = 0;

        // Nhóm theo (module, level, isAssessment) và đếm counter
        record GroupKey(String module, String level, Boolean isAssessment) {}
        Map<GroupKey, Integer> groupCounters = new HashMap<>();

        // Sắp xếp: module -> level -> isAssessment -> orderIndex hiện tại
        List<Topic> sorted = allTopics.stream()
                .sorted((a, b) -> {
                    int cmp = String.valueOf(a.getModuleType()).compareTo(String.valueOf(b.getModuleType()));
                    if (cmp != 0) return cmp;
                    cmp = String.valueOf(a.getLevelRequired()).compareTo(String.valueOf(b.getLevelRequired()));
                    if (cmp != 0) return cmp;
                    Boolean aAssess = Boolean.TRUE.equals(a.getIsAssessment());
                    Boolean bAssess = Boolean.TRUE.equals(b.getIsAssessment());
                    cmp = aAssess.compareTo(bAssess);
                    if (cmp != 0) return cmp;
                    int aIdx = a.getOrderIndex() != null ? a.getOrderIndex() : 999;
                    int bIdx = b.getOrderIndex() != null ? b.getOrderIndex() : 999;
                    return Integer.compare(aIdx, bIdx);
                })
                .toList();

        for (Topic topic : sorted) {
            if (topic.getLevelRequired() == null) continue; // Bỏ qua topic không có level

            GroupKey key = new GroupKey(
                    String.valueOf(topic.getModuleType()),
                    String.valueOf(topic.getLevelRequired()),
                    Boolean.TRUE.equals(topic.getIsAssessment())
            );

            int expectedOrder = groupCounters.getOrDefault(key, -1) + 1;
            groupCounters.put(key, expectedOrder);

            if (topic.getOrderIndex() == null || topic.getOrderIndex() != expectedOrder) {
                log.debug("🔧 Fix topic ID={} ('{}') orderIndex: {} -> {}",
                        topic.getId(), topic.getName(), topic.getOrderIndex(), expectedOrder);
                topic.setOrderIndex(expectedOrder);
                topicRepository.save(topic);
                fixedCount++;
            }
        }

        if (fixedCount > 0) {
            log.info("✅ Normalized orderIndex for {} topics", fixedCount);
        } else {
            log.info("ℹ️ All topic orderIndexes are already correct");
        }

        return fixedCount;
    }
}
