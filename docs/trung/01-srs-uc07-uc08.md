# Software Requirements Specification: UC07 Add Visit and UC08 View Veterinarian List

Author: Trung. Status: draft for team review (requirement codes are not final until the team confirms them).
System: Spring PetClinic, source commit `1a87d29`. This document is written from the user's point of view. Where the existing software is silent or doubtful, the behaviour stated here is the one the team considers reasonable for clinic staff, and the reason is recorded in Section 7. Existing behaviour is therefore not copied into the requirements.

## 1. Introduction

### 1.1 Purpose
This document specifies the functional and non-functional requirements of two functions of the Spring PetClinic web application: booking a visit for a pet (UC07) and browsing the list of veterinarians (UC08). It is the basis of the black-box, white-box and automated test cases of the same author.

### 1.2 Scope
In scope: UC07 Add Visit, UC08 View Veterinarian List, and the non-functional requirements that apply to them. Out of scope for the whole system: authentication, authorization (roles and permissions), deletion of any data, editing or cancelling an existing visit, and creating or editing veterinarians.

### 1.3 Definitions
| Term | Meaning |
|---|---|
| Staff | Clinic staff member, the only actor. No login is required. |
| Visit | An appointment of one pet on one date, with a description. |
| Today | The current calendar date on the server. |
| Specialty | A field of expertise of a veterinarian (radiology, surgery, dentistry). A veterinarian has zero or more specialties. |

### 1.4 References
Spring PetClinic source code, commit `1a87d29`; team test plan (`Ke hoach Software Testing.pdf`).

## 2. Overall description

### 2.1 Context
PetClinic is a server-rendered web application (Spring MVC, Thymeleaf). Staff reach a visit form from the owner details page (UC02) through the "Add Visit" link of a pet. The veterinarian list is reached from the "Veterinarians" menu entry.

### 2.2 Users
One actor, the clinic staff member, who is assumed to be familiar with the clinic's work but not with the software internals.

### 2.3 Assumptions
1. The owner and the pet already exist (UC03 and UC05).
2. The server clock is correct; "today" is the server date.
3. The database holds the owners, pets, veterinarians and specialties of the sample data set plus anything staff have added.

## 3. Functional requirements

### 3.1 UC07 Add Visit

| Item | Description |
|---|---|
| Actor | Staff |
| Trigger | Staff selects "Add Visit" for a pet on the owner details page, or opens `/owners/{ownerId}/pets/{petId}/visits/new`. |
| Preconditions | The owner exists, the pet exists and belongs to that owner. |
| Postconditions (success) | One new visit (date, description) is stored for the pet. Staff see the owner details page with the message "Your visit has been booked", and the visit appears in the pet's visit list. |
| Postconditions (failure) | Nothing is stored. The form is shown again with the entered values and error messages. |

**Main flow**
1. Staff opens the visit form.
2. The system shows the pet (name, birth date, type, owner), the form with the date field pre-filled with tomorrow, an empty description field, and the table of previous visits of the pet.
3. Staff enters or confirms the date and enters a description, then selects "Add Visit".
4. The system validates the input (rules BR-07-1 to BR-07-4).
5. The system stores the visit and shows the owner details page with the message "Your visit has been booked".

**Alternative and exception flows**
| ID | Condition | System behaviour |
|---|---|---|
| A1 | Date is today or in the past | Form shown again; error "Visit date must be in the future" under the date field; nothing stored. |
| A2 | Date is empty | Form shown again; error under the date field; nothing stored. |
| A3 | Date is not a valid date in format `yyyy-MM-dd` (for example `2026-13-45`, `abc`) | Form shown again; error under the date field; no server error. |
| A4 | Description is empty or consists of whitespace only | Form shown again; error under the description field; nothing stored. |
| A5 | Description is longer than 255 characters | Form shown again; error under the description field; nothing stored. |
| E1 | The owner does not exist | HTTP 404 with the standard error page. |
| E2 | The pet does not exist, or does not belong to the owner in the URL | HTTP 404 with the standard error page. |

**Business rules**
- BR-07-1: The visit date is mandatory.
- BR-07-2: The visit date must be after today (tomorrow or later). There is no upper limit.
- BR-07-3: The description is mandatory and must contain at least one non-whitespace character.
- BR-07-4: The description has at most 255 characters.
- BR-07-5: Only the date and the description are taken from the request; any other submitted field (for example `id`, `petId`) is ignored.
- BR-07-6: Several visits for the same pet on the same date are allowed (see decision D3 in Section 7).

