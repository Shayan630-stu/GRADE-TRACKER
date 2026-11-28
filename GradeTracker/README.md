# Student Grade Tracker (Java Swing GUI)

A professional desktop application to input and manage student grades.

## Features
- Add, update and delete students (ID, name and marks in 5 subjects)
- Automatic **total, average %, grade** (A+ to F) for every student
- **Class average, highest and lowest** scores shown on dashboard cards
- Data stored in an `ArrayList<Student>`
- Searchable and sortable table (click any column header to sort)
- **Analytics tab** with charts: subject-wise average and grade distribution
- **Summary report** of all students (ranked) with option to save as `.txt`
- Save / Open data as **CSV** files
- Input validation and confirmation dialogs

## Project Structure
```
GradeTracker/
├── src/
│   ├── Main.java              # Entry point
│   ├── MainFrame.java         # Main GUI window
│   ├── Student.java           # Model class
│   ├── GradeManager.java      # ArrayList storage + calculations + CSV + report
│   ├── StudentTableModel.java # Table data model
│   ├── ReportDialog.java      # Summary report window
│   ├── BarChart.java          # Custom chart component
│   ├── StatCard.java          # Dashboard card component
│   ├── FlatButton.java        # Styled button
│   └── Theme.java             # Colours and fonts
├── data/sample_students.csv   # Sample data (File > Open CSV)
├── run.bat                    # Windows: compile and run
└── run.sh                     # Mac / Linux: compile and run
```

## Requirements
JDK 17 or newer (JDK 21 recommended). Check with `javac --version`.

Install on Windows from the terminal:
```
winget install -e --id Microsoft.OpenJDK.21
```
Close and reopen the terminal afterwards.

## How to Run
**Windows:** double-click `run.bat`, or in the terminal:
```
javac -d out src\*.java
java -cp out Main
```
**VS Code:** install the "Extension Pack for Java", open the `GradeTracker` folder,
open `src/Main.java` and click **Run** above `main`.

## How to Use
1. Click **File > Load Sample Data** to see the app with example students.
2. Fill in the form on the left and press **Add**.
3. Click a row in the table to edit it, then press **Update**, or **Delete** to remove it.
4. Use the **Search** box to filter by ID or name.
5. Open the **Analytics** tab for charts.
6. **Summary Report** (top right) shows the full ranked report.

## Grading Scale
| Average | Grade |
|---------|-------|
| 90+ | A+ |
| 80-89 | A |
| 70-79 | B |
| 60-69 | C |
| 50-59 | D |
| below 50 | F (fail) |

To change subjects or the pass mark, edit the constants at the top of `Student.java`.
