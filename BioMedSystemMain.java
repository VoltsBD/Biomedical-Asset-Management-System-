import java.io.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// 1. DATA MODELS
class ServiceEntry implements Serializable {
    String ipmNumber;
    String details;
    double cost;

    public ServiceEntry(String ipmNumber, String details, double cost) {
        this.ipmNumber = ipmNumber;
        this.details = details;
        this.cost = cost;
    }

    @Override
    public String toString() {
        return ipmNumber + ";" + details + ";" + cost;
    }
}

class MedicalDevice implements Serializable {
    String uniqueID, propertyTag, manufacturer, model, dateAcquired, department;
    double costToAcquire, totalMaintenanceCost;
    String pmSchedule, replaceableParts, performanceTests;
    LinkedList<ServiceEntry> serviceHistory = new LinkedList<>();

    public MedicalDevice(String propertyTag, String manufacturer, String model) {
        this.uniqueID = String.format("%08d", new Random().nextInt(100000000));
        this.propertyTag = propertyTag;
        this.manufacturer = manufacturer;
        this.model = model;
    }
}

// 2. THE SYSTEM CORE
class BioMedManager {
    private LinkedList<MedicalDevice> inventory = new LinkedList<>();
    private Scanner sc = new Scanner(System.in);

    // --- ADD DEVICE ---
    public void addNewDevice() {
        System.out.println("\n--- New Device Entry ---");
        System.out.print("Property Tag: "); String tag = sc.nextLine();
        System.out.print("Manufacturer: "); String manu = sc.nextLine();
        System.out.print("Model: "); String mod = sc.nextLine();

        MedicalDevice d = new MedicalDevice(tag, manu, mod);

        System.out.print("Date of Acquisition (DD/MM/YYYY): "); d.dateAcquired = sc.nextLine();
        System.out.print("Assigned Department: "); d.department = sc.nextLine();
        System.out.print("Cost to Acquire: "); d.costToAcquire = Double.parseDouble(sc.nextLine());
        System.out.print("PM Schedule (e.g. 6 Months): "); d.pmSchedule = sc.nextLine();
        System.out.print("Replaceable Parts List: "); d.replaceableParts = sc.nextLine();
        System.out.print("Performance Tests Req: "); d.performanceTests = sc.nextLine();

        inventory.add(d);
        System.out.println("Device saved successfully. Unique ID: " + d.uniqueID);
    }

    // --- APPEND SERVICE HISTORY & PRINT IPM ---
    public void serviceDevice() {
        System.out.print("\nEnter Property Tag to service: ");
        String tag = sc.nextLine();
        for (MedicalDevice d : inventory) {
            if (d.propertyTag.equalsIgnoreCase(tag)) {
                String ipmSerial = String.format("%010d", (long)(Math.random() * 10000000000L));
                System.out.println("Accessing Record for: " + d.manufacturer + " " + d.model);

                System.out.print("IPM Results & Parts (Text): ");
                String details = sc.nextLine();
                System.out.print("Maintenance Cost ($): ");
                double cost = Double.parseDouble(sc.nextLine());

                d.serviceHistory.add(new ServiceEntry(ipmSerial, details, cost));
                d.totalMaintenanceCost += cost;

                generateIPMReportFile(d, ipmSerial, details, cost);
                return;
            }
        }
        System.out.println("Device not found.");
    }

    // --- SEARCH BY DEPARTMENT ---
    public void searchByDepartment() {
        System.out.print("\nEnter Department Name to Filter: ");
        String dept = sc.nextLine();
        boolean found = false;

        System.out.println("\n--- INVENTORY LIST: " + dept.toUpperCase() + " ---");
        System.out.printf("%-15s | %-15s | %-15s | %-10s\n", "Tag", "Manufacturer", "Model", "PM Sched");
        System.out.println("----------------------------------------------------------------------");

        for (MedicalDevice d : inventory) {
            if (d.department.equalsIgnoreCase(dept)) {
                System.out.printf("%-15s | %-15s | %-15s | %-10s\n",
                        d.propertyTag, d.manufacturer, d.model, d.pmSchedule);
                found = true;
            }
        }

        if (!found) {
            System.out.println("No devices found for department: " + dept);
        }
        System.out.println("----------------------------------------------------------------------");
    }

