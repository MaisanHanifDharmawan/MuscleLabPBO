# Class Diagram — Modul Anggota 3 (aktual vs kode, T8.2)

Diagram ini mencerminkan implementasi saat ini, termasuk semua penyimpangan
dari proposal yang tercatat di `AGENTS.md` §10 (#1–#12). Nama class Java memakai
PascalCase (`AIChatbot`, `ChatbotController`, `ChatbotView`, deviasi #3).

```mermaid
classDiagram
    class Booking {
        -bookingId: String
        -memberId: String
        -trainerId: String
        -sessionDate: LocalDate
        -sessionTime: String
        -status: BookingStatus
        -notes: String
        +createBooking() boolean
        +confirmBooking() boolean
        +confirmBooking(trainerId) boolean
        +cancelBooking() boolean
        +updateStatus(status) void
        +rescheduleBooking(tanggalBaru) boolean
        +getBookingDetails() String
    }
    class BookingStatus {
        <<enumeration>>
        PENDING
        CONFIRMED
        CANCELLED
    }
    class AIChatbot {
        -chatbotId: String
        -sessionId: String
        -memberId: String
        -conversationHistory: List~Message~
        -knowledgeBase: List~String~$
        +processQuery(query) String
        +handleFAQ(pertanyaan) String
        +provideScheduleInfo() String
        +provideMembershipInfo() String
        +provideClassInfo() String
        +provideFacilityInfo() String
        +saveConversation() void
    }
    class Message {
        -messageId: String
        -senderId: String
        -content: String
        -timestamp: LocalDateTime
        -messageType: MessageType
        +formatMessage() String
        +validateMessage() boolean
    }
    class MessageType {
        <<enumeration>>
        USER
        BOT
    }
    class AiEngine {
        <<interface>>
        +answer(query, knowledgeBase, history) String
    }
    class RuleBasedAiEngine {
        +answer(query, knowledgeBase, history) String
    }
    class KnowledgeBaseBuilder {
        +build() List~String~
    }
    class GymInfoProvider {
        <<interface>>
        +facilities() List~String~
        +classes() List~String~
        +scheduleInfo() List~String~
        +membershipPackages() List~String~
    }
    class MembershipStatusProvider {
        <<interface>>
        +isActive(memberId) boolean
    }
    class TrainerAvailabilityProvider {
        <<interface>>
        +isAvailable(trainerId, date, time) boolean
        +suggestSlots(trainerId, date) List~TimeSlot~
    }
    class TrainerDirectory {
        <<interface>>
        +findAll() List~TrainerInfo~
        +findById(trainerId) Optional~TrainerInfo~
    }
    class BookingService {
        +createBooking(...) BookingResult
        +confirmBooking(bookingId, trainerId) BookingResult
        +cancelBooking(bookingId, memberId) BookingResult
        +rescheduleBooking(...) BookingResult
        +viewBookingHistory(memberId) List~Booking~
        +viewTrainingSchedule(trainerId) List~Booking~
    }
    class ChatbotService {
        +startSession(memberId) AIChatbot
        +chatWithBot(chatbot, pesan) String
    }
    class BookingController {
        +chooseTrainer()
        +bookPersonalTrainer(...)
        +viewBookingHistory(memberId)
    }
    class TrainingController {
        +viewTrainingSchedule(trainerId)
        +confirmTrainingSession(bookingId, trainerId)
    }
    class ChatbotController {
        +startSession(memberId)
        +chatWithBot(chatbot, pesan)
    }
    class BookingView
    class TrainingScheduleView
    class ChatbotView

    Booking --> BookingStatus
    AIChatbot "1" *-- "0..*" Message : komposisi cascade+orphanRemoval
    Message --> MessageType
    AIChatbot --> AiEngine : bergantung pada abstraction
    RuleBasedAiEngine ..> AiEngine : mengimplementasikan
    KnowledgeBaseBuilder --> GymInfoProvider : membaca read-only
    BookingService --> MembershipStatusProvider
    BookingService --> TrainerAvailabilityProvider
    BookingService --> TrainerDirectory
    ChatbotService --> KnowledgeBaseBuilder
    ChatbotService --> AiEngine
    BookingView --> BookingController
    TrainingScheduleView --> TrainingController
    ChatbotView --> ChatbotController
```

Catatan deviasi terhadap proposal (detail di `AGENTS.md` §10):

1. `provideGymInfo()` → tiga method class design + `provideFacilityInfo()` tambahan.
2. `bookPersonalTrainer(trainerId, tanggal)` → ditambah parameter jam.
3. `AIChatBot`/`chatbotView` → `AIChatbot`/`ChatbotView`/`ChatbotController`.
4. `memberId`/`trainerId` tetap `String` sesuai proposal.
5. Status booking ditambah `CANCELLED`.
6. `viewTrainingSchedule()` mengembalikan `List<Booking>` (bukan `List<Schedule>`).
7. `senderId` bot = konstanta `"BOT"`; `messageType` = enum `USER`/`BOT`.
8. Tanggal memakai `LocalDate`/`LocalDateTime` (bukan `java.util.Date`) untuk JPA — diizinkan §6.
9. Method `Member.*`/`PersonalTrainer.*` berada sebagai facade di controller
   karena class aslinya (Anggota 1) belum ada di repo (#11) — dipindah pada T6.1.
10. Package `service` dan `config` ditambahkan di luar struktur §4 awal (#11/#12).
