# PRJ-2: Dormitory Management System (Yurt Yönetim Sistemi)

A full-stack **Dormitory Management System (PRJ-2)** developed for the *Software Architecture and Design* (*Yazılım Mimarisi ve Tasarımı*) course at Kırklareli University, Faculty of Engineering, Department of Software Engineering.

---

## English Documentation

### 1. Project Name, Purpose, and Scope

- **Project Name:** PRJ-2: Dormitory Management System (`yurt-yonetim-sistemi`)
- **Purpose:** To develop a web application with role-based authorization and persistent relational database support where dormitory students can manage their profile, room, and leave operations, while dormitory staff can manage student, room, placement, and leave requests.
- **Scope:**
  - **Student Operations:** Sign in using username, email, or student number and password; view and update profile and contact information (email, phone, address); view assigned building, room number, room capacity, placement dates, and permitted basic information of roommates in the same room; create leave requests by specifying start date, end date, and leave reason; view leave request statuses (`PENDING` / Beklemede, `APPROVED` / Onaylandı, `REJECTED` / Reddedildi) and staff remarks; list past leave requests; change and reset passwords.
  - **Staff Operations:** Sign in as staff; create new student records and send temporary login credentials via email; list students, search (by first name, last name, student number, or room number), and view student details and leave history; create, update, search, delete rooms, and monitor bed occupancy status; assign students to rooms, change/transfer rooms, and deactivate placements; prevent placement when room capacity is full, when an overlapping active placement exists, or when the date range is invalid; review all, pending, or calendar/date-filtered leave requests, approve or reject them with an optional remark; list students on approved leave within a specific date range.

### 2. User Roles and Role-Based Permissions

| Role | Access and Authorization Scope |
| --- | --- |
| **Student (`STUDENT`)** | Can access only their own profile records, active room information, permitted basic information of other students in their own room, and their own leave requests. Cannot view information of other rooms or staff management screens. |
| **Staff (`STAFF`)** | Has full management authority over student records, rooms, room placement/transfer operations, and leave request evaluations; can query students on leave by date range. |

### 3. Application Architecture and Technologies

- **Backend:** Java, Spring Boot, Spring Web, Spring Security (JWT-based authentication and `@PreAuthorize` role-based authorization), Spring Data JPA / Hibernate, Jakarta Bean Validation, JavaMailSender, and OpenAPI / Swagger (`springdoc-openapi`).
- **Frontend:** Next.js, React, and TypeScript.
- **Database:** Persistent data storage with a relational database (MariaDB / MySQL compatible). Database creation (`createDatabaseIfNotExist=true`) and table schema generation (`spring.jpa.hibernate.ddl-auto=update`) are performed automatically by Spring Boot when the application starts.
- **Documentation & Diagrams:** PlantUML (`docs/*.puml`, `docs/*.svg`, `docs/*.png`) and DBeaver (database ER diagram).

#### Backend Package Structure (`backend`)
- `controller` and `controller.doc`: REST API endpoints and separated Swagger/OpenAPI documentation interfaces (`*ControllerDoc`).
- `service`: Business rules, transaction management, and ownership/role checks.
- `repository`: Spring Data JPA data access interfaces and custom JPQL queries.
- `model`: Persistent database entities (`BaseEntity`, `BaseUser`, `Student`, `Staff`, `DormRoom`, `RoomPlacement`, `LeaveRequest`, `PasswordResetToken`) and enum classes (`Role`, `LeaveStatus`).
- `pattern`: Classes of the Singleton, Factory, Observer, State, and Strategy design patterns.
- `security`: JWT generation/validation (`JwtService`), security filters (`JwtAuthenticationFilter`, `AuthRateLimitFilter`, `DormPrefixStripFilter`), and security configuration.
- `exception`: Business rule exceptions and centralized error handling (`GlobalExceptionHandler`).

### 4. Abstract Classes

