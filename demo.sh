#!/bin/bash

# Udhaar Ledger Assistant - Demo Script
# This script demonstrates the key features of the application

JAR="build/libs/LedgerBook-1.0.0.jar"

echo "========================================="
echo "Udhaar Ledger Assistant - Demo"
echo "========================================="
echo ""

# Step 1: Show help
echo "1. Showing available commands..."
java -jar $JAR --help
echo ""
read -p "Press Enter to continue..."
echo ""

# Step 2: Initialize database (if not already done)
echo "2. Initializing database..."
java -jar $JAR init-db
echo ""
read -p "Press Enter to continue..."
echo ""

# Step 3: Add contacts
echo "3. Adding sample contacts..."
java -jar $JAR add-contact --name "Rajesh Kumar" --phone "9876543210"
java -jar $JAR add-contact --name "Priya Sharma" --phone "9876543211"
java -jar $JAR add-contact --name "Amit Patel" --phone "9876543212"
echo ""
read -p "Press Enter to continue..."
echo ""

# Step 4: List contacts
echo "4. Listing all contacts..."
java -jar $JAR list-contacts
echo ""
read -p "Press Enter to continue..."
echo ""

# Step 5: Add transactions
echo "5. Adding transactions..."
echo "   - Rajesh borrows ₹500 for groceries"
java -jar $JAR add-transaction --contact-id 1 --type BORROW --amount 500 --note "Groceries purchase"
echo ""
echo "   - Priya borrows ₹300 for medicine"
java -jar $JAR add-transaction --contact-id 2 --type BORROW --amount 300 --note "Medicine from pharmacy"
echo ""
echo "   - Rajesh makes partial payment of ₹200"
java -jar $JAR add-transaction --contact-id 1 --type DEPOSIT --amount 200 --note "Partial payment"
echo ""
read -p "Press Enter to continue..."
echo ""

# Step 6: List contacts again to see updated balances
echo "6. Listing contacts with updated balances..."
java -jar $JAR list-contacts
echo ""
read -p "Press Enter to continue..."
echo ""

# Step 7: View database directly
echo "7. Viewing database contents..."
echo ""
echo "Contacts table:"
sqlite3 data/udhaar.db "SELECT id, name, phone, balance FROM contacts;"
echo ""
echo "Transactions table:"
sqlite3 data/udhaar.db "SELECT id, contact_id, type, amount, status, note FROM transactions;"
echo ""
echo "Audit logs (last 5):"
sqlite3 data/udhaar.db "SELECT action, entity_type, performed_by, timestamp FROM audit_logs ORDER BY timestamp DESC LIMIT 5;"
echo ""
read -p "Press Enter to continue..."
echo ""

# Step 8: Create backup
echo "8. Creating backup..."
java -jar $JAR export-backup --output backups/demo-backup.zip
echo ""

echo "========================================="
echo "Demo Complete!"
echo "========================================="
echo ""
echo "You can now explore the application further:"
echo "  - Try 'java -jar $JAR list-pending' to see pending transactions"
echo "  - Try 'java -jar $JAR --help' to see all commands"
echo "  - Check the 'data/' directory for the database"
echo "  - Check the 'backups/' directory for backup files"
echo ""
