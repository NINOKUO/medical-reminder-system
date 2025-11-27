import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.Comparator; 

/**
 * Base abstract class for all medicines. Handles common properties, 
 * status management (now manually controlled), and dose calculation.
 */
abstract class Medicine {
    private String name;
    private String dosage;
    private String frequency; 
    private LocalDateTime nextTakeTime;
    private LocalDate startDate;
    private long treatmentDurationInDays; 
    
    // Core status flags, now controlled manually by the user
    private boolean isCompleted = false; // True if treatment is finished
    private boolean isActive = true;     // True if the prescription is currently being taken (regardless of completion)

    public static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public Medicine(String name, String dosage, String frequency, LocalDateTime nextTakeTime, long durationDays) {
        this.name = name;
        this.dosage = dosage;
        this.frequency = frequency;
        this.nextTakeTime = nextTakeTime;
        this.startDate = nextTakeTime.toLocalDate(); 
        this.treatmentDurationInDays = durationDays;
        
        // New prescriptions are always active by default.
        this.isActive = true; 
        this.isCompleted = false;
    }

    public static DateTimeFormatter getDateFormatter() {
        return DATE_FORMATTER;
        
    }

    public abstract void take();

    // Treatment duration check is now purely informative, not determinative of status.
    public boolean isDurationExceeded() {
        if (treatmentDurationInDays <= 0) {
            return false;
        }
        LocalDate today = LocalDate.now();
        // Calculate the last day of the treatment
        LocalDate endDate = startDate.plusDays(treatmentDurationInDays - 1); 
        return today.isAfter(endDate);
    }
    
    /**
     * Calculates the next dose time based on the frequency.
     * Note: This method only updates time and does NOT change user-defined status flags.
     */
    public void calculateNextTime() {
        if (isCompleted) {
             System.out.println("\n Cannot calculate next time. Treatment is already marked as COMPLETED.");
             return;
        }
        
        String[] parts = frequency.split(" ");
        if (parts.length != 2) {
            System.out.println("Warning: Invalid frequency format. Cannot calculate next time.");
            return;
        }

        try {
            long value = Long.parseLong(parts[0]);
            String unit = parts[1].toLowerCase();

            Duration duration = switch (unit) {
                case "hours", "hour" -> Duration.ofHours(value);
                case "days", "day" -> Duration.ofDays(value);
                default -> {
                    System.out.println("Warning: Unknown frequency unit '" + unit + "'. Cannot calculate.");
                    yield null;
                }
            };

            if (duration != null) {
                this.nextTakeTime = this.nextTakeTime.plus(duration);
                System.out.println(" Next dose scheduled for: " + this.nextTakeTime.format(FORMATTER));
                
                // Provide a warning if the calculated time is beyond the original duration
                if (isDurationExceeded()) {
                    System.out.println(" *** WARNING: The calculated next dose time is past the original " + treatmentDurationInDays + "-day duration. ***");
                    System.out.println(" *** Please use Option 4 to mark this treatment as COMPLETED if you are finished. ***");
                }
            }
        } catch (NumberFormatException e) {
            System.out.println("Warning: Frequency value is not a number. Cannot calculate next time.");
        }
    }

    // --- Status Setter Methods (Used by Menu 4) ---
    public void setIsCompleted(boolean completed) { 
        this.isCompleted = completed; 
        if (completed) {
             this.isActive = false; // Completed implies inactive
        }
    }
    
    public void setIsActive(boolean active) { 
        this.isActive = active; 
        if (active) {
            this.isCompleted = false; // Active implies not completed
        }
    } 

    // --- Getter Methods ---
    public String getName() { return name; }
    public String getDosage() { return dosage; }
    public String getFrequency() { return frequency; }
    public LocalDateTime getNextTakeTime() { return nextTakeTime; }
    public long getTreatmentDurationInDays() { return treatmentDurationInDays; }
    public boolean getIsCompleted() { return isCompleted; }
    public boolean getIsActive() { return isActive; }
    public LocalDate getStartDate() { return startDate; }
    
    /**
     * Provides a clear status string based on user-set flags.
     */
    public String getStatusDisplay() {
        if (isCompleted) return "COMPLETED (Manual)";
        if (!isActive) return "INACTIVE (Paused)";
        
        // If active and not completed, check duration for context
        if (treatmentDurationInDays > 0 && isDurationExceeded()) {
             return "ACTIVE (Overdue)";
        }
        return "ACTIVE";
    }
    