To centralize shared properties and behaviors across the project, 2 abstract classes (`abstract class`) are defined and extended by concrete subclasses:

1. **`BaseEntity`** (`com.yurt_yonetim_api.model.BaseEntity`)
   - **Purpose and Shared Behavior:** Jointly manages the primary key (`id`) and audit timestamps (`createdAt`, `updatedAt`) for all persistent entities together with JPA lifecycle methods (`@PrePersist`, `@PreUpdate`).
   - **Extending Classes:** Extended by `DormRoom`, `LeaveRequest`, `PasswordResetToken`, `RoomPlacement`, and the abstract `BaseUser` class.
2. **`BaseUser`** (`com.yurt_yonetim_api.model.BaseUser`)
   - **Purpose and Shared Behavior:** Extends the `BaseEntity` class; defines common authentication, contact, and role fields (`username`, `email`, `passwordHash`, `phone`, `role`) and common display behaviors for all user types in the system.
   - **Extending Concrete Subclasses:** Extended by the concrete classes `Student` (`studentNumber`, `firstName`, `lastName`, `address`) and `Staff` (`staffNumber`, `firstName`, `lastName`, `title`) using the `JOINED` inheritance strategy.

### 5. Design Patterns

A total of 6 design patterns, including mandatory patterns and additional patterns, are applied in the application to solve real design problems:

1. **Singleton — `DormitoryPolicyManager`** (`com.yurt_yonetim_api.pattern.singleton`)
   - **Purpose:** Ensures that dormitory leave policy rules (whether past start dates are allowed, maximum leave days, and leave duration calculation rule) are managed consistently across the application through a single instance.
   - **Related Classes and Relationships:** `DormitoryPolicyManager` exposes its singleton instance via the `getInstance()` method and is used by `LeaveRequestService` during leave date validation.
   - **Design Problem Solved:** Prevents policy constants and date validation logic from being duplicated across different services and prevents inconsistent rule enforcement.

2. **Factory — `UserFactory`, `StudentUserFactory`, `StaffUserFactory`, `UserFactoryProvider`** (`com.yurt_yonetim_api.pattern.factory`)
   - **Purpose:** Encapsulates the creation process of the appropriate concrete user object (`Student` or `Staff`) according to the user role.
   - **Related Classes and Relationships:** `StudentUserFactory` and `StaffUserFactory` implement the `UserFactory` interface; `UserFactoryProvider` provides the appropriate factory based on the selected `Role` value to the `AuthService` and `StudentService` classes.
   - **Design Problem Solved:** Separates the service layer from direct instantiation of concrete user subclasses (`new Student()` / `new Staff()`) and role-based field preparation details.

3. **Observer — `LeaveStatusObserver`, `LeaveAuditLogObserver`, `LeaveNotificationObserver`, `LeaveRequestEventPublisher`** (`com.yurt_yonetim_api.pattern.observer`)
   - **Purpose:** Ensures that relevant observer components are notified in an event-driven manner when a leave request is approved or rejected.
   - **Related Classes and Relationships:** `LeaveAuditLogObserver` and `LeaveNotificationObserver` implement the `LeaveStatusObserver` interface and are connected to the `LeaveRequestEventPublisher` component; `LeaveRequestService` invokes `notifyDecision(...)` after a decision is made.
   - **Design Problem Solved:** Allows new notification channels to be added easily without embedding audit log and email notification operations inside `LeaveRequestService`.

4. **State — `LeaveRequestState`, `PendingLeaveState`, `ApprovedLeaveState`, `RejectedLeaveState`, `LeaveStateResolver`** (`com.yurt_yonetim_api.pattern.state`)
   - **Purpose:** Encapsulates approval and rejection behaviors according to the current state of a leave request (`PENDING`, `APPROVED`, `REJECTED`) and prevents invalid state transitions.
   - **Related Classes and Relationships:** `PendingLeaveState`, `ApprovedLeaveState`, and `RejectedLeaveState` classes implement the `LeaveRequestState` interface; `LeaveStateResolver` resolves the state object corresponding to the current `LeaveStatus` value for `LeaveRequestService`.
   - **Design Problem Solved:** Instead of mimicking state transitions with scattered `if-else` or `switch-case` blocks, allows each state to manage its own transition rule and prevents approved/rejected requests from being modified again.