**Error messages**
- Past or present date: "Visit date must be in the future".
- Invalid date: "invalid date" (existing message `typeMismatch.date`).
- Empty description: the standard "must not be blank" message; too long: "size must be between 0 and 255".
- Missing owner or pet: standard error page, status 404 ("The requested page was not found.").

**Requirements**
| ID | Requirement |
|---|---|
| FR-07-01 | The visit form shall show the pet's name, birth date, type and owner, the date pre-filled with tomorrow, and the pet's previous visits. |
| FR-07-02 | The visit date shall be mandatory. An empty date shall be rejected with a message on the date field. |
| FR-07-03 | The visit date shall be after today. Today and any earlier date shall be rejected with "Visit date must be in the future". Tomorrow shall be accepted, and so shall dates far in the future. |
| FR-07-04 | A date that is not a valid `yyyy-MM-dd` date shall be rejected with a message on the date field and shall not cause a server error. |
| FR-07-05 | The description shall be mandatory; empty or whitespace-only descriptions shall be rejected. |
| FR-07-06 | The description shall have at most 255 characters; 255 shall be accepted and 256 rejected. |
| FR-07-07 | On success the visit shall be stored, staff shall be redirected to the owner details page, and the message "Your visit has been booked" shall be shown. |
| FR-07-08 | A stored visit shall appear (date and description) in the visit list of its pet on the owner details page and in the "Previous Visits" table of the visit form. |
| FR-07-09 | If the owner does not exist, or the pet does not exist or does not belong to the owner, the system shall answer with HTTP 404 and not store anything. |
| FR-07-10 | When validation fails, no visit shall be stored and the entered values shall remain in the form. |
| FR-07-11 | Only the date and the description shall be read from the request; other fields, such as `id`, shall be ignored. |

**Acceptance criteria**
| ID | Requirements | Given | When | Then |
|---|---|---|---|---|
| AC-07-1 | FR-07-07, FR-07-08 | An existing owner and one of their pets | Staff submit a future date and a description of 1 to 255 characters | The visit is stored for the pet, staff are redirected to the owner page, "Your visit has been booked" is shown and the visit is listed under the pet |
| AC-07-2 | FR-07-03, FR-07-10 | The visit form is open | Staff submit today or a past date | The form is shown again with "Visit date must be in the future", the entered values are kept and nothing is stored |
| AC-07-3 | FR-07-02, FR-07-04 | The visit form is open | Staff submit an empty date or a text that is not a `yyyy-MM-dd` date | An error is shown on the date field, nothing is stored and there is no server error |
| AC-07-4 | FR-07-05, FR-07-06 | The visit form is open | Staff submit a description that is empty, only spaces or longer than 255 characters | An error is shown on the description field and nothing is stored; a description of exactly 255 characters is accepted |
| AC-07-5 | FR-07-09 | An owner or pet that does not exist, or a pet that belongs to another owner | Staff open or submit the visit form | The system answers HTTP 404 and nothing is stored |
| AC-07-6 | FR-07-11 | A valid submission that also contains other fields such as `id` | The form is submitted | Only the date and the description are used; the other fields are ignored |

**Activity diagram (Mermaid)**
```mermaid
flowchart TD
    A([Start]) --> B[Staff opens visit form for a pet]
    B --> C{Owner and pet exist<br/>and pet belongs to owner?}
    C -- No --> D[/Show 404 error page/]
    D --> Z([End])
    C -- Yes --> E[System shows form: date = tomorrow, empty description, previous visits]
    E --> F[Staff enters date and description and submits]
    F --> G{Date valid?<br/>present, yyyy-MM-dd, after today}
    G -- No --> G1[Mark error on date field]
    G -- Yes --> H{Description valid?<br/>not blank, at most 255}
    G1 --> H
    H -- No --> H1[Mark error on description field]
    H -- Yes --> M{Any field marked?}
    H1 --> L[Show form again with entered values and errors]
    M -- Yes --> L
    L --> F
    M -- No --> N[Store visit for the pet]
    N --> O[Redirect to owner details with message 'Your visit has been booked']
    O --> Z
```

