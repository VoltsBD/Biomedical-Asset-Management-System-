User Manual: Biomedical Asset Management System (BAMS)
1. Introduction
The Biomedical Asset Management System (BAMS) is a specialized Java-based utility designed for Biomedical Engineering departments to maintain rigorous inventory records and compliance documentation. The software streamlines the generation of AS/NZS 3551:2014 Inspection and Preventive Maintenance (IPM) reports.
________________________________________
2. Getting Started
System Requirements
•	Java Runtime Environment (JRE): Version 8 or higher.
•	Operating System: Windows, macOS, or Linux (Terminal/Command Prompt access required).
•	Storage: Permissions to read/write files in the local directory for CSV and TXT generation.
Installation & Launch
1.	Save the source code as BioMedSystemMain.java.
2.	Open your terminal and navigate to the folder.
3.	Compile the program: javac BioMedSystemMain.java
4.	Launch the application: java BioMedSystemMain
________________________________________
3. Operational Guide
3.1 Adding a New Device (Option 1)
Use this module to register new equipment into the hospital database.
•	Property Tag: Enter the unique hospital asset sticker number.
•	PM Schedule: Define the frequency (e.g., "6 Months" or "Annual").
•	Replaceable Parts: List common consumables (e.g., "Filters, Lead-acid battery").
3.2 Servicing & IPM Generation (Option 2)
This is the core compliance feature.
1.	Enter the Property Tag of the device you are testing.
2.	The system generates a 10-digit unique IPM Serial Number.
3.	Input the test results (e.g., "Earth Res: 0.15 Ohm, Passed").
4.	Output: The system automatically creates a .txt file named IPM_[Tag]_[Serial].txt containing a formatted AS/NZS 3551 certificate ready for printing.
3.3 Searching by Department (Option 3)
Quickly view all assets assigned to a specific ward (e.g., ICU, Radiology, ED). This helps in planning "ward sweeps" for scheduled maintenance.
3.4 Data Persistence (Options 4 & 5)
•	Export: Saves the entire LinkedList structure, including nested service histories, into Inventory_Database.csv. This file can be opened in Excel for auditing.
•	Import: Reloads a previous database from the CSV file. Note: Ensure the Inventory_Database.csv is in the same folder as the program.
________________________________________
4. Technical Reference: Data Structure
The system uses a hierarchical Linked List architecture to ensure efficient memory usage as the service history grows over the life of the medical device.
Level	Component	Description
Primary	LinkedList<MedicalDevice>	The master list containing all equipment entries.
Secondary	LinkedList<ServiceEntry>	A nested list inside each device containing every IPM performed on it.
________________________________________
5. Troubleshooting & FAQ
•	"Device Not Found": Ensure the Property Tag matches exactly (the system is case-insensitive, but check for leading/trailing spaces).
•	"Import Failed": Ensure the CSV file is not currently open in Excel, as this may lock the file and prevent the program from reading it.
•	Printing Reports: The generated .txt files use standard ASCII formatting. Open them in Notepad or TextEdit and select "Fixed Width" fonts (like Courier) for the best alignment.
________________________________________
6. Regulatory Compliance Note
This software is a tool for documentation. Successful generation of an IPM sheet does not replace the physical testing required by a calibrated Electrical Safety Analyzer as per AS/NZS 3551 standards.