5. **Strategy — `RoomPlacementStrategy`, `StandardRoomPlacementStrategy`** (`com.yurt_yonetim_api.pattern.strategy`)
   - **Purpose:** Groups validation rules applied before room placement and room transfer (date order, maximum placement duration, overlapping active placement of the student, and room capacity check) under an interchangeable strategy.
   - **Related Classes and Relationships:** `StandardRoomPlacementStrategy` implements the `RoomPlacementStrategy` interface and is used by `RoomPlacementService` in placement/transfer operations.
   - **Design Problem Solved:** Separates the placement rule set from the persistence and transfer flow so that rules can be updated and tested independently.

6. **Repository and Separated API Contract Layer — `*Repository`, `*ControllerDoc`** (`repository`, `controller.doc`)
   - **Purpose:** Abstracts database queries behind Spring Data JPA interfaces and separates OpenAPI/Swagger documentation definitions from controller routing code.
   - **Related Classes and Relationships:** While `StudentRepository`, `DormRoomRepository`, `RoomPlacementRepository`, and `LeaveRequestRepository` abstract the service layer from SQL/JPQL details, `*ControllerDoc` interfaces are implemented by `*Controller` classes.

### 6. UML Diagrams

UML diagrams consistent with the actual class and database structure of the developed application are located in the `docs/` directory:

- **Use-Case Diagram:** `docs/use-case.puml` (`docs/use-case.svg`, `docs/use-case.png`) — Shows the `Student` (`Öğrenci`) and `Staff` (`Yurt Personeli`) roles and the operations they can perform.
- **ER Diagram:** `docs/er-diagram.puml` (`docs/er-diagram.svg`, `docs/er-diagram.png`) and DBeaver ER output — Shows the `users`, `students`, `staff`, `dorm_rooms`, `room_placements`, `leave_requests`, and `password_reset_tokens` tables, fields, primary keys, foreign keys, and relationships.
- **Class Diagram:** `docs/class-diagram.puml` (`docs/class-diagram.svg`, `docs/class-diagram.png`) — Shows the `BaseEntity` and `BaseUser` abstract classes, concrete subclasses, core domain relationships (`Student 1 — 0..* RoomPlacement`, `DormRoom 1 — 0..* RoomPlacement`, `Student 1 — 0..* LeaveRequest`), and design pattern classes.
- **Sequence Diagram:** `docs/sequence-leave.puml` (`docs/sequence-leave.svg`, `docs/sequence-leave.png`) — Shows object interactions in the workflow where a student creates a leave request and staff approves the leave request (`DormitoryPolicyManager`, `LeaveStateResolver`, `LeaveRequestState`, `LeaveRequestEventPublisher`).

### 7. Configuration and Running

#### Configuration (`application.properties`)
Create your own `backend/src/main/resources/application.properties` file by referencing `backend/src/main/resources/application.properties-example` and enter your database, JWT secret key, and SMTP details. You do not need to create database tables manually; thanks to `createDatabaseIfNotExist=true` inside `spring.datasource.url` and `spring.jpa.hibernate.ddl-auto=update`, the database and all tables are created automatically when Spring Boot starts.

#### Running the Backend (`backend`)
```bash
cd backend
./mvnw spring-boot:run
```
After the application starts, Swagger UI can be accessed at `/swagger-ui.html` and the OpenAPI schema at `/v3/api-docs`.

#### Running the Frontend (`frontend`)
```bash
cd frontend
npm install
npm run dev
```

---

## Türkçe Dokümantasyon

### 1. Projenin Adı, Amacı ve Kapsamı

