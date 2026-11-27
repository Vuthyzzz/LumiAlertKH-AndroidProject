package com.example.lumialertkh.data.mock

import com.example.lumialertkh.data.model.HazardCategoryEnum
import com.example.lumialertkh.data.model.HazardReport
import com.example.lumialertkh.data.model.NotificationItem
import com.example.lumialertkh.data.model.ReportStatus
import com.example.lumialertkh.data.model.SavedLocation
import com.example.lumialertkh.data.model.Severity
import com.example.lumialertkh.data.model.User
import com.example.lumialertkh.data.model.UserRole

object MockData {
    val sampleUsers = listOf(
        User(
            id = "user_01",
            fullName = "Dara Chan",
            email = "dara.chan@example.com",
            phoneNumber = "+855 12 345 678",
            role = UserRole.USER
        ),
        User(
            id = "mod_01",
            fullName = "Vichheka Reth",
            email = "moderator@lumialertkh.app",
            phoneNumber = "+855 98 765 432",
            role = UserRole.MODERATOR
        ),
        User(
            id = "admin_01",
            fullName = "Dara Chea",
            email = "admin@lumialertkh.app",
            phoneNumber = "+855 11 223 344",
            role = UserRole.ADMIN
        )
    )

    val sampleReports = mutableListOf(
        HazardReport(
            id = "rep_101",
            title = "ជំនន់ទឹកភ្លៀងធ្ងន់ធ្ងរនៅជិតទួលគោក",
            description = "ភ្លៀងធ្លាក់ខ្លាំងបណ្តាលឱ្យមានទឹកលិចដល់កម្រិតជង្គង់នៅជិតផ្លូវបំបែក 289។ សូមបើកបរដោយប្រុងប្រយ័ត្នបំផុត ឬប្រើផ្លូវជំនួស។",
            category = HazardCategoryEnum.FLOOD,
            severity = Severity.HIGH,
            latitude = 11.5732,
            longitude = 104.8984,
            address = "ផ្លូវ 289, ទួលគោក, ភ្នំពេញ",
            status = ReportStatus.VERIFIED,
            reporterId = "user_01",
            reporterName = "Dara Chan",
            createdAt = "2026-11-26 08:30",
            confirmationCount = 12,
            rejectionCount = 1
        ),
        HazardReport(
            id = "rep_102",
            title = "រណ្តៅជ្រៅលើមហាវិថីសហព័ន្ធរុស្ស៊ី",
            description = "រណ្តៅធំនៅកណ្តាលគន្លងខាងស្តាំ ទល់មុខបរិវេណសាកលវិទ្យាល័យភូមិន្ទភ្នំពេញ។ មានហានិភ័យខ្ពស់សម្រាប់អ្នកបើកម៉ូតូនៅពេលយប់។",
            category = HazardCategoryEnum.POTHOLE,
            severity = Severity.HIGH,
            latitude = 11.5684,
            longitude = 104.8906,
            address = "មហាវិថីសហព័ន្ធរុស្ស៊ី, សែនសុខ, ភ្នំពេញ",
            status = ReportStatus.UNDER_REVIEW,
            reporterId = "user_01",
            reporterName = "Dara Chan",
            createdAt = "2026-11-26 10:15",
            confirmationCount = 5,
            rejectionCount = 0
        ),
        HazardReport(
            id = "rep_103",
            title = "ដើមឈើដួលរារាំងគន្លងផ្លូវ",
            description = "ខ្យល់ខ្លាំងបានផ្តួលមែកឈើធំមួយរារាំងគន្លងផ្លូវមួយនៅជិតឧទ្យានវត្តភ្នំ។",
            category = HazardCategoryEnum.OBSTACLE,
            severity = Severity.MEDIUM,
            latitude = 11.5760,
            longitude = 104.9230,
            address = "ដូនពេញ, ភ្នំពេញ",
            status = ReportStatus.VERIFIED,
            reporterId = "user_01",
            reporterName = "Bunthoeun K.",
            createdAt = "2026-11-25 17:45",
            confirmationCount = 8,
            rejectionCount = 0
        ),
        HazardReport(
            id = "rep_104",
            title = "ការងារសាងសង់បំពង់លូ",
            description = "ការជីកផ្លូវ និងគ្រឿងចក្រកំពុងដំណើរការដោយគ្មានសញ្ញាឆ្លុះបញ្ចាំងសុវត្ថិភាពច្បាស់លាស់។ សូមបន្ថយល្បឿននៅពេលខិតជិតស្ពានចំការមន។",
            category = HazardCategoryEnum.CONSTRUCTION,
            severity = Severity.MEDIUM,
            latitude = 11.5492,
            longitude = 104.9288,
            address = "មហាវិថីនរោត្តម, ចំការមន, ភ្នំពេញ",
            status = ReportStatus.SUBMITTED,
            reporterId = "user_01",
            reporterName = "Keo Pisey",
            createdAt = "2026-11-26 12:00",
            confirmationCount = 2,
            rejectionCount = 0
        ),
        HazardReport(
            id = "rep_105",
            title = "ការស្ទះចរាចរណ៍បន្ទាប់ពីការប៉ះទង្គិច",
            description = "យានយន្តពីរបានប៉ះទង្គិចគ្នា រារាំងគន្លងខាងឆ្វេងនៅជិតផ្លូវវាងស្ពានជ្រោយចង្វារ។ ចរាចរណ៍ធ្វើដំណើរយឺត។",
            category = HazardCategoryEnum.ACCIDENT_OBSTRUCTION,
            severity = Severity.HIGH,
            latitude = 11.5880,
            longitude = 104.9280,
            address = "ស្ពានជ្រោយចង្វារ, ភ្នំពេញ",
            status = ReportStatus.RESOLVED,
            reporterId = "user_01",
            reporterName = "Vannak Meng",
            createdAt = "2026-11-24 14:20",
            confirmationCount = 18,
            rejectionCount = 0
        ),
        HazardReport(
            id = "rep_106",
            title = "ភ្លើងសញ្ញាចរាចរណ៍ដំណើរការខូច",
            description = "ភ្លើងសញ្ញាចរាចរណ៍នៅផ្លូវបំបែកពន្លត់ទាំងស្រុង បណ្តាលឱ្យមានការភ័ន្តច្រឡំក្នុងអំឡុងម៉ោងចេញពីការងារពេលល្ងាច។",
            category = HazardCategoryEnum.OTHER,
            severity = Severity.MEDIUM,
            latitude = 11.5540,
            longitude = 104.9120,
            address = "មហាវិថីម៉ៅសេទុង, ចំការមន, ភ្នំពេញ",
            status = ReportStatus.VERIFIED,
            reporterId = "user_01",
            reporterName = "Sophea Lin",
            createdAt = "2026-11-26 07:10",
            confirmationCount = 9,
            rejectionCount = 1
        )
    )

