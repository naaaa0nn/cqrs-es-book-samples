package org.example.cqrsesbooksamples.chapter03._16;
import org.axonframework.common.jdbc.PersistenceExceptionResolver;
import org.axonframework.common.transaction.TransactionManager;
import org.axonframework.eventsourcing.eventstore.EmbeddedEventStore;
import org.axonframework.eventsourcing.eventstore.EventStorageEngine;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.axonframework.eventsourcing.eventstore.jdbc.EventSchema;
import org.axonframework.eventsourcing.eventstore.jdbc.JdbcEventStorageEngine;
import org.axonframework.serialization.Serializer;
import org.axonframework.serialization.json.JacksonSerializer;
import org.axonframework.spring.jdbc.SpringDataSourceConnectionProvider;
import org.axonframework.spring.messaging.unitofwork.SpringTransactionManager;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;
import java.time.Duration;

// ▶ 集約と購読側からは一つのストアに見えるよう、現用と保管の保存先を組み立てる
// ▶ @Configuration：Spring が二つの保存先と、それを使う Axon の部品定義を読む
@Configuration
public class AxonConfig {

    /**
     * アクティブストレージ用のデータソース
     */
    // ▶ @Bean：Spring が戻り値を現用の DataSource として登録する
    @Bean
    // ▶ @Primary：DataSource を一つ求められたとき、現用を優先する
    @Primary
    // ▶ @ConfigurationProperties：spring.datasource.active 配下の接続設定を現用 DataSource に適用する
    @ConfigurationProperties(prefix = "spring.datasource.active")
    public DataSource activeDataSource() {
        return DataSourceBuilder.create().build();
    }

    /**
     * アーカイブストレージ用のデータソース
     */
    // ▶ @Bean：Spring が戻り値を保管用の DataSource として登録する
    @Bean
    // ▶ @Qualifier：同じ型の候補を区別する印。保管用 DataSource に archiveDataSource を指定する
    @Qualifier("archiveDataSource")
    // ▶ @ConfigurationProperties：spring.datasource.archive 配下の接続設定を保管用 DataSource に適用する
    @ConfigurationProperties(prefix = "spring.datasource.archive")
    public DataSource archiveDataSource() {
        return DataSourceBuilder.create().build();
    }

    /**
     * アクティブストレージ用のSpringトランザクションマネージャ
     */
    // ▶ @Bean：Spring が戻り値を現用 JDBC のトランザクション管理として登録する
    @Bean
    // ▶ @Primary：Spring のトランザクション管理は、現用側を優先する
    @Primary
    public PlatformTransactionManager activeSpringTransactionManager(DataSource activeDataSource) {
        return new DataSourceTransactionManager(activeDataSource);
    }

    /**
     * アクティブストレージ用のAxonトランザクションマネージャ（Springのトランザクションマネージャをラップ）
     */
    // ▶ @Bean：Spring が戻り値を現用ストレージ用の Axon のトランザクション管理として登録する
    @Bean
    // ▶ @Primary：Axon のトランザクション管理は、現用側を優先する
    @Primary
    public TransactionManager activeTransactionManager(PlatformTransactionManager activeSpringTransactionManager) {
        return new SpringTransactionManager(activeSpringTransactionManager);
    }

    /**
     * アーカイブストレージ用のSpringトランザクションマネージャ
     */
    // ▶ @Bean：Spring が戻り値を保管 DB 用の JDBC トランザクション管理として登録する
    @Bean
    // ▶ @Qualifier：同じ型の候補を区別する印。保管用の Spring の管理部品に archiveSpringTransactionManager を付ける
    @Qualifier("archiveSpringTransactionManager")
    // ▶ @Qualifier：DataSource の候補から archiveDataSource を選び、保管用の管理部品に渡す
    public PlatformTransactionManager archiveSpringTransactionManager(@Qualifier("archiveDataSource") DataSource archiveDataSource) {
        return new DataSourceTransactionManager(archiveDataSource);
    }

    /**
     * アーカイブストレージ用のAxonトランザクションマネージャ（Springのトランザクションマネージャをラップ）
     */
    // ▶ @Bean：Spring が戻り値を保管ストレージ用の Axon のトランザクション管理として登録する
    @Bean
    // ▶ @Qualifier：同じ型の候補を区別する印。保管用の Axon の管理部品に archiveTransactionManager を付ける
    @Qualifier("archiveTransactionManager")
    // ▶ @Qualifier：同じ型の候補から archiveSpringTransactionManager を選び、Axon の管理部品に渡す
    public TransactionManager archiveTransactionManager(@Qualifier("archiveSpringTransactionManager") PlatformTransactionManager archiveSpringTransactionManager) {
        return new SpringTransactionManager(archiveSpringTransactionManager);
    }

