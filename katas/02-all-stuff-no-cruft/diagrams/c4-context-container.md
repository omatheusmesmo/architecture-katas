# C4 Diagrams — All Stuff, No Cruft

## 1. System Context

```mermaid
flowchart LR
    speaker["Speaker\n(hundreds)"]
    attendee["Attendee\n(thousands during bursts)"]
    organizer["Conference Organizer\n(tiny support staff)"]

    platform["All Stuff, No Cruft\n(Conference Platform)"]

    notify["Notification Delivery\n(SSE / Push)"]
    eval_channels["Evaluation Channels\n(Web, Email, SMS, Phone)"]

    speaker -->|"Manages talks & uploads slides"| platform
    attendee -->|"Views branded schedule,\nvotes, downloads slides"| platform
    organizer -->|"Configures branding,\nassigns/updates rooms"| platform

    platform -->|"Real-time schedule updates"| notify
    eval_channels -->|"Normalized feedback"| platform
```

## 2. Containers and Event-Driven Modules

```mermaid
flowchart TB
    client["Web / Mobile / CLI"]

    subgraph app["All Stuff, No Cruft (Event-Driven Modular Core)"]
        conference["conference\n(multi-tenant branding & tickets)"]
        schedule["schedule\n(talks, rooms, cache-aside reads)"]
        voting["voting\n(idempotent talk UP/DOWN votes)"]
        notifications["notifications\n(event fan-out + cache invalidation)"]
        slides["slides\n(attendee-ticket-gated access)"]
        evaluations["evaluations\n(Web/Email/SMS/Phone adapters)"]

        schedule -->|"ScheduleChangedEvent"| notifications
        notifications -->|"invalidates entry"| cache[("In-process\nCache-Aside")]
        schedule -->|"reads/populates"| cache
        slides -->|"verifies ticket"| conference
        voting -->|"scopes by conference"| conference
        evaluations -->|"validates conference"| conference
    end

    db[("PostgreSQL\n(isolated schemas per module)")]

    client --> app
    app --> db
```

## 3. Critical Flow: Live Schedule Change + Cache Invalidation + Notification

```mermaid
sequenceDiagram
    participant O as Organizer
    participant S as Schedule Module
    participant DB as PostgreSQL
    participant E as Event Bus (in-process port)
    participant C as Schedule Cache
    participant N as Notifications (SSE/Subscribers)
    participant A as Connected Attendees

    O->>S: PATCH /api/conferences/{cid}/talks/{tid}/room
    S->>DB: UPDATE schedule.talks SET room = 'Hall B'
    DB-->>S: COMMIT
    S->>E: Publish ScheduleChangedEvent(cid, tid, oldRoom, newRoom)
    S-->>O: 200 OK

    par Event-driven invalidation
        E->>C: Evict schedule cache for conferenceId = cid
    and Real-time notification
        E->>N: Fan-out update to conference subscribers
        N-->>A: "Talk moved: Hall A -> Hall B"
    end
```