- **Proje Adı:** PRJ-2: Yurt Yönetim Sistemi (`yurt-yonetim-sistemi`)
- **Amaç:** Yurt öğrencilerinin profil, oda ve izin işlemlerini; yurt personelinin ise öğrenci, oda, yerleştirme ve izin taleplerini rol bazlı yetkilendirme ve kalıcı ilişkisel veritabanı desteğiyle yönetebildiği bir web uygulaması geliştirmektir.
- **Kapsam:**
  - **Öğrenci İşlemleri:** Kullanıcı adı, e-posta veya öğrenci numarası ve şifre ile giriş yapma; profil ve iletişim bilgilerini (e-posta, telefon, adres) görüntüleme ve güncelleme; kalınan bina, oda numarası, oda kapasitesi, yerleştirme tarihleri ve aynı odadaki oda arkadaşlarının izin verilen temel bilgilerini görüntüleme; başlangıç tarihi, bitiş tarihi ve izin nedeni belirterek izin talebi oluşturma; izin taleplerinin durumlarını (`PENDING` / Beklemede, `APPROVED` / Onaylandı, `REJECTED` / Reddedildi) ve personel açıklamalarını görüntüleme; geçmiş izin taleplerini listeleme; şifre değiştirme ve şifre sıfırlama.
  - **Yurt Personeli İşlemleri:** Personel girişi yapma; yeni öğrenci kaydı oluşturma ve geçici giriş bilgilerinin e-posta ile gönderilmesi; öğrencileri listeleme, arama (ad, soyad, öğrenci numarası veya oda numarasına göre) ve öğrenci detayı ile izin geçmişini görüntüleme; yeni oda oluşturma, güncelleme, arama, silme ve yatak doluluk durumunu izleme; öğrencileri odalara yerleştirme, oda değişikliği yapma ve yerleştirmeyi pasifleştirme; oda kapasitesi doluyken veya çakışan aktif yerleşim varken ya da geçersiz tarih aralığında yerleştirmeyi engelleme; tüm, bekleyen veya takvim/tarih filtreli izin taleplerini inceleme, isteğe bağlı açıklama girerek onaylama veya reddetme; belirli bir tarih aralığında onaylı izinli öğrencileri listeleme.

### 2. Kullanıcı Rolleri ve Rol Tabanlı Yetkiler

| Rol | Erişim ve Yetki Kapsamı |
| --- | --- |
| **Öğrenci (`STUDENT`)** | Yalnızca kendi profil kayıtlarına, aktif oda bilgisine, kendi odasındaki diğer öğrencilerin izin verilen temel bilgilerine ve kendi izin taleplerine erişebilir. Diğer odaların bilgilerini veya personel yönetim ekranlarını görüntüleyemez. |
| **Yurt Personeli (`STAFF`)** | Öğrenci kayıtları, odalar, oda yerleştirme/transfer işlemleri ve izin talebi değerlendirmeleri üzerinde tam yönetim yetkisine sahiptir; tarih aralığına göre izinli öğrencileri sorgulayabilir. |

### 3. Uygulama Mimarisi ve Kullanılan Teknolojiler

- **Arka Yüz (Backend):** Java, Spring Boot, Spring Web, Spring Security (JWT tabanlı kimlik doğrulama ve `@PreAuthorize` rol bazlı yetkilendirme), Spring Data JPA / Hibernate, Jakarta Bean Validation, JavaMailSender ve OpenAPI / Swagger (`springdoc-openapi`).
- **Ön Yüz (Frontend):** Next.js, React ve TypeScript.
- **Veritabanı:** İlişkisel veritabanı (MariaDB / MySQL uyumlu) ile kalıcı veri saklama. Veritabanı oluşturma (`createDatabaseIfNotExist=true`) ve tablo şeması üretimi (`spring.jpa.hibernate.ddl-auto=update`) uygulama başlatıldığında Spring Boot tarafından otomatik gerçekleştirilir.
- **Dokümantasyon ve Diyagramlar:** PlantUML (`docs/*.puml`, `docs/*.svg`, `docs/*.png`) ve DBeaver (veritabanı ER diyagramı).

