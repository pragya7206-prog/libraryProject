# Library Management System

A console-based Java and MySQL Library Management System that lets you browse books, issue them to members, check dues via a stored procedure, and keep a running log in `library_logs.txt`—built with JDBC, OOP (`Book` extending `Item`), and parameterized queries.

## Features
- **Fetch Available Books:** View all books and their available copies.
- **Issue Book:** Record a new book borrowing with an automatic 14-day due date.
- **Check Member Dues:** Call the `GetMemberDues` MySQL stored procedure to see unpaid fines.
- **Activity Logging:** Logs all actions to `library_logs.txt`.

## Requirements
- Java (JDK)
- MySQL Server (`library_management` database)
- MySQL JDBC Driver (`mysql-connector-j-26.7.0.jar`) 
