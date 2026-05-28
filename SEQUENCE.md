# SEQUENCE.md — 推しとき シーケンス定義

## SEQ-01 初回利用フロー

ユーザーが初めてアプリを起動し、推しを登録してホーム画面に到達するまでの流れ。

```mermaid
sequenceDiagram
    actor U as ユーザー
    participant App as アプリ
    participant Auth as Firebase Auth
    participant DB as Room DB
    participant AI as AI API

    U->>App: アプリ起動
    App->>App: 初回起動フラグ確認
    App->>U: オンボーディング画面表示
    U->>App: ログイン方式を選択 (Google / メール / ゲスト)

    alt Googleログイン
        App->>Auth: Google認証リクエスト
        Auth-->>App: 認証トークン返却
        App->>DB: ユーザー情報保存
    else メールログイン
        App->>Auth: メール・パスワード認証
        Auth-->>App: 認証トークン返却
        App->>DB: ユーザー情報保存
    else ゲスト利用
        App->>DB: ゲストセッション生成（端末内のみ）
    end

    App->>U: 推し登録画面を表示
    U->>App: 推し情報入力（名前・カテゴリ・開始日・テーマカラー・性格）
    App->>DB: 推し情報保存
    App->>App: 記念日を自動生成（7/30/50/100/200/365/500/730/1000日）
    App->>DB: 記念日一覧保存
    App->>AI: 今日の一言リクエスト（性格プロンプト付き）
    AI-->>App: 今日の一言テキスト返却
    App->>DB: 今日の一言をキャッシュ（有効期限：翌日0時）
    App->>U: ホーム画面表示（経過日数・次の記念日・今日の一言）
```

---

## SEQ-02 毎日の確認フロー

既存ユーザーがアプリを起動してホーム画面を確認する流れ。

```mermaid
sequenceDiagram
    actor U as ユーザー
    participant App as アプリ
    participant Auth as Firebase Auth
    participant DB as Room DB
    participant AI as AI API

    U->>App: アプリ起動
    App->>Auth: セッション有効確認
    Auth-->>App: 認証済み

    App->>DB: 推し情報・経過日数を取得
    App->>App: 経過日数を計算（今日 - 推し始めた日）
    App->>DB: 次の記念日を取得
    App->>DB: 今日の一言キャッシュを確認

    alt キャッシュあり（同日）
        DB-->>App: キャッシュ済みテキスト返却
    else キャッシュなし（日付が変わっていた）
        App->>AI: 今日の一言リクエスト（経過日数・性格・直近記念日情報付き）
        AI-->>App: 今日の一言テキスト返却
        App->>DB: キャッシュ更新（有効期限：翌日0時）
    end

    App->>U: ホーム画面表示

    note over U,App: 記念日当日の場合
    opt 今日が記念日
        App->>App: 記念日検出
        App->>U: 記念日バナー・特別演出を表示
    end
```

---

## SEQ-03 AIチャットフロー

ユーザーがAIチャットを送信し、回数制限を管理する流れ。

```mermaid
sequenceDiagram
    actor U as ユーザー
    participant App as アプリ
    participant DB as Room DB
    participant AI as AI API
    participant Ad as 広告SDK

    U->>App: チャット画面を開く
    App->>DB: 本日の残り無料回数を確認
    DB-->>App: 残り回数返却
    App->>U: チャット画面表示（残り回数・AI創作表示）

    U->>App: メッセージ入力・送信

    alt 無料回数あり or プレミアム
        App->>DB: AI参照許可の日記を取得
        DB-->>App: 日記コンテキスト返却
        App->>AI: チャットリクエスト（性格・日数・日記・ユーザー名付きプロンプト）
        AI-->>App: AI返答テキスト返却
        App->>App: 安全フィルタ確認
        App->>DB: チャット履歴保存
        App->>DB: 無料回数を1減算（プレミアムは月間カウント）
        App->>U: AI返答を表示

    else 無料回数ゼロ
        App->>U: 回数上限ダイアログを表示（広告視聴 / プレミアム案内）

        alt 広告視聴を選択
            App->>Ad: 動画広告再生リクエスト
            Ad-->>App: 広告視聴完了
            App->>DB: 無料回数 +5 付与
            App->>U: チャット画面に戻る
        else プレミアム課金を選択
            App->>U: 課金フロー画面へ遷移
        else キャンセル
            App->>U: ダイアログを閉じる
        end
    end
```