#### Arka Yüz Paket Yapısı (`backend`)
- `controller` ve `controller.doc`: REST API uç noktaları ve ayrıştırılmış Swagger/OpenAPI dokümantasyon arayüzleri (`*ControllerDoc`).
- `service`: İş kuralları, işlem (transaction) yönetimi ve sahiplik/rol kontrolleri.
- `repository`: Spring Data JPA veri erişim arayüzleri ve özel JPQL sorguları.
- `model`: Kalıcı veritabanı varlıkları (`BaseEntity`, `BaseUser`, `Student`, `Staff`, `DormRoom`, `RoomPlacement`, `LeaveRequest`, `PasswordResetToken`) ve enum sınıfları (`Role`, `LeaveStatus`).
- `pattern`: Singleton, Factory, Observer, State ve Strategy tasarım desenlerinin sınıfları.
- `security`: JWT üretimi/doğrulaması (`JwtService`), güvenlik filtreleri (`JwtAuthenticationFilter`, `AuthRateLimitFilter`, `DormPrefixStripFilter`) ve güvenlik yapılandırması.
- `exception`: İş kuralı istisnaları ve merkezi hata yönetimi (`GlobalExceptionHandler`).

### 4. Abstract Class Kullanımı

Projede ortak özellikleri ve davranışları merkezileştirmek amacıyla 2 soyut sınıf (`abstract class`) tanımlanmış ve somut alt sınıflarla genişletilmiştir:

1. **`BaseEntity`** (`com.yurt_yonetim_api.model.BaseEntity`)
   - **Kullanım Amacı ve Ortak Davranış:** Tüm kalıcı varlıklar için birincil anahtar (`id`) ve denetim zaman damgalarını (`createdAt`, `updatedAt`) JPA yaşam döngüsü metotlarıyla (`@PrePersist`, `@PreUpdate`) birlikte ortak biçimde yönetir.
   - **Genişleten Sınıflar:** `DormRoom`, `LeaveRequest`, `PasswordResetToken`, `RoomPlacement` ve soyut `BaseUser` sınıfı tarafından genişletilir.
2. **`BaseUser`** (`com.yurt_yonetim_api.model.BaseUser`)
   - **Kullanım Amacı ve Ortak Davranış:** `BaseEntity` sınıfını genişletir; sistemdeki tüm kullanıcı türleri için ortak kimlik doğrulama, iletişim ve rol alanlarını (`username`, `email`, `passwordHash`, `phone`, `role`) ve ortak görüntüleme davranışlarını tanımlar.
   - **Genişleten Somut Alt Sınıflar:** `JOINED` kalıtım stratejisiyle `Student` (`studentNumber`, `firstName`, `lastName`, `address`) ve `Staff` (`staffNumber`, `firstName`, `lastName`, `title`) somut sınıfları tarafından genişletilir.

### 5. Tasarım Desenleri

Uygulamada zorunlu desenler ve ek desenler dahil olmak üzere toplam 6 tasarım deseni gerçek tasarım problemlerini çözmek amacıyla uygulanmıştır:

1. **Singleton — `DormitoryPolicyManager`** (`com.yurt_yonetim_api.pattern.singleton`)
   - **Amacı:** Yurt izin politikası kurallarının (geçmiş başlangıç tarihine izin verilip verilmeyeceği, maksimum izin gün sayısı ve izin süresi hesaplama kuralı) uygulama boyunca tek bir örnek üzerinden tutarlı biçimde yönetilmesini sağlar.
   - **İlgili Sınıflar ve İlişkiler:** `DormitoryPolicyManager`, `getInstance()` metoduyla tekil örneğini sunar ve `LeaveRequestService` tarafından izin tarihi doğrulaması sırasında kullanılır.
   - **Çözdüğü Tasarım Sorunu:** Politika sabitlerinin ve tarih doğrulama mantığının farklı servislerde tekrarlanmasını ve tutarsız kural uygulanmasını önler.