    val sampleNotifications = listOf(
        NotificationItem(
            id = "notif_1",
            title = "របាយការណ៍បានផ្ទៀងផ្ទាត់!",
            message = "របាយការណ៍របស់អ្នក 'ជំនន់ទឹកភ្លៀងធ្ងន់ធ្ងរនៅជិតទួលគោក' ត្រូវបានផ្ទៀងផ្ទាត់ដោយសហគមន៍។",
            type = "VERIFICATION",
            isRead = false,
            createdAt = "10 នាទីមុន"
        ),
        NotificationItem(
            id = "notif_2",
            title = "គ្រោះថ្នាក់នៅជិតអ្នក",
            message = "របាយការណ៍ថ្មី៖ រណ្តៅជ្រៅលើមហាវិថីសហព័ន្ធរុស្ស៊ី (ចម្ងាយ 800 ម៉ែត្រ)។",
            type = "ALERT",
            isRead = true,
            createdAt = "2 ម៉ោងមុន"
        ),
        NotificationItem(
            id = "notif_3",
            title = "គ្រោះថ្នាក់បានដោះស្រាយ",
            message = "ឧបសគ្គពីការប៉ះទង្គិចនៅស្ពានជ្រោយចង្វារត្រូវបានសម្គាល់ថាបានដោះស្រាយហើយ។",
            type = "STATUS_UPDATE",
            isRead = true,
            createdAt = "1 ថ្ងៃមុន"
        )
    )

    val sampleSavedLocations = listOf(
        SavedLocation(
            id = "loc_1",
            userId = "user_01",
            name = "ផ្ទះ",
            latitude = 11.5732,
            longitude = 104.8984,
            address = "ទួលគោក, ភ្នំពេញ"
        ),
        SavedLocation(
            id = "loc_2",
            userId = "user_01",
            name = "ការងារ / សាកលវិទ្យាល័យ",
            latitude = 11.5684,
            longitude = 104.8906,
            address = "បរិវេណសាកលវិទ្យាល័យភូមិន្ទភ្នំពេញ, មហាវិថីរុស្ស៊ី"
        )
    )
}
