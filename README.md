# Udhaar Ledger Assistant - MVP

A Java-based command-line application for managing "Udhaar" (informal credit) transactions with photo proof workflow, local SQLite persistence, and backup/restore capabilities.

## Features

- **Contact Management**: Add, list, and archive contacts with optional photos
- **Transaction Recording**: Record BORROW and DEPOSIT transactions with notes
- **Photo Proof Workflow**: Attach photo proofs to transactions requiring confirmation
- **Confirmation System**: Pending transactions require explicit confirmation before updating balances
- **Local SQLite Database**: All data stored locally in SQLite
- **Backup & Restore**: Export/import complete data as ZIP files
- **Audit Trail**: Complete audit log of all system actions
- **Sample Data**: Load sample data for testing

## Tech Stack

- **Language**: Java 17
- **Build Tool**: Gradle 8.5 with Kotlin DSL
- **Database**: SQLite (via Xerial JDBC driver)
- **CLI Framework**: Picocli 4.7.5
- **Testing**: JUnit 5
- **OCR/STT**: Pluggable interfaces with stub implementations (ML Kit/Vosk integration documented)

## Project Structure

```
LedgerBook/
├── src/main/java/com/udhaar/
│   ├── model/              # Domain models (User, Contact, Transaction, Proof, AuditLog)
│   ├── persistence/        # Database layer (DatabaseManager, DAOs)
│   ├── service/            # Business logic (ContactService, TransactionService, etc.)
│   │   ├── ocr/           # OCR service interfaces and stubs
│   │   └── stt/           # Speech-to-Text service interfaces and stubs
│   ├── util/              # Utilities (FileUtils, ZipUtils, ImageUtils)
│   └── app/cli/           # CLI application and commands
├── src/main/resources/
│   └── schema.sql         # Database schema
├── data/                  # Runtime data directory (created automatically)
│   ├── udhaar.db         # SQLite database
│   ├── contacts/         # Contact photos
│   └── proofs/           # Transaction proof images
├── backups/              # Backup ZIP files
└── build.gradle.kts      # Build configuration
```

## Quick Start

### Prerequisites

- **Java 21 or higher** (Java 24 also works)
- **Gradle 8.5+** installed system-wide

### Build

**Important**: This project uses local JAR files to bypass SSL issues with Maven Central.

```bash
# Set Java 21 (recommended)
export JAVA_HOME=/Library/Java/JavaVirtualMachines/jdk-21.jdk/Contents/Home

# Build the project
gradle clean build -x test
```

This will:
- Compile all source code using local dependencies from `lib/` directory
- Create a fat JAR in `build/libs/LedgerBook-1.0.0.jar` (14 MB)
- Skip tests (not yet implemented)

**Build Output:**
```
BUILD SUCCESSFUL in 4s
7 actionable tasks: 7 executed
```

### Initialize Database

```bash
java -jar build/libs/LedgerBook-1.0.0.jar init-db
```

**Expected Output:**
```
Database schema initialized successfully at: data/udhaar.db
✓ Database initialized successfully!
```

### Load Sample Data

```bash
java -jar build/libs/LedgerBook-1.0.0.jar sample-data-load
```

**Note**: You may see `getGeneratedKeys()` warnings - this is a known SQLite JDBC limitation, but data is still created successfully.

### Run the Interactive Demo

```bash
./demo.sh
```

This walks through all features step-by-step.

## CLI Commands

### Contact Management

**Add a contact:**
```bash
java -jar build/libs/LedgerBook-1.0.0-all.jar add-contact \
  --name "John Doe" \
  --phone "9876543210" \
  --photo /path/to/photo.jpg
```

**List all contacts:**
```bash
java -jar build/libs/LedgerBook-1.0.0-all.jar list-contacts
```

**List including archived contacts:**
```bash
java -jar build/libs/LedgerBook-1.0.0-all.jar list-contacts --include-archived
```

### Transaction Management

**Add a BORROW transaction (customer takes credit):**
```bash
java -jar build/libs/LedgerBook-1.0.0-all.jar add-transaction \
  --contact-id 1 \
  --type BORROW \
  --amount 500 \
  --note "Groceries purchase"
```

**Add a DEPOSIT transaction (customer pays back):**
```bash
java -jar build/libs/LedgerBook-1.0.0-all.jar add-transaction \
  --contact-id 1 \
  --type DEPOSIT \
  --amount 200 \
  --note "Partial payment"
```

### Photo Proof Workflow

**Attach proof to a transaction:**
```bash
java -jar build/libs/LedgerBook-1.0.0-all.jar attach-proof \
  --transaction-id 1 \
  --image /path/to/receipt.jpg \
  --by customer
```

This sets the transaction status to PENDING and reverts any balance changes.

