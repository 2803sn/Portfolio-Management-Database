# Stock-Management-Database

This database allows users to store and to keep track their personal stock investments and portfolio(s). Users can add themselves to the database, as well as creating their portfolios in the data base.

This is a desktop stock portfolio management app built with Java Swing and JDBC, connected to a PostgreSQL database('PortfolioManagement').

##Prerequisites
-Java installed: 'javac' and 'java' that works in terminal. **https://www.java.com/en/download/manual.jsp
-PostgreSQL running locally
** https://www.postgresql.org/download/windows/ (Windows) or https://postgresapp.com/ (Mac)
-PostgreSQL JDBC driver:
**`postgresql-42.7.4.jar`

##Configuration
###1. OS & PostgreSQL Setup

**On Windows:** Install PostgreSQL, make sure the PostgreSQL service is running, and add PostgreSQL's `bin` folder (for example `C:\Program Files\PostgreSQL\16\bin`) to your Windows **Environment Variables -> Path** so `createdb` and `psql` work in Command Prompt or PowerShell.
- **On Mac (Postgres.app users):** Add Postgres to your PATH permanently so you do not have to set it every time you run the database:
Add Postgres to your PATH permanently so you do not have to set it every time you run the database:
```bash
echo 'export PATH="/Applications/Postgres.app/Contents/Versions/latest/bin:$PATH"' >> ~/.zshrc
```
This will add postgres permanetly to your path so that you don't have to add it every time you run this database

###2. Database & Scripts Setup
1. Download the repository files and modify the COPY paths in create-tables.sql to match the directory where the data files are located on your computer.
2. Start and connect to PostgreSQL (PostgreSQL service/pgAdmin on Windows, or Postgres.app on Mac)
3. Create the PortfolioManagement database and run the SQL scripts to set up and populate the tables
 - users
 - investment_goal
 - portfolio
 - stock
 - sector
 - transaction
 - etc
```bash
createdb portfolioManagement
psql -d portfolioManagement -f create-tables.sql
psql -d portfolioManagement -f queries.sql
```
###3. JAVA and JDBC Configuration
1. Open 'Portfolio_Management.java' and update the database connection details at the top of the file to match your local PostgreSQL setup
  - URL
  - username
  - password
2. Make sure the path to 'Postgresql-42.7.4.jar' is valid
  - place it in the project folder or update the -cp path when running

## How to Compile and Run
Open VS code, open project folder and open Command Prompt,navigate to the project folder containing Portfolio_Management.java, and Run:

OR

Open Powershell, go to the project folder and run:
**On Mac/Linux:
**On Windows:
```
javac -cp ".;postgresql-42.7.4.jar" Portfolio_Management.java
java -cp ".;postgresql-42.7.4.jar" Portfolio_Management
```
**On Mac/Linux:
```
javac -cp ".:postgresql-42.7.4.jar" Portfolio_Management.java
java -cp ".:postgresql-42.7.4.jar" Portfolio_Management
```

