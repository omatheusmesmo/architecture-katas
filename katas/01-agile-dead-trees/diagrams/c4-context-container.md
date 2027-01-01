# C4 Diagrams — Agile Dead Trees

## 1. System Context

```mermaid
flowchart LR
    author["Author\n(hundreds)"]
    reviewer["Reviewer / Editor\n(dozens)"]
    customer["Customer\n(thousands to millions)"]

    adt["Agile Dead Trees\n(Unified CMS + Online Bookstore)"]

    legacy_print["Printing Mainframe\n(Legacy)"]
    legacy_royalties["Royalties / Spreadsheets\n(Legacy)"]

    author -->|"Submits chapters,\naccepts/rejects changes"| adt
    reviewer -->|"Technical review &\ncopy-editing"| adt
    customer -->|"Buys books (e-form, physical, beta)\nand receives updates"| adt

    adt -->|"Sends print batch orders"| legacy_print
    adt -->|"Reports sales & royalties"| legacy_royalties
```

## 2. Containers and Modules (Modular Monolith)

```mermaid
flowchart TB
    client["Web / Mobile / CLI"]

    subgraph app["Agile Dead Trees (Quarkus Modular Monolith)"]
        authoring["authoring\n(chapters, versions, drafts)"]
        review["review\n(tech review, copy-edit, comments)"]
        catalog["catalog\n(books, pricing, orders, beta opt-in)"]
        beta["beta\n(outbox + update dispatcher)"]
        legacy["legacy (ACL)\n(print & royalty adapters)"]

        authoring -->|"submits for review"| review
        review -->|"approves for beta/final"| catalog
        catalog -->|"writes outbox event"| beta
        catalog -->|"PrintOrderPort / RoyaltyReportingPort"| legacy
    end

    db[("PostgreSQL\n(isolated schemas per module)")]
    outbox[("Outbox table\n(at-least-once delivery)")]

    client --> app
    app --> db
    beta --> outbox
```

## 3. Critical Flow: Beta Chapter Publish (Transactional Outbox)

```mermaid
sequenceDiagram
    participant A as Author / Editor
    participant C as Catalog / Authoring
    participant DB as Database (single transaction)
    participant D as Beta Outbox Dispatcher
    participant S as Beta Subscribers

    A->>C: POST /books/{id}/chapters/{ch}/publish-beta
    C->>DB: UPDATE chapter status = PUBLISHED_BETA
    C->>DB: INSERT INTO beta_outbox (ChapterPublishedEvent)
    DB-->>C: COMMIT
    C-->>A: 202 Accepted (publication recorded)

    loop Async relay worker
        D->>DB: Poll pending outbox events
        D->>S: Deliver chapter update (idempotent)
        D->>DB: Mark event DISPATCHED
    end
```