**List pending transactions:**
```bash
java -jar build/libs/LedgerBook-1.0.0-all.jar list-pending
```

**Confirm a pending transaction:**
```bash
java -jar build/libs/LedgerBook-1.0.0-all.jar confirm \
  --transaction-id 1 \
  --by shopkeeper
```

**Reject a pending transaction:**
```bash
java -jar build/libs/LedgerBook-1.0.0-all.jar reject \
  --transaction-id 1 \
  --by shopkeeper
```

### Backup & Restore

**Export backup:**
```bash
java -jar build/libs/LedgerBook-1.0.0-all.jar export-backup \
  --output backups/my-backup.zip
```

**Restore from backup:**
```bash
java -jar build/libs/LedgerBook-1.0.0-all.jar restore-backup \
  --input backups/my-backup.zip
```

⚠️ **Warning**: Restore will replace all existing data. A backup of the current state is created automatically before restoring.

## Testing

### Run all tests:
```bash
./gradlew test
```

### View test coverage report:
```bash
./gradlew jacocoTestReport
open build/reports/jacoco/test/html/index.html
```

## OCR and Speech-to-Text Integration

The application includes pluggable interfaces for OCR and Speech-to-Text functionality:

### OCR Integration

1. **Using Tesseract (Recommended for Desktop)**:
   - Add dependency to `build.gradle.kts`:
     ```kotlin
     implementation("net.sourceforge.tess4j:tess4j:5.7.0")
     ```
   - Download Tesseract data files from https://github.com/tesseract-ocr/tessdata
   - Implement `OCRService` interface in a new class
   - Update `ProofService` to use your implementation

2. **Current Implementation**: Uses `OcrStub` which returns empty string

### Speech-to-Text Integration

1. **Using Vosk (Recommended)**:
   - Add dependency to `build.gradle.kts`:
     ```kotlin
     implementation("com.alphacephei:vosk:0.3.45")
     ```
   - Download Vosk model from https://alphacephei.com/vosk/models
   - Implement `SpeechToTextService` interface
   - See `VoskAdapter.java` for example code

2. **Current Implementation**: Uses `SttStub` which returns test phrases

## Known Limitations

1. **Single-User**: Designed for single-user CLI usage, not multi-user concurrent access
2. **SQLite Concurrency**: SQLite's locking mechanism limits concurrent writes
3. **No Authentication**: No user authentication or authorization
4. **Local Only**: No cloud sync or multi-device support
5. **OCR/STT Stubs**: Real ML models not included (integration documented)
6. **CLI Only**: No GUI - terminal-based interface only (mobile/web GUI planned for future)
7. **getGeneratedKeys() Warning**: SQLite JDBC driver shows warnings for `getGeneratedKeys()` but data is created successfully
8. **SSL Workaround**: Uses local JAR files instead of Maven Central due to SSL issues during development
9. **No Unit Tests**: Test framework configured but tests not yet implemented

## Development

### Code Structure

- **Domain Models**: POJOs with builder pattern
- **Persistence Layer**: DAO pattern with JDBC
- **Service Layer**: Business logic with audit logging
- **CLI Layer**: Picocli commands

### Adding New Commands

1. Create a new class in `com.udhaar.app.cli.commands`
2. Annotate with `@Command`
3. Implement `Runnable`
4. Add to `UdhaarCli` subcommands list

### Database Migrations

Schema version is tracked in `schema_version` table. For future migrations:
1. Create new SQL script with version number
2. Update `DatabaseManager` to apply migrations
3. Increment version in `schema_version` table

## License

MIT License - see LICENSE file for details

## Troubleshooting

### "getGeneratedKeys() not implemented" Warning

**Symptom:**
```
java.sql.SQLFeatureNotSupportedException: not implemented by SQLite JDBC driver
```

**Solution:** This is a known limitation of SQLite JDBC driver. The warning is non-blocking - data is still being created successfully. You can verify by running:
```bash
sqlite3 data/udhaar.db "SELECT * FROM contacts;"
```

### Build Fails with SSL Errors

**Symptom:**
```
(bad_record_mac) Tag mismatch
```

**Solution:** The project is already configured to use local JAR files in the `lib/` directory. Ensure all JAR files are present:
```bash
ls -lh lib/
# Should show: sqlite-jdbc, picocli, gson, slf4j-api, slf4j-simple
```

### "No suitable driver found for jdbc:sqlite"

**Symptom:**
```
No suitable driver found for jdbc:sqlite:data/udhaar.db
```

**Solution:** Rebuild the project to ensure SQLite JDBC driver is included in the fat JAR:
```bash
gradle clean build -x test
```

## Support

For issues or questions, please refer to the [ANTIGRAVITY_RUNBOOK.md](ANTIGRAVITY_RUNBOOK.md) for detailed implementation notes and troubleshooting.