    public void displayInfo() {
        System.out.println("------------------------------------");
        System.out.println("  Medicine Name:  " + name + " (" + this.toString() + ")");
        System.out.println("  Dosage:         " + dosage);
        System.out.println("  Frequency:      " + frequency);
        System.out.println("  Next Dose Time: " + nextTakeTime.format(FORMATTER));
        System.out.println("  Status:         " + getStatusDisplay());
        
        if (treatmentDurationInDays > 0) {
            LocalDate today = LocalDate.now();
            LocalDate endDate = startDate.plusDays(treatmentDurationInDays - 1);
            long daysRemaining = ChronoUnit.DAYS.between(today, endDate) + 1; 
            
            System.out.println("  Start Date:     " + startDate.format(getDateFormatter()));
            System.out.println("  Total Duration: " + treatmentDurationInDays + " days");
            
            if (daysRemaining > 0 && (today.isBefore(endDate) || today.isEqual(endDate)) && isActive) {
                System.out.println("  Days Remaining: " + daysRemaining);
            } else if (isDurationExceeded()) {
                System.out.println("  Duration Status: Treatment duration of " + treatmentDurationInDays + " days has been exceeded.");
            }
        } else {
            System.out.println("  Duration:       Continuous/Indefinite");
        }
    }
}

class OralMedicine extends Medicine {
    public OralMedicine(String name, String dosage, String frequency, LocalDateTime nextTakeTime, long durationDays) {
        super(name, dosage, frequency, nextTakeTime, durationDays);
    }
    @Override
    public void take() {
        System.out.println(" Instruction: Swallow the Oral Medicine: " + getName());
        System.out.println("------------------------------------\n");
    }
    @Override
    public String toString() {
        return "Oral Medicine";
    }
}

class Tablet extends Medicine {
    public Tablet(String name, String dosage, String frequency, LocalDateTime nextTakeTime, long durationDays) {
        super(name, dosage, frequency, nextTakeTime, durationDays);
    }
    @Override
    public void take() {
        System.out.println(" Instruction: Take Tablet with water: " + getName());
        System.out.println("------------------------------------\n");
    }
    @Override
    public String toString() {
        return "Tablet";
    }
}

class Capsule extends Medicine {
    public Capsule(String name, String dosage, String frequency, LocalDateTime nextTakeTime, long durationDays) {
        super(name, dosage, frequency, nextTakeTime, durationDays);
    }
    @Override
    public void take() {
        System.out.println(" Instruction: Swallow Capsule whole: " + getName());
        System.out.println("------------------------------------\n");
    }
    @Override
    public String toString() {
        return "Capsule";
    }
}

public class Medical {