2. **Factory — `UserFactory`, `StudentUserFactory`, `StaffUserFactory`, `UserFactoryProvider`** (`com.yurt_yonetim_api.pattern.factory`)
   - **Amacı:** Kullanıcı rolüne göre uygun somut kullanıcı nesnesinin (`Student` veya `Staff`) oluşturulma sürecini kapsüller.
   - **İlgili Sınıflar ve İlişkiler:** `StudentUserFactory` ve `StaffUserFactory`, `UserFactory` arayüzünü uygular; `UserFactoryProvider` seçilen `Role` değerine göre uygun fabrikayı `AuthService` ve `StudentService` sınıflarına sağlar.
   - **Çözdüğü Tasarım Sorunu:** Servis katmanını somut kullanıcı alt sınıflarının doğrudan örneklenmesinden (`new Student()` / `new Staff()`) ve rol bazlı alan hazırlama ayrıntılarından ayırır.

3. **Observer — `LeaveStatusObserver`, `LeaveAuditLogObserver`, `LeaveNotificationObserver`, `LeaveRequestEventPublisher`** (`com.yurt_yonetim_api.pattern.observer`)
   - **Amacı:** Bir izin talebi onaylandığında veya reddedildiğinde ilgili gözlemci bileşenlerin olay bazlı olarak bilgilendirilmesini sağlar.
   - **İlgili Sınıflar ve İlişkiler:** `LeaveAuditLogObserver` ve `LeaveNotificationObserver`, `LeaveStatusObserver` arayüzünü uygular ve `LeaveRequestEventPublisher` bileşenine bağlıdır; `LeaveRequestService` karar sonrasında `notifyDecision(...)` çağrısı yapar.
   - **Çözdüğü Tasarım Sorunu:** Denetim günlüğü ve e-posta bildirim işlemlerini `LeaveRequestService` içine gömmeden yeni bildirim kanallarının kolayca eklenebilmesini sağlar.

4. **State — `LeaveRequestState`, `PendingLeaveState`, `ApprovedLeaveState`, `RejectedLeaveState`, `LeaveStateResolver`** (`com.yurt_yonetim_api.pattern.state`)
   - **Amacı:** İzin talebinin mevcut durumuna (`PENDING`, `APPROVED`, `REJECTED`) göre onaylama ve reddetme davranışlarını kapsüller ve geçersiz durum geçişlerini engeller.
   - **İlgili Sınıflar ve İlişkiler:** `PendingLeaveState`, `ApprovedLeaveState` ve `RejectedLeaveState` sınıfları `LeaveRequestState` arayüzünü uygular; `LeaveStateResolver` mevcut `LeaveStatus` değerine karşılık gelen durum nesnesini `LeaveRequestService` için çözer.
   - **Çözdüğü Tasarım Sorunu:** Durum geçişlerini dağınık `if-else` veya `switch-case` bloklarıyla taklit etmek yerine her durumun kendi geçiş kuralını yönetmesini ve onaylanmış/reddedilmiş taleplerin tekrar değiştirilmesini engellemesini sağlar.

5. **Strategy — `RoomPlacementStrategy`, `StandardRoomPlacementStrategy`** (`com.yurt_yonetim_api.pattern.strategy`)
   - **Amacı:** Oda yerleştirme ve oda değişikliği öncesinde uygulanan doğrulama kurallarını (tarih sırası, azami yerleştirme süresi, öğrencinin çakışan aktif yerleşimi ve oda kapasitesi kontrolü) değiştirilebilir bir strateji altında toplar.
   - **İlgili Sınıflar ve İlişkiler:** `StandardRoomPlacementStrategy`, `RoomPlacementStrategy` arayüzünü uygular ve `RoomPlacementService` tarafından yerleştirme/transfer işlemlerinde kullanılır.
   - **Çözdüğü Tasarım Sorunu:** Yerleştirme kural setini kalıcılık ve transfer akışından ayırarak kuralların bağımsız biçimde güncellenmesini ve test edilmesini sağlar.