**Sequence diagram (Mermaid)**
```mermaid
sequenceDiagram
    actor Staff
    participant Browser
    participant Controller as VisitController
    participant Repo as OwnerRepository
    participant DB as Database
    Staff->>Browser: Select "Add Visit"
    Browser->>Controller: GET /owners/{ownerId}/pets/{petId}/visits/new
    Controller->>Repo: findById(ownerId)
    Repo->>DB: SELECT owner, pets, visits
    DB-->>Repo: owner
    alt owner or pet missing
        Controller-->>Browser: 404 error page
    else found
        Controller-->>Browser: visit form (date = tomorrow)
    end
    Staff->>Browser: Enter date and description, submit
    Browser->>Controller: POST .../visits/new (date, description)
    Controller->>Repo: findById(ownerId)
    Repo-->>Controller: owner with pet
    Controller->>Controller: validate date (after today) and description
    alt validation errors
        Controller-->>Browser: form again with field errors
    else valid
        Controller->>Repo: save(owner)
        Repo->>DB: INSERT visit
        DB-->>Repo: ok
        Controller-->>Browser: 302 redirect /owners/{ownerId} (flash message)
        Browser->>Controller: GET /owners/{ownerId}
        Controller-->>Browser: owner details with "Your visit has been booked"
    end
```

### 3.2 UC08 View Veterinarian List

| Item | Description |
|---|---|
| Actor | Staff |
| Trigger | Staff selects "Veterinarians" in the menu, or opens `/vets.html`. A machine-readable list is available at `/vets`. |
| Preconditions | None. |
| Postconditions | The list is shown. No data is changed. |

**Main flow**
1. Staff opens the veterinarian list.
2. The system shows page 1: up to 5 veterinarians, each with first name, last name and specialties, and, if there is more than one page, the page navigation.
3. Staff selects another page or the first, previous, next or last link.
4. The system shows the requested page.

**Alternative and exception flows**
| ID | Condition | System behaviour |
|---|---|---|
| A1 | Requested page is less than 1 or greater than the last page | The system redirects to page 1. |
| A2 | Requested page is not an integer (for example `abc`) | The system answers with a client error (400); no server error (500). |
| A3 | A veterinarian has no specialty | The specialties column shows "none". |
| A4 | There are no veterinarians | Page 1 is shown with an empty table and no error; any other page redirects to page 1. |
| A5 | JSON list requested at `/vets` | The system returns all veterinarians (not paged) as JSON, each with id, first name, last name and specialties. |

**Business rules**
- BR-08-1: A page holds at most 5 veterinarians.
- BR-08-2: A veterinarian with several specialties shows all of them, in alphabetical order.
- BR-08-3: Page navigation is shown only when there is more than one page; the current page is not a link; "first" and "previous" are not links on page 1; "next" and "last" are not links on the last page.
- BR-08-4: The list reflects the veterinarians currently stored in the database (see decision D5).

**Requirements**
| ID | Requirement |
|---|---|
| FR-08-01 | The list shall show every veterinarian with first name, last name and specialties, 5 per page, page 1 by default. |
| FR-08-02 | A veterinarian without specialties shall show "none"; a veterinarian with several specialties shall show all of them. |
| FR-08-03 | Page navigation (page numbers, first, previous, next, last) shall appear only when there is more than one page and shall disable the links that do not apply. |
| FR-08-04 | A page number below 1 or above the last page shall redirect to page 1. |
| FR-08-05 | A page number that is not an integer shall not cause a server error (HTTP 500). |
| FR-08-06 | `/vets` shall return all veterinarians as JSON with their specialties. |
| FR-08-07 | The list (HTML and JSON) shall reflect the data in the database, so that a veterinarian added to the database appears without restarting the application. |
| FR-08-08 | When there are no veterinarians, page 1 shall show an empty table without error. |

**Acceptance criteria**
| ID | Requirements | Given | When | Then |
|---|---|---|---|---|
| AC-08-1 | FR-08-01 | More than five veterinarians exist | Staff open "Veterinarians" | Page 1 shows the first five with first name, last name and specialties, and a link to the next page |
| AC-08-2 | FR-08-02 | A veterinarian without specialty and one with several specialties | The page is shown | The first shows "none"; the second shows all specialties in alphabetical order |
| AC-08-3 | FR-08-03 | The list has more than one page | Staff are on the first or the last page | The links that do not apply (first and previous, or next and last) are not links. With one page only, no navigation is shown |
| AC-08-4 | FR-08-04 | The list has N pages | Staff request page 0, a negative page or page N+1 | The system redirects to page 1 |
| AC-08-5 | FR-08-05 | Any list | Staff request a page that is not an integer (for example `abc`) | The system answers with a client error (400) and never with HTTP 500 |
| AC-08-6 | FR-08-06 | Veterinarians exist | A client requests `/vets` as JSON | All veterinarians are returned with their specialties |
| AC-08-7 | FR-08-07 | The list was shown once | A veterinarian is added to the database | It appears in the HTML list and in the JSON without restarting the application (not met by the current application, see BUG-T03 and decision D5) |
| AC-08-8 | FR-08-08 | The database has no veterinarians | Staff open page 1 | An empty table is shown without error |