    private static final DateTimeFormatter INPUT_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private static Medicine createMedicine(Scanner sc) {
        System.out.println("\n=== NEW PRESCRIPTION SETUP (Menu 1) ===");
        System.out.print("Enter Name: ");
        String name = sc.nextLine();

        System.out.print("Enter Dosage: ");
        String dosage = sc.nextLine();

        System.out.print("Enter Frequency (e.g., '8 hours' or '1 day'): ");
        String frequency = sc.nextLine();

        LocalDateTime initialTime = null;
        while (initialTime == null) {
            System.out.println("\n--- Initial Dose Time ---");
            System.out.print("Enter FIRST dose Date (Format: DD/MM/YYYY): ");
            String dateStr = sc.nextLine();

            System.out.print("Enter FIRST dose Time (Format: HH:MM): ");
            String timeStr = sc.nextLine();
            
            String combinedStr = dateStr + " " + timeStr;

            try {
                initialTime = LocalDateTime.parse(combinedStr, INPUT_FORMATTER);
                if (initialTime.isBefore(LocalDateTime.now())) {
                    System.out.println("Warning: Initial dose time is in the past. Proceeding with entry.");
                }
            } catch (DateTimeParseException e) {
                System.out.println("Invalid Date/Time format. Please ensure Date is DD/MM/YYYY and Time is HH:MM.");
            }
        }
        
        long durationDays = -1; 
        while(true) {
            System.out.println("\n--- Treatment Duration ---");
            System.out.println("Set the total number of days for the treatment.");
            System.out.print("Enter total treatment duration in days (Enter 0 for continuous/indefinite): ");
            String durationStr = sc.nextLine().trim();

            if (durationStr.isEmpty()) {
                durationStr = "0"; // Treat empty input as 0 for continuous
            }
            
            try {
                durationDays = Long.parseLong(durationStr);
                if (durationDays >= 0) {
                    System.out.println("Duration set: " + (durationDays == 0 ? "Continuous/Indefinite" : durationDays + " days"));
                    break;
                } else {
                    System.out.println("Duration cannot be negative. Please enter 0 or a positive number.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a whole number (e.g., 0, 7, 14, etc.).");
            }
        }

        System.out.println("\n--- Medicine Type ---");
        System.out.println("1 - Oral Medicine");
        System.out.println("2 - Tablet");
        System.out.println("3 - Capsule");
        
        int type = 0;
        while(true) {
            System.out.print("Choose type (1-3): ");
            String typeStr = sc.nextLine();
            try {
                type = Integer.parseInt(typeStr);
                if (type >= 1 && type <= 3) {
                    break;
                } else {
                    System.out.println("Invalid choice. Please enter a number between 1 and 3.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter the number 1, 2, or 3.");
            }
        }

        return switch (type) {
            case 1 -> new OralMedicine(name, dosage, frequency, initialTime, durationDays);
            case 2 -> new Tablet(name, dosage, frequency, initialTime, durationDays);
            case 3 -> new Capsule(name, dosage, frequency, initialTime, durationDays);
            default -> new OralMedicine(name, dosage, frequency, initialTime, durationDays);
        };
    }
    
    /**
     * Lists only ACTIVE, NON-COMPLETED prescriptions and returns the index 
     * in the main list. Used by Menu 3 (Take Dose) and Menu 5 (Remove).
     */
    private static int getActiveIndex(Scanner sc, List<Medicine> meds) {
        
        // 1. Filter for items that are currently ACTIVE and NOT completed
        List<Medicine> activeMeds = new ArrayList<>();
        for(Medicine m : meds) {
            if (m.getIsActive() && !m.getIsCompleted()) {
                activeMeds.add(m);
            }
        }
        
        if (activeMeds.isEmpty()) {
            System.out.println("\n--- Schedule Empty ---");
            System.out.println("No prescriptions are currently active/in progress for dosing.");
            return -1;
        }

        System.out.println("\n=== SELECT ACTIVE PRESCRIPTION ===");
        System.out.println("=======================================================================================");
        System.out.println("No. | NAME                  | DOSAGE       | NEXT DOSE             | STATUS");
        System.out.println("=======================================================================================");
        
        // Sort the active list by next dose time
        activeMeds.sort(Comparator.comparing(Medicine::getNextTakeTime));
        
        // Create a mapping to link the displayed index (1, 2, 3...) to the original meds list index
        List<Integer> mapToIndex = new ArrayList<>(); 

        for (int i = 0; i < activeMeds.size(); i++) {
            Medicine m = activeMeds.get(i);
            String doseTime = m.getNextTakeTime().format(DateTimeFormatter.ofPattern("HH:mm dd/MM"));
            String status = m.getStatusDisplay();
            
            // Find the original index for removal/modification later
            mapToIndex.add(meds.indexOf(m));

            System.out.printf("%3d | %-20s | %-12s | %-20s | %s\n", (i + 1), m.getName(), m.getDosage(), doseTime, status);
        }
        System.out.println("=======================================================================================");

        System.out.print("Enter the number of the prescription to select (0 to cancel): ");
        int selection = -1;
        
        String indexStr = sc.nextLine(); 

        try {
            selection = Integer.parseInt(indexStr);
        } catch (NumberFormatException e) {
            System.out.println("\nInvalid input. Selection must be a number.");
            return -1;
        }
        
        if (selection == 0) {
            System.out.println("Operation cancelled.");
            return -1;
        }

        if (selection > 0 && selection <= activeMeds.size()) {
            // Return the index from the original 'meds' list
            return mapToIndex.get(selection - 1);
        } else {
            System.out.println("\nInvalid selection. Please choose a number from the list.");
            return -1;
        }
    }
    
    /**
     * Handles Menu 3: Mark Dose Taken and Recalculate Next Time.
     */
    private static void takeAndRecalculate(Scanner sc, List<Medicine> meds) {
        // Only list active/in-progress items
        int index = getActiveIndex(sc, meds);
        if (index != -1) {
            Medicine m = meds.get(index);
            
            System.out.println("\n=== CONFIRM DOSE TAKEN ===");
            System.out.println("Prescription: " + m.getName() + " (" + m.getDosage() + ")");
            m.take(); 
            
            System.out.print("Calculate next dose time? (y/n): ");
            String confirm = sc.nextLine();
            if (confirm.equalsIgnoreCase("y")) {
                m.calculateNextTime();
            } else {
                System.out.println("Next dose time remains unchanged: " + m.getNextTakeTime().format(INPUT_FORMATTER));
            }
        }
    }
    
    /**
     * Handles Menu 4: Change Treatment Status (Active/Inactive/Completed).
     * Now lists ALL medicines for user to manage their status.
     */
    private static void updateMedicineStatus(Scanner sc, List<Medicine> meds) {
        
        if (meds.isEmpty()) {
             System.out.println("\n--- Schedule Empty ---");
             System.out.println("No prescriptions are currently entered.");
             return;
        }

        System.out.println("\n=== SELECT PRESCRIPTION (ALL) FOR STATUS UPDATE (Menu 4) ===");
        System.out.println("=======================================================================================");
        System.out.println("No. | NAME                  | DOSAGE       | NEXT DOSE             | STATUS");
        System.out.println("=======================================================================================");
        
        // List ALL meds, sorted by next dose time
        meds.sort(Comparator.comparing(Medicine::getNextTakeTime));
        
        for (int i = 0; i < meds.size(); i++) {
            Medicine m = meds.get(i);
            String doseTime = m.getNextTakeTime().format(DateTimeFormatter.ofPattern("HH:mm dd/MM"));
            String status = m.getStatusDisplay();
            System.out.printf("%3d | %-20s | %-12s | %-20s | %s\n", (i + 1), m.getName(), m.getDosage(), doseTime, status);
        }
        System.out.println("=======================================================================================");
        
        System.out.print("Enter the number of the prescription to select (0 to cancel): ");
        int index = -1;
        String indexStr = sc.nextLine();
        
        try {
            index = Integer.parseInt(indexStr) - 1;
        } catch (NumberFormatException e) {
            System.out.println("\nInvalid input. Selection must be a number.");
            return;
        }
        
        if (index < 0 || index >= meds.size()) {
            System.out.println("Invalid selection or operation cancelled.");
            return;
        }
        
        Medicine medToUpdate = meds.get(index);
        System.out.println("\n=== UPDATE STATUS: " + medToUpdate.getName().toUpperCase() + " ===");
        
        System.out.println("Current Status: " + medToUpdate.getStatusDisplay() + "\n");
        
        System.out.println("Choose new status:");
        System.out.println("1 - ACTIVE (Currently taking)");
        System.out.println("2 - INACTIVE (Paused/On hold)");
        System.out.println("3 - COMPLETED (Finished treatment - Note: This will remove it from the list if confirmed)");
        
        System.out.print("Enter choice (1-3): ");
        String choiceStr = sc.nextLine();
        int choice = 0;
        try {
            choice = Integer.parseInt(choiceStr);
        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Status remains unchanged.");
            return;
        }

        switch (choice) {
            case 1:
                medToUpdate.setIsActive(true);
                System.out.println("\nStatus updated: ACTIVE. This treatment is now ready for dosing.");
                break;
            case 2:
                medToUpdate.setIsActive(false);
                System.out.println("\nStatus updated: INACTIVE. This treatment is now paused.");
                break;
            case 3:
                System.out.print("Are you sure you want to mark '" + medToUpdate.getName() + "' as COMPLETED and remove it? (y/n): ");
                String confirmRemove = sc.nextLine();
                if (confirmRemove.equalsIgnoreCase("y")) {
                    medToUpdate.setIsCompleted(true);
                    // It is cleaner to remove completed treatments to declutter the master list
                    meds.remove(index); 
                    System.out.println("\nStatus updated: COMPLETED. '" + medToUpdate.getName() + "' has been permanently removed.");
                } else {
                    System.out.println("\nStatus change cancelled. Prescription remains unchanged.");
                }
                break;
            default:
                System.out.println("Invalid choice. Status remains unchanged.");
        }
    }
    
    private static void displayAgeRecommendation(int age, String medName) {
        System.out.println("------------------------------------");
        System.out.println("|   AGE-BASED DOSAGE INSIGHTS    |");
        System.out.println("------------------------------------");
        System.out.println("Patient Age: " + age + " years old.");
        
        if (age <= 12) {
            System.out.println("Insight for " + medName + ": Patient is a **child**. Dosage must be pediatric (based on weight/surface area).");
        } else if (age >= 65) {
            System.out.println("Insight for " + medName + ": Patient is a **senior**. Reduced dosage or close monitoring may be required.");
        } else {
            System.out.println("Insight for " + medName + ": Patient is an **adult**. Standard adult dosage is typically followed.");
        }
        System.out.println("------------------------------------\n");
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        List<Medicine> meds = new ArrayList<>();
        
        System.out.println("=== WELCOME TO THE PRESCRIPTION TRACKER ===");
        System.out.println("--- Patient Information Setup ---");
        System.out.print("Enter First Name: ");
        String firstName = sc.nextLine();
        System.out.print("Enter Middle Initial: ");
        String middleInitial = sc.nextLine();
        System.out.print("Enter Last Name: ");
        String lastName = sc.nextLine();
        
        int age = 0;
        while(age <= 0) {
            System.out.print("Enter Age: ");
            String ageStr = sc.nextLine();
            try {
                age = Integer.parseInt(ageStr);
                if (age <= 0) {
                    System.out.println("Age must be a positive whole number.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a whole number for age.");
            }
        }
        
        String prefix = "";
        boolean validSex = false;
        
        while (!validSex) {
            System.out.print("Enter Sex (F/M/Female/Male): ");
            String inputSex = sc.nextLine().trim();
            String normalizedSex = inputSex.toLowerCase();

            switch (normalizedSex) {
                case "f", "female" -> {
                    prefix = "Ms./Mrs./Miss";
                    validSex = true;
                }
                case "m", "male" -> {
                    prefix = "Mr.";
                    validSex = true;
                }
                default -> {
                    System.out.println("Invalid input. Please enter 'F', 'M', 'Female', or 'Male'.");
                }
            }
        }
        
        System.out.println("\n=======================================================");
        System.out.println("  PATIENT: " + prefix + " " + firstName + " " + middleInitial + ". " + lastName + " (Age: " + age + ")");
        System.out.println("  SYSTEM READY. Please select an option from the menu.");
        System.out.println("=======================================================");

        int choice = -1;
        while (choice != 6) {
            System.out.println("\n\n=== MAIN SCHEDULE MENU ===");
            System.out.println("1. Add New Prescription");
            System.out.println("2. View Complete Schedule and History"); // Updated label
            System.out.println("3. Mark Dose Taken & Calculate Next Time"); 
            System.out.println("4. Change Treatment Status (Active/Inactive/Completed)"); // Fixed logic
            System.out.println("5. Remove Prescription (Only Active/Inactive)");
            System.out.println("6. Exit Program");
            System.out.println("============================");
            System.out.print("Enter your choice (1-6): ");

            String choiceStr = sc.nextLine();
            
            try {
                choice = Integer.parseInt(choiceStr);
            } catch (NumberFormatException e) {
                System.out.println("\nInvalid input. Please enter a number.");
                continue;
            }

            switch (choice) {
                case 1:
                    Medicine newMed = createMedicine(sc);
                    meds.add(newMed);
                    System.out.println("\nNew prescription '" + newMed.getName() + "' added successfully. Status is ACTIVE.");
                    displayAgeRecommendation(age, newMed.getName()); 
                    break;

                case 2:
                    // FIX: This case now lists ALL prescriptions, providing a complete history/data view.
                    System.out.println("\n=== COMPLETE SCHEDULE & HISTORY (Menu 2) ===");
                    if (meds.isEmpty()) {
                        System.out.println("Your schedule is empty. Use Option 1 to add prescriptions.");
                    } else {
                        // Sort ALL items by next dose time
                        meds.sort(Comparator.comparing(Medicine::getNextTakeTime));

                        System.out.println("=================================================================================================================");
                        System.out.println("No. | NAME                  | DOSAGE       | FREQUENCY | NEXT DOSE             | DURATION | STATUS");
                        System.out.println("=================================================================================================================");

                        for (int i = 0; i < meds.size(); i++) {
                            Medicine m = meds.get(i);
                            
                            String doseTime = m.getNextTakeTime().format(DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy"));
                            String status = m.getStatusDisplay();
                            String freq = m.getFrequency();
                            String durationText = m.getTreatmentDurationInDays() > 0 ? m.getTreatmentDurationInDays() + " days" : "Continuous";
                            
                            System.out.printf("%3d | %-20s | %-12s | %-9s | %-20s | %-8s | %s\n", 
                                                (i + 1), m.getName(), m.getDosage(), freq, doseTime, durationText, status);
                        }
                        System.out.println("=================================================================================================================\n");
                    }
                    break;
                
                case 3:
                    takeAndRecalculate(sc, meds);
                    break;

                case 4:
                    // FIX: Uses the enhanced function for manual status control
                    updateMedicineStatus(sc, meds);
                    break;

                case 5:
                    // Reuse getActiveIndex, which lists active prescriptions for selection (or any item that isn't completed)
                    int removeIndex = getActiveIndex(sc, meds);
                    if (removeIndex != -1) {
                        Medicine removedMed = meds.remove(removeIndex);
                        System.out.println("\nSuccessfully removed '" + removedMed.getName() + "' from your schedule.");
                    }
                    break;

                case 6:
                    System.out.println("\n===========================================");
                    System.out.println("Thank thank you for using the Medical Reminder System!");
                    System.out.println("===========================================");
                    break;

                default:
                    System.out.println("\nInvalid choice. Please enter a number between 1 and 6.");
                    break;
            }
        }
        sc.close();
    }
}