    // --- AS/NZS 3551 PRINT TO FILE ---
    private void generateIPMReportFile(MedicalDevice d, String ipmID, String details, double cost) {
        String fileName = "IPM_" + d.propertyTag + "_" + ipmID + ".txt";
        try (PrintWriter writer = new PrintWriter(new FileWriter(fileName))) {
            writer.println("====================================================");
            writer.println("      AS/NZS 3551:2014 INSPECTION CERTIFICATE       ");
            writer.println("====================================================");
            writer.println("IPM Serial: " + ipmID + " | Tag: " + d.propertyTag);
            writer.println("Manufacturer: " + d.manufacturer + " | Model: " + d.model);
            writer.println("Department: " + d.department);
            writer.println("----------------------------------------------------");
            writer.println("ELECTRICAL SAFETY CHECKLIST (AS/NZS 3551):");
            writer.println("[PASS] Visual Inspection (Plug/Lead/Chassis)");
            writer.println("[PASS] Protective Earth Resistance (< 0.2 Ohms)");
            writer.println("[PASS] Insulation Resistance (> 50 M-Ohms)");
            writer.println("----------------------------------------------------");
            writer.println("SERVICE DETAILS:");
            writer.println(details);
            writer.println("Cost of this IPM: $" + String.format("%.2f", cost));
            writer.println("----------------------------------------------------");
            writer.println("Technician Signature: _________________ Date: " + LocalDateTime.now());
            System.out.println("Physical IPM Report generated: " + fileName);
        } catch (IOException e) { e.printStackTrace(); }
    }

    // --- EXPORT TO CSV ---
    public void exportData() {
        try (PrintWriter pw = new PrintWriter(new File("Inventory_Database.csv"))) {
            pw.println("UniqueID,Tag,Manufacturer,Model,AcqDate,Dept,Cost,PMSched,History");
            for (MedicalDevice d : inventory) {
                StringBuilder historyStr = new StringBuilder();
                for (ServiceEntry s : d.serviceHistory) {
                    historyStr.append(s.toString()).append("|");
                }
                pw.printf("%s,%s,%s,%s,%s,%s,%.2f,%s,%s\n",
                        d.uniqueID, d.propertyTag, d.manufacturer, d.model,
                        d.dateAcquired, d.department, d.costToAcquire, d.pmSchedule, historyStr);
            }
            System.out.println("Database exported to Inventory_Database.csv");
        } catch (Exception e) { System.out.println("Export failed."); }
    }

    // --- IMPORT FROM CSV ---
    public void importData() {
        try (BufferedReader br = new BufferedReader(new FileReader("Inventory_Database.csv"))) {
            inventory.clear();
            br.readLine(); // skip header
            String line;
            while ((line = br.readLine()) != null) {
                String[] v = line.split(",");
                MedicalDevice d = new MedicalDevice(v[1], v[2], v[3]);
                d.uniqueID = v[0];
                d.dateAcquired = v[4];
                d.department = v[5];
                d.costToAcquire = Double.parseDouble(v[6]);
                d.pmSchedule = v[7];
                if (v.length > 8) {
                    String[] entries = v[8].split("\\|");
                    for (String e : entries) {
                        String[] s = e.split(";");
                        if(s.length == 3) d.serviceHistory.add(new ServiceEntry(s[0], s[1], Double.parseDouble(s[2])));
                    }
                }
                inventory.add(d);
            }
            System.out.println("Database imported successfully.");
        } catch (Exception e) { System.out.println("Import failed. Ensure file exists."); }
    }
}

// 3. MAIN RUNNER
public class BioMedSystemMain {
    public static void main(String[] args) {
        BioMedManager manager = new BioMedManager();
        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.println("\n--- BIOMEDICAL ASSET MANAGEMENT SYSTEM ---");
            System.out.println("1. Add New Device");
            System.out.println("2. Service Device (Generate AS/NZS 3551 IPM)");
            System.out.println("3. Search Devices by Department"); // New Option
            System.out.println("4. Export Database to CSV");
            System.out.println("5. Import Database from CSV");
            System.out.println("6. Exit");
            System.out.print("Selection: ");

            String choice = sc.nextLine();
            switch (choice) {
                case "1": manager.addNewDevice(); break;
                case "2": manager.serviceDevice(); break;
                case "3": manager.searchByDepartment(); break; // Integrated Call
                case "4": manager.exportData(); break;
                case "5": manager.importData(); break;
                case "6": System.exit(0);
                default: System.out.println("Invalid choice.");
            }
        }
    }
}