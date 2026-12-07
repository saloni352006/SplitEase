# SplitEase – Collaborative Split-Expense Utility

## 1. Project Overview
SplitEase is a web-based expense management application developed using Java and Spring Boot. It helps users manage shared expenses, divide bills among group members, and track individual balances.

## 2. Features
- User Registration and Login
- Secure Password Encryption using BCrypt
- Create Expense Groups
- Add Members to Groups
- Add and Manage Expenses
- Equal Expense Splitting
- Custom Expense Splitting
- Individual Balance Calculation
- Settlement Suggestions
- Payment Tracking (Paid/Unpaid)
- Edit and Delete Expenses
- Logout Functionality

## 3. Technologies Used

| Technology | Purpose |
|---|---|
| Java | Programming Language |
| Spring Boot | Backend Framework |
| Spring MVC | Web Application Handling |
| Spring Data JPA | Database Operations |
| MySQL | Database |
| Thymeleaf | Dynamic Web Pages |
| HTML | Page Structure |
| CSS | Styling |
| JavaScript | Client-side Functionality |
| Bootstrap | Responsive UI |
| Maven | Project Build Tool |
| Git | Version Control |

## 4. System Requirements
- Java Development Kit (JDK)
- MySQL Server
- MySQL Workbench
- Visual Studio Code or IntelliJ IDEA
- Web Browser

## 5. Database
Database Name: `split_expense_db`

The application uses MySQL to store user accounts, expense groups, members, expenses, and payment records.

## 6. How to Run the Project

1. Start MySQL Server.
2. Open the project folder in the terminal.
3. Configure database credentials in `application.properties`.
4. Run the following command:

```bash
.\mvnw.cmd spring-boot:run
```

5. Open the browser and visit:

```text
http://localhost:8080
```

## 7. Main Modules
- User Management
- Group Management
- Expense Management
- Expense Splitting
- Balance Management
- Payment Tracking

## 8. Project Objective
The main objective of SplitEase is to simplify shared expense management by providing transparent expense division, balance calculation, and payment tracking among group members.

## 9. Future Enhancements
- Online Payment Gateway Integration
- Email Notifications
- Expense Reports and Charts
- Mobile Application Support

## 10. Conclusion
SplitEase provides a simple and efficient way to manage group expenses, calculate balances, and track payments. It reduces manual calculations and makes shared expense management easier.