6. **Repository ve Ayrıştırılmış API Sözleşme Katmanı — `*Repository`, `*ControllerDoc`** (`repository`, `controller.doc`)
   - **Amacı:** Veritabanı sorgularını Spring Data JPA arayüzleri arkasında soyutlar ve OpenAPI/Swagger dokümantasyon tanımlarını kontrolcü yönlendirme kodundan ayırır.
   - **İlgili Sınıflar ve İlişkiler:** `StudentRepository`, `DormRoomRepository`, `RoomPlacementRepository` ve `LeaveRequestRepository` servis katmanını SQL/JPQL ayrıntılarından soyutlarken; `*ControllerDoc` arayüzleri `*Controller` sınıfları tarafından uygulanır.

### 6. UML Diyagramları

Geliştirilen uygulamanın gerçek sınıf ve veritabanı yapısıyla tutarlı UML diyagramları `docs/` dizininde yer almaktadır:

- **Use-Case Diagram:** `docs/use-case.puml` (`docs/use-case.svg`, `docs/use-case.png`) — `Öğrenci` ve `Yurt Personeli` rollerini ve gerçekleştirebildikleri işlemleri gösterir.
- **ER Diagram:** `docs/er-diagram.puml` (`docs/er-diagram.svg`, `docs/er-diagram.png`) ve DBeaver ER çıktısı — `users`, `students`, `staff`, `dorm_rooms`, `room_placements`, `leave_requests` ve `password_reset_tokens` tablolarını, alanları, birincil anahtarları, yabancı anahtarları ve ilişkileri gösterir.
- **Class Diagram:** `docs/class-diagram.puml` (`docs/class-diagram.svg`, `docs/class-diagram.png`) — `BaseEntity` ve `BaseUser` soyut sınıflarını, somut alt sınıfları, temel alan ilişkilerini (`Student 1 — 0..* RoomPlacement`, `DormRoom 1 — 0..* RoomPlacement`, `Student 1 — 0..* LeaveRequest`) ve tasarım deseni sınıflarını gösterir.
- **Sequence Diagram:** `docs/sequence-leave.puml` (`docs/sequence-leave.svg`, `docs/sequence-leave.png`) — Öğrencinin izin talebi oluşturması ve personelin izin talebini onaylaması iş akışındaki nesne etkileşimlerini (`DormitoryPolicyManager`, `LeaveStateResolver`, `LeaveRequestState`, `LeaveRequestEventPublisher`) gösterir.

### 7. Yapılandırma ve Çalıştırma

#### Yapılandırma (`application.properties`)
`backend/src/main/resources/application.properties-example` dosyasını referans alarak kendi `backend/src/main/resources/application.properties` dosyanızı oluşturun ve veritabanı, JWT gizli anahtarı ile SMTP bilgilerinizi girin. Veritabanı tablolarını elle oluşturmanıza gerek yoktur; `spring.datasource.url` içerisindeki `createDatabaseIfNotExist=true` ve `spring.jpa.hibernate.ddl-auto=update` ayarları sayesinde veritabanı ve tüm tablolar Spring Boot başlatıldığında otomatik olarak oluşturulur.

#### Arka Yüzü Çalıştırma (`backend`)
```bash
cd backend
./mvnw spring-boot:run
```
Uygulama çalıştıktan sonra Swagger arayüzüne `/swagger-ui.html`, OpenAPI şemasına ise `/v3/api-docs` adresinden erişilebilir.

#### Ön Yüzü Çalıştırma (`frontend`)
```bash
cd frontend
npm install
npm run dev
```


### Collaborators 
https://github.com/mehmetaa52
https://github.com/polatcaltntas
