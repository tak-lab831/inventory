# 簡易在庫管理システム

Java / Spring Boot / PostgreSQLを使用して作成した、簡易的な在庫管理システムです。

商品の登録、在庫の入庫・出庫、商品削除、入出庫履歴の管理をWebブラウザから行うことができます。

## 概要

本システムでは、Spring BootによるREST APIと、HTML / CSS / JavaScriptによるWeb画面を使用しています。

商品情報および在庫情報はPostgreSQLに保存し、入庫・出庫などの在庫変動については履歴として記録します。

## 使用技術

| 技術              | 内容                     |
| --------------- | ---------------------- |
| Java            | 21                     |
| Spring Boot     | 4.1.0                  |
| Spring Web MVC  | REST API               |
| Spring Data JPA | データベースアクセス             |
| PostgreSQL      | データベース                 |
| Maven           | ビルド・依存関係管理             |
| HTML            | Web画面                  |
| CSS             | Web画面のスタイル             |
| JavaScript      | Web画面からREST APIを呼び出す処理 |

## 主な機能

### 商品管理

* 商品登録
* 商品一覧表示
* 商品削除
* 商品コードの重複チェック

### 在庫管理

* 入庫処理
* 出庫処理
* 在庫不足チェック
* 入庫・出庫数量のバリデーション
* 現在庫数の管理

### 入出庫履歴

* 商品登録時の初期在庫を履歴として記録
* 入庫履歴の記録
* 出庫履歴の記録
* 入出庫履歴を新しい順に表示
* 商品削除時に関連する入出庫履歴も削除

## API

| 機能    | HTTPメソッド | エンドポイント                           |
| ----- | -------- | --------------------------------- |
| 商品一覧  | GET      | `/api/products`                   |
| 商品登録  | POST     | `/api/products`                   |
| 入庫    | POST     | `/api/products/{productCode}/in`  |
| 出庫    | POST     | `/api/products/{productCode}/out` |
| 商品削除  | DELETE   | `/api/products/{productCode}`     |
| 入出庫履歴 | GET      | `/api/transactions`               |

## システム構成

```text
┌──────────────────────┐
│      Web Browser     │
│  HTML / CSS / JS     │
└──────────┬───────────┘
           │ HTTP
           ▼
┌──────────────────────┐
│     Spring Boot      │
│      REST API        │
├──────────────────────┤
│    Controller        │
│        ↓             │
│     Service          │
│        ↓             │
│    Repository        │
└──────────┬───────────┘
           │
           │ JPA
           ▼
┌──────────────────────┐
│     PostgreSQL       │
│                      │
│  Product             │
│  InventoryTransaction│
└──────────────────────┘
```

## プロジェクト構成

```text
inventory/
├── .gitignore
├── .gitattributes
├── pom.xml
├── mvnw
├── mvnw.cmd
├── README.md
│
└── src/
    └── main/
        ├── java/
        │   └── com/example/inventory/
        │       ├── InventoryApplication.java
        │       │
        │       ├── controller/
        │       │   └── ProductController.java
        │       │
        │       ├── entity/
        │       │   ├── Product.java
        │       │   └── InventoryTransaction.java
        │       │
        │       ├── repository/
        │       │   ├── ProductRepository.java
        │       │   └── InventoryTransactionRepository.java
        │       │
        │       └── service/
        │           └── ProductService.java
        │
        └── resources/
            ├── application.properties
            ├── application.properties.example
            │
            └── static/
                ├── index.html
                ├── style.css
                └── app.js
```

## データ構成

### Product

商品情報を管理します。

* 商品ID
* 商品コード
* 商品名
* 在庫数量

### InventoryTransaction

入庫・出庫の履歴を管理します。

* 履歴ID
* 商品
* 取引種別（IN / OUT）
* 数量
* 登録日時

## 在庫処理

入庫時は、指定された数量を現在庫数に加算します。

出庫時は、現在庫数を確認し、出庫数量が在庫数を超えない場合のみ在庫を減算します。

また、入庫・出庫処理と履歴登録を `@Transactional` で管理しています。

## データベース設定

PostgreSQLを使用します。

データベース名は `inventory` を想定しています。

GitHubには実際のデータベースパスワードを公開しないため、`application.properties.example` を用意しています。

### application.properties.example

```properties
spring.application.name=inventory

spring.datasource.url=jdbc:postgresql://localhost:5432/inventory
spring.datasource.username=postgres
spring.datasource.password=YOUR_PASSWORD

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

server.port=8080
```

実際に使用する環境では、`application.properties` に自分のPostgreSQL環境に合わせた設定を行います。

## 起動方法

### 1. PostgreSQLを起動

PostgreSQLが起動していることを確認します。

### 2. データベースを作成

PostgreSQLに `inventory` データベースを作成します。

### 3. データベース接続設定

`src/main/resources/application.properties` にPostgreSQLの接続情報を設定します。

### 4. Spring Bootを起動

Linux / macOSの場合：

```bash
./mvnw spring-boot:run
```

またはMavenをインストールしている場合：

```bash
mvn spring-boot:run
```

Windowsの場合：

```cmd
mvnw.cmd spring-boot:run
```

### 5. Webブラウザからアクセス

Spring Boot起動後、以下にアクセスします。

```text
http://localhost:8080
```

## 開発について

本システムは、JavaおよびSpring Bootを使用したWebアプリケーション開発の学習を目的として作成しました。

REST API、データベースアクセス、トランザクション処理、フロントエンドからのAPI呼び出しなど、Webアプリケーションの基本的な構成を実際に実装しています。

## 今後の改善予定

今後は以下のような機能追加・改善を検討しています。

* 入力値バリデーションの強化
* エラーレスポンスの改善
* 例外処理の整理
* ユーザー認証・認可
* Dockerによるコンテナ化
* AWS / Azureなどのクラウド環境へのデプロイ
* テストコードの追加
* UIの改善

## License

本プロジェクトは自由に変更・配布可能です。データの破損や解析ミス等、本スクリプトの使用によって生じたあらゆる損害について、作者は一切の責任を負いません。
