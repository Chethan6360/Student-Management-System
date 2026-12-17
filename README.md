# Student Management

Requirements: JDK 17, Maven 3.9+, MySQL 8, Apache Tomcat 10.1, internet for Maven dependencies and React CDN.

1. Run database.sql in MySQL Workbench.
2. Set DB_USER and DB_PASSWORD in the terminal that will start Tomcat. Windows PowerShell: `$env:DB_USER="root"` and `$env:DB_PASSWORD="your_password"`. Linux/macOS: `export DB_USER=root DB_PASSWORD=your_password`.
3. Open this project folder in a terminal and run `mvn clean package`.
4. Copy `target/student-management.war` into Tomcat's `webapps` directory.
5. Start Tomcat from the same environment: Windows PowerShell `& "C:/path/to/tomcat/bin/catalina.bat" run`; Linux/macOS `/path/to/tomcat/bin/catalina.sh run`.
6. Open http://localhost:8080/student-management/ in a browser.
7. Add, search, edit and delete records to test. Enter marks and attendance from 0 to 100. Grade thresholds are A=90, B=75, C=50, otherwise D.

This is a local learning demo, not production software. No login or access control. Uses a single table for simplicity; separate course/member/history tables are future enhancements. React uses CDN scripts, no Node build required.
