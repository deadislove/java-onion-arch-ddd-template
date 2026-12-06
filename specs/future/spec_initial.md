# java-onion-arch-ddd-template — Initial Spec

對應範本：`specs/future/onion-ddd-architecture/initial_spec.md`（NestJS 版），本文件把同一套 Onion Architecture + DDD 規劃對應到 Java 技術棧（Spring Boot + Maven/Gradle）。

專案名稱：`java-onion-arch-ddd-template`

## 1. 概述

以 Onion Architecture 的同心圓分層為骨架，導入 Domain-Driven Design 概念，**明確區分「Domain Service（純業務規則）」與「Application Service（流程編排 + DTO 轉換）」兩層服務**，這是與 Clean Architecture 版本（只有 use-case 一層）最大的差異。目標是讓核心業務規則（例如「使用者名稱不可重複」）集中在 Domain 層，不被應用層的流程邏輯稀釋。

適用情境：業務規則本身有一定複雜度、需要明確的 Domain Service / Aggregate 概念、團隊對 DDD 術語有共識的專案。Java 生態中這類分層與 Spring Boot 的慣例（`@Service` 扁平化）略有張力，需要團隊明確約定「兩種 Service 各放什麼」才能避免分層形同虛設。

## 2. 分層與套件（package）結構

```
com.davidskyspace.onionddd/
├── OnionDddApplication.java            # Spring Boot 啟動類（main），對應 main.ts
├── application/
│   └── service/
│       └── UserApplicationService.java  # Application Service：協調 domain service + repository，轉 DTO
├── domain/
│   ├── repository/
│   │   └── UserRepository.java          # 介面，對應 user.repo.interface.ts（Java 用型別注入，免 DI token）
│   ├── model/
│   │   ├── entity/User.java             # 純業務 Entity（POJO，無 JPA 註解）
│   │   ├── vo/UserValueObject.java      # Value Object，對應 user.dto.ts
│   │   ├── request/UserRequestModel.java
│   │   └── response/UserResponseModel.java
│   └── service/
│       └── UserDomainService.java       # Domain Service：封裝不變規則（registerUser）
├── infrastructure/
│   ├── repository/
│   │   ├── UserJpaEntity.java            # @Entity，與 domain.model.entity.User 分離
│   │   ├── UserJpaRepository.java        # extends JpaRepository
│   │   └── UserRepositoryImpl.java       # 實作 domain.repository.UserRepository
│   └── config/
│       └── datasource/
│           ├── DataSourceFactory.java
│           ├── H2DataSourceConfig.java      # 對應 sqlite.database.ts
│           ├── PostgresDataSourceConfig.java
│           └── MysqlDataSourceConfig.java
├── interfaces/
│   └── user/
│       ├── UserController.java
│       └── UserModuleConfig.java         # @Configuration，組裝該領域 Bean（對應 user.module.ts）
├── config/                                # AppConfig / ConfigProperties（對應 ConfigModule/ConfigService）
├── shared/                                # 共用工具（Result、統一例外等）
```

> 與 NestJS 原模板相同，這裡**刻意保留命名規範的對齊練習**：原模板資料夾大小寫不一致（`Interfaces`、`Models`、`Repositories` 首字大寫、`reqeust` 拼字錯誤），Java 版本直接採用標準 Java package 全小寫慣例（`domain.repository`、`domain.model.request`）一次性修正，不複製原模板的命名瑕疵。

## 3. 核心設計模式

### 3.1 Domain Service vs Application Service 分工

```java
// domain/service/UserDomainService.java —— 只放「不變規則」
@Component
public class UserDomainService {

    private final UserRepository userRepository;

    public UserDomainService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User registerUser(User user) {
        Optional<User> existingUser = userRepository.findUser(user);
        if (existingUser.isPresent()) {
            throw new IllegalStateException("User name already taken.");
        }
        User newUser = new User();
        newUser.setUsername(user.getUsername());
        newUser.setEmail(user.getEmail());
        newUser.setPassword(user.getPassword());
        return userRepository.save(newUser);
    }
}
```

```java
// application/service/UserApplicationService.java —— 負責流程編排與 DTO 轉換
@Service
public class UserApplicationService {

    private final UserRepository userRepository;
    private final UserDomainService userDomainService;

    public UserApplicationService(UserRepository userRepository, UserDomainService userDomainService) {
        this.userRepository = userRepository;
        this.userDomainService = userDomainService;
    }

    public UserResponseModel createUser(UserRequestModel request) {
        User newUser = UserMapper.toDomain(request);
        User saved = userDomainService.registerUser(newUser);   // 業務規則委派給 Domain Service
        return UserMapper.toResponse(saved);
    }

    public Optional<UserResponseModel> getUserById(Long id) {
        return userRepository.findById(id).map(UserMapper::toResponse);
    }

    public List<UserResponseModel> getAllUsers() {
        return userRepository.findAll().stream().map(UserMapper::toResponse).toList();
    }
}
```

判斷準則：**「這條規則換一個 delivery 機制（REST 換成 CLI 或排程）還成立嗎？」** 成立 → 放 `UserDomainService`；只是當前這個 use case 的流程 → 放 `UserApplicationService`。這條判斷準則在 Java/Spring 團隊內需要寫進 code review checklist，否則工程師很容易因為「都是 `@Service`」而把規則全部塞進 Application Service，讓 Domain Service 形同虛設。

### 3.2 Repository 介面 + Spring 型別注入（取代 DI Token）

```java
// domain/repository/UserRepository.java
public interface UserRepository {
    Optional<User> findById(Long id);
    Optional<User> findUser(User user);
    List<User> findAll();
    User save(User user);
}
```