**Activity diagram (Mermaid)**
```mermaid
flowchart TD
    A([Start]) --> B[Staff opens Veterinarians or /vets.html?page=n]
    B --> C{page is an integer?}
    C -- No --> D[/Show 400 error/]
    D --> Z([End])
    C -- Yes --> E{1 <= page <= last page?<br/>last page = 1 if no vets}
    E -- No --> F[Redirect to /vets.html page 1]
    F --> E2[Load page 1]
    E -- Yes --> E2[Load requested page of 5 vets]
    E2 --> G[Show name and specialties<br/>'none' when no specialty]
    G --> H{More than one page?}
    H -- Yes --> I[Show page links, first/previous/next/last]
    H -- No --> J[No page links]
    I --> K{Staff selects another page?}
    K -- Yes --> B
    K -- No --> Z
    J --> Z
```

**Sequence diagram (Mermaid)**
```mermaid
sequenceDiagram
    actor Staff
    participant Browser
    participant Controller as VetController
    participant Repo as VetRepository
    participant DB as Database
    Staff->>Browser: Select "Veterinarians"
    Browser->>Controller: GET /vets.html?page=1
    Controller->>Repo: findAll(page 1, size 5)
    Repo->>DB: SELECT vets with specialties
    DB-->>Repo: 5 vets, total count
    alt page < 1 or page > last page
        Controller-->>Browser: 302 redirect /vets.html?page=1
        Browser->>Controller: GET /vets.html?page=1
    end
    Controller-->>Browser: vet list page (names, specialties, page links)
    Staff->>Browser: Select page 2
    Browser->>Controller: GET /vets.html?page=2
    Controller->>Repo: findAll(page 2, size 5)
    Repo-->>Controller: remaining vets
    Controller-->>Browser: vet list page 2
    Staff->>Browser: Open /vets (JSON)
    Browser->>Controller: GET /vets
    Controller->>Repo: findAll()
    Repo-->>Controller: all vets
    Controller-->>Browser: 200 JSON {"vetList": [...]}
```

## 4. Data requirements

| Table | Field | Constraint |
|---|---|---|
| visits | id | Auto-generated primary key |
| visits | pet_id | Required, refers to `pets.id` |
| visits | visit_date | Date, required by FR-07-02 (the column currently allows NULL; see decision D2) |
| visits | description | Text up to 255 characters, required, not blank |
| vets | id, first_name, last_name | First and last name are text up to 30 characters |
| specialties | id, name | Name up to 80 characters |
| vet_specialties | vet_id, specialty_id | Many-to-many link; a vet may have none |

Sample data: 6 veterinarians (James Carter with no specialty; Helen Leary: radiology; Linda Douglas: surgery and dentistry; Rafael Ortega: surgery; Henry Stevens: radiology; Sharon Jenkins: none), 3 specialties, 13 pets and 4 visits (pets 7 and 8, owner 6).

## 5. Interface requirements

- Visit form (`/owners/{ownerId}/pets/{petId}/visits/new`): a date input pre-filled with tomorrow and with the browser minimum set to tomorrow, a text input for the description, an "Add Visit" button, the pet summary above and the previous-visits table below. Field errors appear next to the field.
- Owner details page: a green message "Your visit has been booked" after a successful booking; the new visit in the pet's visit table.
- Veterinarian list (`/vets.html`): table with Name and Specialties; below it, when there is more than one page, "Pages: [1 2]" and four icon links (first, previous, next, last).
- JSON (`/vets`): `{"vetList":[{"id":1,"firstName":"James","lastName":"Carter","specialties":[],"nrOfSpecialties":0,"new":false}, ...]}`.
- Screenshots are produced by the test runs and stored in `docs/trung/screenshots/`.

## 6. Non-functional requirements (section 2.3.11 of the report)

