# Pilot Metrics Collection Template

## Overview
This document provides templates for collecting metrics during the Udhaar Ledger Assistant pilot program.

## Daily Usage Metrics

### CSV Format
```csv
Date,Shopkeeper_ID,Shopkeeper_Name,Transactions_Created,Proofs_Attached,Confirmations,Rejections,Backups_Created,Active_Contacts,Total_Balance
2025-01-15,SK001,Mohan's Kirana,12,10,8,1,1,45,₹15000
2025-01-15,SK002,Rita Medical,8,7,6,0,0,32,₹8500
```

### Fields Description
- **Date**: Date of data collection (YYYY-MM-DD)
- **Shopkeeper_ID**: Unique identifier for shopkeeper
- **Shopkeeper_Name**: Name of the shop/shopkeeper
- **Transactions_Created**: Number of new transactions created
- **Proofs_Attached**: Number of proofs attached to transactions
- **Confirmations**: Number of pending transactions confirmed
- **Rejections**: Number of pending transactions rejected
- **Backups_Created**: Number of backups created
- **Active_Contacts**: Number of non-archived contacts
- **Total_Balance**: Sum of all outstanding balances

## Weekly Feedback Survey

### Questions
1. **Ease of Use** (1-5 scale):
   - How easy is it to use the CLI commands?
   - Did you face any difficulties?

2. **Reliability** (1-5 scale):
   - Did the application crash or have errors?
   - Were you able to recover from any issues?

3. **Feature Satisfaction**:
   - Which features do you use most?
   - Which features are missing or need improvement?

4. **Proof Workflow**:
   - How often do customers attach proofs?
   - How many disputes have you had?
   - Does the proof system help resolve disputes?

5. **Performance**:
   - Is the application fast enough?
   - Any lag or delays?

6. **Overall Satisfaction** (1-5 scale):
   - Would you recommend this to other shopkeepers?
   - Will you continue using it after the pilot?

## Incident Log

### CSV Format
```csv
Date,Time,Shopkeeper_ID,Incident_Type,Description,Severity,Resolution,Resolved_Date
2025-01-15,14:30,SK001,Error,Database locked error,Medium,Restart application,2025-01-15
2025-01-16,10:15,SK003,Bug,Photo not displaying,Low,Update to v1.0.1,2025-01-17
```

### Incident Types
- **Error**: Application error or crash
- **Bug**: Unexpected behavior
- **Data Loss**: Lost transactions or contacts
- **Performance**: Slow or unresponsive
- **User Error**: Misunderstanding of feature
- **Feature Request**: New feature suggestion

### Severity Levels
- **Critical**: Data loss, application unusable
- **High**: Major feature broken, workaround exists
- **Medium**: Minor feature broken, doesn't block usage
- **Low**: Cosmetic issue, minor inconvenience

## Retention Metrics

### Weekly Active Users
```csv
Week,Total_Shopkeepers,Active_Users,Retention_Rate,Avg_Transactions_Per_User,Avg_Proofs_Per_User
Week_1,15,15,100%,45,38
Week_2,15,14,93%,52,45
Week_3,15,13,87%,48,41
Week_4,15,14,93%,55,50
```

## Transaction Analysis

### Transaction Type Distribution
```csv
Week,Total_Transactions,BORROW_Count,DEPOSIT_Count,BORROW_Amount,DEPOSIT_Amount,Net_Credit_Extended
Week_1,680,420,260,₹125000,₹85000,₹40000
Week_2,750,450,300,₹145000,₹105000,₹40000
```

### Proof Attachment Rate
```csv
Week,Transactions_With_Proof,Transactions_Without_Proof,Proof_Attachment_Rate,Avg_Confirmation_Time_Hours
Week_1,612,68,90%,4.5
Week_2,690,60,92%,3.8
```

## Success Criteria Tracking

| Metric | Target | Week 1 | Week 2 | Week 3 | Week 4 | Status |
|--------|--------|--------|--------|--------|--------|--------|
| Daily Usage Rate | 80% | 100% | 93% | 87% | 93% | ✅ |
| Proof Attachment Rate | 90% | 90% | 92% | 91% | 94% | ✅ |
| Disputed Transactions | <5% | 2% | 3% | 2% | 1% | ✅ |
| Data Loss Incidents | 0 | 0 | 0 | 0 | 0 | ✅ |
| Avg Transactions/Week | 50+ | 45 | 52 | 48 | 55 | ✅ |

## Feedback Collection Methods

### 1. In-Person Interviews
- Weekly 15-minute check-ins
- Record notes in feedback log
- Capture screenshots of issues

### 2. WhatsApp Group
- Create pilot group for quick questions
- Share tips and best practices
- Collect spontaneous feedback

### 3. Usage Data Export
- Weekly export of audit logs
- Analyze transaction patterns
- Identify power users and inactive users

## Data Analysis

### Key Questions to Answer
1. What is the average time from transaction creation to confirmation?
2. What percentage of transactions are disputed?
3. How many backups are created per week?
4. What is the average outstanding balance per contact?
5. Which CLI commands are used most frequently?
6. What is the average number of contacts per shopkeeper?
7. What is the ratio of BORROW to DEPOSIT transactions?
8. How long do shopkeepers typically use the app each day?

## Reporting Schedule

- **Daily**: Collect usage metrics
- **Weekly**: Conduct feedback surveys, analyze trends
- **Bi-weekly**: Review incidents, update documentation
- **Monthly**: Comprehensive report with recommendations

## Contact Information

**Pilot Coordinator**: [Name]
**Email**: [Email]
**Phone**: [Phone]
**Support Hours**: 9 AM - 6 PM IST
