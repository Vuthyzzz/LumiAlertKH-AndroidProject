package com.example.lumiBackendApi.config;

import com.example.lumiBackendApi.entity.HazardCategory;
import com.example.lumiBackendApi.entity.HazardReport;
import com.example.lumiBackendApi.entity.ReportStatus;
import com.example.lumiBackendApi.entity.Severity;
import com.example.lumiBackendApi.repository.HazardReportRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

/**
 * Seeds a few demo reports so the Android app has content on a fresh database.
 * Existing data is never overwritten.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final HazardReportRepository hazardReportRepository;

    public DataSeeder(HazardReportRepository hazardReportRepository) {
        this.hazardReportRepository = hazardReportRepository;
    }

    @Override
    public void run(String... args) {
        if (hazardReportRepository.count() > 0) {
            return;
        }

        Instant now = Instant.now();

        hazardReportRepository.saveAll(List.of(
                report(
                        "ជំនន់ទឹកភ្លៀងធ្ងន់ធ្ងរនៅជិតទួលគោក",
                        "ភ្លៀងធ្លាក់ខ្លាំងបណ្តាលឱ្យមានទឹកលិចដល់កម្រិតជង្គង់នៅជិតផ្លូវបំបែក 289។ សូមបើកបរដោយប្រុងប្រយ័ត្នបំផុត ឬប្រើផ្លូវជំនួស។",
                        HazardCategory.FLOOD,
                        Severity.HIGH,
                        11.5732,
                        104.8984,
                        "ផ្លូវ 289, ទួលគោក, ភ្នំពេញ",
                        ReportStatus.VERIFIED,
                        12,
                        1,
                        now.minus(Duration.ofHours(3))
                ),
                report(
                        "រណ្តៅជ្រៅលើមហាវិថីសហព័ន្ធរុស្ស៊ី",
                        "រណ្តៅធំនៅកណ្តាលគន្លងខាងស្តាំ ទល់មុខបរិវេណសាកលវិទ្យាល័យភូមិន្ទភ្នំពេញ។ មានហានិភ័យខ្ពស់សម្រាប់អ្នកបើកម៉ូតូនៅពេលយប់។",
                        HazardCategory.POTHOLE,
                        Severity.HIGH,
                        11.5684,
                        104.8906,
                        "មហាវិថីសហព័ន្ធរុស្ស៊ី, សែនសុខ, ភ្នំពេញ",
                        ReportStatus.UNDER_REVIEW,
                        5,
                        0,
                        now.minus(Duration.ofHours(2))
                ),
                report(
                        "ដើមឈើដួលរារាំងគន្លងផ្លូវ",
                        "ខ្យល់ខ្លាំងបានផ្តួលមែកឈើធំមួយរារាំងគន្លងផ្លូវមួយនៅជិតឧទ្យានវត្តភ្នំ។",
                        HazardCategory.OBSTACLE,
                        Severity.MEDIUM,
                        11.5760,
                        104.9230,
                        "ដូនពេញ, ភ្នំពេញ",
                        ReportStatus.SUBMITTED,
                        2,
                        0,
                        now.minus(Duration.ofMinutes(30))
                )
        ));
    }

    private HazardReport report(
            String title,
            String description,
            HazardCategory category,
            Severity severity,
            double latitude,
            double longitude,
            String address,
            ReportStatus status,
            int confirmationCount,
            int rejectionCount,
            Instant createdAt
    ) {
        HazardReport report = new HazardReport();
        report.setTitle(title);
        report.setDescription(description);
        report.setCategory(category);
        report.setSeverity(severity);
        report.setLatitude(latitude);
        report.setLongitude(longitude);
        report.setAddress(address);
        report.setStatus(status);
        report.setReporterId("user_01");
        report.setReporterName("Dara Chan");
        report.setCreatedAt(createdAt);
        report.setUpdatedAt(createdAt);
        report.setConfirmationCount(confirmationCount);
        report.setRejectionCount(rejectionCount);
        return report;
    }
}