```java
// infrastructure/repository/UserRepositoryImpl.java
@Repository
public class UserRepositoryImpl implements UserRepository {

    private final UserJpaRepository jpaRepository;
    private final UserEntityMapper mapper;

    public UserRepositoryImpl(UserJpaRepository jpaRepository, UserEntityMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public User save(User user) {
        UserJpaEntity saved = jpaRepository.save(mapper.toJpaEntity(user));
        return mapper.toDomain(saved);
    }
    // findById / findUser / findAll ...
}
```

NestJS 版本需要手動建立 `user_interface`（Symbol/字串）當 DI token，並在 Module 裡 `{ provide: user_interface, useClass: UserRepo }` 綁定；Java/Spring 因為用型別（介面）做依賴解析，`UserApplicationService`、`UserDomainService` 的建構子直接宣告 `UserRepository` 參數即可，Spring 自動找到唯一實作 `UserRepositoryImpl` 注入，**省去 NestJS 版本的 DI token 手動綁定步驟**，是 Java 版本相對簡化之處。

### 3.3 Value Object vs Entity vs Request/Response Model 四件分離

- **Entity**（`domain/model/entity/User.java`）：業務實體，純 POJO，**不含任何 JPA 註解**（與 NestJS 原模板不同，原模板此處 domain entity 與 infra 耦合度較高；Java 版本直接依照 Onion Architecture 原則修正，另建 `infrastructure/repository/UserJpaEntity.java` 承載 `@Entity`/`@Column`）
- **Value Object**（`domain/model/vo/UserValueObject.java`）：值物件，建構時白名單過濾欄位（對應 `excludeExtraneousValues`，Java 可用 builder pattern 或手寫 constructor 做欄位白名單）
- **Request Model**（`domain/model/request/UserRequestModel.java`）：Controller 輸入
- **Response Model**（`domain/model/response/UserResponseModel.java`）：Controller 輸出

四者用 `UserMapper`（手寫 static method 或 MapStruct `@Mapper`）互轉，避免 Controller 直接把 JPA entity 吐給前端。

### 3.4 Database Factory

`infrastructure/config/datasource/DataSourceFactory.java` 用 Spring Profile（`h2` / `postgres` / `mysql`）切換連線設定，概念與其他 Java 模板（`java-clean-arch-template`、`java-hex-arch-template`）一致。

## 4. Demo 資料表（對應原模板內建範例）

```sql
CREATE TABLE "user" (
  "id" INTEGER PRIMARY KEY AUTOINCREMENT,
  "username" TEXT NOT NULL,
  "password" TEXT NOT NULL,
  "email" TEXT NOT NULL
);
```

對應 `infrastructure/repository/UserJpaEntity.java`：

```java
@Entity
@Table(name = "user")
public class UserJpaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private String email;
}
```

## 5. 技術棧

| 分類 | NestJS 版本 | Java 版本 |
|---|---|---|
| Web 框架 | NestJS ^11 | Spring Boot 3.x（`spring-boot-starter-web`）|
| ORM | TypeORM ^0.3 + `@nestjs/typeorm` | Spring Data JPA + Hibernate |
| DB Driver | sqlite3 / pg / mysql2 | H2（開發）/ PostgreSQL JDBC / MySQL Connector/J |
| DTO 轉換 | `class-transformer` | MapStruct（`@Mapper`）或手寫 mapper |
| 設定管理 | `dotenv` | Spring Boot `application.yml` + `@ConfigurationProperties` |
| 建置工具 | npm/pnpm | Maven 或 Gradle |

## 6. 測試策略

- **Domain Service 單元測試**：JUnit 5 + Mockito mock `UserRepository` 介面，測「不變規則」（如重複使用者名稱檢查），不啟動 Spring Context
- **Application Service 單元測試**：重點在「流程是否正確呼叫 `UserDomainService` + DTO 轉換是否正確」，`UserDomainService` 可用 Mockito mock
- **E2E**：`@SpringBootTest(webEnvironment = RANDOM_PORT)` 做基本 smoke test，對應 `test/app.e2e-spec.ts`

## 7. 與其他模板的關鍵差異

- 五個模板中**唯一明確拆出「Domain Service」與「Application Service」兩層服務**的模板（Clean 版本只有 use-case，Hexagonal/Modular Monolith 只有單一 Service）
- Java 版本已修正原模板「Domain Entity 與 ORM 耦合度較高」的問題，`domain/model/entity/User.java` 與 `infrastructure/repository/UserJpaEntity.java` 一開始就分離，比原 NestJS 模板更貼近 Onion Architecture 原則
- 目前只有 `user` 一個領域範例，缺少跨領域協作的參考（不像 `java-hex-arch-template` 有 Product 依賴 User 的範例），建立第二個領域時需自行定義 Domain Service 之間如何協作（例如透過 Domain Event 或直接呼叫對方 Domain Service）

## 8. 落地到 java-onion-arch-ddd-template 專案時的待辦

- [ ] 制定「Domain Service vs Application Service」判斷準則的 code review checklist，避免規則全部堆進 Application Service
- [ ] 建立第二個領域（如 `product`），驗證 Domain Service 之間如何協作（跨 Aggregate 規則，例如下單時檢查用戶額度）
- [ ] 補統一 Response 包裝（`shared/response/ApiResponse.java`）與全域 Exception Handler（`@RestControllerAdvice`），原模板未內建
- [ ] 導入 MapStruct 取代手寫 `UserMapper`，降低四種 Model（Entity/VO/Request/Response）互轉的維護成本
- [ ] 補 `springdoc-openapi`（Swagger UI）文件與 JUnit 單元測試範例，作為後續貢獻者的參考模板
