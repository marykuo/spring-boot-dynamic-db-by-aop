# spring-boot-dynamic-db-by-aop-demo

a solution for multi-tenant operation

---

結合 **AOP (Aspect-Oriented Programming)** 是實現動態資料源切換的「終極方案」。透過自定義註解，我們可以將切換邏輯從業務程式碼（Service）中徹底分離，達到「非侵入式」的設計。

以下是完整的實作步驟：

---

### 1. 定義自定義註解

首先，建立一個註解，讓我們可以標記在方法或類別上，指定要使用的資料源名稱。

```java
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface DataSource {
    String value();
}

```

---

### 2. 實作 AOP 切面 (Aspect)

這是核心邏輯所在。切面會監控所有標記了 `@DataSource` 的方法，在方法執行**前**設定 `DbContextHolder`，並在方法結束**後**清除。

若未標記 `@DataSource`，則使用 `DataSourceConfig` 宣告的 `defaultTargetDataSource`。 

```java
@Aspect
@Component
@Order(-1) // 確保在事務控制 (@Transactional) 之前執行
public class DataSourceAspect {

    @Around("@annotation(ds) || @within(ds)")
    public Object around(ProceedingJoinPoint point, DataSource ds) throws Throwable {
        String originalDb = DbContextHolder.get();
        try {
            // 1. 取得註解上的資料源名稱並設定
            DbContextHolder.set(ds.value());
            return point.proceed();
        } finally {
            // 2. 執行完畢後還原或清除，避免 ThreadLocal 污染
            DbContextHolder.clear();
        }
    }
}

```

---

### 3. 系統配置架構

為了讓這套機制運作，整體的物件關係如下圖所示：

1. **Client**: 呼叫 Service 方法。
2. **AOP Proxy**: 攔截請求，讀取 `@DataSource` 並寫入 `ThreadLocal`。
3. **AbstractRoutingDataSource**: 當 `JdbcTemplate` 需要連線時，呼叫 `determineCurrentLookupKey()` 從 `ThreadLocal` 讀取 Key。
4. **Target DataSource**: 根據 Key 轉發 SQL 給真正的資料庫。

---

### 4. 實際使用範例

現在，你的業務程式碼會變得異常乾淨，完全不需要處理資料源切換的邏輯：

```java
@Service
public class InventoryService {

    private final JdbcTemplate jdbcTemplate;

    public InventoryService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @DataSource("PROD") // 自動切換到生產庫
    public void updateStock() {
        jdbcTemplate.update("UPDATE inventory SET count = count - 1 WHERE id = 1");
    }

    @DataSource("TEST") // 自動切換到測試庫
    public List<Map<String, Object>> getTestReport() {
        return jdbcTemplate.queryForList("SELECT * FROM report_test");
    }
}

```

---

### 5. 進階考量：與 `@Transactional` 的衝突

在使用 `AbstractRoutingDataSource` 時，有一個常見的陷阱：**Spring 的事務管理器會在事務開始時就「綁定」資料源連線**。

如果你的 `@Transactional` 執行優先級高於 AOP 切面，資料源會切換失敗。解決方案有兩種：

* **調整優先級**：如上方代碼所示，在 Aspect 使用 `@Order(-1)`，使其比事務（預設為最低優先級）更早執行。
* **傳播行為**：如果同一個請求中需要切換不同資料源，子方法的事務傳播行為應設為 `Propagation.REQUIRES_NEW`。

---

### 總結

透過這套組合拳，你獲得了以下優勢：

* **極簡化**：只需要一個註解就能切換資料庫。
* **類型安全**：不再需要在 Service 層處理字串邏輯。
* **高維護性**：若未來增加第三個資料源，只需在 `DataSourceConfig` 註冊，業務程式碼不需改動。

您是否想嘗試將這套邏輯應用到 **MyBatis** 或是 **Spring Data JPA** 上？這兩者的配置方式會略有不同（特別是 EntityManager 的處理）。
