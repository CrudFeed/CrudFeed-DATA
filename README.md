<p align="center">
    <img width="120" height="120" alt="DATA" src="https://github.com/user-attachments/assets/0a1b1595-434c-42be-8991-a5c1842c59a5" />
</p>

<h1 align="center">CrudFeed DATA</h1>

<p align="center">
  Shared domain layer and foundation for all CrudFeed versions.<br>
</p>

<br>

<p align="center">
  <img src="https://img.shields.io/badge/Type-Data_Library-brightgreen?style=for-the-badge&logo=git&logoColor=white" alt="Type">
  <img src="https://img.shields.io/badge/Version-1.0-blue?style=for-the-badge&logo=git&logoColor=white" alt="DATA Version">
</p>

<br>

<p align="center">
  <img src="https://img.shields.io/badge/Java-ED8B00?style=flat-square&logo=openjdk&logoColor=white" alt="Java">
  <img src="https://img.shields.io/badge/Hibernate-59666C?style=flat-square&logo=hibernate&logoColor=white" alt="Hibernate">
  <img src="https://img.shields.io/badge/PostgreSQL-4169E1?style=flat-square&logo=postgresql&logoColor=white" alt="PostgreSQL">
  <img src="https://img.shields.io/badge/Maven-C71A36?style=flat-square&logo=apachemaven&logoColor=white" alt="Maven">
  <img src="https://img.shields.io/badge/IntelliJ_IDEA-000000?style=flat-square&logo=intellijidea&logoColor=white" alt="IntelliJ IDEA">
  <img src="https://img.shields.io/badge/Linux-FCC624?style=flat-square&logo=linux&logoColor=black" alt="Linux">
</p>

---

## 🧱 What's Inside

The core module provides:

- **Entities & Models** — JPA-mapped entities and domain flags with Lombok
- **Repositories** — Hibernate-backed data access layer (`Message`, `Mod`, `Post`, `User`)
- **Utilities** — Hibernate session helper (`HibernateUtil`)

All standardized, no shortcuts. Single source of truth for the domain.

<br>

**How work Data, Logic and Protocol libraries**

```
 ┌──────────────────────────────────────────────┐
 │                   Services                   │ ← Auth, Message, Mod, Post, User
 └──────────────────────┬───────────────────────┘
                        ▼
 ┌──────────────────────────────────────────────┐
 │                 Repositories                 │ ← Message, Mod, Post, User
 └──────────────────────┬───────────────────────┘
                        ▼
 ┌──────────────────────────────────────────────┐
 │             Entities / Models / DTOs         │ ← Message, Post, Role, User, FriendFlags
 └──────────────────────┬───────────────────────┘     ▲
                        ▼                             │  ┌──────────────────────┐
                  ┌────────────┐                      └──┤      Utilities       │
                  │ PostgreSQL │                         │ (HibernateUtil,      │
                  └────────────┘                         │  PasswordUtil)       │
                                                         └──────────────────────┘
```

---

## 📦 Getting Started

### 1. Clone `CrudFeed-DATA`

```bash
git clone https://github.com/CrudFeed/CrudFeed-DATA.git
cd CrudFeed-DATA
```

### 2. Configure Hibernate

Update `src/main/resources/hibernate.cfg.xml` with your PostgreSQL credentials:

```xml
<property name="hibernate.connection.url">jdbc:postgresql://localhost:5432/crudfeed</property>
<property name="hibernate.connection.username">your_user</property>
<property name="hibernate.connection.password">your_password</property>
<property name="hibernate.dialect">org.hibernate.dialect.PostgreSQLDialect</property>
```

### 3. Build and install

```bash
mvn clean install
```

### 4. Add dependency to Logic library

```xml
<dependency>
  <groupId>org.crudfeed</groupId>
  <artifactId>data</artifactId>
  <version>1.0</version>
</dependency>
```

---

## 🏗️ Module Structure
```
src/main/java/org/crudfeed/data/
├── entity/           ← JPA entities (Message, Post, Role, User)
├── model/            ← Domain models & flags (FriendFlags)
├── repository/       ← Data access repositories
└── util/             ← Utilities (HibernateUtil)
```

---

## 💡 Design Principles

- **Single Responsibility** — Each layer has one job
- **Testability** — Repositories are mockable, services are testable
- **Reusability** — One implementation, multiple consumers

---

## 🚧 Status

Active development. Used as the foundation for all CrudFeed clients.

---

## 📄 License

This project is licensed under the GNU Affero General Public License v3.0 — see the [LICENSE](LICENSE) file for details.