| ID | Requirement |
|---|---|
| NFR-01 | Multilingual: all labels and messages of both functions are taken from message bundles. Every language bundle (`messages_*.properties`) shall contain the same keys as the default bundle; this is checked by the existing `I18nPropertiesSyncTest`. |
| NFR-02 | Error pages: an unknown owner, pet or other resource shall produce the standard error page with a meaningful status (404 for a missing resource, 400 for malformed input), never a stack trace or a 500 for bad user input. |
| NFR-03 | Browser compatibility: both functions shall work in the current versions of Chrome, Firefox and Edge. Browser-side checks (such as the minimum date) are a convenience; the server shall enforce every rule independently. |
| NFR-04 | Security of input: output is escaped (no script injection through the description); only the declared fields are bound (FR-07-11). |

## 7. Decisions for the team to confirm

| ID | Question | Proposed behaviour and reason |
|---|---|---|
| D1 | Does a missing owner or pet give 404 or 500? | 404 (FR-07-09). A wrong identifier is a client error; a 500 with a stack trace suggests a defect of the server. Same issue as BUG-K02 of UC02. |
| D2 | Is the visit date mandatory? | Yes (FR-07-02). A visit without a date cannot be scheduled; the form pre-fills a date, so it is natural to require one. The database column allows NULL, which does not make the requirement optional. |
| D3 | May a pet have several visits on the same day? | Yes (BR-07-6). A pet can legitimately be seen twice in a day, and the original application does not forbid it. Not tested as a defect. |
| D4 | Is "today" an acceptable visit date? | No (FR-07-03). The assignment states that the visit date must be after today, and the form's minimum date is tomorrow. |
| D5 | Should a veterinarian added to the database show without restart? | Yes (FR-08-07). The original application caches the list for performance, which makes new data invisible until restart. The team should confirm whether staleness is acceptable; if it is, FR-08-07 is dropped and the cache test becomes an observation instead of a defect. |
| D6 | Non-integer page number | A 400 response is acceptable; redirecting to page 1 would also satisfy FR-08-05. |
| D7 | Description made only of whitespace | Rejected (FR-07-05), consistent with a mandatory field. |
| D8 | Page numbers: is `/vets` paged? | No; `/vets` returns the whole list (FR-08-06), as it is a machine-readable resource. |

## 8. Use case diagrams (decomposed) (section 2.3.2 of the report)

The two use cases are decomposed in UML use case notation (Mermaid has no use case notation, so the diagrams are images in `docs/trung/diagrams/`). The system boundary groups a use case with its sub-functions. An `<<include>>` arrow points from the base use case to a function that is always part of it. An `<<extend>>` arrow points from an optional or exceptional behaviour to the base use case. The only actor is Staff.

**Visit management (UC07)**

![Decomposed use case diagram of UC07 Add Visit](diagrams/uc_decomp_uc07.png)

| Relationship | Sub use case | Meaning | Requirements |
|---|---|---|---|
| include | Open the visit form | Shows the pet, the default date (tomorrow) and the previous visits | FR-07-01 |
| include | Validate visit data | Checks that the date is a valid future date and the description is 1 to 255 non-blank characters | FR-07-02 to FR-07-06 |
| include | Store the visit for the pet | Saves the visit, redirects to the owner page and shows the success message | FR-07-07, FR-07-08, FR-07-11 |
| extend | Show validation errors on the form | Applies when validation fails; the values are kept and nothing is stored | FR-07-10 |
| extend | Show 404 error page | Applies when the owner or pet is missing, or the pet belongs to another owner | FR-07-09 |

**Veterinarian list (UC08)**

![Decomposed use case diagram of UC08 View Veterinarian List](diagrams/uc_decomp_uc08.png)

| Relationship | Sub use case | Meaning | Requirements |
|---|---|---|---|
| include | Show the veterinarians of the requested page | Five veterinarians per page, page 1 by default | FR-08-01, FR-08-07, FR-08-08 |
| include | Show the specialties of each veterinarian | All specialties in alphabetical order, "none" if there is none | FR-08-02 |
| include | Show page navigation links | Shown only when there is more than one page; links that do not apply are disabled | FR-08-03 |
| extend | Get the whole list as JSON | The client requests `/vets` instead of the HTML page | FR-08-06 |
| extend | Redirect to page 1 | Applies when the page number is below 1 or above the last page | FR-08-04 |
| extend | Show 400 error | Applies when the page number is not an integer | FR-08-05 |

## 9. Out of scope

Login, roles and permissions; deleting, editing or cancelling visits; creating or editing veterinarians and specialties; sending reminders; payment.
