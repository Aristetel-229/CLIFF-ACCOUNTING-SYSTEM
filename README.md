# FinTrack — Accounting Worksheet System (Java + MySQL)

A desktop accounting app written in **Java (Swing)** with a **MySQL** database. It follows the FinTrack design: navy / yellow / cream, sign in as User or Admin, and the full accounting cycle from Journal Entry to the 12 Columnar Worksheet.

## What's new in the Advanced edition

**Quick start:** set your MySQL password in `src/data/Db.java` (`DEF_PASSWORD`), then double-click **`run-advanced.bat`**. It runs the ready-built `FinTrack-Advanced.jar`. To rebuild it after changing the code, run `build-jar.bat`. The old `run.bat` still compiles and runs straight from `src`.

**Look and motion**
- Bundled **Inter** and **Plus Jakarta Sans** fonts (in `resources/fonts`, open licence), so the app looks the same on every PC.
- One animation engine (`Ui.Anim`) with smooth easing:
  - Pages fade and slide in.
  - Numbers count up, and bars and charts grow in.
  - The sidebar highlight slides to the open page.
- Hover everywhere:
  - Cards lift and glow.
  - Buttons get a gloss, a light sweep and a click ripple.
  - Menu items nudge, the bell rings, and fields light up.
- **Reduce motion** in the profile menu turns animations off and remembers your choice.
- Crisp **vector icons** throughout (`Ui.Ico`), with no image files needed.

**Sign in**
- Drifting light background, and the card rises in when the screen opens.
- Icon inputs, a show/hide password eye and a **Caps Lock warning**.
- **Remember my username**.
- A spinner while signing in, and the card **shakes** on a wrong password.
- A **password strength meter** on sign up.

**App shell**
- **Collapsible icon sidebar** (Ctrl+B) with a live **MySQL connected** pulse and a journal entry count.
- Breadcrumb, live clock, and a **profile menu**: change password, theme, reduce motion, shortcuts, sign out.
- **Command palette (Ctrl+K):** search pages, actions, every account (opens it in the General Ledger) and every entry (opens it in the General Journal).
- **Notification bell:** checks the current period for out-of-balance books, trial balance differences, future-dated entries, missing adjusting entries, net loss and closed books. Click an item to go fix it.
- **Toast notifications:** welcome, entry posted, theme changed, errors.
- **Keyboard shortcuts:**
  - Ctrl+1…7 open the pages, Ctrl+K opens the palette and Ctrl+N starts a new entry.
  - Ctrl+Shift+D switches light/dark and F5 refreshes the page.
  - **F1** lists every shortcut.

