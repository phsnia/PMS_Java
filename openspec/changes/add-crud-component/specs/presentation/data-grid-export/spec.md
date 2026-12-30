# Spec Delta

## Purpose

Lets users take the rows of a data grid out of the application as a CSV file, an Excel file or a printout, with the columns and rows they see.

## ADDED Requirements

### Requirement: Export menu
A data grid SHALL offer an export button in its toolbar with the entries CSV, Excel and print. Application code SHALL be able to remove each entry, and the button SHALL disappear when no entry is left. The menu SHALL state how many rows will be exported and whether they are the selected ones. Application code SHALL also be able to start each export without the toolbar.

#### Scenario: Default menu
- **WHEN** the user opens the export menu of a grid with 25 rows and no selection
- **THEN** it offers CSV, Excel and print, and states that 25 rows will be exported

#### Scenario: Print removed
- **WHEN** application code removes the print entry
- **THEN** the menu offers only CSV and Excel

#### Scenario: Everything removed
- **WHEN** application code removes all three entries
- **THEN** the toolbar has no export button

### Requirement: Exported columns
An export SHALL contain the visible columns in the order in which they are shown. Application code SHALL be able to exclude a column from every export, to include hidden columns, or to name the exact columns and their order. Naming the columns SHALL override the other two options. An unknown name SHALL be rejected. Checkboxes for selection SHALL NOT be exported.

#### Scenario: Hidden column
- **WHEN** the user hides the column "Year" and exports
- **THEN** the file has no column "Year"

#### Scenario: Hidden columns included
- **WHEN** hidden columns are included and one of them is excluded from exports
- **THEN** the file contains every column except the excluded one

#### Scenario: Exact columns
- **WHEN** application code names the columns "Year" and "Title"
- **THEN** the file contains exactly these two, with "Year" first

### Requirement: Exported rows
An export SHALL contain the selected rows if there are any, and otherwise all rows that match the search, on every page. The rows SHALL be in the order of the active sorting. Application code SHALL be able to choose the current page, the matching rows or all rows instead, or to supply its own rows.

#### Scenario: Search on several pages
- **WHEN** 30 of 100 rows match the search, the page size is 10 and nothing is selected
- **THEN** the export contains these 30 rows in the shown order

#### Scenario: Selection
- **WHEN** three rows on two pages are selected with checkboxes
- **THEN** the export contains exactly these three rows

#### Scenario: Current page
- **WHEN** application code chooses the current page
- **THEN** the export contains only the rows on that page, whether they are selected or not

#### Scenario: Nothing to export
- **WHEN** no row matches the search
- **THEN** the file contains only the column titles

### Requirement: CSV files
A CSV export SHALL be encoded as UTF-8 and SHALL write each value as the grid formats it. Application code SHALL be able to set the file name, the delimiter (a comma by default), a byte order mark (off by default) and whether the column titles are written (on by default). Values that contain the delimiter, quotes or line breaks SHALL be quoted.

#### Scenario: Vietnamese text for Excel
- **WHEN** the byte order mark is turned on and a title contains "Phòng đôi"
- **THEN** Excel opens the file with the text shown correctly

#### Scenario: Semicolon
- **WHEN** the delimiter is a semicolon and a value contains one
- **THEN** that value is quoted and stays in one column

### Requirement: Formulas in CSV files
A CSV export SHALL by default put an apostrophe before text that a spreadsheet would run as a formula, that is text starting with `=`, `+`, `-`, `@`, a tab or a carriage return. This SHALL also apply to column titles. Numbers SHALL stay unchanged. Application code SHALL be able to turn this off.

#### Scenario: Text that looks like a formula
- **WHEN** a guest name is `=1+2`
- **THEN** the file contains `'=1+2`

#### Scenario: Negative number
- **WHEN** a numeric column contains -5
- **THEN** the file contains `-5`

### Requirement: Excel files
An Excel export SHALL write an `.xlsx` file with one sheet. Numbers SHALL be numbers in the sheet, also when the grid formats them, so that they can be added up. A number that Excel cannot store exactly SHALL be written as text. All other values SHALL be text as the grid formats them, and text SHALL never be run as a formula.

#### Scenario: Prices
- **WHEN** the grid shows the price 1200000 as "1.200.000 ₫"
- **THEN** the cell contains the number 1200000

#### Scenario: Long identifier
- **WHEN** a numeric identifier has 18 digits
- **THEN** the cell contains all 18 digits as text

### Requirement: Saving a file
CSV and Excel exports SHALL ask where to save and suggest a file name. The export SHALL ask before it replaces a file, and a failed export SHALL leave an existing file unchanged. Writing SHALL NOT block the window, the export button SHALL be disabled meanwhile, and the grid SHALL report the result. The file SHALL contain the rows as they were when the user chose the export.

#### Scenario: Existing file
- **WHEN** the user chooses a file that exists and then cancels
- **THEN** the file is unchanged and nothing is reported as saved

#### Scenario: File opened in another program
- **WHEN** the chosen file is locked by Excel
- **THEN** the grid shows an error, the old file is intact, and the user can export again

#### Scenario: Rows change while saving
- **WHEN** the grid is refreshed while a file is being written
- **THEN** the file contains the rows from before the refresh

### Requirement: Print
A print export SHALL open the print dialog of the system and print the exported rows and columns as a table that fits the page width, with the column titles on every page. It SHALL use dark text on a white background in every theme. Application code SHALL be able to set the title and to hide the page number.

#### Scenario: More rows than one page
- **WHEN** a grid with 200 rows is printed
- **THEN** all 200 rows are printed, not only the current grid page, and each sheet starts with the column titles

#### Scenario: Dark theme
- **WHEN** the grid is printed while a dark theme is active
- **THEN** the paper shows dark text on white

#### Scenario: Nothing to print
- **WHEN** the user prints while no row matches the search
- **THEN** no print dialog opens and the grid says that there are no rows to print

#### Scenario: Print cancelled
- **WHEN** the user cancels the print dialog
- **THEN** nothing is printed and no error is shown
