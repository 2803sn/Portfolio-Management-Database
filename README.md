# Portfolio-Management-Database

This database allows users to store and to keep track their personal stock investments and portfolio(s). Users can add themselves to the database, as well as creating their portfolios in the data base.

HOW TO USE:

1) Download https://www.java.com/en/download/help/mac_install.html and https://postgresapp.com/
2)  Add postgres to your path before running the database. You can use this code: echo 'export PATH="/Applications/Postgres.app/Contents/Versions/latest/bin:$PATH"' >> ~/.zshrc

This will add postgres permanetly to your path so that you don't have to add it every time you run this database

3) Download the files in the repository and modify the COPY paths in the create-tables.sql file to match the your directory (of where these files are located in your computer)

4) Connect to the Postgress app

5) 1. Create the data base
ex. createdb portfolioDB

6. Run create table script 
ex. psql -d portfolioManagement -f create-tables.sql  

7. Run queries script (only need to run query 1 and 7 to calculate and load total_value and percent_return onto the portfolio table)
ex. psql -d portfolioManagement -f queries.sql

9.  Launch the java gui file: 
ex. javac -cp .:postgresql-42.7.4.jar Portfolio_Management.java
ex. java -cp .:postgresql-42.7.4.jar Portfolio_Management