**Pages**
- **Dashboard:** count-up equation, a progress ring for the accounting cycle, an **Income vs expenses** monthly chart with hover details, **Quick actions** tiles, and clickable stat tiles.
- **General Journal:** live **search** (by #id, description, account, reference or date) and **type filters** (Regular / Adjusting / Closing).
- **Chart of Accounts:** tiles per account type that you click to filter, and a double-click on an account opens it in the ledger.
- **General Ledger** and **Admin Panel:** icon stat cards with count-up numbers.

## What you need

- **JDK 11 or newer.** Check with `javac -version`.
- **MySQL 8** or **XAMPP** (MariaDB works too), running on port 3306.
- The MySQL driver is already in `lib/`.

## First run (3 steps)

1. **Start MySQL.** In XAMPP, click *Start* beside MySQL.
2. **Set your MySQL password.** Open `src/data/Db.java` and change `DEF_PASSWORD` near the top:
   - XAMPP's default root password is **empty**, so write `DEF_PASSWORD = "";`.
   - If you use MySQL Workbench, write your own root password.
3. **Run the app.**
   - Windows: double-click `run.bat`.
   - Mac or Linux: run `./run.sh`.

On first run the app creates the `fintrack_db` database, its tables and the chart of accounts (the 27 ACCTG21 accounts plus 303 Income Summary, used for closing) by itself. An older FinTrack database is upgraded automatically, and its entries are kept. You don't need to import anything by hand. If you'd rather set it up yourself, run `database/fintrack_db.sql` in phpMyAdmin or Workbench first.

**Default administrator:** username `admin`, password `admin123`. Sign in with **Admin** selected, then add your groupmates' accounts in the Admin Panel. You can also sign up as a normal user from the login screen.

To try it with real numbers, go to **General Journal** and click **Import ACCTG21 test file**. This loads the 50 sample entries, and it only works while the journal is empty.


## Printing

Every report page has a **Print** button (or press **Ctrl+P**): General Journal, Chart of Accounts, General Ledger, 12 Columnar Worksheet and Financial statements. It opens a print preview with real pages: report title and period, column titles repeated on every page, totals with single and double rules, page numbers, who printed it and when, and "Prepared by / Checked by / Approved by" lines on the journal, worksheet and statements. Switch Portrait / Landscape in the preview, then **Print…**; choose **Microsoft Print to PDF** to save a PDF.

## Welcome screen

Right after you sign in, a full-page welcome screen greets you by name, introduces FinTrack, shows your books at a glance (entries, accounts, trial balance, net income) and the five steps of the accounting cycle (click one to jump straight there). **Get started** or Enter opens your home page, **Skip intro** or Esc skips it. Tick **Don't show this again** to hide it; turn it back on in **Settings → Appearance → Welcome screen**.

## Pages

| Page | What it does |
|---|---|
| Sign in / Sign up | Choose User or Admin. The photo panel slides when you switch to Sign up. Passwords are hashed (PBKDF2). |
| Dashboard | The accounting equation (Assets = Liabilities + Owner's equity), your progress through the accounting cycle, and the latest entries. |
| Journal Entry | Type the amount once. Pick the debit account and the credit account. For a **compound entry** (e.g. part cash, part on account), click **Add another line**: each line gets an account and a debit or a credit, and it posts only when total debits = total credits. The reference number fills in automatically (`JE-2026-0051`, or `AJE-…` for adjusting entries). A live preview shows the entry before you post it. |
| General Journal | Every entry in date order. **Reverse selected** cancels a posted entry with a new reversing entry (`RV-…`) and keeps both on record. Deleting one entry or all entries is admin only. Export to Excel (CSV), or import the ACCTG21 sample. |
| Chart of Accounts | The accounts. Filter them by type or search. |
| General Ledger | Postings account by account, with a running balance. Shows Total debits, Total credits and Ending balance for the account you pick, or for the Owner's Equity accounts. Export to Excel saves what's shown. |
| 12 Columnar Worksheet | Unadjusted Trial Balance → Adjustments → Adjusted Trial Balance → Income Statement → Owner's Equity → Balance Sheet. Code and account title stay in place while you scroll. The status card checks that every section is balanced. Export to Excel saves all 12 columns. **Financial statements** opens the statements window (below). |
| Admin Panel | User list, enable or disable accounts, add users, **reset a user's password**, recent activity, and **Back up database / Restore backup** (one `.sql` file). |
| Financial statements | Income Statement, Statement of Owner's Equity, Balance Sheet, Statement of Cash Flows (direct method: operating, investing, financing) and Post-Closing Trial Balance, with Export to Excel and Print. An admin can **Close the books**, which posts the 4 closing entries (`CE-…`), or **Undo closing**. While the books are closed, entries can't be posted, reversed or deleted. |
| Password | Everyone can change their own password with **Password** under their name in the sidebar. |

**Accounting periods:** the books are kept period by period.
1. Post the period's entries, then in **Financial statements** the admin clicks **Close the books** (closing entries `CE-…`).
2. Click **Start next period** and pick its first day (e.g. March 1). The post-closing balances carry forward automatically:
   - the General Ledger starts each account with **Balance forwarded**
   - the Unadjusted Trial Balance includes them
   - the Statement of Owner's Equity begins with last period's ending capital
   - revenue, expenses and drawings start at zero.
3. Use the **Period** drop-down on the General Ledger, 12 Columnar Worksheet and Financial statements to look at any period. Closed periods are locked. The General Journal shows every period, with a banner where each one starts.

**Undo closing** (admin) reopens the latest closed period. A next period that was started but has no entries yet is removed.

Shortcuts: **Ctrl+1 … Ctrl+7** switch pages.

**Light / dark mode:** click the round moon / sun button in the top bar (or top-right of the sign-in screen). Dark mode uses charcoal backgrounds with the navy sidebar and yellow highlights. The app remembers your choice.

## Expected results with the ACCTG21 test file

| Item | Expected |
|---|---|
| Journal total | Debit 227,050.00 = Credit 227,050.00 |
| Unadjusted Trial Balance | 130,100.00 |
| Adjustments | 7,400.00 |
| Adjusted Trial Balance | 132,000.00 |
| Net income | 11,750.00 |
| Owner's equity, end | 68,250.00 |
| Balance Sheet | Assets 102,150.00 = Liabilities 33,900.00 + Equity 68,250.00. The difference shows as 0.00 / 0.00. |
| Statement of Owner's Equity | Investments 60,000.00 + Net income 11,750.00 − Drawings 3,500.00 = 68,250.00 |
| Period 2 example | Close Jan–Feb, start Mar 1: Cash is forwarded at 56,750.00 and Owner's Capital, beginning is 68,250.00 |
| Closing entries | 4 entries: revenue 37,800.00 and expenses 26,050.00 to Income Summary, net income 11,750.00 to Capital, drawings 3,500.00 to Capital |
| Statement of Cash Flows | Operating (1,750.00) + Investing (18,000.00) + Financing 76,500.00 = Net increase 56,750.00 = Cash on the Balance Sheet |
| Post-Closing Trial Balance | Debit 102,450.00 = Credit 102,450.00 |
| Cash ending balance | 56,750.00 Debit |

## Files

```
FinTrack/
├─ run-advanced.bat           start the ready-built FinTrack-Advanced.jar
├─ run.bat / run.sh           compile src/ and run
├─ build-jar.bat              rebuild FinTrack-Advanced.jar (plain javac + jar, no Maven)
├─ FinTrack-Advanced.jar      the ready-built program
├─ database/
│  ├─ fintrack_db.sql         database, tables, 27 accounts
│  └─ sample_acctg21.sql      50 ACCTG21 test entries (loaded into an empty journal)
├─ lib/                       MySQL Connector/J driver
├─ resources/                 logo, background pictures and fonts
└─ src/
   ├─ app/                    the main window
   │  ├─ FinTrack.java        sidebar, top bar, page switching, printing (main method)
   │  └─ CommandPalette.java  Ctrl+K search
   ├─ data/                   MySQL and plain data
   │  ├─ Db.java              the ONLY class that talks to MySQL (connection settings, all SQL)
   │  └─ Model.java           Account, Entry, Line, User, Activity
   ├─ accounting/             the accounting math (no database, no screens)
   │  ├─ Books.java           balances, ledger, worksheet, statements, cash flows
   │  └─ Attention.java       checks behind the notification bell
   ├─ ui/                     shared look and parts
   │  ├─ Ui.java              colours, fonts, cards, buttons, tables, animations
   │  ├─ Report.java          print preview and printing
   │  └─ PeriodPicker.java    the Period drop-down
   ├─ screens/                full-window screens
   │  ├─ LoginScreen.java     sign in / sign up
   │  └─ WelcomeScreen.java   welcome screen after signing in
   └─ pages/                  the pages in the sidebar
      ├─ DashboardPage.java
      ├─ JournalEntryPage.java
      ├─ GeneralJournalPage.java
      ├─ ChartPage.java       chart of accounts
      ├─ LedgerPage.java      general ledger
      ├─ WorksheetPage.java   12 columnar worksheet
      ├─ StatementsDialog.java financial statements, closing the books
      ├─ AdminPage.java       admin panel
      └─ SettingsPage.java    profile, appearance, security
```

All classes stay in Java's default package; the folders are just for finding things. Each folder under `src/` is a
source folder (see `.vscode/settings.json`), so VS Code shows no package errors. Compiled classes go to `out/`,
which VS Code hides.

## Database tables

- `users`: who can sign in, with their role (USER / ADMIN) and status (ACTIVE / DISABLED).
- `accounts`: the chart of accounts, with each account's type and normal balance.
- `journal_entries`: one row per entry (date, reference, description, REGULAR / ADJUSTING).
- `journal_lines`: the debit and credit lines of each entry. Lines are deleted together with their entry.
- `activity_log`: sign-ins, postings and deletions, shown in the Admin Panel.

## Troubleshooting

- **"Can't connect to MySQL"**: MySQL isn't running, or `DEF_PASSWORD` in `src/data/Db.java` is wrong.
- **"Access denied for user 'root'"**: fix `DEF_PASSWORD` in `src/data/Db.java` and run again (it recompiles). For XAMPP, make it `""`.
- **Running from an IDE (NetBeans, IntelliJ, VS Code)**:
  - Add `lib/mysql-connector-j-8.4.0.jar` to the libraries.
  - Add `resources/` to the classpath.
  - Mark each folder under `src/` as a source folder (VS Code does this from `.vscode/settings.json`).
  - Set the working directory to this folder, so the app can find the `database/` folder.
- **Connection settings** (host, port, database, user, password) live only in the `DEF_*` constants at the top of `src/data/Db.java`. After changing them, use `run.bat`, or run `build-jar.bat` before `run-advanced.bat`.