    /**
     * イベントスキーマの設定
     */
    // ▶ @Bean：Spring が戻り値を、両 DB のイベント表とスナップショット表の設定として登録する
    @Bean
    public EventSchema eventSchema() {
        return EventSchema.builder()
                .eventTable("DomainEventEntry")
                .snapshotTable("SnapshotEventEntry")
                .build();
    }

    /**
     * シリアライザの設定
     */
    // ▶ @Primary：Serializer を一つ選ぶとき、Jackson で JSON にする部品を優先する
    @Primary
    // ▶ @Bean：Spring が戻り値を、両ストレージが使う Jackson のシリアライザーとして登録する
    @Bean
    public Serializer serializer() {
        return JacksonSerializer.builder().build();
    }

    /**
     * アクティブストレージ用のJDBCイベントストレージエンジン
     */
    // ▶ @Bean：Spring が戻り値を、新着イベントを書く現用 JDBC ストレージとして登録する
    @Bean
    public JdbcEventStorageEngine activeStorageEngine(
            DataSource activeDataSource,
            Serializer serializer,
            TransactionManager activeTransactionManager,
            EventSchema eventSchema) {

        return JdbcEventStorageEngine.builder()
                .connectionProvider(new SpringDataSourceConnectionProvider(activeDataSource))
                .transactionManager(activeTransactionManager)
                .eventSerializer(serializer)
                .snapshotSerializer(serializer)
                .schema(eventSchema)
                .build();
    }

    /**
     * アーカイブストレージ用のJDBCイベントストレージエンジン
     */
    // ▶ @Bean：Spring が戻り値を、移動済みイベントを読む保管用 JDBC ストレージとして登録する
    @Bean
    public JdbcEventStorageEngine archiveStorageEngine(
            // ▶ @Qualifier：DataSource の候補から archiveDataSource を選び、保管ストレージにつなぐ
            @Qualifier("archiveDataSource") DataSource archiveDataSource,
            Serializer serializer,
            // ▶ @Qualifier：同じ型の候補から archiveTransactionManager を選び、保管ストレージに渡す
            @Qualifier("archiveTransactionManager") TransactionManager archiveTransactionManager,
            EventSchema eventSchema) {

        return JdbcEventStorageEngine.builder()
                .connectionProvider(new SpringDataSourceConnectionProvider(archiveDataSource))
                .transactionManager(archiveTransactionManager)
                .eventSerializer(serializer)
                .snapshotSerializer(serializer)
                .schema(eventSchema)
                .build();
    }

    /**
     * 階層型ストレージエンジン
     */
    // ▶ @Bean：Spring が戻り値を、二つの保存先をまとめるストレージとして登録する
    @Bean
    public TieredEventStorageEngine eventStorageEngine(
            JdbcEventStorageEngine activeStorageEngine,
            JdbcEventStorageEngine archiveStorageEngine,
            PlatformTransactionManager activeSpringTransactionManager,
            DataSource activeDataSource,
            // ▶ @Qualifier：DataSource の候補から archiveDataSource を選び、古い行の移動先にする
            @Qualifier("archiveDataSource") DataSource archiveDataSource) {

        // アーカイブ閾値の設定（例：30日）
        Duration archiveThreshold = Duration.ofDays(30);

        // バッチサイズの設定（例：100件ずつ処理）
        int batchSize = 100;

        return new TieredEventStorageEngine(
                activeStorageEngine,
                archiveStorageEngine,
                archiveThreshold,
                activeSpringTransactionManager,
                activeDataSource,
                archiveDataSource,
                batchSize);
    }

    /**
     * イベントストアの設定
     */
    // ▶ @Bean：Spring が戻り値を、階層型ストレージを使う Axon の EventStore として登録する
    @Bean
    public EventStore eventStore(EventStorageEngine eventStorageEngine) {
        return EmbeddedEventStore.builder()
                .storageEngine(eventStorageEngine)
                .build();
    }

    /**
     * イベントアーカイバの設定
     */
    // ▶ @Bean：Spring が戻り値を、古いイベントの移動を依頼する EventArchiver として登録する
    @Bean
    public EventArchiver eventArchiver(TieredEventStorageEngine eventStorageEngine) {
        return new EventArchiver(eventStorageEngine);
    }
}