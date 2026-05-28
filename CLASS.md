# CLASS.md — 推しとき クラス設計

## クラス図

```mermaid
classDiagram
    direction TB

    class User {
        +String userId
        +String displayName
        +String email
        +LoginType loginType
        +SubscriptionStatus subscriptionStatus
        +LocalDateTime createdAt
    }

    class Oshi {
        +String oshiId
        +String userId
        +String name
        +OshiCategory category
        +LocalDate startDate
        +LocalDate birthday
        +String imageUrl
        +String themeColor
        +String personalityPrompt
        +String nickname
        +LocalDateTime createdAt
        +elapsedDays() Int
    }

    class Anniversary {
        +String anniversaryId
        +String oshiId
        +String title
        +LocalDate date
        +AnniversaryType type
        +Boolean notificationEnabled
        +daysUntil() Int
    }

    class Diary {
        +String diaryId
        +String oshiId
        +LocalDate date
        +String title
        +String content
        +String imageUrl
        +List~String~ tags
        +Boolean aiReferenceEnabled
    }

    class ChatMessage {
        +String messageId
        +String oshiId
        +String userMessage
        +String aiResponse
        +LocalDateTime sentAt
    }

    class DailyMessageCache {
        +String oshiId
        +String message
        +LocalDate cacheDate
        +isValid() Boolean
    }

    class ChatQuota {
        +String userId
        +Int dailyFreeCount
        +Int monthlyPremiumCount
        +LocalDate freeResetDate
        +LocalDate premiumResetDate
        +canSendMessage(SubscriptionStatus) Boolean
        +decrementCount(SubscriptionStatus)
        +addBonus(Int)
    }

    class AnniversaryRepository {
        +findByOshiId(oshiId) List~Anniversary~
        +generateAutoAnniversaries(oshi) List~Anniversary~
        +findUpcoming(days) List~Anniversary~
        +save(anniversary)
        +delete(anniversaryId)
    }

    class DiaryRepository {
        +findByOshiId(oshiId) List~Diary~
        +findAiReferenceEnabled(oshiId) List~Diary~
        +save(diary)
        +update(diary)
        +delete(diaryId)
    }

    class ChatRepository {
        +findByOshiId(oshiId) List~ChatMessage~
        +save(message)
        +deleteByUserId(userId)
    }

    class OshiRepository {
        +findByUserId(userId) List~Oshi~
        +save(oshi)
        +update(oshi)
        +delete(oshiId)
    }

    class UserRepository {
        +findById(userId) User
        +save(user)
        +delete(userId)
    }

    class AIChatService {
        +sendMessage(oshi, userMessage, diaries) String
        +generateDailyMessage(oshi) String
        +generateAnniversaryMessage(oshi, anniversary, isPremium) String
        -buildSystemPrompt(oshi, diaries) String
        -applySafetyFilter(response) String
    }

    class NotificationService {
        +scheduleAnniversaryNotifications(userId)
        +cancelNotifications(userId)
        +updateSettings(userId, settings)
    }

    class SubscriptionService {
        +getStatus(userId) SubscriptionStatus
        +startPremium(userId)
        +cancelPremium(userId)
        +verifyPurchase(purchaseToken) Boolean
    }

    class ShareCardService {
        +generateCard(oshi, template) Bitmap
        +saveToGallery(bitmap)
        +share(bitmap, platform)
    }

    class AuthService {
        +loginWithGoogle() User
        +loginWithEmail(email, password) User
        +loginAsGuest() User
        +logout()
        +deleteAccount(userId)
    }

    %% Enums
    class LoginType {
        <<enumeration>>
        GOOGLE
        EMAIL
        GUEST
    }

    class SubscriptionStatus {
        <<enumeration>>
        FREE
        PREMIUM
    }

    class OshiCategory {
        <<enumeration>>
        IDOL
        ANIME_MANGA
        GAME
        ACTOR_VOICE
        STREAMER
        ORIGINAL
        OTHER
    }

    class AnniversaryType {
        <<enumeration>>
        AUTO
        USER
    }

    %% Relationships
    User "1" --> "0..*" Oshi : owns
    User "1" --> "1" ChatQuota : has
    Oshi "1" --> "0..*" Anniversary : has
    Oshi "1" --> "0..*" Diary : has
    Oshi "1" --> "0..*" ChatMessage : has
    Oshi "1" --> "0..1" DailyMessageCache : caches

    AIChatService ..> Oshi : uses
    AIChatService ..> Diary : reads
    AIChatService ..> ChatMessage : creates

    AnniversaryRepository ..> Anniversary : manages
    DiaryRepository ..> Diary : manages
    ChatRepository ..> ChatMessage : manages
    OshiRepository ..> Oshi : manages
    UserRepository ..> User : manages

    NotificationService ..> Anniversary : reads
    ShareCardService ..> Oshi : reads
    SubscriptionService ..> User : updates
    AuthService ..> User : creates
```

---

## クラス責務説明

### エンティティ

| クラス | 責務 |
|--------|------|
| `User` | ユーザーの認証情報・課金状態を保持する。ゲスト／無料／プレミアムをsubscriptionStatusで区別する |
| `Oshi` | 推しプロフィールと推し始めた日を保持する。`elapsedDays()`で経過日数を計算する |
| `Anniversary` | 記念日の日付・種別（自動生成／ユーザー追加）を保持する。`daysUntil()`で残り日数を返す |
| `Diary` | 思い出日記のテキスト・タグ・AI参照許可フラグを保持する |
| `ChatMessage` | ユーザー発言とAI返答のペアを保持する |
| `DailyMessageCache` | 今日の一言を1日1回のみAI生成してキャッシュする。`isValid()`で当日かを確認する |
| `ChatQuota` | 無料ユーザーの日次回数・プレミアムユーザーの月次回数を管理する |

### サービス

| クラス | 責務 |
|--------|------|
| `AIChatService` | 推しの性格プロンプト・日記情報・日数を組み立てて外部AI APIを呼び出す。安全フィルタを適用して返す |
| `NotificationService` | Firebase Cloud Messaging を使い、記念日7日前・前日・当日に通知をスケジュールする |
| `SubscriptionService` | Google Play Billing との連携で課金状態を管理する |
| `ShareCardService` | Canvas APIでカード画像を生成し、Android MediaStore に保存または ShareSheet で共有する |
| `AuthService` | Firebase Authentication でログイン・ゲストセッション・アカウント削除を行う |

### リポジトリ

Room Database のDAO実装を包む。各リポジトリはエンティティの CRUD を担い、サービス層はリポジトリ経由でデータにアクセスする。

---

## 設計上の注意

- **ゲストユーザー**は`LoginType.GUEST`で区別し、`UserRepository`はRoom（端末内）のみに保存する。Firebase への書き込みは行わない。
- **チャット回数管理**は`ChatQuota`が担う。無料は日次リセット、プレミアムは月次リセット。
- **AI安全フィルタ**は`AIChatService.applySafetyFilter()`で実装し、断定表現・依存促進・危険行為のキーワードを検出してフォールバック応答に切り替える。
- **日記のAI参照**はユーザーの`aiReferenceEnabled`フラグを確認してから`DiaryRepository.findAiReferenceEnabled()`を呼ぶ。
