# grpc-server-practice

gRPCサーバーをゼロから構築するハンズオン用の練習プロジェクト。
SNSアプリ本体（`~/backend/SNSApp/backend/sns-app`）とは独立したリポジトリ。

## 環境

- Spring Boot 3.3.5 / Java 21 / Gradle 9.6.1（Gradleラッパー使用）
- ポート: gRPC = 9090（REST用の8080と衝突しないよう分離）
- gRPC Spring統合: `net.devh:grpc-spring-boot-starter:3.1.0.RELEASE`
- .protoコード生成: `com.google.protobuf` Gradleプラグイン + protoc 3.25.1 + grpc-java 1.68.0系

## 実装している内容

`src/main/proto/post_service.proto` に `PostService.GetPost`（Unary RPC）を定義。
`PostServiceImpl`（`@GrpcService`）がダミーの`content`を返すだけのシンプルな実装。

```protobuf
service PostService {
  rpc GetPost (GetPostRequest) returns (PostResponse);
}

message GetPostRequest {
  int64 post_id = 1;
}

message PostResponse {
  int64 id = 1;
  string content = 2;
}
```

## 起動方法

```shell
./gradlew bootRun
```

「gRPC Server started, listening on address: *, port: 9090」のようなログが出れば起動成功。

## 動作確認（grpcurl）

```shell
grpcurl -plaintext localhost:9090 list
grpcurl -plaintext -d '{"post_id": 1}' localhost:9090 sns.v1.PostService/GetPost
```

`GetPost`のレスポンス例:

```json
{
  "id": "1",
  "content": "dummy content for post 1"
}
```

## つまずいたポイントと解決

### 1. Spring Initializrが3.3.xを生成できない

`start.spring.io` が「Spring Boot 4.0.0以上のみサポート」という互換範囲チェックを持っており、3.3.xでは400エラーになった。加えてGradle形式の生成自体がサーバー側の内部エラーで失敗する状態だったため、Initializrを使わず `build.gradle` / `settings.gradle` / Gradleラッパーを手動で組み立てた。

### 2. net.devh:grpc-spring-boot-starter とSpring Boot 4.xの非互換

`net.devh:grpc-spring-boot-starter`の最新版（3.1.0.RELEASE）はSpring Boot 3.2.4を前提としており、それ以降のリリースは存在しない。Boot 4.x特有の破壊的変更との相性リスクを避けるため、Spring Bootを3.3.5に変更した。

### 3. Gradle 8.8ではSpring Boot 4.xプラグインが動かない

```
Spring Boot plugin requires Gradle 8.x (8.14 or later) or 9.x. The current version is Gradle 8.8
```

`build.gradle`を一時的にプラグインなしの最小構成にしてから`gradle wrapper --gradle-version 9.6.1`を実行し、ラッパー生成後に元の内容へ復元して回避した。

### 4. 生成コードが `javax.annotation.Generated` を解決できない

```
PostServiceGrpc.java:7: エラー: シンボルを見つけられません
@javax.annotation.Generated(
```

`javax.annotation.Generated` はJava 9で`java.base`から削除されたクラス。`javax.annotation:javax.annotation-api:1.3.2` を `compileOnly` スコープで追加して解決。

## 今後

Server Streamingの追加などは今回は見送り。

## 関連ドキュメント

- Confluence: [gRPCサーバー ゼロからのハンズオン実践記録](https://hcmnorgir0808.atlassian.net/wiki/spaces/MD/pages/696352770/gRPC)
