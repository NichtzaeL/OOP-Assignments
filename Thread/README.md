# Thread and Database in Java

A simple Java Swing app to manage student data (CRUD) with MySQL. Database work runs on a separate thread so the UI never freezes.

Made by Tania (NIM YOUR_NIM_HERE) for PBO-12, Java Multithreading, Java Database Connection & Package.

## Features

- Create, read, update, and delete students
- DAO layer using Connection, PreparedStatement, transaction (commit and rollback), and ResultSet
- Every DB call runs on a background thread, then the UI is updated with `SwingUtilities.invokeLater`
- Buttons get disabled while saving and the status label shows "Saving..."

## Project Structure

```
src/
  dao/
    DBConnection.java
    StudentDAO.java
  model/
    Student.java
  ui/
    MainFrame.java
  SQL.sql
lib/
  mysql-connector-java-8.0.18.jar
```

Or from the terminal on Windows.

```
javac -cp "lib/*" -d bin src/dao/*.java src/model/*.java src/ui/*.java
java -cp "bin;lib/*" ui.MainFrame
```

## How It Works

### DAO

`StudentDAO` holds all the SQL. Insert, update, and delete use a PreparedStatement inside a transaction, so if something fails it rolls back. `findAll` reads rows with a ResultSet.

### Thread pattern

Every button click follows this flow.

```
click handler -> disable buttons + show "Saving..." -> DB on a thread -> invokeLater -> update UI
```

```java
setBusy(true, "Saving...");
new Thread(() -> {
    task.run();
    SwingUtilities.invokeLater(() -> {
        setBusy(false, "Done");
        loadData();
    });
}).start();
```

The DB call stays off the Event Dispatch Thread, and Swing components are only touched inside `invokeLater`.

### Using the app

- Fill in NIM and Name, then click Save to add a student
- Click a row in the table to load it into the fields, edit it, then click Update
- Select a row and click Delete to remove it

## Screenshots

Main window

![Main window](main.png)

After state

![Saving](saving.png)