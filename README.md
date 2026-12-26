# M3U Android by Urushihara

公式に無料公開されている M3U 一覧の住所を集めて、コピーするための Android アプリです。iPhone 版（repo `M3U`）と同じ画面・同じ一覧です。

- 対象：Android 8.0 以上。使う許可はインターネットだけ。無料。ログイン・鍵・有料 API は使いません。
- 一覧は、repo `M3U` の GitHub Actions が1日2回集めている物（`data` ブランチの `list.json`）を読みます。**repo `M3U` は消さず、公開のままにしてください。** 読めない時は、前回の一覧か、アプリに入っている一覧を出します。
- 「探す」は、集めてある一覧を読んだ後、端末から GitHub も直接探します。「更新」は、集めてある一覧だけを読み直します。

## 入れ方

- この repo の一番上にある `M3U-Android-v1.0.0.apk` を入れます。ゲートパスなら `yosqiyuan-create/M3U-Android` を足すと入れられます。

## ファイル

- `app/src/main/assets/www/` … 画面（`app.js`）と、出して良い一覧かの判定（`core.js`。repo `M3U` の物と同じ）
- `app/src/main/java/…/MainActivity.kt` … 画面を出す枠とコピー
- `version.json`、`app/build.gradle.kts` … 版。上げる時は両方と、画面の表示（`index.html`、`app.js`）を変える

## 署名

固定キーで署名しています（上書き更新のため、毎回同じ物を使う）。公開 repo なので、キーと合言葉は入れていません。原本はプロジェクトのファイル `m3u-android/signing/` にあります。組み立てる時は、その2つを `signing/` に置いて `./gradlew assembleRelease` を動かします。