---

## SEQ-04 記念日通知フロー

通知システムが記念日の前後に通知を送り、ユーザーが記念日演出を体験する流れ。

```mermaid
sequenceDiagram
    participant Sched as スケジューラ
    participant FCM as Firebase Cloud Messaging
    actor U as ユーザー
    participant App as アプリ
    participant DB as Room DB
    participant AI as AI API

    Note over Sched,FCM: 毎日0時にバッチ処理実行
    Sched->>DB: 7日後・翌日・当日が記念日のユーザーを取得
    DB-->>Sched: 対象リスト返却

    loop 対象ユーザーごと
        Sched->>FCM: 通知送信（タイトル・本文・推しID付き）
        FCM->>U: プッシュ通知受信
    end

    U->>App: 通知をタップ
    App->>DB: 推し情報・記念日情報取得

    alt 記念日当日
        App->>AI: 記念日特別メッセージリクエスト（プレミアムは豪華版プロンプト）
        AI-->>App: 記念日メッセージ返却
        App->>U: 記念日カード＋特別AIメッセージを表示
        App->>U: SNS共有カード作成ボタンを表示
    else 7日前・前日
        App->>U: カウントダウン画面表示
    end
```

---

## SEQ-05 SNS共有カード作成フロー

ユーザーが記念日カードを作成してSNSへ共有する流れ。

```mermaid
sequenceDiagram
    actor U as ユーザー
    participant App as アプリ
    participant DB as Room DB
    participant Canvas as 画像生成モジュール
    participant Share as Android 共有API

    U->>App: 共有カード作成画面を開く
    App->>DB: 推し情報（名前・画像URL・テーマカラー・経過日数）取得
    DB-->>App: 推し情報返却
    App->>U: テンプレート一覧表示（無料：基本テンプレート、プレミアム：全テンプレート）

    U->>App: テンプレートを選択
    App->>Canvas: カード画像生成リクエスト（推し画像・名前・日数・テーマカラー・テンプレート）
    Canvas-->>App: 生成画像返却
    App->>U: プレビュー表示

    U->>App: 保存または共有を選択
    App->>U: 著作権注意ダイアログ表示
    U->>App: 確認

    alt 画像保存
        App->>App: MediaStore へ画像保存
        App->>U: 保存完了トースト表示
    else SNS共有
        App->>Share: Android ShareSheet 起動（画像URI付き）
        Share->>U: 共有先アプリ一覧表示（X / Instagram / LINE など）
    end
```

---

## SEQ-06 データ削除・退会フロー

ユーザーが全データを削除してアカウントを退会する流れ。

```mermaid
sequenceDiagram
    actor U as ユーザー
    participant App as アプリ
    participant DB as Room DB
    participant Auth as Firebase Auth
    participant Storage as Firebase Storage

    U->>App: 設定画面 → データ削除・退会を選択
    App->>U: 確認ダイアログ（「すべてのデータが削除されます。元に戻せません。」）
    U->>App: 削除を確認

    App->>DB: チャット履歴を全削除
    App->>DB: 日記情報を全削除
    App->>DB: 記念日情報を全削除
    App->>DB: 推し情報を全削除
    App->>Storage: ユーザー画像を全削除
    App->>DB: ユーザー情報を削除
    App->>Auth: アカウント削除
    App->>App: ローカルキャッシュを全消去

    App->>U: 初回起動画面へ遷移
```
